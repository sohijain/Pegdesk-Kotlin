package com.pegdesk.android.adapters.fragments

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.response.AccountData
import com.pegdesk.android.views.fragments.PerformanceQuestionListFragment

class PerformanceQuestionViewPagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle,
    private val isView: Boolean,
    private val account: AccountData? = null
):  FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 11
    }

    override fun createFragment(position: Int): Fragment {
        return PerformanceQuestionListFragment.newInstance(position+1, isView, getTitle(position),account)
    }
    fun getTitle(position:Int):String{
        val title = when (position) {
            0 -> "Collection Specialist"
            1 -> "Vacuum Specialist"
            2 -> "Restroom Specialist"
            3 -> "Utility Specialist"
            4 -> "Logistics Bulk Storage"
            5 -> "Logistics Laundry"
            6 -> "Logistics Equipment"
            7 -> "Logistics Check-In"
            8 -> "Training"
            9 -> "Supervision"
            10 -> "Management"
            else -> "Collection Specialist"
        }
        return title
    }

}

interface PerformanceQuestionDataDelegate{
    fun refreshQuestions()
}