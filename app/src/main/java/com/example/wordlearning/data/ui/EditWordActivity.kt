
package com.example.wordlearning.data.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.wordlearning.R
import com.example.wordlearning.data.data.WordDatabase
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import android.content.Intent
class EditWordActivity : AppCompatActivity() {

    private var currentWordId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_word)

        // Connect XML input fields
        val etTitle = findViewById<TextInputEditText>(R.id.etTitle)
        val etMeaning = findViewById<TextInputEditText>(R.id.etMeaning)
        val etSynonyms = findViewById<TextInputEditText>(R.id.etSynonyms)
        val etDetails = findViewById<TextInputEditText>(R.id.etDetails)

        // Connect buttons
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)

        // Connect database and DAO
        val dao = WordDatabase.getDatabase(this).wordDao()

        // Receive selected word ID
        currentWordId = intent.getIntExtra("WORD_ID", -1)

        if (currentWordId == -1) {
            Toast.makeText(this, "Word ID not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // READ: Load existing word information
        lifecycleScope.launch {
            val word = dao.getWordById(currentWordId)

            if (word != null) {
                etTitle.setText(word.title)
                etMeaning.setText(word.meaning)
                etSynonyms.setText(word.synonyms)
                etDetails.setText(word.details)
            } else {
                Toast.makeText(
                    this@EditWordActivity,
                    "Word not found",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }

        // UPDATE: Save modified word
        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val meaning = etMeaning.text.toString().trim()
            val synonyms = etSynonyms.text.toString().trim()
            val details = etDetails.text.toString().trim()

            if (title.isEmpty() || meaning.isEmpty()) {
                Toast.makeText(
                    this,
                    "Please enter title and meaning",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                // Retrieve original word
                val oldWord = dao.getWordById(currentWordId)

                if (oldWord != null) {

                    // Create updated word with the same ID
                    val updatedWord = oldWord.copy(
                        title = title,
                        meaning = meaning,
                        synonyms = synonyms,
                        details = details
                    )

                    // UPDATE: Save changes to Room database
                    dao.updateWord(updatedWord)

                    Toast.makeText(
                        this@EditWordActivity,
                        "Word updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Save changes to Room database
                    dao.updateWord(updatedWord)

                    Toast.makeText(
                        this@EditWordActivity,
                        "Word updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@EditWordActivity, MainActivity::class.java)

                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                    startActivity(intent)
                    finish()

                } else {
                    Toast.makeText(
                        this@EditWordActivity,
                        "Word not found!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
