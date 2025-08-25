package com.pegdesk.android.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pegdesk.android.database.dao.*
import com.pegdesk.android.database.dao.crossref.InspectionFormAccountInfoDao
import com.pegdesk.android.database.dao.crossref.UserAccountInfoDao
import com.pegdesk.android.database.entities.*
import com.pegdesk.android.database.entities.crossref.InspectionFormAccountInfoCrossRef
import com.pegdesk.android.database.entities.crossref.UserAccountInfoCrossRef
import com.pegdesk.android.database.typeconverters.DateStringTypeConverter
import com.pegdesk.android.database.typeconverters.StringListTypeConverter
import com.pegdesk.android.repository.com.pegdesk.android.database.dao.SelfAuditLineItemDao
import com.pegdesk.android.repository.com.pegdesk.android.database.dao.TeamCheckListManagerDao
import com.pegdesk.android.repository.com.pegdesk.android.database.dao.*
import com.pegdesk.android.repository.com.pegdesk.android.database.entities.*
import com.pegdesk.android.utils.PegLog


@Database(
    entities = [CategoryEntity::class, CriteriaEntity::class, RatingTypeEntity::class, RatingOptionsAttributeEntity::class, AccountInfoEntity::class, UserModeEntity::class, DatabaseEntity::class, UserEntity::class, InspectionFormEntity::class, SectionAttributeEntity::class, LineAttributeEntity::class,
        InspectionFormAccountInfoCrossRef::class, UserAccountInfoCrossRef::class, InspectionEntity::class, TicketEntity::class, InspectedByEntity::class, LocationEntity::class, CommentEntity::class, FeedbackEntity::class, AnswerEntity::class, QuestionEntity::class, AttachmentEntity::class, ScheduleTicketEntity::class, RemaindersEntity::class,
        QuoteEntity::class, CreatedByEntity::class, TicketEventsEntity::class, TeamCheckListLogEntity::class, TeamCheckListEntity::class, TrainingLogListEntity::class, AccountEntity::class, TeamChecklistSectionEntity::class, TeamCheckListSupervisorEntity::class, CompanyEntity::class, TeamChecklistSupervisorSectionEntity::class, TeamCheckListManagerEntity::class, TeamChecklistLineItemEntity::class, TeamManagerCheckListSectionEntity::class,
        BuildingProfileEntity::class, BuildingProfileSectionEntity::class, BuildingProfileAccountEntity::class, BuildingProfileSectionLineItemEntity::class, BuildingProfileSurveyItemEntity::class,
        BuildingProfileLineItemEntity::class,
        JobCardEntity::class, JobCardCoreMapsEntity::class, JobCardSectionDataEntity::class, JobCardTaskEntity::class, JobCardNotesDataEntity::class, JobCardLineItemEntity::class,
        RequestFormEntity::class, RequestFormSectionEntity::class, RequestFormLineItemEntity::class, FormAccessActionsEntity::class,
        LogBookRestroomEntity::class, LogBookRestroomSectionEntity::class, LogBookRestroomLineItemEntity::class, LogBookRestroomCommentEntity::class, LogBookRestroomShiftEntity::class, AuditQuestionEntity::class, DailyKittyEntity::class,DailyKitLogSectionEntity::class ,DailyKittyInventoryProductEntity::class,
        PerformanceAuditorEntity::class,PerformanceAuditorSectionEntity::class,PerformanceAuditorSectionLineItemEntity::class,PerformanceAuditorMainTableEntity::class, PerformanceAuditDataEntity::class, PerformanceAuditQuestionEntity::class, ProductEntity::class,
        SelfAuditListEntity::class,SelfAuditAuditorSectionsListEntity::class,SelfAuditAuditorMainTableEntity::class,AuditorSectionsLineItemsEntity::class,CollectionSpecialistDataEntities::class,SelfAuditAllQuestionsEntity::class],
    version = 58,
    exportSchema = false

)
@TypeConverters(DateStringTypeConverter::class, StringListTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun criteriaDao(): CriteriaDao
    abstract fun ratingTypeDao(): RatingTypeDao
    abstract fun ratingOptionsAttributeDao(): RatingOptionAttributeDao
    abstract fun accountInfoDao(): AccountInfoDao
    abstract fun userModeDao(): UserModeDao
    abstract fun databaseDao(): DatabaseDao
    abstract fun userDao(): UserDao
    abstract fun inspectionFormDao(): InspectionFormDao
    abstract fun lineAttributeDao(): LineAttributeDao
    abstract fun sessionAttributeDao(): SectionAttributeDao
    abstract fun inspectionFormAccountInfoDao(): InspectionFormAccountInfoDao
    abstract fun userAccountInfoDao(): UserAccountInfoDao
    abstract fun inspectionDao(): InspectionDao
    abstract fun ticketDao(): TicketDao
    abstract fun inspectedByDao(): InspectedByDao
    abstract fun locationDao(): LocationDao
    abstract fun commentDao(): CommentDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun answerDao(): AnswerDao
    abstract fun questionDao(): QuestionDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun quoteDao(): QuoteDao
    abstract fun scheduleTicketsDao(): ScheduleTicketsDao
    abstract fun remaindersDao(): RemaindersDao
    abstract fun createdByDao(): CreatedByDao
    abstract fun ticketEventsDao(): TicketEventsDao

    abstract fun teamCheckListDao(): TeamCheckListDao

    abstract fun teamCheckListSectionDao(): TeamChecklistSectionDao

    abstract fun teamCheckListLogDao(): TeamCheckListLogDao
    abstract fun traningLogListDao(): TrainingLogListDao

    abstract fun teamCheckListManagerDao(): TeamCheckListManagerDao

    abstract fun teamCheckListSupervisorSectionDao(): TeamChecklistSupervisorSectionDao
    abstract fun companyDao(): CompanyDao
    abstract fun accountDao(): AccountDao
    abstract fun teamCheckListSupervisorDao(): TeamCheckListSupervisorDao

    abstract fun teamChecklistLineItemDao(): TeamChecklistLineItemDao
    abstract fun teamCheckListManagerSectionDao(): TeamCheckListManagerSectionDao

    //Log Book Restroom Dao
    abstract fun logBookRestroomDao(): LogBookRestroomDao
    abstract fun logBookRestroomSectionDao(): LogBookRestroomSectionDao
    abstract fun logBookRestroomLineItemDao(): LogBookRestroomLineItemDao
    abstract fun logBookRestroomCommentDao(): LogBookRestroomCommentDao
    abstract fun logBookRestroomShiftDao(): LogBookRestroomShiftDao

    abstract fun requestFormDao(): RequestFormsDaos
    abstract fun requestFormSectionDao(): RequestFormSectionDao
    abstract fun requestFormLineItemDao(): RequestFormLineItemDao

    abstract fun formAccessActionsDao(): FormAccessActionsDao

    abstract fun buildingProfileDao(): BuildingProfileDao
    abstract fun buildingProfileSurveyItemDao(): BuildingProfileSurveyItemDao
    abstract fun buildingProfileSAccountDao(): BuildingProfileSAccountDao
    abstract fun buildingProfileSectionDao(): BuildingProfileSectionDao
    abstract fun buildingProfileSectionLineItemDao(): BuildingProfileSectionLineItemDao
    abstract fun buildingProfileLineItemDao(): BuildingProfileLineItemDao


    abstract fun jobCardDao(): JobCardDao
    abstract fun sectionDataJobCardDao(): JobCardSectionDataDao

    abstract fun coreMapsJobCardDao(): JobCardCoreMapsJDao

    abstract fun taskDataJobCardDao(): JobCardTaskDataDao
    abstract fun lineItemJobCardDao(): JobCardLineItemDao

    abstract fun notesDataJobCardDao(): JobCardNotesDataDao

    abstract fun dailyKittyDao():DailyKittyDao

    abstract fun dailyKittyLogSectionDao():DailyKittyLogSectionDao

    abstract fun productDao():ProductDao
    abstract fun auditQuestionDao(): AuditQuestionDao
    abstract fun selfAuditListDao(): SelfAuditListDao
    abstract fun selfAuditSectionDao(): SelfAuditSectionDao
    abstract fun selfAuditLineItemDao(): SelfAuditLineItemDao
    abstract fun selfAuditAuditorMainTableDao(): SelfAuditAuditorMainTableDao
    abstract fun selfAuditSpecialistDataDao(): SelfAuditSpecialistDataDao
    abstract fun SslfAuditAllQuestionsDao(): SelfAuditAllQuestionsDao

    abstract fun performanceAuditorDao() : PerformanceAuditorDao
    abstract fun performanceAuditorSectionDao() : PerformanceAuditorSectionEntityDao
    abstract fun performanceAuditorSectionLineItemDao() : PerformanceAuditorSectionLineItemEntityDao
    abstract fun performanceAuditorMainTableDao() : PerformanceAuditorMainTableEntityDao
    abstract fun performanceAuditDataDao() : PerformanceAuditDataDao
    abstract fun performanceAuditQuestionDao() : PerformanceAuditQuestionDao

    abstract fun dailyKittyInventoryProductDao():DailyKittyInventoryProductDao

    abstract fun dailyKittyAccountSectionDao():DailyKittyAccountSectionDao

    companion object {
        private var INSTANCE: AppDatabase? = null
        private val DB_NAME = "pegdesk.db"
        fun getDatabase(context: Context): AppDatabase {
            if (INSTANCE == null) {
                //  synchronized(AppDatabase::class.java) {
                if (INSTANCE == null) {
//                        val factory = SupportFactory(SQLiteDatabase.getBytes("PassPhrase".toCharArray()))
                    INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java, DB_NAME
                    )
                        .fallbackToDestructiveMigration()
                        //.allowMainThreadQueries() // SHOULD NOT BE USED IN PRODUCTION !!!
                        .addCallback(object : RoomDatabase.Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                PegLog.d("AppDatabase", "create db called")
                            }
                        }).build()
                }
            }
            //}
            return INSTANCE!!
        }

        fun deleteDatabase() {
            synchronized(AppDatabase::class.java) {
                INSTANCE?.clearAllTables()
            }
        }
    }

}
