package com.pegdesk.android.repository.com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.JobsAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityPickupDetailsBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.response.Boxes
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.BoxAdapter
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.FulFilmentQuantityAdapter
import com.pegdesk.android.toSnackbarError
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.ConfigViewModel
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.MyAppCompatActivity
import com.pegdesk.android.views.inventoryflow.Scan_InventoryFlow


class PickupDetailsActivity : MyAppCompatActivity() {
    var boxList = ArrayList<Boxes>()
    var boxId:Int ?=null
    var inventoryStatus:String ?=null

    var boxNumber:String ?=null

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }


    protected val configViewModel: ConfigViewModel by lazy {
        ViewModelProvider(this).get(ConfigViewModel::class.java)
    }


    private val qtyItemsAdapter by lazy {
        val qtyAdapter = FulFilmentQuantityAdapter(this.applicationContext)
        return@lazy qtyAdapter
    }

    private val boxAdapter: BoxAdapter by lazy {
        BoxAdapter(this, ArrayList())
    }


    private val jobsAdapter by lazy {
        JobsAdapter(this.applicationContext, ArrayList())
    }


    private lateinit var binding: ActivityPickupDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPickupDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)
        setUpLoader(configViewModel)
        initViews()
    }

    private fun initViews() {
        binding.fullfilmentManagerToolbar.toolbarTitle.text = "PickUp Details"//getString(R.string.fullfilmentManagerTitle)
        binding.fullfilmentManagerToolbar.imgClose.setOnClickListener {
            finish()
        }

     /*   jobAutoCompleteTV.setAdapter(jobsAdapter)
        jobAutoCompleteTV.setOnClickListener {
            jobAutoCompleteTV.showDropDown()
        }
        jobAutoCompleteTV.onTextChanged {
            jobsAdapter.filter.filter(it)
        }*/
        configViewModel.getAllBoxes()
        showProgress()
        binding.selectBoxTV.setAdapter(boxAdapter)


        binding.selectBoxTV.setOnClickListener {
            boxAdapter.updateList(boxList)
            binding.selectBoxTV.showDropDown()
        }

        binding.selectBoxTV.onTextChanged {
            boxAdapter.filter.filter(it)
        }

        binding.selectBoxTV.setOnItemClickListener { parent, view, position, id ->
            val selectedBox = boxAdapter.getItemAt(position)
            boxId =selectedBox.id
            boxNumber =selectedBox.number

        }

        viewModel.fetchInventoryTicketDetail(id)
        showProgress()

        binding.totalItemRv.adapter = qtyItemsAdapter


        binding.pickupButton.setOnClickListener {
            validateFields()
        }


    }

    private fun validateFields() {
        if (binding.jobAutoCompleteTV.text.toString().isNullOrEmpty()) {
            showError("Please select job".toSnackbarError())
            return
        }
//        if (selectBoxTV.text.toString().isNullOrEmpty()) {
//            showError("Please select Box".toSnackbarError())
//            return
//        }

      //  val intent = Intent(this, Scan_InventoryFlow::class.java)
        val intent = Intent(this, Scan_InventoryFlow::class.java)
        intent.putExtra(PegDeskExtraIntent.ID, id)
        intent.putExtra(PegDeskExtraIntent.BOX_ID, boxId.toString())
        intent.putExtra(PegDeskExtraIntent.BOX_NUMBER, boxNumber.toString())
        intent.putExtra(PegDeskExtraIntent.INVENTORY_STATUS, inventoryStatus)
        intent.putExtra(PegDeskExtraIntent.ID,id)
        startActivity(intent)
        finish()

    }


    override fun initObservers() {
      /*  configViewModel.jobsLiveData.observe(this) {
            jobsAdapter.updateList(it)
        }*/

        configViewModel.boxLiveData.observe(this) {
            if (it != null && it.success) {
                hideProgress()
                boxList.addAll(it.boxes)
            }

        }

        viewModel.inventoryTicketDetailLiveData.observe(this) {
            if (it?.ticket != null) {
                hideProgress()
                inventoryStatus =it.ticket.status
                PegLog.d(TAG, "InventoryStatus $inventoryStatus")
                binding.pickupIdTv.setText(it.ticket.id.toString())
                if (it.ticket.items != null) {
                    qtyItemsAdapter.updateItems(it.ticket.items)
                    qtyItemsAdapter.notifyDataSetChanged()

                }
                if (it.ticket.account!=null){
                    binding.jobAutoCompleteTV.setText(it.ticket.account.name.toString())
                }
                if(it.ticket.status.equals("picked")){
                    binding.pickupButton.setText("Scan for Delivery")
                }
            }

        }
    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
        if (!it?.message.equals("No more tickets to show"))
        showError(ErrorModel(it!!.message, it!!.messageType))
    }
}