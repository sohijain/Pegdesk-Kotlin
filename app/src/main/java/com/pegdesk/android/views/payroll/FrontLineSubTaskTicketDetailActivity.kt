package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ConcatAdapter
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.constants.PegDeskExtraIntent
import com.pegdesk.android.databinding.ActivitySubTaskTicketDetailBinding
import com.pegdesk.android.enums.ErrorMessageType
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.model.pojo.ErrorModel
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.CreateCommentItem
import com.pegdesk.android.repository.com.pegdesk.android.repository.ScheduleTaskRepository
import com.pegdesk.android.repository.com.pegdesk.android.viewmodels.ScheduleTaskViewModel
import com.pegdesk.android.utils.PegLog
import com.pegdesk.android.views.base.AttachmentsActivity
import com.smartlook.android.core.api.model.Properties
import java.util.ArrayList

class FrontLineSubTaskTicketDetailActivity : AttachmentsActivity() {

    private var ticket_id: String? = null

    private var subTaskName: String? = null
    private var userId: String? = null


    private var id: String? = null
    private lateinit var timeZoneType: TimeZoneType
    private lateinit var statusType: StatusType
    private lateinit var comments:ArrayList<CreateCommentItem>

    protected val viewModel: ScheduleTaskViewModel by lazy {
        ViewModelProvider(this).get(ScheduleTaskViewModel::class.java)
    }

    private val subTaskDetailHeaderAdapter: SubTaskDetailHeaderAdapter by lazy {
        SubTaskDetailHeaderAdapter(this)
    }


    private val subTaskDetailsCommentsAdapter: SubTaskDetailsCommentsAdapter by lazy {
        val adapter = SubTaskDetailsCommentsAdapter(PegDeskApp.getRole(this))
        adapter.onCommentToDoClicked = { ticketCommentToDo, pair, list ->
            onCommentToDo(ticketCommentToDo, pair, list)
        }
        adapter.onCommentResolveClicked ={ticketCommentToDo, pair, list ->
            onCommentResolved(ticketCommentToDo, pair, list)

        }

        adapter.onCommentCancelButton = { ticketCommentToDo, pair, list ->
            onCommentCancel(ticketCommentToDo, pair, list)
        }
        adapter.onAddAttachmentClicked = {
            if (checkPermissionForCamera()) {
                selectImages("comment_ticket_${id}")
            } else {
                requestPermission()
            }

        }
        return@lazy adapter
    }

    private lateinit var binding: ActivitySubTaskTicketDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubTaskTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setUpLoader(viewModel)

        ticket_id = intent.getStringExtra(PegDeskExtraIntent.SUB_TICKET_ID) ?: ""
        PegLog.d(TAG,"SubTicketId "+ticket_id)

        id = intent.getStringExtra(PegDeskExtraIntent.SUB_TASK_ID)
        PegLog.d(TAG,"SubTaskId "+id)



        if (intent.getStringExtra(PegDeskExtraIntent.SUB_TASK_NAME) != null) {
            subTaskName = intent.getStringExtra(PegDeskExtraIntent.SUB_TASK_NAME)
        }

        PegLog.d(TAG, "SubTAskId" + subTaskName)

