package com.gaika.pro.ui.journal

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaika.pro.R
import com.gaika.pro.databinding.FragmentJournalBinding
import com.gaika.pro.databinding.ItemJournalMetricBinding
import com.gaika.pro.ui.tasks.DateChipAdapter
class JournalFragment : Fragment() {

    private var _binding: FragmentJournalBinding? = null
    private val binding get() = _binding!!
    private val viewModel: JournalViewModel by viewModels()
    private lateinit var dateAdapter: DateChipAdapter
    private var isLoadingEntry = false

    private lateinit var metricMood: ItemJournalMetricBinding
    private lateinit var metricProductivity: ItemJournalMetricBinding
    private lateinit var metricSelf: ItemJournalMetricBinding
    private lateinit var metricEnergy: ItemJournalMetricBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        metricMood = ItemJournalMetricBinding.bind(binding.metricMood.root)
        metricProductivity = ItemJournalMetricBinding.bind(binding.metricProductivity.root)
        metricSelf = ItemJournalMetricBinding.bind(binding.metricSelf.root)
        metricEnergy = ItemJournalMetricBinding.bind(binding.metricEnergy.root)

        setupMetric(metricMood, R.string.metric_mood)
        setupMetric(metricProductivity, R.string.metric_productivity)
        setupMetric(metricSelf, R.string.metric_self)
        setupMetric(metricEnergy, R.string.metric_energy)

        dateAdapter = DateChipAdapter { viewModel.selectDay(it) }
        binding.rvDates.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvDates.adapter = dateAdapter

        viewModel.dateChips.observe(viewLifecycleOwner) { chips ->
            dateAdapter.submitList(chips)
            val idx = chips.indexOfFirst { it.isSelected }
            if (idx >= 0) binding.rvDates.post { binding.rvDates.smoothScrollToPosition(idx) }
        }

        viewModel.entry.observe(viewLifecycleOwner) { entry ->
            isLoadingEntry = true
            binding.etNote.setText(entry?.note ?: "")
            metricMood.sliderMetric.value = (entry?.mood ?: 0).toFloat()
            metricProductivity.sliderMetric.value = (entry?.productivity ?: 0).toFloat()
            metricSelf.sliderMetric.value = (entry?.selfSatisfaction ?: 0).toFloat()
            metricEnergy.sliderMetric.value = (entry?.energy ?: 0).toFloat()
            updateMetricLabel(metricMood)
            updateMetricLabel(metricProductivity)
            updateMetricLabel(metricSelf)
            updateMetricLabel(metricEnergy)
            isLoadingEntry = false
        }

        binding.etNote.addTextChangedListener(simpleWatcher { scheduleSave() })
        binding.btnPrevWeek.setOnClickListener { viewModel.showPreviousWeek() }
        binding.btnNextWeek.setOnClickListener { viewModel.showNextWeek() }
        binding.btnToday.setOnClickListener { viewModel.goToToday() }
    }

    private fun setupMetric(b: ItemJournalMetricBinding, labelRes: Int) {
        b.tvMetricLabel.setText(labelRes)
        b.sliderMetric.addOnChangeListener { _, _, _ ->
            updateMetricLabel(b)
            scheduleSave()
        }
    }

    private fun updateMetricLabel(b: ItemJournalMetricBinding) {
        val v = b.sliderMetric.value.toInt()
        b.tvMetricValue.text = if (v == 0) "—" else "$v / 5"
    }

    private fun scheduleSave() {
        if (isLoadingEntry) return
        viewModel.save(
            note = binding.etNote.text?.toString() ?: "",
            mood = metricMood.sliderMetric.value.toInt(),
            productivity = metricProductivity.sliderMetric.value.toInt(),
            selfSatisfaction = metricSelf.sliderMetric.value.toInt(),
            energy = metricEnergy.sliderMetric.value.toInt()
        )
        binding.tvSaveStatus.isVisible = true
        binding.tvSaveStatus.postDelayed({
            if (_binding != null) binding.tvSaveStatus.isVisible = false
        }, 1500)
    }

    private fun simpleWatcher(after: () -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) { after() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
