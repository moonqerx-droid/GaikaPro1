package com.gaika.pro.ui.reminders

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.gaika.pro.ui.habits.HabitsFragment
import com.gaika.pro.ui.tasks.TasksFragment
import com.gaika.pro.ui.todo.TodoFragment

class RemindersPagerAdapter(host: Fragment) : FragmentStateAdapter(host) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> TodoFragment()
        1 -> TasksFragment()
        2 -> HabitsFragment()
        else -> TodoFragment()
    }
}
