
package com.example.wordlearning.data.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.wordlearning.R
import android.graphics.Color
import android.widget.TextView
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import android.widget.LinearLayout
import android.content.Intent
import android.widget.Button
import android.widget.ImageButton
import android.widget.EditText
import android.text.Editable
import android.text.TextWatcher
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wordlearning.data.data.WordDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import android.widget.RadioButton
import android.widget.RadioGroup

class MainActivity : AppCompatActivity() {

    // Track which tab is selected
    private val showCompletedWords = MutableStateFlow(false)

    // Track search text
    private val searchQuery = MutableStateFlow("")

    // Track applied sorting option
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

        btnAddWord.setOnClickListener {
            val intent = Intent(this, AddWordActivity::class.java)
            startActivity(intent)
        }

        val tabNewWord = findViewById<TextView>(R.id.tabNewWord)
        val tabCompletedWord = findViewById<TextView>(R.id.tabCompletedWord)

        fun selectTab(selectedTab: TextView, unselectedTab: TextView) {
            selectedTab.setTextColor(Color.parseColor("#2196E8"))
            unselectedTab.setTextColor(Color.WHITE)
        }

        // New Words tab
        tabNewWord.setOnClickListener {
            selectTab(tabNewWord, tabCompletedWord)
            showCompletedWords.value = false
        }

        // Completed Words tab
        tabCompletedWord.setOnClickListener {
            selectTab(tabCompletedWord, tabNewWord)
            showCompletedWords.value = true
        }

        val recyclerWords = findViewById<RecyclerView>(R.id.recyclerWords)
        val emptyLayout = findViewById<LinearLayout>(R.id.emptyLayout)

        // Connect RecyclerView with adapter
        val wordAdapter = WordAdapter()

        recyclerWords.layoutManager = LinearLayoutManager(this)
        recyclerWords.adapter = wordAdapter

        // Connect to Room database
        val dao = WordDatabase.getDatabase(this).wordDao()

        // SEARCH: Listen for changes in search text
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
                searchQuery.value = s.toString().trim()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // SORT: Open sorting dialog
        btnSort.setOnClickListener {
            showSortDialog()
        }

        // READ, SEARCH AND SORT: Display matching words
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                combine(
                    showCompletedWords,
                    searchQuery,
                    sortOrder
                ) { isComplete, query, order ->
                    Triple(isComplete, query, order)
                }.flatMapLatest { (isComplete, query, order) ->

                    dao.searchAndSortWords(
                        isComplete,
                        query,
                        order
                    )

                }.collect { words ->

                    wordAdapter.updateWords(words)

                    if (words.isEmpty()) {
                        emptyLayout.visibility = View.VISIBLE
                        recyclerWords.visibility = View.GONE
                    } else {
                        emptyLayout.visibility = View.GONE
                        recyclerWords.visibility = View.VISIBLE
                    }
                }
            }
        }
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

                    // Combine both conditions
                    val selectedValue = when {
                        selectedSortBy == 0 && selectedOrder == 0 -> "title_asc"
                        selectedSortBy == 0 && selectedOrder == 1 -> "title_desc"
                        selectedSortBy == 1 && selectedOrder == 0 -> "date_asc"
                        else -> "date_desc"
                    }

                    // Apply sorting only after Done
                    sortOrder.value = selectedValue

                    dialog.dismiss()
                }
        }

        dialog.show()

}
}
