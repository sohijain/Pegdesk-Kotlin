package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import com.pegdesk.android.repository.com.pegdesk.android.views.payrollsecondphase.DetailedShiftStatusActivity

interface OnExceptionDataChangedListener {
    fun onExceptionDataChanged(exceptionData: DetailedShiftStatusActivity.ExceptionData)
}