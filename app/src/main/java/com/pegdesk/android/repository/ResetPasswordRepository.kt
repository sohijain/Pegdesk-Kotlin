package com.pegdesk.android.repository

import android.content.Context
import com.pegdesk.android.managers.RetrofitManager
import com.pegdesk.android.model.response.ResetPassword
import com.pegdesk.android.model.response.ResetPasswordResponse
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.utils.Result

class ResetPasswordRepository(ctx: Context) : BaseRepository(ctx) {



    companion object {

        private var INSTANCE: ResetPasswordRepository? = null

        val TAG = ResetPasswordRepository::class.java.simpleName
        fun getInstance(app: Context): ResetPasswordRepository {
            if (INSTANCE == null)
                INSTANCE = ResetPasswordRepository(app)
            return INSTANCE!!
        }
    }

    suspend fun updatePassword(resetPassword: ResetPassword): Result<ResetPasswordResponse> {

        try {

            val retrofit = RetrofitManager.getInstance(baseContext).updatePassword()

            val response = retrofit.updatePassword(resetPassword)

            if ((response.isSuccessful)) {
                val gson = response.body()?.resetPassword!!

                return Result.Success(gson!!)

            } else {
                throw (Throwable(response.errorBody().toString()))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.Error(e)
        }
    }





    override fun clearAll() {
        INSTANCE = null
    }

}