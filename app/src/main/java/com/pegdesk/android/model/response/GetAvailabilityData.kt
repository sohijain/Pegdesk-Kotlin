package com.pegdesk.android.repository.com.pegdesk.android.model.response

import com.google.gson.annotations.SerializedName

data class GetAvailabilityData(

    @SerializedName("availability")
    var availability : ArrayList<AvailabilityData>,
    @SerializedName("overwriteAvailability")
    var overwriteAvailability :ArrayList<OverWriteAvailabilityData>,
    @SerializedName("leaves")
    var leaves :ArrayList<LeavesData>

)