package com.example.wordlearning.data.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

//hold database file, connect word and wordDao
@Database(
    entities = [Word::class], //tell which tables belong in this database
    version = 1, //structure version
    exportSchema = false //avoid warning when aren't exporting schema JSON files to folder
)
abstract class WordDatabase : RoomDatabase(){
    abstract fun wordDao(): WordDao //app access to WordDao
    companion object{
        @Volatile
        private var INSTANCE: WordDatabase? = null
        fun getDatabase(context: Context): WordDatabase { //check for instance to reuse
            return INSTANCE ?: synchronized(this) { //if yes reuse instance, if no make sure only one build at a time
                val instance = Room.databaseBuilder(
                    context.applicationContext, //prevent memory leak
                    WordDatabase::class.java,
                    "word_learning_db"  //random room name for local database
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}