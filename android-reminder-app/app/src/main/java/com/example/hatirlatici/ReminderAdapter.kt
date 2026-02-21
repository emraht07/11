package com.example.hatirlatici

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderAdapter(
    private val reminders: MutableList<Reminder>,
    private val onDelete: (Reminder) -> Unit
) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    private val formatter = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault())

    class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTitle)
        val info: TextView = view.findViewById(R.id.tvInfo)
        val date: TextView = view.findViewById(R.id.tvDate)
        val delete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun getItemCount(): Int = reminders.size

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]
        holder.title.text = reminder.title
        holder.info.text = "${reminder.category} • ${reminder.note}"
        holder.date.text = formatter.format(Date(reminder.triggerAtMillis))
        holder.delete.setOnClickListener { onDelete(reminder) }
    }

    fun add(reminder: Reminder) {
        reminders.add(0, reminder)
        notifyItemInserted(0)
    }

    fun remove(reminder: Reminder) {
        val idx = reminders.indexOfFirst { it.id == reminder.id }
        if (idx != -1) {
            reminders.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }
}
