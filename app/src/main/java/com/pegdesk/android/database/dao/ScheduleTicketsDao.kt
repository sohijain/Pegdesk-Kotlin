package com.pegdesk.android.repository.com.pegdesk.android.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.sqlite.db.SimpleSQLiteQuery
import com.pegdesk.android.database.dao.BaseDao
import com.pegdesk.android.database.entities.TicketEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.ScheduleTicketEntity
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.combined.ScheduleTicketWithAllAttributes

@Dao
interface ScheduleTicketsDao :BaseDao<ScheduleTicketEntity> {

    @Transaction
    @Query("select * from ScheduleTicketEntity order by updated_at desc")
    fun getAll(): List<ScheduleTicketWithAllAttributes>

   @Transaction
    @Query("select * from ScheduleTicketEntity where id = :id")
    fun getById(id:String): List<ScheduleTicketWithAllAttributes>

    @Transaction
    @Query("select * from ScheduleTicketEntity where title = :title")
    fun getByTitle(title:String): List<ScheduleTicketWithAllAttributes>

    @Transaction
    @Query("select * from ScheduleTicketEntity where id = :id")
    fun getByIdOnly(id:String): ScheduleTicketWithAllAttributes
/*
    @Transaction
    @Query("select * from ScheduleTicketEntity where is_sync = 0")
    fun getToSyncItems(): List<ScheduleTicketWithAllAttributes>*/


    @RawQuery(observedEntities = [TicketEntity::class])
    fun getFromQuery(startDate: SimpleSQLiteQuery): PagingSource<Int, TicketEntity>

    @Query("DELETE from ScheduleTicketEntity where id in (:ids)")
    fun deleteLocItems(ids: List<String>)


}