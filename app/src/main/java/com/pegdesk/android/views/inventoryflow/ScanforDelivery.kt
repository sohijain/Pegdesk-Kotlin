package com.pegdesk.android.views.inventoryflow

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.pegdesk.android.R
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivityScanforDeliveryBinding
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.response.TicketXX
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.viewmodels.TicketsViewModel
import com.pegdesk.android.views.base.AttachmentsActivity
import org.json.JSONObject
import java.io.Serializable
import java.util.ArrayList

class ScanforDelivery : AttachmentsActivity() {
    private var boxId:String?=null
    private var noClicked:Boolean =false

    private val id: String by lazy {
        intent.getStringExtra(PegDeskExtraIntent.ID) ?: "0"
    }

    protected val viewModel: TicketsViewModel by lazy {
        ViewModelProvider(this).get(TicketsViewModel::class.java)
    }

    private val attachmentsAdapter by lazy {
        val adapter = UriAttachmentImageAdapter(true)
        adapter.itemRemoved = { uri, pos ->

            uri.attachmentsAttributesItem?.let {
                deleteAttachments.add(it.id!!)
            }
            updateGalleryImages(null, null, null)
            setVisibility()
        }
        return@lazy adapter
    }


    private val deleteAttachments = ArrayList<String>()

    private lateinit var binding: ActivityScanforDeliveryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanforDeliveryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        boxId =intent.getStringExtra(PegDeskExtraIntent.BOX_ID)

        initViews()
        setUpLoader(viewModel)
    }

    private fun initViews() {
        binding.scanDeliveryToolbar.toolbarTitle.text = getString(R.string.scan_for_del_title)
        binding.scanDeliveryToolbar.imgClose.setOnClickListener {
            finish()
        }

        binding.imageConst.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("delivery_${it.id}", "Delivery")

            } else {
                requestPermission()
            }
        }
        binding.attachmentLabel.setOnClickListener {
            if (checkPermissionForCamera()) {
                selectImages("delivery_${it.id}", "Delivery")
            } else {
                requestPermission()
            }
        }

        binding.attachmentsRV.adapter = attachmentsAdapter
        if (!binding.attachmentsRV.isVisible) {
            binding.imageConst.visibility = View.VISIBLE
            val params = binding.additionalPackageTv.layoutParams as ConstraintLayout.LayoutParams
            params.topToBottom = binding.imageConst.id
            binding.attachmentsRV.requestLayout()
        }

        binding.noButton.setOnClickListener {
            noClicked =true

            if (attachmentsAdapter.list.isNullOrEmpty()){
                showSnackbar("Please Add Attachment")
            }
            else {
                var listOfItemsComingBackResposne = TicketXX()
                listOfItemsComingBackResposne.status = "completed"
                listOfItemsComingBackResposne.is_extras = false
                viewModel.changeToCompletedStatus(boxId,listOfItemsComingBackResposne,id,attachmentsAdapter.list)
                showProgress()
            }

        }

        val scan = JSONObject()

        binding.yesButton.setOnClickListener {
            if (attachmentsAdapter.list.isNullOrEmpty()){
                showSnackbar("Please Add Attachment")
            }
            else {
                val intent = Intent(this, ListofItemsComingBackActivity::class.java)
                intent.putExtra(PegDeskExtraIntent.ID, id)
                intent.putExtra(PegDeskExtraIntent.BOX_ID,boxId)
                intent.putExtra(PegDeskExtraIntent.ATTACHMENT_LIST,attachmentsAdapter.list as Serializable)
                startActivity(intent)
                finish()
            }
        }

        viewModel.updateInventoryTicketPickupStatus(id ?: "", scan)
    }

    override fun initObservers() {

        viewModel.inventoryLiveData.observe(this, Observer {
            if (it?.success == true){
                if (!noClicked) {
                    hideProgress()
                    val intent = Intent(this, PickingTicketsActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                else{
                    val intent = Intent(this, InventoryThankYouActivity::class.java)
                    startActivity(intent)
                    finish()

                }
            }

        })

    }

    override fun onErrorCalled(it: ErrorModel?) {
        it?.let {
            hideProgress()
        }
    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        PegLog.d(TAG, "updateGalleryImages Called")

        photosList?.let {
            attachmentsAdapter.addToList(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            attachmentsAdapter.addToList(listOf(UriAttachmentPojo(it.first, null, it.second)))
        }
        binding.attachmentsRV?.visibility =
            if (attachmentsAdapter.list.isEmpty()) View.GONE else View.VISIBLE
        if (binding.attachmentsRV.isVisible) {
            binding.imageConst.visibility = View.GONE
            val params = binding.additionalPackageTv.layoutParams as ConstraintLayout.LayoutParams
            params.topToBottom = binding.attachmentsRV.id
            binding.attachmentsRV.requestLayout()
        } else binding.imageConst.visibility = View.VISIBLE


    }

    private fun setVisibility() {
        var visibleChild: View = binding.attachmentsRV.getChildAt(0)
        val firstChild: Int = binding.attachmentsRV.getChildAdapterPosition(visibleChild)
        visibleChild = binding.attachmentsRV.getChildAt(binding.attachmentsRV.childCount - 1)
        val lastChild: Int = binding.attachmentsRV.getChildAdapterPosition(visibleChild)

        if (firstChild - lastChild == 0) {
            PegLog.d(TAG, "Rv is Empty$firstChild")
            binding.imageConst.visibility = View.VISIBLE
            binding.attachmentsRV.visibility = View.GONE
            val params = binding.additionalPackageTv.layoutParams as ConstraintLayout.LayoutParams
            params.topToBottom = binding.imageConst.id
            binding.imageConst.requestLayout()
        }
    }
}