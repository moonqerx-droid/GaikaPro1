package com.gaika.pro.ui.todo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gaika.pro.R
import com.gaika.pro.data.Task
import com.gaika.pro.databinding.ItemTodoBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TodoAdapter(
    private val onToggle: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : ListAdapter<Task, TodoAdapter.VH>(DIFF) {

    private val timeFormat = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())

    inner class VH(private val b: ItemTodoBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(task: Task) {
            b.tvTitle.text = task.title
            b.cbDone.isChecked = task.isDone
            b.tvTitle.paintFlags = if (task.isDone)
                b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            else
                b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            if (task.hasAlarm && task.alarmMillis > 0) {
                b.tvReminder.visibility = View.VISIBLE
                b.tvReminder.text = b.root.context.getString(
                    R.string.reminder_label,
                    timeFormat.format(Date(task.alarmMillis))
                )
            } else {
                b.tvReminder.visibility = View.GONE
            }

            b.cbDone.setOnCheckedChangeListener(null)
            b.cbDone.setOnCheckedChangeListener { _, _ -> onToggle(task) }
            b.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTodoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(a: Task, b: Task) = a.id == b.id
            override fun areContentsTheSame(a: Task, b: Task) = a == b
        }
    }
}
