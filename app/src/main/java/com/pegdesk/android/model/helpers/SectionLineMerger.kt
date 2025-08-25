package com.pegdesk.android.model.helpers

interface SectionLineMerger {
    fun isSection(): Boolean
    fun fetchSectionId(): String
    fun fetchCalculatedId(): String
    fun updateNa(checked: Boolean)
    fun isNa():Boolean
}