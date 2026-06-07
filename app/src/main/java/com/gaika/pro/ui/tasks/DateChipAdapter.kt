package com.gaika.pro.ui.tasks

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gaika.pro.R
import com.gaika.pro.databinding.ItemDateChipBinding

data class DateChipItem(
    val dayStartMillis: Long,
    val dayName: String,
    val dayNumber: String,
    val isToday: Boolean,
    val isSelected: Boolean
)

class DateChipAdapter(
    private val onDaySelected: (Long) -> Unit
) : ListAdapter<DateChipItem, DateChipAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemDateChipBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: DateChipItem) {
            b.tvDayName.text = if (item.isToday) {
                b.root.context.getString(R.string.today_short)
            } else {
                item.dayName
            }
            b.tvDayNumber.text = item.dayNumber

            val ctx = b.root.context
            if (item.isSelected) {
                b.chipRoot.setBackgroundResource(R.drawable.bg_date_chip_selected)
                b.tvDayName.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                b.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                b.tvDayNumber.setTypeface(null, Typeface.BOLD)
            } else {
                b.chipRoot.setBackgroundResource(R.drawable.bg_date_chip)
                b.tvDayName.setTextColor(ContextCompat.getColor(ctx, R.color.secondary_text))
                b.tvDayNumber.setTextColor(ContextCompat.getColor(ctx, R.color.on_surface))
                b.tvDayNumber.setTypeface(null, Typeface.NORMAL)
            }

            b.root.setOnClickListener { onDaySelected(item.dayStartMillis) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemDateChipBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<DateChipItem>() {
            override fun areItemsTheSame(a: DateChipItem, b: DateChipItem) =
                a.dayStartMillis == b.dayStartMillis

            override fun areContentsTheSame(a: DateChipItem, b: DateChipItem) = a == b
        }
    }
}
