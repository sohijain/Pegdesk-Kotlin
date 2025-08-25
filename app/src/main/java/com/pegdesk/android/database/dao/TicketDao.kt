package com.pegdesk.android.database.dao

import androidx.paging.PagingSource
import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import com.pegdesk.android.database.entities.TicketEntity
import com.pegdesk.android.database.entities.combined.TicketWithAllAttributes

@Dao
interface TicketDao : BaseDao<TicketEntity> {

    @Transaction
    @Query("select * from TicketEntity where mode = :mode order by updated_at desc")
    fun getAll(mode:String): List<TicketWithAllAttributes>

    @Transaction
    @Query("select * from TicketEntity where id = :id and mode = :mode")
    fun getById(id:String, mode:String): List<TicketWithAllAttributes>

    @Transaction
    @Query("select * from TicketEntity where id = :id")
    fun getById(id:String): TicketWithAllAttributes

    @Transaction
    @Query("select * from TicketEntity where is_sync = 0")
    fun getToSyncItems(): List<TicketWithAllAttributes>


    @RawQuery(observedEntities = [TicketEntity::class])
    fun getFromQuery(startDate: SimpleSQLiteQuery): PagingSource<Int, TicketEntity>

    @Query("DELETE from TicketEntity where id in (:ids)")
    fun deleteLocItems(ids: List<String>)
}