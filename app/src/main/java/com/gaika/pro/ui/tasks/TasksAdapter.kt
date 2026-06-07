package com.gaika.pro.ui.tasks

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gaika.pro.R
import com.gaika.pro.data.Task
import com.gaika.pro.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.*

class TasksAdapter(
    private val onToggle: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : ListAdapter<Task, TasksAdapter.VH>(DIFF) {

    private val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    inner class VH(private val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(task: Task) {
            b.tvTitle.text = task.title
            b.tvDeadline.text = if (task.deadlineMillis > 0) {
                val prefix = if (task.isSchedule) {
                    b.root.context.getString(R.string.class_starts_label, fmt.format(Date(task.deadlineMillis)))
                } else {
                    b.root.context.getString(R.string.deadline_label, fmt.format(Date(task.deadlineMillis)))
                }
                prefix
            } else ""
            if (task.isSchedule && task.description.isNotBlank()) {
                b.tvDescription.visibility = View.VISIBLE
                b.tvDescription.text = task.description
            } else {
                b.tvDescription.visibility = View.GONE
            }
            b.cbDone.isChecked = task.isDone
            b.tvTitle.paintFlags = if (task.isDone)
                b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            else
                b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            b.cbDone.setOnCheckedChangeListener(null)
            b.cbDone.setOnCheckedChangeListener { _, _ -> onToggle(task) }
            b.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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
