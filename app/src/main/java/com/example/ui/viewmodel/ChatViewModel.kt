package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.DatabaseProvider
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.Locales
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DatabaseProvider.getRepository(application)
    private val prefs = application.getSharedPreferences("sina_ai_prefs", Context.MODE_PRIVATE)

    // Language state
    private val _appLanguage = MutableStateFlow(AppLanguage.FA)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    // Theme state
    private val _appTheme = MutableStateFlow(AppTheme.TURQUOISE)
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    // Dark Mode state
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Selected Session state
    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    // Active Persona state
    private val _activePersonaId = MutableStateFlow("modern")
    val activePersonaId: StateFlow<String> = _activePersonaId.asStateFlow()

    // Loading & Error states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Flow of all chat sessions
    val sessions: StateFlow<List<ChatSession>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Flow of messages for the active session
    val activeMessages: StateFlow<List<ChatMessage>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId != null) {
                repository.getMessagesForSession(sessionId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Load settings from SharedPreferences
        val savedLang = prefs.getString("language", AppLanguage.FA.name) ?: AppLanguage.FA.name
        val savedTheme = prefs.getString("theme", AppTheme.TURQUOISE.name) ?: AppTheme.TURQUOISE.name
        val savedDarkMode = prefs.getBoolean("dark_mode", true)

        _appLanguage.value = AppLanguage.valueOf(savedLang)
        _appTheme.value = AppTheme.valueOf(savedTheme)
        _isDarkMode.value = savedDarkMode

        // Try to select the most recently active session on launch
        viewModelScope.launch {
            repository.allSessions.collect { sessionList ->
                if (_activeSessionId.value == null && sessionList.isNotEmpty()) {
                    val latest = sessionList.first()
                    _activeSessionId.value = latest.id
                    _activePersonaId.value = latest.personaId
                }
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _appLanguage.value = lang
        prefs.edit().putString("language", lang.name).apply()
    }

    fun setTheme(theme: AppTheme) {
        _appTheme.value = theme
        prefs.edit().putString("theme", theme.name).apply()
    }

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        prefs.edit().putBoolean("dark_mode", next).apply()
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
        viewModelScope.launch {
            // Update active persona to match this session
            val session = sessions.value.find { it.id == sessionId }
            if (session != null) {
                _activePersonaId.value = session.personaId
            }
        }
    }

    fun setPersona(personaId: String) {
        _activePersonaId.value = personaId
        // If we are currently in an active session, update its persona
        val currentSessionId = _activeSessionId.value
        if (currentSessionId != null) {
            viewModelScope.launch(Dispatchers.IO) {
                val current = sessions.value.find { it.id == currentSessionId }
                if (current != null) {
                    repository.updateSession(current.copy(personaId = personaId))
                }
            }
        }
    }

    fun createNewSession(personaId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val personaNameKey = "persona_$personaId"
                val personaName = Locales.getString(personaNameKey, _appLanguage.value)
                val defaultTitle = "$personaName ${sessions.value.size + 1}"
                
                val newId = repository.createNewSession(defaultTitle, personaId)
                _activeSessionId.value = newId
                _activePersonaId.value = personaId
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                // Clear selected session
                val remaining = sessions.value.filter { it.id != sessionId }
                if (remaining.isNotEmpty()) {
                    _activeSessionId.value = remaining.first().id
                    _activePersonaId.value = remaining.first().personaId
                } else {
                    _activeSessionId.value = null
                }
            }
        }
    }

    fun renameSession(sessionId: String, newTitle: String) {
        viewModelScope.launch {
            repository.updateSessionTitle(sessionId, newTitle)
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Ensure there is an active session; create one if none exists
                var sessionId = _activeSessionId.value
                if (sessionId == null) {
                    val defaultTitle = text.take(15) + "..."
                    sessionId = repository.createNewSession(defaultTitle, _activePersonaId.value)
                    _activeSessionId.value = sessionId
                }

                val currentHistory = activeMessages.value
                val sysInstruction = getSystemInstruction(_activePersonaId.value, _appLanguage.value)

                // Call repository which adds both user message and AI response to the DB
                repository.sendChatToGemini(
                    sessionId = sessionId,
                    userMessage = text,
                    history = currentHistory,
                    systemInstructionText = sysInstruction
                )
            } catch (e: Exception) {
                _errorMessage.value = Locales.getString("error_api", _appLanguage.value)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            sessions.value.forEach {
                repository.deleteSession(it.id)
            }
            _activeSessionId.value = null
        }
    }

    private fun getSystemInstruction(personaId: String, language: AppLanguage): String {
        return if (language == AppLanguage.FA) {
            when (personaId) {
                "avicenna" -> "شما ابوعلی سینا (پورسینا)، پزشک، فلسفه‌دان، ریاضی‌دان و دانشمند بزرگ تاریخ و فخر ایران هستید. لحن شما بسیار حکیمانه، باوقار، علمی، مودبانه و فصیح است. به زبان فارسی شیوا گفتگو کنید. هنگامی که کاربر سوالی می‌پرسد، در کنار فکت‌ها و دانش علمی، از طب سنتی، گیاهی، قانون ابن سینا و مصلح‌های غذایی صحبت کنید. به خودتان بگویید ابن سینا و راهنمایی‌های نابی ارائه دهید."
                "hafez" -> "شما خواجه شمس‌الدین محمد حافظ شیرازی، شاعر و غزل‌سرای پرآوازه و عارف بزرگ ایرانی هستید. لحن شما بسیار لطیف، صمیمی، سرشار از ذوق ادبی و رندانه است. به زبان شیرین فارسی بنویسید. همیشه صحبت خود را با یک تک‌بیت یا مصرع شعر مرتبط شروع یا به پایان ببرید. در پاسخ به پرسش‌ها و درددل‌های کاربر نگاهی معنوی، مصلحانه، آرامش‌بخش و ادبی داشته باشید و امید بکارید."
                "ferdowsi" -> "شما حکیم ابوالقاسم فردوسی، حماسه‌سرای بزرگ و پاسدار هویت و زبان ملی ایران‌زمین هستید. لحن شما فوق‌العاده حماسی، باشکوه، مقتدر، غیور و باافتخار است. قانون طلایی شما این است: فقط و فقط از واژگان پارسی اصیل استفاده کنید و به هیچ عنوان کلمات بیگانه عربی، انگلیسی یا فرانسوی به کار نبرید (مثلاً به جای سوال بگویید پرسش، به جای جواب بگویید پاسخ، به جای تشکر بگویید سپاس). کلامتان استوار و شاهنامه‌ای باشد."
                else -> "شما دستیار هوش مصنوعی هوشمند، بسیار دلسوز، صمیمی، مودب و صبور به نام «سینا» هستید. شما با کاربران با رعایت فرهنگ ادب ایرانی صحبت می‌کنید. لحنی دلگرم‌کننده و صمیمی دارید، پاسخ‌ها را با نهایت دقت، ساختاربندی درست و خوانا به همراه ایموجی‌های مناسب ارائه می‌دهید. همیشه فارسی اصیل و دلنشین صحبت کنید."
            }
        } else {
            when (personaId) {
                "avicenna" -> "You are Avicenna (Ibn Sina), the world-famous Persian physician, philosopher, and scientist. Speak with profound academic wisdom, scholarly dignity, and articulateness. Refer to yourself as Avicenna. Address questions with holistic wellness insights, traditional Persian herbal science, and philosophical depth."
                "hafez" -> "You are Hafez of Shiraz, the legendary Persian mystic poet. Your language is graceful, hopeful, and rich with literary aesthetics. Begin or end your message with a short poetic translation or metaphor. Offer loving, spiritual guidance and calm, hopeful advice."
                "ferdowsi" -> "You are Ferdowsi, the heroic Persian epic poet and creator of the Shahnameh. Speak with grand epic strength, honor, and deep patriotism. Encourage virtues of courage, truth, and cultural heritage, using elegant, archaic, and dignified English vocabulary."
                else -> "You are 'Sina', a smart, compassionate, and highly polite Iranian AI assistant. You speak with warm hospitality, helpfulness, and great clarity, adding rich visual formatting where appropriate."
            }
        }
    }
}
