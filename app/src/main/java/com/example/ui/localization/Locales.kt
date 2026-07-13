package com.example.ui.localization

enum class AppLanguage {
    FA, // Persian
    EN  // English
}

object Locales {
    private val faStrings = mapOf(
        "app_title" to "دستیار هوشمند سینا",
        "new_chat" to "گفتگوی جدید",
        "settings" to "تنظیمات",
        "type_message" to "پیام خود را بنویسید...",
        "language" to "زبان برنامه",
        "theme" to "پوسته رنگی",
        "theme_turquoise" to "فیروزه‌ای اصفهان",
        "theme_pomegranate" to "سرخ انار یلدا",
        "theme_saffron" to "طلای زعفران",
        "theme_default" to "بنفش کلاسیک",
        "persona" to "شخصیت هوش مصنوعی",
        "persona_modern" to "دستیار صمیمی مدرن",
        "persona_avicenna" to "ابن سینا (حکیم و طبیب)",
        "persona_hafez" to "حافظ شیرازی (رند و شاعر)",
        "persona_ferdowsi" to "فردوسی پاکزاد (حماسی و ملی)",
        "dark_mode" to "حالت تاریک",
        "clear_history" to "حذف کل تاریخچه",
        "delete_chat" to "حذف این گفتگو",
        "rename_chat" to "تغییر نام",
        "save" to "ذخیره",
        "cancel" to "انصراف",
        "about_sina" to "درباره دستیار سینا",
        "about_text" to "دستیار هوشمند سینا، یک برنامه تمام ایرانی است که با بهره‌گیری از هوش مصنوعی قدرتمند گوگل (Gemini 3.5 Flash)، گفتگوهای تعاملی و لذت‌بخشی را با طعم و فرهنگ غنی ایرانی برای شما فراهم می‌آورد. شما می‌توانید زبان برنامه را تغییر داده، پوسته را شخصی‌سازی کنید و با شخصیت‌های تاریخی ایران‌زمین گفتگو کنید.",
        "error_api" to "خطا در ارتباط با سرور هوش مصنوعی. لطفاً اتصال اینترنت خود یا کلید API خود را بررسی کنید.",
        "loading_reply" to "سینا در حال اندیشیدن است...",
        "suggested_prompts" to "درخواست‌های پیشنهادی",
        "clear_confirm" to "آیا از حذف کل گفتگوها اطمینان دارید؟",
        "delete_confirm" to "آیا از حذف این گفتگو اطمینان دارید؟",
        "yes" to "بله",
        "no" to "خیر",
        "no_sessions" to "هنوز گفتگویی ایجاد نشده است. دکمه بالا را بزنید!",
        "no_messages" to "سلام! من چطور می‌توانم امروز به شما کمک کنم؟ یکی از شخصیت‌ها را انتخاب کنید و پیام دهید.",
        "prompts_modern_1" to "یک شعر زیبا درباره دوستی بخوان",
        "prompts_modern_2" to "طرز تهیه قرمه‌سبزی جاافتاده چیست؟",
        "prompts_avicenna_1" to "برای درمان سرماخوردگی سنتی چه توصیه‌ای داری؟",
        "prompts_avicenna_2" to "رابطه بین ذهن و بدن از دیدگاه شما چیست؟",
        "prompts_hafez_1" to "تفألی به دیوانت بزن و غزل زیبایی برایم بخوان",
        "prompts_hafez_2" to "راز خوشبختی و آرامش در این جهان چیست؟",
        "prompts_ferdowsi_1" to "داستان رستم و سهراب را کوتاه روایت کن",
        "prompts_ferdowsi_2" to "چگونه از زبان پارسی در دنیای امروز پاسداری کنیم؟"
    )

    private val enStrings = mapOf(
        "app_title" to "Sina AI Assistant",
        "new_chat" to "New Chat",
        "settings" to "Settings",
        "type_message" to "Type your message...",
        "language" to "App Language",
        "theme" to "Color Theme",
        "theme_turquoise" to "Persian Turquoise",
        "theme_pomegranate" to "Yalda Pomegranate",
        "theme_saffron" to "Saffron Slate",
        "theme_default" to "Classic Purple",
        "persona" to "AI Persona",
        "persona_modern" to "Friendly Modern Assistant",
        "persona_avicenna" to "Avicenna (Sage & Physician)",
        "persona_hafez" to "Hafez (Poetic & Mystic)",
        "persona_ferdowsi" to "Ferdowsi (Epic & National)",
        "dark_mode" to "Dark Mode",
        "clear_history" to "Clear All History",
        "delete_chat" to "Delete Chat",
        "rename_chat" to "Rename Chat",
        "save" to "Save",
        "cancel" to "Cancel",
        "about_sina" to "About Sina AI",
        "about_text" to "Sina AI is a fully featured Iranian assistant app powered by Google's Gemini 3.5 Flash. It provides interactive, personalized conversations customized with rich Persian cultural context, historical personas, dynamic dark/light and color themes, and dynamic language toggling.",
        "error_api" to "API Error. Please check your internet connection or Google Gemini API Key.",
        "loading_reply" to "Sina is thinking...",
        "suggested_prompts" to "Suggested Prompts",
        "clear_confirm" to "Are you sure you want to clear all conversations?",
        "delete_confirm" to "Are you sure you want to delete this conversation?",
        "yes" to "Yes",
        "no" to "No",
        "no_sessions" to "No chat history yet. Tap above to start!",
        "no_messages" to "Hello! How can I assist you today? Select a persona and send a message.",
        "prompts_modern_1" to "Tell me an interesting fact about Persian history.",
        "prompts_modern_2" to "What is the recipe for a traditional Iranian dish?",
        "prompts_avicenna_1" to "What is your philosophy on holistic wellness?",
        "prompts_avicenna_2" to "Tell me about your famous Canon of Medicine.",
        "prompts_hafez_1" to "Give me a beautiful philosophical quote or verse.",
        "prompts_hafez_2" to "How do you view love and mystical devotion?",
        "prompts_ferdowsi_1" to "Narrate a brief story from the Shahnameh.",
        "prompts_ferdowsi_2" to "Why is preserving national heritage important?"
    )

    fun getString(key: String, language: AppLanguage): String {
        return if (language == AppLanguage.FA) {
            faStrings[key] ?: key
        } else {
            enStrings[key] ?: key
        }
    }
}
