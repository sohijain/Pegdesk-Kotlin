package com.pegdesk.android.model.pojo

import com.pegdesk.android.endOfDay
import com.pegdesk.android.startOfDay
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.enums.FilterType
import com.pegdesk.android.enums.SessionType
import com.pegdesk.android.enums.SortDirection
import com.pegdesk.android.enums.SortOption
import com.pegdesk.android.model.retrofit.inner.AccountsInfoItem
import java.util.*

data class InspectionFilter(
    var sessionType: SessionType = PegDeskApp.selectedSessionType,
    var sortOption: SortOption = SortOption.none,
    var job: AccountsInfoItem? = null,
    var sortDirection: SortDirection = SortDirection.ascending,
    var filterType: FilterType? = null,
    var id: String? = null
) {

    var fromDate: Date? = null
        set(value) {
            field = value?.startOfDay()
        }
    var toDate: Date? = null
        set(value) {
            field = value?.endOfDay()
        }

    fun parse(newFilter: InspectionFilter) {
        sessionType = newFilter.sessionType
        sortOption = newFilter.sortOption
        job = newFilter.job
        sortDirection = newFilter.sortDirection
        fromDate = newFilter.fromDate
        toDate = newFilter.toDate
        id = newFilter.id
        filterType = newFilter.filterType
    }

    fun isDifferentFrom(inspectionFilter: InspectionFilter): Boolean {
        if (sessionType != inspectionFilter.sessionType)
            return true
        else if (sortOption != inspectionFilter.sortOption || sortDirection != inspectionFilter.sortDirection)
            return true
        else if (!(filterType?.equals(inspectionFilter.filterType) ?: true))
            return true
        else if (!(fromDate?.time?.equals(inspectionFilter.fromDate?.time)
                ?: true) || !(toDate?.time?.equals(inspectionFilter.toDate?.time)
                ?: true)
        )
            return true
        else if (!(job?.equals(inspectionFilter.job) ?: true))
            return true
        else if (!(id?.equals(inspectionFilter.id) ?: true))
            return true
        else
            return false
    }
}