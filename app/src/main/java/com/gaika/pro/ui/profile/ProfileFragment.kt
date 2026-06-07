package com.gaika.pro.ui.profile

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gaika.pro.R
import com.gaika.pro.databinding.FragmentProfileBinding
import com.gaika.pro.databinding.ItemProfileStatRowBinding
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.userName.observe(viewLifecycleOwner) { name ->
            if (binding.etUserName.text?.toString() != name) {
                binding.etUserName.setText(name)
            }
        }

        binding.etUserName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.setUserName(s?.toString() ?: "")
            }
        })

        viewModel.weekStats.observe(viewLifecycleOwner) { stats ->
            renderStats(binding.layoutWeekStats, stats, includeCount = true)
        }

        viewModel.monthStats.observe(viewLifecycleOwner) { stats ->
            renderStats(binding.layoutMonthStats, stats, includeCount = true)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshStats()
    }

    private fun renderStats(container: ViewGroup, stats: ProfileStats, includeCount: Boolean) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())

        if (includeCount) {
            addRow(inflater, container, getString(R.string.profile_entries_count), stats.entryCount.toString())
        }
        addRow(inflater, container, getString(R.string.metric_mood), formatAvg(stats.mood))
        addRow(inflater, container, getString(R.string.metric_productivity), formatAvg(stats.productivity))
        addRow(inflater, container, getString(R.string.metric_self), formatAvg(stats.selfSatisfaction))
        addRow(inflater, container, getString(R.string.metric_energy), formatAvg(stats.energy))
    }

    private fun addRow(inflater: LayoutInflater, container: ViewGroup, label: String, value: String) {
        val row = ItemProfileStatRowBinding.inflate(inflater, container, false)
        row.tvStatLabel.text = label
        row.tvStatValue.text = value
        container.addView(row.root)
    }

    private fun formatAvg(value: Float?): String {
        if (value == null) return "—"
        return String.format(Locale.getDefault(), "%.1f / 5", value)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
