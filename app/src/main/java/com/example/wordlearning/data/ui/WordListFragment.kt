package com.example.wordlearning.data.ui

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.data.data.WordDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class WordListFragment : Fragment(R.layout.fragment_word_list) {

    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow("date_desc")
    private var isCompleted: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCompleted = arguments?.getBoolean(ARG_IS_COMPLETED, false) ?: false
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerWords = view.findViewById<RecyclerView>(R.id.recyclerWords)
        val emptyLayout = view.findViewById<LinearLayout>(R.id.emptyLayout)

        val wordAdapter = WordAdapter()
        recyclerWords.layoutManager = LinearLayoutManager(requireContext())
        recyclerWords.adapter = wordAdapter

        val dao = WordDatabase.getDatabase(requireContext()).wordDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(searchQuery, sortOrder) { query, order ->
                    query to order
                }.flatMapLatest { (query, order) ->
                    dao.searchAndSortWords(isCompleted, query, order)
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

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateSortOrder(order: String) {
        sortOrder.value = order
    }

    companion object {
        private const val ARG_IS_COMPLETED = "arg_is_completed"

        fun newInstance(isCompleted: Boolean): WordListFragment {
            return WordListFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_IS_COMPLETED, isCompleted)
                }
            }
        }
    }
}