package com.pegdesk.android.views.formsFlow

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.databinding.ActivityDeepCleanChartTicketsBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanChartTicketsAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartListData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartTicketsData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity


class DeepCleanChartTicketsActivity : MyAppCompatActivity() {

    private val deepCleanViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }
    private lateinit var deepCleanChartTicketsData: DeepCleanChartListData

    private lateinit var deepCleanChartTicketsAdapter : DeepCleanChartTicketsAdapter

    private lateinit var binding: ActivityDeepCleanChartTicketsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeepCleanChartTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(deepCleanViewModel)

        initViews()
    }

    private fun initViews() {
        val string = intent.getStringExtra("deepCleanChartListData")
        deepCleanChartTicketsData = JsonUtils.parseJson(string?:"")

        binding.toolbarDeepCleanTickets.toolbarTitle.text = deepCleanChartTicketsData.title + " " + getString(R.string.deepClean)

        binding.toolbarDeepCleanTickets.imgClose.setOnClickListener { finish() }

        deepCleanChartTicketsAdapter = DeepCleanChartTicketsAdapter(this@DeepCleanChartTicketsActivity, ArrayList(),object : DeepCleanChartTicketsAdapter.OnItemClick{
            override fun onViewClick(position: Int, deepCleanChartTicketsData: DeepCleanChartTicketsData?) {
                val intent = Intent(this@DeepCleanChartTicketsActivity, DeepCleanTicketPreviewActivity::class.java)
                intent.putExtra("deepCleanChartTicketsData", JsonUtils.toJson(deepCleanChartTicketsData))
                startActivityForResult(intent, 101)
            }

            override fun onEditClick(position: Int, deepCleanChartTicketsData: DeepCleanChartTicketsData?) {
                val intent = Intent(this@DeepCleanChartTicketsActivity, EditDeepCleanTicketActivity::class.java)
                intent.putExtra("deepCleanChartTicketsData", JsonUtils.toJson(deepCleanChartTicketsData))
                startActivity(intent)
            }

            override fun onDeleteClick(position: Int, arrDeepCleanChartTicketsData: ArrayList<DeepCleanChartTicketsData?>??) {
                deleteDeepCleanTicket(arrDeepCleanChartTicketsData?.get(position)?.id?:"")
            }
        })

        binding.rvDeepCleanChartTickets.adapter = deepCleanChartTicketsAdapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            if (requestCode == 101) {
                val intent = Intent(this@DeepCleanChartTicketsActivity, DeepCleanTicketPreviewActivity::class.java)
                intent.putExtra("deepCleanChartTicketsData", JsonUtils.toJson(deepCleanChartTicketsData))
                startActivity(intent)
            }
        }
    }

    private fun getDeepCleanTicketList(id : String) {
        showProgress()
        deepCleanViewModel.fetchDeepCleanTicketsList(true,id)
    }

    private fun deleteDeepCleanTicket(id : String) {
        showProgress()
        deepCleanViewModel.deleteDeepCleanTickets(true,id)
    }

    override fun initObservers() {
        deepCleanViewModel.getDeepCleanTicketListLiveData.observe(this) {
            if (it != null) {
                if (it.isNotEmpty()) {
                    binding.tvNoDataScheduledTicket.visibility = View.GONE
                    binding.rvDeepCleanChartTickets.visibility = View.VISIBLE

                    hideProgress()
                    binding.toolbarDeepCleanTickets.toolbarTitle.text = deepCleanChartTicketsData.title + "(" + it.size + ")" + " " + getString(R.string.deepClean)
                    deepCleanChartTicketsAdapter.setData(it)
                } else {
                    binding.tvNoDataScheduledTicket.visibility = View.VISIBLE
                    binding.rvDeepCleanChartTickets.visibility = View.GONE
                }
            } else {
                //hideProgress()
                deepCleanChartTicketsAdapter.setData(arrayListOf())

                binding.tvNoDataScheduledTicket.visibility = View.VISIBLE
                binding.rvDeepCleanChartTickets.visibility = View.GONE
            }
        }

        deepCleanViewModel.deleteDeepCleanMainChartLiveData.observe(this) {
            if (it != null) {
                hideProgress()

                val builder = AlertDialog.Builder(this)
                builder.setTitle("Alert")
                builder.setMessage("Ticket Deleted Successfully")
                builder.setPositiveButton("OK") { dialog, which ->
                    getDeepCleanTicketList(deepCleanChartTicketsData.id.toString()?:"")
                }

                val dialog = builder.create()
                dialog.show()
            }
        }
/*
        deepCleanViewModel.deepCleanTicketListCountLiveData.observe(this){
            if(it!=null){

            }
        }
*/
    }

    override fun onResume() {
        super.onResume()
        getDeepCleanTicketList(deepCleanChartTicketsData.id.toString())
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
          //  showSnackbar(it.message)
        }
    }
}