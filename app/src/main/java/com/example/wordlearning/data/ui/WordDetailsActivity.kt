package com.example.wordlearning

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.wordlearning.data.data.WordDatabase
import com.example.wordlearning.data.data.WordRepository
import kotlinx.coroutines.launch
import com.example.wordlearning.R
import android.content.Intent
import com.example.wordlearning.data.ui.EditWordActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.wordlearning.data.ui.MainActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class WordDetailsActivity : AppCompatActivity() {

    private lateinit var repository: WordRepository

    private lateinit var title: TextView
    private lateinit var meaning: TextView
    private lateinit var synonyms: TextView
    private lateinit var details: TextView

    private var currentWordId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_word_details)

        title = findViewById(R.id.tvTitle)
        meaning = findViewById(R.id.tvMeaning)
        synonyms = findViewById(R.id.tvSynonyms)
        details = findViewById(R.id.tvDetails)

        val btnDone = findViewById<Button>(R.id.btnDone)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        // Connect to database
        val dao = WordDatabase.getDatabase(applicationContext).wordDao()
        repository = WordRepository(dao)

        // Receive selected word ID
        currentWordId = intent.getIntExtra("WORD_ID", -1)

        if (currentWordId != -1) {
            loadWordDetails()
        } else {
            Toast.makeText(this, "Word ID not found", Toast.LENGTH_SHORT).show()
        }

        btnDelete.setOnClickListener {
            showDeleteDialog()
        }

        btnDone.setOnClickListener {
            showCompletedDialog()
        }

        btnUpdate.setOnClickListener {

            val intent = Intent(this, EditWordActivity::class.java)

            intent.putExtra("WORD_ID", currentWordId)

            startActivity(intent)
        }
    }

    private fun loadWordDetails() {
        lifecycleScope.launch {
            val word = repository.getWordById(currentWordId)

            if (word != null) {
                title.text = word.title
                meaning.text = word.meaning
                synonyms.text = word.synonyms
                details.text = word.details
            } else {
                Toast.makeText(
                    this@WordDetailsActivity,
                    "Word not found",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Word")
            .setMessage("Are you sure you want to delete this word?")
            .setPositiveButton("Yes") { _, _ ->

                lifecycleScope.launch {

                    val dao = WordDatabase
                        .getDatabase(this@WordDetailsActivity)
                        .wordDao()

                    val word = dao.getWordById(currentWordId)

                    if (word != null) {

                        // Delete the word from Room database
                        dao.deleteWord(word)

                        Toast.makeText(
                            this@WordDetailsActivity,
                            "Word deleted successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Navigate back to MainActivity
                        val intent = Intent(
                            this@WordDetailsActivity,
                            MainActivity::class.java
                        )

                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP

                        startActivity(intent)
                        finish()
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showCompletedDialog() {
        AlertDialog.Builder(this)
            .setTitle("Are you sure?")
            .setMessage("Do you want to move this word to completed list?")
            .setPositiveButton("Yes") { _, _ ->

                lifecycleScope.launch {
                    val dao = WordDatabase.getDatabase(this@WordDetailsActivity).wordDao()

                    val word = dao.getWordById(currentWordId)

                    if (word != null) {
                        val updatedWord = word.copy(
                            isCompleted = true,
                            isAvailable = true
                        )

                        dao.updateWord(updatedWord)

                        Toast.makeText(
                            this@WordDetailsActivity,
                            "Word moved to completed!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(
                            this@WordDetailsActivity,
                            MainActivity::class.java
                        )

                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP

                        startActivity(intent)
                        finish()
                    }
                }
            }
            .setNegativeButton("No", null)
            .show()
    }
}