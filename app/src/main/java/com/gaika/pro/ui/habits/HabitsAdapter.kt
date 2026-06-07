package com.gaika.pro.ui.habits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gaika.pro.data.Habit
import com.gaika.pro.databinding.ItemHabitBinding
import java.util.Locale

class HabitsAdapter(
    private val onToggle: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit
) : ListAdapter<Habit, HabitsAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemHabitBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(habit: Habit) {
            b.tvTitle.text = habit.title
            val times = habit.timesPerDay.coerceAtLeast(1)
            val schedule = if (times > 1) {
                String.format(
                    Locale.getDefault(),
                    "%02d:%02d, каждые %d ч (%d раз/день)",
                    habit.hour, habit.minute, habit.intervalHours, times
                )
            } else {
                String.format(Locale.getDefault(), "%02d:%02d", habit.hour, habit.minute)
            }
            b.tvSchedule.text = schedule
            b.tvNote.text = habit.note
            b.switchEnabled.isChecked = habit.isEnabled
            b.switchEnabled.setOnCheckedChangeListener(null)
            b.switchEnabled.setOnCheckedChangeListener { _, _ -> onToggle(habit) }
            b.btnDelete.setOnClickListener { onDelete(habit) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Habit>() {
            override fun areItemsTheSame(a: Habit, b: Habit) = a.id == b.id
            override fun areContentsTheSame(a: Habit, b: Habit) = a == b
        }
    }
}
