package com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner

class LogbookFormListData (
    var id : String,
    var restroomTitle : String,
    var dayAndDate : String,
    var shiftHours : String,
    var checkBoxStates: MutableList<Boolean>,
    var inTime : String,
    var outTime : String,
    var restroomCondition : String,
)