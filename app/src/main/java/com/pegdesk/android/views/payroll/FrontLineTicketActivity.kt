package com.pegdesk.android.views.payroll

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.ConcatAdapter
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.retrofit.inner.TicketItem
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineTicketsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.views.payroll.FrontlineTicketsFilterAdapter
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.main.tickets.TicketDetailActivity

class FrontLineTicketActivity {
////    private val frontlineTicketsAdapter: FrontlineTicketsAdapter by lazy {
////        val adapter = FrontlineTicketsAdapter(
////            PegDeskApp.getLoggedInUser(this), ArrayList()
////        )
////        adapter.viewItem ={
////            viewTicket(it)
////        }
////
////        return@lazy adapter
////    }
//
//
//
////    private val frontlineTicketsFilterAdapter: FrontlineTicketsFilterAdapter by lazy {
////        val adapter = FrontlineTicketsFilterAdapter(
////
////        )
////
////        return@lazy adapter
////    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_front_line_ticket)
//        initViews()
//    }
//
//    private fun initViews() {
//        val mergeAdapter = ConcatAdapter()
//     //   mergeAdapter.addAdapter(frontlineTicketsAdapter)
//      //  mergeAdapter.addAdapter(frontlineTicketsFilterAdapter)
//        front_line_ticketsRV.adapter = mergeAdapter
//
//    }
//
//    private fun viewTicket(it: TicketItem) {
//        val intent: Intent = Intent(this, FrontLineSubTicketsActivity::class.java)
//        intent.putExtra(PegDeskExtraIntent.ID, it.id)
//      //  intent.putExtra(PegDeskExtraIntent.ADAPTER_ITEM, frontlineTicketsAdapter.itemCount)
//        startActivity(intent)
//
//    }
//
//
//    override fun initObservers() {
//
//    }
//
//    override fun onErrorCalled(it: ErrorModel?) {
//    }
}