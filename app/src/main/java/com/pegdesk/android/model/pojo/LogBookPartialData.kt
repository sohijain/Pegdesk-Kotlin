package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.CreateRestroomLineItemRequestData

data class PartiaLogBookData(
    var inTime: String? = null,
    var outTime: String? = null,
    var restroomConditionCrowdSafety: String? = null,
    var nextRestroom: String? = null,
    var inital: String? = null,
    var comments: String? = null,
    var measureTaken: String? = null,
    var restroom: String? = null,
    var discrepencies: String? = null,
    var showDelete: Boolean = true,
    var lineItemsList: ArrayList<CreateRestroomLineItemRequestData> = getDefaultLineItemRequestData()

) {
    fun checkAllDataPresentOrReturnError(): String? {
        if (inTime == null) {
            return "Please enter In Time"
        } else if (outTime == null) {
            return "Please enter Out Time"
        } else if (restroomConditionCrowdSafety == null) {
            return "Please enter Restroom condition"
        } else if (nextRestroom == null) {
            return "Please enter Next Restroom"
        } else if (inital == null) {
            return "Please enter Initial"
        } else if (comments == null) {
            return "Please enter Comments"
        } else if (measureTaken == null) {
            return "Please enter Measure Taken"
        } else if (restroom == null) {
            return "Please enter Restroom"
        } else if (discrepencies == null) {
            return "Please enter Discrepancies"
        } else if (lineItemsList.filter { it.is_checked }.size == 0) {
            return "Please check at least one item"
        } else {
            return null
        }

    }


}

fun getDefaultLineItemRequestData(): ArrayList<CreateRestroomLineItemRequestData> {
    /** Text */
    val arrTeamChecklistCheckboxItem1 = ArrayList<CreateRestroomLineItemRequestData>()
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Removed debris",
            1,
            false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Mopped residual liquids", 2, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Mopped floor (show)", 3, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Cleaned sinks / counters", 4, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Wiped urinals", 5, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Wiped toilets", 6, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Stocked-seat covers", 7, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Stocked-soap", 8, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Stocked-toilets tissue", 9, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Stocked-towels", 10, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Wiped Stainless Steel", 11, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Cleaned baby chan. table", 12, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Cleaned mirror(s)", 13, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Deodorized", 14, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Pushed down trash", 15, false
        )
    )
    arrTeamChecklistCheckboxItem1.add(
        CreateRestroomLineItemRequestData(
            "Dumped trash", 16, false
        )
    )

    return arrTeamChecklistCheckboxItem1

}


