package com.gaika.pro.ui.alarm

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gaika.pro.data.Alarm
import com.gaika.pro.databinding.ItemAlarmBinding
import java.util.Locale

class AlarmAdapter(
    private val onToggle: (Alarm) -> Unit,
    private val onDelete: (Alarm) -> Unit
) : ListAdapter<Alarm, AlarmAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemAlarmBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(alarm: Alarm) {
            b.tvTime.text = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute)
            b.tvLabel.text = alarm.label.ifEmpty { "Будильник" }
            b.switchEnabled.isChecked = alarm.isEnabled
            b.switchEnabled.setOnCheckedChangeListener(null)
            b.switchEnabled.setOnCheckedChangeListener { _, _ -> onToggle(alarm) }
            b.btnDelete.setOnClickListener { onDelete(alarm) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemAlarmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Alarm>() {
            override fun areItemsTheSame(a: Alarm, b: Alarm) = a.id == b.id
            override fun areContentsTheSame(a: Alarm, b: Alarm) = a == b
        }
    }
}
