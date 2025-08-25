package com.pegdesk.android.repository.com.pegdesk.android.model.pojo

import java.util.Date

data class LogBookRestroomEmployeeData(
    var employeeId: String? = null,
    var onTime: String? = null,
    var break1Time:String? = null,
    var lunchTime: String? = null,
    var break2Time: String? = null,
    var offTime: String? = null,
    var supervisorId: String? = null

) {
    fun checkAllDataPresentOrReturnError(): String? {
        if(employeeId == null || employeeId!!.isBlank()){
            return "Please select employee"
        } else if(onTime == null || onTime!!.isBlank()){
            return "Please select on time"
        }else if(break1Time == null || break1Time!!.isBlank()){
            return "Please select break 1 time"
        }else if(lunchTime == null || lunchTime!!.isBlank()){
            return "Please select lunch time"
        }else if(break2Time == null || break2Time!!.isBlank()){
            return "Please select break 2 time"
        }else if(offTime == null || offTime!!.isBlank()){
            return "Please select off time"
        }else if(supervisorId == null || supervisorId!!.isBlank()){
            return "Please select supervisor"
        }

        return null
    }
}
