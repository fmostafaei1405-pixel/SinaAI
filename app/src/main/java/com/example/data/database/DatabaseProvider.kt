package com.example.data.database

import android.content.Context
import androidx.room.Room
import com.example.data.repository.ChatRepository

object DatabaseProvider {
    private var database: ChatDatabase? = null
    private var repository: ChatRepository? = null

    fun getRepository(context: Context): ChatRepository {
        if (repository == null) {
            val db = database ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChatDatabase::class.java,
                    "sina_chat_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                database = instance
                instance
            }
            repository = ChatRepository(db.chatDao())
        }
        return repository!!
    }
}
