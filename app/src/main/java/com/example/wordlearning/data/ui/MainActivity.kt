package com.example.wordlearning.data.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.wordlearning.R
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : AppCompatActivity() {

    // Track current search text and sort order in Activity so tab switches keep them
    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow("date_desc")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val btnAddWord = findViewById<Button>(R.id.btnAddWord)
        val btnSort = findViewById<ImageButton>(R.id.btnSort)
        val searchWord = findViewById<EditText>(R.id.searchWord)
        val tabNewWord = findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = findViewById<TextView>(R.id.tabCompletedWord)

        btnAddWord.setOnClickListener {
            val intent = Intent(this, AddWordActivity::class.java)
            startActivity(intent)
        }

        // Load default "New Word" fragment only when Activity is first created
        if (savedInstanceState == null) {
            openWordTab(isCompleted = false, tabNewWord = tabNewWord, tabCompletedWord = tabCompletedWord)
        }

        // New Words tab
        tabNewWord.setOnClickListener {
            openWordTab(isCompleted = false, tabNewWord = tabNewWord, tabCompletedWord = tabCompletedWord)
        }

        // Completed Words tab
        tabCompletedWord.setOnClickListener {
            openWordTab(isCompleted = true, tabNewWord = tabNewWord, tabCompletedWord = tabCompletedWord)
        }

        // SEARCH: Forward changes to the active WordListFragment
        searchWord.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                val trimmed = s.toString().trim()
                searchQuery.value = trimmed
                currentWordFragment()?.updateSearchQuery(trimmed)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // SORT: Open sorting dialog
        btnSort.setOnClickListener {
            showSortDialog()
        }
    }

    private fun currentWordFragment(): WordListFragment? {
        return supportFragmentManager.findFragmentById(R.id.fragmentContainer) as? WordListFragment
    }

    private fun openWordTab(
        isCompleted: Boolean,
        tabNewWord: TextView,
        tabCompletedWord: TextView
    ) {
        if (isCompleted) {
            tabCompletedWord.setTextColor(Color.parseColor("#2196E8"))
            tabNewWord.setTextColor(Color.WHITE)
        } else {
            tabNewWord.setTextColor(Color.parseColor("#2196E8"))
            tabCompletedWord.setTextColor(Color.WHITE)
        }

        val fragment = WordListFragment.newInstance(isCompleted)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .runOnCommit {
                fragment.updateSearchQuery(searchQuery.value)
                fragment.updateSortOrder(sortOrder.value)
            }
            .commit()
    }

    // Show sorting dialog
    private fun showSortDialog() {
        val sortOrderOptions = arrayOf(
            "Ascending",
            "Descending"
        )

        val sortByOptions = arrayOf(
            "Title",
            "Date"
        )

        // Keep temporary selections
        var selectedOrder = 0
        var selectedSortBy = 0

        val dialogLayout = LinearLayout(this)
        dialogLayout.orientation = LinearLayout.VERTICAL
        dialogLayout.setPadding(50, 20, 30, 10)

        // First condition: Ascending or Descending
        val orderTitle = TextView(this)
        orderTitle.text = "Sort Order"
        orderTitle.textSize = 18f
        dialogLayout.addView(orderTitle)

        val orderRadioGroup = RadioGroup(this)
        orderRadioGroup.orientation = RadioGroup.VERTICAL

        sortOrderOptions.forEachIndexed { index, option ->
            val radioButton = RadioButton(this)
            radioButton.text = option
            radioButton.id = View.generateViewId()
            orderRadioGroup.addView(radioButton)

            if (index == selectedOrder) {
                radioButton.isChecked = true
            }
        }

        orderRadioGroup.setOnCheckedChangeListener { group, checkedId ->
            selectedOrder = group.indexOfChild(
                group.findViewById(checkedId)
            )
        }
        dialogLayout.addView(orderRadioGroup)

        // Second condition: Title or Date
        val sortByTitle = TextView(this)
        sortByTitle.text = "Sort By"
        sortByTitle.textSize = 18f
        dialogLayout.addView(sortByTitle)

        val sortByRadioGroup = RadioGroup(this)
        sortByRadioGroup.orientation = RadioGroup.VERTICAL

        sortByOptions.forEachIndexed { index, option ->
            val radioButton = RadioButton(this)
            radioButton.text = option
            radioButton.id = View.generateViewId()
            sortByRadioGroup.addView(radioButton)

            if (index == selectedSortBy) {
                radioButton.isChecked = true
            }
        }

        sortByRadioGroup.setOnCheckedChangeListener { group, checkedId ->
            selectedSortBy = group.indexOfChild(
                group.findViewById(checkedId)
            )
        }
        dialogLayout.addView(sortByRadioGroup)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Sort Words")
            .setView(dialogLayout)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Done", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val selectedValue = when {
                        selectedSortBy == 0 && selectedOrder == 0 -> "title_asc"
                        selectedSortBy == 0 && selectedOrder == 1 -> "title_desc"
                        selectedSortBy == 1 && selectedOrder == 0 -> "date_asc"
                        else -> "date_desc"
                    }

                    // Apply sorting only after Done
                    sortOrder.value = selectedValue
                    currentWordFragment()?.updateSortOrder(selectedValue)

                    dialog.dismiss()
                }
        }

        dialog.show()
    }
}