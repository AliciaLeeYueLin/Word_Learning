
package com.example.wordlearning.data.ui

import android.os.Bundle
import android.widget.Toast
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.wordlearning.R
import com.example.wordlearning.data.data.Word
import com.example.wordlearning.data.data.WordDatabase
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddWordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_word)

        // Connect XML input fields
        val etTitle = findViewById<TextInputEditText>(R.id.etTitle)
        val etMeaning = findViewById<TextInputEditText>(R.id.etMeaning)
        val etSynonyms = findViewById<TextInputEditText>(R.id.etSynonyms)
        val etDetails = findViewById<TextInputEditText>(R.id.etDetails)

        // Connect buttons
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        val btnBack = findViewById<Button>(R.id.btnBack)

        // Connect database and DAO
        val dao = WordDatabase.getDatabase(this).wordDao()

        // CREATE: Add new word
        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val meaning = etMeaning.text.toString().trim()
            val synonyms = etSynonyms.text.toString().trim()
            val details = etDetails.text.toString().trim()

            if (title.isEmpty() || meaning.isEmpty()) {
                Toast.makeText(this, "Please enter title and meaning", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val word = Word(
                title = title,
                meaning = meaning,
                synonyms = synonyms,
                details = details,
                createdAt = System.currentTimeMillis()
            )

            lifecycleScope.launch {
                dao.addWord(word)

                Toast.makeText(
                    this@AddWordActivity,
                    "Word added successfully!",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }

        // BACK: Return to previous screen
        btnBack.setOnClickListener {
            finish()
        }
    }
}
