package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import com.alamkanak.weekview.WeekView
import com.alamkanak.weekview.WeekViewEntity
import com.pegdesk.android.repository.com.pegdesk.android.model.response.MyEvent

class WeekViewAdapter: WeekView.SimpleAdapter<MyEvent>() {
    override fun onCreateEntity(item: MyEvent): WeekViewEntity {
        return WeekViewEntity.Event.Builder(item)
            .setId(item.id!!)
            .setTitle(item.title?:"")
            /*.setStartTime(item.startTime)
            .setEndTime(item.endTime)*/
            .build()

    }


}