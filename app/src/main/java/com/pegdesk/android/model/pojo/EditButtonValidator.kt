package com.pegdesk.android.model.pojo

import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.retrofit.inner.InspectionItem


/*
* A helper class to enable disable edit button based on what role the user is logged in
* */
class EditButtonValidator(
    private val userRole: UserRole,
    private val item: InspectionItem
) {

    fun shouldShowEditButtonOnInspectionScreen(): Boolean {
        if (item.activeStatus.equals(FilterType.completed.key) || !item.isDraftInspection) {
            return false
        } else {
            if (userRole == UserRole.superAdmin) {
                return true
            } else if (userRole == UserRole.client) {
                return false
            } else
                return true
        }
    }


}