
package com.example.wordlearning.data.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wordlearning.R
import com.example.wordlearning.WordDetailsActivity
import com.example.wordlearning.data.data.Word
import android.content.Intent

class WordAdapter : RecyclerView.Adapter<WordAdapter.WordViewHolder>() {

    private var wordList = emptyList<Word>()

    class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtWord: TextView = itemView.findViewById(R.id.txtWord)
        val txtMeaning: TextView = itemView.findViewById(R.id.txtMeaning)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_word, parent, false)

        return WordViewHolder(view)
    }

    override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
        val currentWord = wordList[position]

        holder.txtWord.text = currentWord.title
        holder.txtMeaning.text = currentWord.meaning

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, WordDetailsActivity::class.java)
            intent.putExtra("WORD_ID", currentWord.id)
            holder.itemView.context.startActivity(intent)
        }
    }



    override fun getItemCount(): Int {
        return wordList.size
    }

    fun updateWords(newWords: List<Word>) {
        wordList = newWords
        notifyDataSetChanged()
    }
}
