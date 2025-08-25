    package com.pegdesk.android.repository.com.pegdesk.android.views.payrollphasethree

    import androidx.lifecycle.LiveData
    import androidx.room.Dao
    import androidx.room.Insert
    import androidx.room.OnConflictStrategy
    import androidx.room.Query

    @Dao
    interface TimerDao {
        @Query("SELECT * FROM timer WHERE id = :id")
        fun getTimer(id: Int): LiveData<TimerEntity>

        @Insert(onConflict = OnConflictStrategy.REPLACE)
        suspend fun saveTimer(timer: TimerEntity)
    }