package com.example.sign_board_translator

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private val items: MutableList<HistoryEntity>,
    private val onDelete: (HistoryEntity) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLangs: TextView = view.findViewById(R.id.tvLangs)
        val tvSource: TextView = view.findViewById(R.id.tvSource)
        val tvTarget: TextView = view.findViewById(R.id.tvTarget)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvLangs.text = item.sourceLang + " → " + item.targetLang
        holder.tvSource.text = item.sourceText
        holder.tvTarget.text = item.translatedText
        holder.tvDate.text = item.date
        holder.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = items.size

    fun removeItem(item: HistoryEntity) {
        val index = items.indexOf(item)
        if (index >= 0) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
