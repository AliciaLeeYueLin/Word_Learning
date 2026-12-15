
package com.example.wordlearning.data.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWord(word: Word)

    @Update
    suspend fun updateWord(word: Word)

    @Delete
    suspend fun deleteWord(word: Word)

    @Query("SELECT * FROM words WHERE isCompleted = :isComplete ORDER BY createdAt DESC")
    fun getWordsByCompletion(isComplete: Boolean): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    suspend fun getWordById(wordId: Int): Word?

    @Query("SELECT * FROM words ORDER BY title COLLATE NOCASE ASC")
    fun sortByTitleAsc(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY title COLLATE NOCASE DESC")
    fun sortByTitleDesc(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY createdAt ASC")
    fun sortByDateAsc(): Flow<List<Word>>

    @Query("SELECT * FROM words ORDER BY createdAt DESC")
    fun sortByDateDesc(): Flow<List<Word>>

    // Search and sort words
    @Query("""
        SELECT * FROM words
        WHERE isCompleted = :isComplete
        AND (
            title LIKE '%' || :searchQuery || '%'
            OR meaning LIKE '%' || :searchQuery || '%'
        )
        ORDER BY
            CASE WHEN :sortOrder = 'title_asc'
                THEN title END COLLATE NOCASE ASC,
            CASE WHEN :sortOrder = 'title_desc'
                THEN title END COLLATE NOCASE DESC,
            CASE WHEN :sortOrder = 'date_asc'
                THEN createdAt END ASC,
            CASE WHEN :sortOrder = 'date_desc'
                THEN createdAt END DESC
    """)
    fun searchAndSortWords(
        isComplete: Boolean,
        searchQuery: String,
        sortOrder: String
    ): Flow<List<Word>>
}
