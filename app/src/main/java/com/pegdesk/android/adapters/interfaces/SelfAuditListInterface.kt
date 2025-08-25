package com.pegdesk.android.repository.com.pegdesk.android.adapters.interfaces

import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.SelfAuditAllQuestions

interface SelfAuditListInterface {
    fun getList (): ArrayList<SelfAuditAllQuestions>
}