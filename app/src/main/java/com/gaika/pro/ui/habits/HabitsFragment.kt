package com.gaika.pro.ui.habits

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gaika.pro.R
import com.gaika.pro.data.Habit
import com.gaika.pro.databinding.FragmentHabitsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import androidx.recyclerview.widget.LinearLayoutManager

class HabitsFragment : Fragment() {

    private var _binding: FragmentHabitsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HabitsViewModel by viewModels()
    private lateinit var adapter: HabitsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHabitsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = HabitsAdapter(
            onToggle = { viewModel.toggleHabit(it) },
            onDelete = { viewModel.deleteHabit(it) }
        )
        binding.rvHabits.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHabits.adapter = adapter
        viewModel.habits.observe(viewLifecycleOwner) { adapter.submitList(it) }
        binding.fabAdd.setOnClickListener { showAddHabitDialog() }
    }

    private fun showAddHabitDialog() {
        var hour = 9
        var minute = 0
        var timesPerDay = 1
        var intervalHours = 4

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }
        val titleInput = TextInputEditText(requireContext()).apply { hint = "Например: Пить воду" }
        val noteInput = TextInputEditText(requireContext()).apply { hint = "Цель (2 л/день, 50 подтягиваний...)" }
        val timesInput = TextInputEditText(requireContext()).apply {
            hint = "Сколько раз в день (1-6)"
            setText("1")
        }
        val intervalInput = TextInputEditText(requireContext()).apply {
            hint = "Интервал в часах (если >1 раз)"
            setText("4")
        }

        container.addView(TextInputLayout(requireContext()).apply { addView(titleInput) })
        container.addView(TextInputLayout(requireContext()).apply { addView(noteInput) })
        container.addView(TextInputLayout(requireContext()).apply { addView(timesInput) })
        container.addView(TextInputLayout(requireContext()).apply { addView(intervalInput) })

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_add_habit_title)
            .setMessage(R.string.section_habits_hint)
            .setView(container)
            .setPositiveButton("Выбрать время") { _, _ ->
                timesPerDay = timesInput.text?.toString()?.toIntOrNull()?.coerceIn(1, 6) ?: 1
                intervalHours = intervalInput.text?.toString()?.toIntOrNull()?.coerceAtLeast(1) ?: 4
                TimePickerDialog(requireContext(), { _, h, m ->
                    hour = h
                    minute = m
                    viewModel.addHabit(
                        Habit(
                            title = titleInput.text?.toString()?.trim() ?: "Цель",
                            note = noteInput.text?.toString()?.trim() ?: "",
                            hour = hour,
                            minute = minute,
                            timesPerDay = timesPerDay,
                            intervalHours = intervalHours
                        )
                    )
                }, hour, minute, true).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
