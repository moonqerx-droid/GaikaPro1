package com.gaika.pro.ui.alarm

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaika.pro.data.Alarm
import com.gaika.pro.databinding.FragmentAlarmBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class AlarmFragment : Fragment() {

    private var _binding: FragmentAlarmBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AlarmViewModel by viewModels()
    private lateinit var adapter: AlarmAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAlarmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = AlarmAdapter(
            onToggle = { viewModel.toggleAlarm(it) },
            onDelete = { viewModel.deleteAlarm(it) }
        )
        binding.rvAlarms.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAlarms.adapter = adapter

        viewModel.alarms.observe(viewLifecycleOwner) { adapter.submitList(it) }

        binding.fabAdd.setOnClickListener { showAddAlarmDialog() }
    }

    private fun showAddAlarmDialog() {
        var selectedHour = 8
        var selectedMinute = 0
        val labelInput = TextInputEditText(requireContext()).apply {
            hint = "Название (необязательно)"
        }

        TimePickerDialog(requireContext(), { _, h, m ->
            selectedHour = h
            selectedMinute = m
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Название будильника")
                .setView(labelInput)
                .setPositiveButton("Добавить") { _, _ ->
                    viewModel.addAlarm(
                        Alarm(
                            hour = selectedHour,
                            minute = selectedMinute,
                            label = labelInput.text?.toString()?.trim() ?: ""
                        )
                    )
                }
                .setNegativeButton("Отмена", null)
                .show()
        }, selectedHour, selectedMinute, true).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
