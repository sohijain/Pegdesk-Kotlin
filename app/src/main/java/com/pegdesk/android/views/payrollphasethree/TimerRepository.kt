package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TimerRepository(private val timerDao: TimerDao) {

    suspend fun saveTimer(timer: TimerEntity) {
        withContext(Dispatchers.IO) {
            timerDao.saveTimer(timer)
        }
    }

    // Return LiveData<TimerEntity> instead of TimerEntity?
    fun getTimer(): LiveData<TimerEntity> {
        return timerDao.getTimer(1) // Return LiveData from the DAO
    }
}
