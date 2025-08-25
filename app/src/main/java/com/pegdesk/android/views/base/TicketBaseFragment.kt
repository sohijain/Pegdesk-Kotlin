package com.pegdesk.android.repository.com.pegdesk.android.views.base

import androidx.fragment.app.Fragment

abstract class TicketBaseFragment : Fragment() {

    var showNext: ((Boolean) -> Unit)? = null
    abstract fun getAnswer():String
    abstract fun setInitialAnswer(item:String)
    abstract fun onCLickNext()
    abstract fun triggerShowNext()

    override fun onResume() {
        super.onResume()
        triggerShowNext()
    }
}