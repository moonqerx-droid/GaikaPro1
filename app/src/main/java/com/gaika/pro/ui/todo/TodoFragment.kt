package com.gaika.pro.ui.todo

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.*
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaika.pro.R
import com.gaika.pro.databinding.FragmentTodoBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class TodoFragment : Fragment() {

    private var _binding: FragmentTodoBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TodoViewModel by viewModels()
    private lateinit var adapter: TodoAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTodoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = TodoAdapter(
            onToggle = { viewModel.toggleDone(it) },
            onDelete = { viewModel.delete(it) }
        )
        binding.rvTodo.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTodo.adapter = adapter

        viewModel.todos.observe(viewLifecycleOwner) { adapter.submitList(it) }

        binding.btnAdd.setOnClickListener { promptAddTodo() }
        binding.etNewTodo.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) { promptAddTodo(); true } else false
        }
    }

    private fun promptAddTodo() {
        val text = binding.etNewTodo.text?.toString()?.trim() ?: return
        if (text.isEmpty()) return

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_add_checklist_title)
            .setMessage(getString(R.string.dialog_add_checklist_message) + "\n\n«$text»")
            .setPositiveButton(R.string.add_with_reminder) { _, _ -> pickReminderTime(text) }
            .setNegativeButton(R.string.add_without_reminder) { _, _ ->
                viewModel.addTodo(text)
                binding.etNewTodo.text?.clear()
            }
            .show()
    }

    private fun pickReminderTime(title: String) {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            TimePickerDialog(requireContext(), { _, h, min ->
                cal.set(y, m, d, h, min, 0)
                viewModel.addTodo(title, cal.timeInMillis)
                binding.etNewTodo.text?.clear()
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
