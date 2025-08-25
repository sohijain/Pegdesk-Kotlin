package com.pegdesk.android.repository.com.pegdesk.android.views.payroll

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.pegdesk.android.*
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.adapters.viewholders.SIMPLE_HEADER_TYPE
import com.pegdesk.android.adapters.viewholders.SimpleTextHeaderViewHolder
import com.pegdesk.android.databinding.ItemSimpleHeaderBinding
import com.pegdesk.android.databinding.ItemTicketCommentBinding
import com.pegdesk.android.databinding.ItemTicketCreateCommentBinding
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.enums.TicketCommentToDo
import com.pegdesk.android.enums.TimeZoneType
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.helpers.DateHelper
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.CreateCommentItem
import com.pegdesk.android.utils.PegLog
import java.util.*
import kotlin.collections.ArrayList

class SubTaskDetailsCommentsAdapter(
    val userRole: UserRole,
    private val commentList: ArrayList<CreateCommentItem?> = ArrayList<CreateCommentItem?>(),
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val COMMENT_TYPE = 11
    private val CREATE_COMMENT_TYPE = 12

    private lateinit var ticketStatus: StatusType

    var currentEditTextComment =
        Pair<String?, String>(null, "") //Here first is id and second is the text

    var onCommentToDoClicked: ((TicketCommentToDo, Pair<String?, String>, List<UriAttachmentPojo>) -> (Unit))? =
        null

    var onCommentResolveClicked: ((TicketCommentToDo, Pair<String?, String>, List<UriAttachmentPojo>) -> (Unit))? =
        null

    var onCommentCancelButton: ((TicketCommentToDo, Pair<String?, String>, List<UriAttachmentPojo>) -> (Unit))? =
        null
    var onAddAttachmentClicked: (() -> Unit)? = null

    var timeZoneType: TimeZoneType? = null

    private val createAttachmentAdapter = UriAttachmentImageAdapter(true)
    private var canAddAttachments = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            SIMPLE_HEADER_TYPE -> {
                val binding = ItemSimpleHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SimpleTextHeaderViewHolder(binding)
            }
            COMMENT_TYPE -> {
                val binding = ItemTicketCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                CommentViewHolder(binding)
            }
            CREATE_COMMENT_TYPE -> {
                val binding = ItemTicketCreateCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                CreateCommentViewHolder(binding)
            }
            else -> throw Error("View Type not supported")
        }
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SimpleTextHeaderViewHolder) {
            holder.bindItem("${commentList.size} Comments")
        } else if (holder is CommentViewHolder) {
            holder.bindItem(commentList.get(position - 1))
        } else if (holder is CreateCommentViewHolder) {
            holder.bindItem()
        }
    }

    override fun getItemCount(): Int {
        if (::ticketStatus.isInitialized) {
            if (userRole == UserRole.client) {
                return commentList.size + 1
            } else {
                return if (ticketStatus == StatusType.isOpen) commentList.size + 2 else commentList.size + 1
            }
        } else
            return 0
    }

    fun updateList(list: List<CreateCommentItem?>, item: StatusType) {
        PegLog.d(com.pegdesk.android.adapters.simple.TAG, "CommentListSize " + list)
        commentList.clear()
        commentList.addAll(list)
        currentEditTextComment = Pair(null, "")
        ticketStatus = item
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        when (position) {
            0 -> return SIMPLE_HEADER_TYPE
            commentList.size + 1 -> return CREATE_COMMENT_TYPE
            else -> return COMMENT_TYPE
        }
    }

    fun addToAddAttachmentList(list: ArrayList<UriAttachmentPojo>) {
        createAttachmentAdapter.addToList(list)
        notifyItemChanged(commentList.size + 1)
    }

    fun clearCreateComment() {
        canAddAttachments = false
        createAttachmentAdapter.list.clear()
        createAttachmentAdapter.notifyDataSetChanged()
        notifyItemChanged(commentList.size + 1)
    }

    inner class CommentViewHolder(private val binding: ItemTicketCommentBinding) : RecyclerView.ViewHolder(binding.root) {

        init {


            binding.editButton.setOnClickListener{
                currentEditTextComment = Pair(
                    commentList[bindingAdapterPosition - 1]?.id,
                    commentList[bindingAdapterPosition - 1]?.description ?: ""
                )
                notifyItemChanged(commentList.size + 1)

            }


        }

        fun bindItem(commentItem: CreateCommentItem?) {
            with(commentItem) {
                commentItem?.user?.photoUrls?.medium.let {
                    binding.profileIV.load(it)
                }

            }
            binding.nameTV.text = commentItem?.user?.firstName
            binding.commentTV.text = commentItem?.description

            if (::ticketStatus.isInitialized) {

                if (userRole.rawValue.equals(UserRole.client.rawValue))
                    binding.editButton.visibility = View.GONE

                /*itemView.editButton.visibility =
                    if (ticketStatus == StatusType.resolved) View.GONE else View.VISIBLE*/
            }

            if (commentItem?.attachmentsAttributes.isNullOrEmpty()) {
                binding.attachmentRV.visibility = View.GONE
            } else {
                binding.attachmentRV.visibility = View.VISIBLE

                val uriAttachmentAdapter: UriAttachmentImageAdapter
                if (binding.attachmentRV.tag != null && binding.attachmentRV.tag is UriAttachmentImageAdapter)
                    uriAttachmentAdapter =
                        binding.attachmentRV.getTag() as UriAttachmentImageAdapter
                else {
                    uriAttachmentAdapter = UriAttachmentImageAdapter(false)
                    uriAttachmentAdapter.addToList(commentItem?.attachmentsAttributes!!.map {
                        UriAttachmentPojo(
                            null,
                            it,
                            null
                        )
                    })
                }
                itemView.setTag(uriAttachmentAdapter)
                binding.attachmentRV.adapter = uriAttachmentAdapter
            }

            if (ticketStatus == StatusType.isOpen)
                binding.editButton.visibility = View.VISIBLE
            else
                binding.editButton.visibility = View.GONE

            if (PegDeskApp.getRole(itemView.context) == UserRole.client) {
                binding.editButton.visibility = View.GONE
            }


            var numberOfDays = ""

            commentItem?.createdAt?.let {
                val date = DateHelper.getLocalDateFromTzString(it)
                val now = Date()
                date?.let {
                    numberOfDays = now.offsetTime(date)
                }
            }

            binding.commentDateTV.text = numberOfDays
        }

    }

    inner class CreateCommentViewHolder(private val binding: ItemTicketCreateCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindItem() {

            binding.commentET.setText(currentEditTextComment.second)

            if (currentEditTextComment.first != null) {
                binding.addCommentButton.setText(itemView.context.getString(R.string.update_comment))
                binding.commentResolveButton.visibility = View.GONE
                binding.commentCancelButton.visibility = View.VISIBLE
                binding.commentResolveButton.setText(itemView.context.getString(R.string.resolve))
//                itemView.commentEditCancelButton.visibility = View.VISIBLE
            } else {
                binding.addCommentButton.setText(itemView.context.getString(R.string.add_comment))
                binding.commentResolveButton.visibility = View.VISIBLE
                binding.commentResolveButton.setText(itemView.context.getString(R.string.resolve))

                binding.commentCancelButton.visibility = View.GONE
            }



            binding.createAttachmentRV.adapter = createAttachmentAdapter

            if (binding.commentET.text.toString().trim().isEmpty()) {
                canAddAttachments = false
                binding.attachmentTV.visibility = View.GONE
                binding.createAttachmentRV.visibility = View.GONE
            } else {
                canAddAttachments = true
                binding.attachmentTV.visibility = View.VISIBLE
                if (createAttachmentAdapter.list.isNotEmpty())
                    binding.createAttachmentRV.visibility = View.VISIBLE
                else
                    binding.createAttachmentRV.visibility = View.GONE

            }


            binding.attachmentTV.setOnClickListener {
                onAddAttachmentClicked?.invoke()
            }
        }

        init {


            binding.commentET.onTextChanged {
                currentEditTextComment = Pair(currentEditTextComment.first, it)
                binding.addCommentButton.isEnabled = it.length > 0
                binding.commentResolveButton.isEnabled = it.length > 0
                binding.commentandCancelButton.isEnabled = it.length > 0
                if (it.trim().isEmpty()) {
                    canAddAttachments = false
                    binding.attachmentTV.visibility = View.GONE
                    binding.createAttachmentRV.visibility = View.GONE


                } else {
                    canAddAttachments = true
                    binding.attachmentTV.visibility = View.VISIBLE
                    if (createAttachmentAdapter.list.isNotEmpty())
                        binding.createAttachmentRV.visibility = View.VISIBLE
                    else
                        binding.createAttachmentRV.visibility = View.GONE

                }
            }

            binding.addCommentButton.setOnClickListener {
                onCommentToDoClicked?.invoke(
                    if (currentEditTextComment.first != null) TicketCommentToDo.edit else TicketCommentToDo.add,
                    currentEditTextComment,
                    if (canAddAttachments) createAttachmentAdapter.list else arrayListOf()
                )
            }
            binding.commentResolveButton.setOnClickListener {
                binding.commentResolveButton.visibility =View.GONE
                onCommentResolveClicked?.invoke(
                    TicketCommentToDo.resolve,
                    currentEditTextComment,
                    if (canAddAttachments) createAttachmentAdapter.list else arrayListOf()
                )
            }

            binding.commentandCancelButton.setOnClickListener {
                it.hideKeyBoard()

                onCommentCancelButton?.invoke(
                    TicketCommentToDo.cancelled,
                    currentEditTextComment,
                    if (canAddAttachments) createAttachmentAdapter.list else arrayListOf()
                )
            }

            binding.commentCancelButton.setOnClickListener {
                binding.commentET.clearFocus()
                it.hideKeyBoard()
                currentEditTextComment = Pair(null, "")
                notifyItemChanged(commentList.size + 1)
            }
        }

    }
}