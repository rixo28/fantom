package com.fantom.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromMessageType(type: MessageType): String = type.name

    @TypeConverter
    fun toMessageType(name: String): MessageType = MessageType.valueOf(name)
}

@Database(entities = [Friend::class, Message::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class FantomDatabase : RoomDatabase() {
    abstract fun dao(): FantomDao

    companion object {
        @Volatile
        private var instance: FantomDatabase? = null

        fun get(context: Context): FantomDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FantomDatabase::class.java,
                    "fantom.db"
                ).build().also { instance = it }
            }
    }
}
