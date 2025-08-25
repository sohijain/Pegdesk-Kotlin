package com.pegdesk.android.views.formsFlow

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.database.AppData
import com.pegdesk.android.databinding.ActivityDeepCleanChartBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.repository.com.pegdesk.android.adapters.forms.DeepCleanChartListAdapter
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DeepCleanChartListData
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.DeepCleanListViewModel
import com.pegdesk.android.utils.JsonUtils
import com.pegdesk.android.views.base.MyAppCompatActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class DeepCleanChartActivity : MyAppCompatActivity() {
    var isCanUpdate: Boolean = true

    private val deepCleanViewModel: DeepCleanListViewModel by lazy {
        ViewModelProvider(this)[DeepCleanListViewModel::class.java]
    }

    private val deepCleanChartListAdapter = DeepCleanChartListAdapter(this, java.util.ArrayList(), object : DeepCleanChartListAdapter.OnItemClick{
        override fun onViewClick(position: Int, deepCleanChartListData: DeepCleanChartListData?) {
            val intent = Intent(this@DeepCleanChartActivity, DeepCleanChartTicketsActivity::class.java)
            intent.putExtra("deepCleanChartListData", JsonUtils.toJson(deepCleanChartListData))
            startActivity(intent)
        }
    },isCanUpdate)

    private lateinit var binding: ActivityDeepCleanChartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDeepCleanChartBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(deepCleanViewModel)

        initViews()
    }

    private fun initViews() {
        binding.toolbarDeepClean.toolbarTitle.text = getString(R.string.deepCleanScheduleTickets)

        binding.toolbarDeepClean.imgClose.setOnClickListener { finish() }
        runBlocking {
            launch(Dispatchers.IO) {
                // Perform your database access operation here
                val formAccessAction = AppData.getInstance(this@DeepCleanChartActivity)
                    .getFormAccessActions()
                isCanUpdate = formAccessAction?.projects?.deepCleanChart?.create ?: false
                if (isCanUpdate) {
                    binding.buttonAddDeepClean.visibility = View.VISIBLE
                }else{
                    binding.buttonAddDeepClean.visibility = View.GONE
                }
            }
        }

        /*val arrDeepCleanChart = ArrayList<DeepCleanChartListData?>()
        arrDeepCleanChart.add(DeepCleanChartListData("1", "12/30/2023", "Test101", "2A", "ABCD 1", "Bitcot Technologies", "-", "-", "-"))
        arrDeepCleanChart.add(DeepCleanChartListData("2", "01/01/2024", "Test102", "2B", "ABCD 2", "Bitcot Technologies", "-", "-", "-"))
        val deepCleanChartListAdapter = DeepCleanChartListAdapter(arrDeepCleanChart, object : DeepCleanChartListAdapter.OnItemClick{
            override fun onViewClick(position: Int) {
                startActivity(Intent(this@DeepCleanChartActivity, DeepCleanChartTicketsActivity::class.java))
            }
        })*/
        binding.rvDeepCleanChartList.adapter = deepCleanChartListAdapter
        binding.rvDeepCleanChartList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (!binding.rvDeepCleanChartList.canScrollVertically(1)) {
                    getDeepCleanList(
                        false
                    )
                }
            }
        })

        binding.buttonAddDeepClean.setOnClickListener {
            startActivity(Intent(this@DeepCleanChartActivity, CreateNewTicketDeepCleanChartActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        getDeepCleanList(true)
    }

    private fun getDeepCleanList(newList: Boolean) {
        showProgress()
        deepCleanViewModel.fetchDeepCleanList(newList)
    }

    override fun initObservers() {
        deepCleanViewModel.getDeepCleanListLiveData.observe(this) {
            if (it != null) {
                hideProgress()
                deepCleanChartListAdapter.setData(it)
            } else {
                deepCleanChartListAdapter.setData(arrayListOf())
            }
        }
        deepCleanViewModel.deepCleanListCountLiveData.observe(this){
            if(it!=null){
                binding.toolbarDeepClean.toolbarTitle.text = getString(R.string.deepCleanScheduleTickets)+" ("+it+")"
            }
        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }
}