        initViews()
    }

    private fun initViews() {


        binding.subTaskTicketdetailToolbar.toolbarTitle.text = subTaskName.toString()

        binding.subTaskTicketdetailToolbar.imgClose.setOnClickListener {
            finish()
        }

        val mergeAdapter = ConcatAdapter()
        mergeAdapter.addAdapter(subTaskDetailHeaderAdapter)
        mergeAdapter.addAdapter(subTaskDetailsCommentsAdapter)

        binding.subTaskTicketDetailRV.adapter = mergeAdapter

        viewModel.subTaskTicketDetails(id.toString(), ticket_id.toString())


    }


    override fun initObservers() {

        viewModel.scheduleSubTaskDetails.observe(this, Observer {

            it?.let { resposne ->
                hideProgress()
                comments =ArrayList()
                comments.clear()
                 userId =it.data?.user_id
                subTaskDetailHeaderAdapter.updateTicketItem(it.data!!)
                timeZoneType = TimeZoneType.from(
                    it.data?.accountInfo?.timezone ?: ""
                )
                statusType = StatusType.from(it.data!!.status ?: "")

                subTaskDetailsCommentsAdapter .timeZoneType = timeZoneType
                subTaskDetailsCommentsAdapter.updateList(
                    it.data!!.commentsAttributes?: ArrayList(),
                    StatusType.from(it.data!!.status ?: ""))
                comments.addAll(it!!.data!!.commentsAttributes!!)

            }
        })
        viewModel.subTicketCommentLiveData.observe(this, Observer {
            hideProgress()
            PegLog.d(ScheduleTaskRepository.TAG, "Comment LiveData $it")
            if (it != null) {
                comments.add(it.data)
            }
            subTaskDetailsCommentsAdapter.timeZoneType = timeZoneType
            subTaskDetailsCommentsAdapter.updateList(comments,statusType)
        })

        viewModel.resolveTicketLiveData.observe(this, Observer {
            if (it!=null){
                finish()
            }
        })


    }

    override fun updateGalleryImages(
        photosList: ArrayList<Uri>?,
        cameraImage: Pair<Uri, String>?,
        tagObj: Any?
    ) {
        val list = arrayListOf<UriAttachmentPojo>()
        photosList?.let {
            list.addAll(it.map { UriAttachmentPojo(it, null, null) })
        }
        cameraImage?.let {
            list.add(UriAttachmentPojo(it.first, null, it.second))
        }
        subTaskDetailsCommentsAdapter.addToAddAttachmentList(list)
    }


    override fun onErrorCalled(it: ErrorModel?) {

        viewModel.errorMediatorLiveData.observe(this, {
            it?.let {
                hideProgress()
                if (intent.getIntExtra(PegDeskExtraIntent.ADAPTER_ITEM, 0) != null) {
                    val adaptersize = intent.getIntExtra(PegDeskExtraIntent.TICKET_ADAPTER_COUNT, 0)
                    if (adaptersize > 0) {

                    }
                } else {
                    if (!it.message.equals("No more tickets to show"))
                        showError(it)
                }
            }
        })

    }

    private fun onCommentToDo(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        if (ticketCommentToDo == TicketCommentToDo.edit && !isOnline()) {
            showError(ErrorModel("Cannot edit while offline!", ErrorMessageType.snackbar))
            return
        }
        showProgress()

        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {
            it.id.toString()



        val ticketCommentProperties = Properties()
        ticketCommentProperties.putString("ticket_id", id.toString())
        ticketCommentProperties.putString("comment", ticketCommentToDo.name)
            ticketCommentProperties.putString("status","resolved")
            PegLog.d(TAG, "TicketCommentTdo $ticketCommentToDo")
        viewModel.addComment(ticketCommentToDo, pair, ticket_id.toString(), it.id.toString(), list)
        }
    }

    private fun onCommentResolved(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        val user = PegDeskApp.getLoggedInUser(this)

        user?.let {
            it.id.toString()



            val ticketCommentProperties = Properties()
            ticketCommentProperties.putString("ticket_id", id.toString())
            ticketCommentProperties.putString("comment", ticketCommentToDo.name)
            ticketCommentProperties.putString("status","resolved")
            PegLog.d(TAG, "TicketCommentTdo $ticketCommentToDo")
            viewModel.resolveTicket(ticketCommentToDo, pair, ticket_id.toString(), it.id.toString(), list,id?:"")
        }
    }


    private fun onCommentCancel(
        ticketCommentToDo: TicketCommentToDo,
        pair: Pair<String?, String>,
        list: List<UriAttachmentPojo>
    ) {
        if (ticketCommentToDo == TicketCommentToDo.edit && !isOnline()) {
            showError(ErrorModel("Cannot edit while offline!", ErrorMessageType.snackbar))
            return
        }
        showProgress()
        viewModel.addComment(ticketCommentToDo, pair, ticket_id.toString(),userId?:"", list)

    }
}