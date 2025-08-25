package com.pegdesk.android.managers.utils

class SwipeRepository {


    private val activeStates: MutableMap<Int, Boolean> = hashMapOf()

    fun toggleActiveState(index: Int) {
        activeStates[index] = !(activeStates[index] ?: false)
    }

    fun isActive(index: Int): Boolean = activeStates[index] ?: false

    fun checkCustomerContact(count: Int): Boolean {
        return count >= 2

    }
}
