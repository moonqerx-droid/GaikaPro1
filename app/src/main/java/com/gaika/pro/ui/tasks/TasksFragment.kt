package com.gaika.pro.ui.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.*
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaika.pro.R
import com.gaika.pro.data.Task
import com.gaika.pro.databinding.FragmentTasksBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.util.*

class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TasksViewModel by viewModels()
    private lateinit var tasksAdapter: TasksAdapter
    private lateinit var dateAdapter: DateChipAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tasksAdapter = TasksAdapter(
            onToggle = { viewModel.toggleDone(it) },
            onDelete = { viewModel.deleteTask(it) }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTasks.adapter = tasksAdapter

        dateAdapter = DateChipAdapter { dayStart -> viewModel.selectDay(dayStart) }
        binding.rvDates.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvDates.adapter = dateAdapter

        viewModel.dateChips.observe(viewLifecycleOwner) { chips ->
            dateAdapter.submitList(chips)
            val selectedIndex = chips.indexOfFirst { it.isSelected }
            if (selectedIndex >= 0) {
                binding.rvDates.post {
                    binding.rvDates.smoothScrollToPosition(selectedIndex)
                }
            }
        }

        viewModel.tasksForSelectedDay.observe(viewLifecycleOwner) { tasks ->
            tasksAdapter.submitList(tasks)
            binding.tvEmptyDay.isVisible = tasks.isEmpty()
            binding.rvTasks.isVisible = tasks.isNotEmpty()
        }

        binding.btnPrevWeek.setOnClickListener { viewModel.showPreviousWeek() }
        binding.btnNextWeek.setOnClickListener { viewModel.showNextWeek() }
        binding.btnToday.setOnClickListener { viewModel.goToToday() }
        binding.fabAdd.setOnClickListener { showAddTaskDialog() }
    }

    private fun showAddTaskDialog() {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = viewModel.selectedDayStart()
            if (get(Calendar.HOUR_OF_DAY) < 9) {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            }
        }
        var deadlineMillis = 0L

        val titleInput = TextInputEditText(requireContext()).apply { hint = "Название задачи" }
        val descInput = TextInputEditText(requireContext()).apply { hint = "Описание (необязательно)" }

        fun pickDateTime(onPicked: (Long) -> Unit) {
            DatePickerDialog(requireContext(), { _, y, m, d ->
                TimePickerDialog(requireContext(), { _, h, min ->
                    cal.set(y, m, d, h, min, 0)
                    onPicked(cal.timeInMillis)
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_add_scheduled_title)
            .setMessage(R.string.dialog_add_scheduled_message)
            .setView(titleInput)
            .setPositiveButton(R.string.pick_date_time) { _, _ ->
                pickDateTime { ms ->
                    deadlineMillis = ms
                    viewModel.addTask(
                        Task(
                            title = titleInput.text?.toString()?.trim() ?: "Задача",
                            description = descInput.text?.toString()?.trim() ?: "",
                            deadlineMillis = deadlineMillis,
                            hasAlarm = true,
                            alarmMillis = deadlineMillis - 5 * 60 * 1000
                        )
                    )
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
