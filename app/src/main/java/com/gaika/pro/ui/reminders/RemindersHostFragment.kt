package com.gaika.pro.ui.reminders

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.gaika.pro.R
import com.gaika.pro.databinding.FragmentRemindersHostBinding
import com.gaika.pro.schedule.UniversityScheduleImporter
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.launch

class RemindersHostFragment : Fragment() {

    private var _binding: FragmentRemindersHostBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRemindersHostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.viewPager.adapter = RemindersPagerAdapter(this)
        binding.viewPager.offscreenPageLimit = 2

        val titles = intArrayOf(
            R.string.section_checklist,
            R.string.section_scheduled,
            R.string.section_habits
        )
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getString(titles[position])
        }.attach()

        val statusView = view.findViewById<TextView>(R.id.tv_schedule_status)
        val refreshBtn = view.findViewById<MaterialButton>(R.id.btn_refresh_schedule)
        val importer = UniversityScheduleImporter(requireContext())

        fun updateStatus() {
            statusView.text = if (importer.isImportedThisWeek()) {
                getString(R.string.schedule_status_loaded, importer.lastImportedCount())
            } else {
                getString(R.string.schedule_card_hint)
            }
        }
        updateStatus()

        refreshBtn.setOnClickListener {
            lifecycleScope.launch {
                when (val result = importer.forceReimport()) {
                    is UniversityScheduleImporter.ImportResult.Success -> {
                        updateStatus()
                        binding.viewPager.currentItem = 1
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.schedule_imported_toast, result.count),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    is UniversityScheduleImporter.ImportResult.AlreadyImported -> {
                        updateStatus()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
