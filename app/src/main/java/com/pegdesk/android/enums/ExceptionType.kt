package com.pegdesk.android.repository.com.pegdesk.android.enums

enum class ExceptionType(val label: String) {
    LATE_CHECK_IN("Checked-In late"),
    EARLY_CHECK_IN("Checked-In early"),
    OVER_TIME_CHECK_OUT("Shift overtime"),
    NOT_CHECKED_OUT("Not checked-out"),
    TIMECARD_CHANGES("Timecard changes"),
    FACE_NOT_MATCHED_CLOCK_IN("Clock-In face not matched"),
    FACE_NOT_MATCHED_CLOCK_OUT("Clock-Out face not matched"),
    FACE_NOT_MATCHED_MEAL_IN("Meal-CheckIn face not matched"),
    FACE_NOT_MATCHED_MEAL_OUT("Meal-CheckOut face not matched"),
    FACE_NOT_MATCHED_SHIFT_JOB_SWITCH("Job Switch face not matched"),
    UNEXPECTED_ERROR("Early/Late Meal break"),
    JOB_SWITCH("Job not clockedIn"),
    SHIFT_MEAL("Shift Meal"),
    EARLY_CHECK_OUT("Checked-Out early");
    // Function to return label

    // Function to return the enum by string
    companion object {
        fun fromString(type: String): ExceptionType? {
            return when (type) {
                "lateCheckIn" -> LATE_CHECK_IN
                "earlyCheckIn" -> EARLY_CHECK_IN
                "overTimeCheckOut" -> OVER_TIME_CHECK_OUT
                "notCheckedOut" -> NOT_CHECKED_OUT
                "timecardChanges" -> TIMECARD_CHANGES
                "faceNotMatchedClockIn" -> FACE_NOT_MATCHED_CLOCK_IN
                "faceNotMatchedClockOut" -> FACE_NOT_MATCHED_CLOCK_OUT
                "faceNotMatchedMealIn" -> FACE_NOT_MATCHED_MEAL_IN
                "faceNotMatchedMealOut" -> FACE_NOT_MATCHED_MEAL_OUT
                "faceNotMatchedShiftJobSwitch" -> FACE_NOT_MATCHED_SHIFT_JOB_SWITCH
                "unexpectedError" -> UNEXPECTED_ERROR
                "jobSwitch" -> JOB_SWITCH
                "shiftMeal" -> SHIFT_MEAL
                "earlyCheckOut" -> EARLY_CHECK_OUT
                else -> null // Handle unknown types
            }
        }
    }
   /* fun getLabel(): String {
        return label
    }*/
}