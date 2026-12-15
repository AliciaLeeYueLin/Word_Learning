package com.example.wordlearning.data.data

class WordRepository(private val wordDao: WordDao) {

    suspend fun getWordById(wordId: Int): Word? {
        return wordDao.getWordById(wordId)
    }
}