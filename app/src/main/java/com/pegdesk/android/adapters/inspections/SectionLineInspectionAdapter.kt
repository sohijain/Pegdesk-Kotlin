package com.pegdesk.android.adapters.inspections

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import  android.os.Build
import android.text.InputFilter
import android.text.SpannableStringBuilder
import android.util.Log
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.core.text.color
import androidx.core.view.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.PegDeskApp
import com.pegdesk.android.R
import com.pegdesk.android.adapters.diffutils.SectionLineDiffCallback
import com.pegdesk.android.adapters.simple.RatingOptionAdapter
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.adapters.simple.UriAttachmentImageAdapter
import com.pegdesk.android.databinding.ItemInspectionformLineBinding
import com.pegdesk.android.databinding.ItemInspectionformSectionBinding
import com.pegdesk.android.enums.UserRole
import com.pegdesk.android.model.helpers.SectionLineMerger
import com.pegdesk.android.model.pojo.UriAttachmentPojo
import com.pegdesk.android.model.retrofit.inner.LineItemAttribute
import com.pegdesk.android.model.retrofit.inner.SectionsAttributesItem
import com.pegdesk.android.textChanges
import com.pegdesk.android.utils.PegLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kr.co.prnd.readmore.ReadMoreTextView


class SectionLineInspectionAdapter(
    val lifecycleScope: CoroutineScope,
    val formName: String,
    val activeStatus:String,
    val completeList: ArrayList<SectionLineMerger> = arrayListOf()
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {

    private val COMMENT_FORM_VALID = "toggleFormValid"
    private val ATTACHMENTS_UPLOADED = "attachmentsUploaded"
    private var customerContactCout: Int = 0
    var hideLineItem: Boolean = false
    var adapterPositon: Int = 0
    var checkDefaultItem = false
    var defaultItemId = "-99"

    var onClearFocus: (() -> Unit)? = null
    private var recyclerViewReference: RecyclerView? = null

    private data class AttachmentState(
        var hasDeficiencyAttachment: Boolean = false,
        var hasEntranceAttachment: Boolean = false,
        var hasRestroomAttachment: Boolean = false,
        var hasJanitorClosetAttachment: Boolean = false,
        var hasCriticalItemAttachment: Boolean = false
    )

    private val attachmentStateMap = mutableMapOf<String, AttachmentState>()

    val filteredList: ArrayList<SectionLineMerger> = ArrayList(completeList)

    private val SECTION_ITEM_TYPE = 1
    private val LINE_ITEM_TYPE = 2
    private var checkMandatory: Boolean = false
    private lateinit var ratingOptionsAdapter: RatingOptionAdapter

    var createQuoteClicked: ((LineItemAttribute) -> (Unit))? = null
    var createTicketClicked: ((LineItemAttribute) -> (Unit))? = null
    var customerFeedback: (() -> Unit)? = null
    var customerContactCount: ((count: Int, position: Int) -> (Int?))? = null
    var attachmentPositionMovedPos: ((position: Int) -> (Int?))? = null
    var criticalEntrancePos: ((position: Int) -> (Int?))? = null
    var criticalRestRoom: ((position: Int) -> (Int?))? = null
    var criticalJanitorCloset: ((position: Int) -> (Int?))? = null
    var imageCheckForEntranceCriticalItems: ((imageAttached: Boolean) -> (Unit))? = null
    var imageCheckForRestroomCriticalItems: ((imageAttached: Boolean) -> (Unit))? = null
    var imageCheckForJanitorClosetCriticalItems: ((imageAttached: Boolean) -> (Unit))? = null
    var imageCheckForDeficiencyItems: ((imageAttached: Boolean) -> (Unit))? = null
    var imageAddedForDeficiencyItems: ((imageAttached: Boolean) -> (Unit))? = null
    var imageCheckForCriticalItems: ((imageAttached: Boolean) -> (Unit))? = null

    var deleteAttachmentItem: ((String, UriAttachmentPojo) -> Unit)? = null
    var addAttachmentClicked: ((LineItemAttribute) -> (Unit))? = null

    private val map = HashMap<String, ArrayList<UriAttachmentPojo>>()

    private fun LineItemAttribute.isCustomerContact(): Boolean =
        name?.contains("Customer Contact") == true

    private fun LineItemAttribute.isCriticalItem(): Boolean =
        name in listOf("Entrance", "A Restroom") || name?.contains("A Janitor") == true

    private fun LineItemAttribute.isGeneralRating(): Boolean =
        ratingOptionName == "General"

    private fun LineItemAttribute.isDeficient(): Boolean =
        ratingOption?.deficient == true

    private fun LineItemAttribute.hasValidAttachments(): Boolean {
        // Check both attachmentsAttributes and the map for this item
        val hasDbAttachments = !attachmentsAttributes.isNullOrEmpty()
        val hasMapAttachments = map[this.id]?.isNotEmpty() == true

        return hasDbAttachments || hasMapAttachments
    }

    private fun LineItemAttribute.requiresComment(): Boolean {
        return when (ratingType?.category) {
            "boolean" -> isDeficient() // Only deficient boolean items need comments
            "text" -> false // Text items don't require comments
            "photo" -> false // Photo items don't require comments
            else -> isDeficient() // Other types require comments if deficient
        }
    }

    private fun LineItemAttribute.requiresAttachment(): Boolean {
        return when (ratingType?.category) {
            "boolean" -> true // All boolean items need attachments
            "photo" -> true // All photo items need attachments
            "text" -> false // Text items don't need attachments
            else -> {
                // Other types need attachments if:
                isDeficient() || isGeneralRating() || isCriticalItem()
            }
        }
    }

    private fun getAttachmentState(itemId: String): AttachmentState {
        return attachmentStateMap.getOrPut(itemId) { AttachmentState() }
    }

    private fun updateAttachmentState(lineItem: LineItemAttribute, hasAttachment: Boolean) {
        val state = getAttachmentState(lineItem.id!!)

        when {
            lineItem.isDeficient() -> {
                state.hasDeficiencyAttachment = hasAttachment
                imageAddedForDeficiencyItems?.invoke(hasAttachment)
                imageCheckForDeficiencyItems?.invoke(hasAttachment)
            }
            lineItem.name == "Entrance" -> {
                state.hasEntranceAttachment = hasAttachment
                imageCheckForEntranceCriticalItems?.invoke(hasAttachment)
            }
            lineItem.name == "A Restroom" -> {
                state.hasRestroomAttachment = hasAttachment
                imageCheckForRestroomCriticalItems?.invoke(hasAttachment)
            }
            lineItem.name?.contains("A Janitor") == true -> {
                state.hasJanitorClosetAttachment = hasAttachment
                imageCheckForJanitorClosetCriticalItems?.invoke(hasAttachment)
            }
            lineItem.isCriticalItem() -> {
                state.hasCriticalItemAttachment = hasAttachment
                imageCheckForCriticalItems?.invoke(hasAttachment)
            }
        }
    }



    fun clearAllEditTextFocus() {
        for (i in 0 until filteredList.size) {
            val viewHolder = try {
                recyclerViewReference?.findViewHolderForAdapterPosition(i) as? LineViewHolder
            } catch (e: Exception) {
                null
            }
            viewHolder?.let {
                it.binding.commentET.clearFocus()
            }
        }
        onClearFocus?.invoke()
    }

    fun setRecyclerViewReference(recyclerView: RecyclerView) {
        this.recyclerViewReference = recyclerView
    }



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        when (viewType) {
            SECTION_ITEM_TYPE -> {
                val binding = ItemInspectionformSectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return SectionViewHolder(binding)
            }
            LINE_ITEM_TYPE -> {
                val binding = ItemInspectionformLineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return LineViewHolder(binding)
            }
            else -> throw Error("Item type not supported")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SectionViewHolder) {
            holder.bindItem(filteredList[position] as SectionsAttributesItem)
        } else if (holder is LineViewHolder) {
            holder.bindItem(filteredList[position] as LineItemAttribute, holder)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (filteredList[position].isSection()) SECTION_ITEM_TYPE else LINE_ITEM_TYPE
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    private fun updateMap(id: String, photolist: ArrayList<UriAttachmentPojo>, add: Boolean) {
        if (add) {
            val list = map.get(id)
            if (list != null) {
                list.addAll(photolist)
                map.put(id, list)
            } else {
                map.put(id, photolist)
            }
        } else {
            map.put(id, photolist)
        }
    }

    fun checkMandatory(covidForm: Boolean) {
        checkMandatory = covidForm
    }

    fun updateList(newList: ArrayList<SectionLineMerger>) {
        completeList.clear()
        completeList.addAll(newList)
        setData(newList)
    }

    fun updateItem(position: Int, hide: Boolean) {
        hideLineItem = hide
        adapterPositon = position
        val isChecked = true
        val item = filteredList.get(position)
        if (item is LineItemAttribute) {
            if (item.name?.contains("Customer Contact") ?: false) {
                item.customerRepAvailable = isChecked
                if (isChecked)
                    item.comment = null

                run loop@{
                    completeList.forEach {
                        if (it.fetchCalculatedId()
                                .equals(item.fetchCalculatedId())
                        ) {
                            (it as LineItemAttribute).customerRepAvailable = isChecked
                            if (isChecked) {
                                it.comment = null
                            }
                            return@loop
                        }
                    }
                }
                notifyItemRemoved(position)
            } else {
                val isChecked = true
                val item = filteredList.get(position)
                item.updateNa(isChecked)
                notifyItemChanged(position)
                var sectionHeaderPosition = -1
                run loop2@{
                    filteredList.forEachIndexed { pos, filteredItem ->
                        if (!isChecked && filteredItem.isSection() && filteredItem.fetchSectionId()
                                .equals(item.fetchSectionId())
                        ) {
                            filteredItem.updateNa(isChecked)
                            sectionHeaderPosition = pos
                            return@loop2
                        }
                    }
                }
                var allChecked = true
                if (isChecked) {
                    run loop3@{
                        filteredList.forEach {
                            if (!it.isSection() && it.fetchSectionId()
                                    .equals(item.fetchSectionId()) && it is LineItemAttribute
                            ) {
                                if (!(it.nA ?: false)) {
                                    allChecked = false
                                    return@loop3
                                }
                            }
                        }
                    }
                }
                run loop3@{
                    completeList.forEach {
                        if (it.isSection() && it.fetchSectionId()
                                .equals(item.fetchSectionId())
                        ) {
                            if (!isChecked)
                                it.updateNa(false)
                            else if (allChecked)
                                it.updateNa(true)
                        }
                        if (it.fetchCalculatedId().equals(item.fetchSectionId())) {
                            it.updateNa(isChecked)
                            return@loop3
                        }
                    }
                }
                if (sectionHeaderPosition > -1) {
                    notifyItemChanged(sectionHeaderPosition)
                }
            }
        }
        //Section Item Attribute
        if (item is SectionsAttributesItem) {
            val startPosition = position
            val isChecked = true
            val item = filteredList.get(position)
            item.updateNa(isChecked)

            completeList.forEach {
                if (it.fetchSectionId().equals(item.fetchSectionId())) {
                    it.updateNa(isChecked)
                }
            }
            var count = 1
            filteredList.forEach {
                if (it.fetchSectionId().equals(item.fetchSectionId())) {
                    it.updateNa(isChecked)
                    count++
                }
            }
            notifyItemRangeChanged(startPosition, count)
        }
    }

    fun updateSectionItem(position: Int, isChecked: Boolean) {
        val item = filteredList.get(position)
        //Section Item Attribute
        if (item is SectionsAttributesItem) {
            val startPosition = position
            val item = filteredList.get(position)
            item.updateNa(isChecked)

            completeList.forEach {
                if (it.fetchSectionId().equals(item.fetchSectionId())) {
                    it.updateNa(isChecked)
                }
            }
            var count = 1
            filteredList.forEach {
                if (it.fetchSectionId().equals(item.fetchSectionId())) {
                    it.updateNa(isChecked)
                    count++
                }
            }
            notifyItemRangeChanged(startPosition, count)
        }
    }

    fun isNAChecked(position: Int): Boolean {
        val item = filteredList.get(position)
        //Section Item Attribute
        if (item is SectionsAttributesItem) {
            val checkNA = item.nA
            if (checkNA ?: false) {
                return true
            }
        } else if (item is LineItemAttribute) {
            val checkNA = item.nA
            if (checkNA ?: false) {
                return true
            }
        }
        return false
    }

    fun isAttachmentScrollable(position: Int): Boolean {
        val item = filteredList.get(position)
        if (item is LineItemAttribute) {
            if (item.attachmentsAttributes?.size!! > 4) {
                return true
            }
        }
        return false
    }

    private fun setData(newList: List<SectionLineMerger>) {
        val diffCallback = SectionLineDiffCallback(filteredList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        filteredList.clear()
        filteredList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
    }

    fun updateLineItem(lineItem: LineItemAttribute) {
        val index = completeList.indexOf(lineItem)
        if (index > -1) {
            completeList.set(index, lineItem)
        }
        val filteredIndex = filteredList.indexOf(lineItem)
        if (filteredIndex > -1) {
            filteredList.set(filteredIndex, lineItem)
            notifyItemChanged(filteredIndex)
        }
    }

    inner class SectionViewHolder(private val binding: ItemInspectionformSectionBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.naCB.setOnClickListener {
                val startPosition = bindingAdapterPosition
                val isChecked = binding.naCB.isChecked
                val item = filteredList.get(bindingAdapterPosition)
                item.updateNa(isChecked)
                completeList.forEach {
                    if (it.fetchSectionId().equals(item.fetchSectionId())) {
                        it.updateNa(isChecked)
                    }
                }
                var count = 1
                filteredList.forEach {
                    if (it.fetchSectionId().equals(item.fetchSectionId())) {
                        it.updateNa(isChecked)
                        count++
                    }
                }
                notifyItemRangeChanged(startPosition, count)
            }
        }

        fun bindItem(attributesItem: SectionsAttributesItem) {
            binding.headerTV.text = attributesItem.name
            binding.naCB.isEnabled = !activeStatus.contains("pending")
            if (attributesItem.name!!.equals("Customer Contact")) {
                binding.headerTV.visibility = View.GONE
                binding.naCB.visibility = View.GONE
                binding.naLabel.visibility = View.GONE
                binding.naLayout.visibility = View.GONE
            } else {
                binding.headerTV.visibility = View.VISIBLE
                binding.naCB.visibility = View.VISIBLE
                binding.naLabel.visibility = View.VISIBLE
                binding.naLayout.visibility = View.VISIBLE
                binding.naCB.isChecked = attributesItem.nA ?: false
                if (attributesItem.name!!.contains("Critical Three Items")) {
                    binding.headerCriticalTV.visibility = View.VISIBLE
                    binding.headerCriticalTV.text = attributesItem.name
                    binding.naLayout.visibility = View.GONE
                    binding.headerTV.visibility = View.GONE
                }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @ExperimentalCoroutinesApi
    inner class LineViewHolder(val binding: ItemInspectionformLineBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.createQuoteButton.setOnClickListener {
                createQuoteClicked?.invoke(filteredList.get(bindingAdapterPosition) as LineItemAttribute)
            }
            binding.createTicketButton.setOnClickListener {
                createTicketClicked?.invoke(filteredList.get(bindingAdapterPosition) as LineItemAttribute)
            }

            if (activeStatus.contains("pending")){
                binding.ratingSpinner.isClickable =false
                binding.ratingSpinner.isEnabled=false
                binding.txtAttachment.isEnabled =false
                binding.commentET.isFocusable = false
                binding.commentET.isCursorVisible = false
                binding.commentET.isFocusableInTouchMode = false
                binding.naCB.isEnabled =false
                binding.questionTV.isEnabled =false
                binding.createQuoteButton.isClickable =false
                binding.createTicketButton.isClickable =false
            }

            //Condition for Customer Feedback
            binding.commentET.textChanges().debounce(500).onEach { comment ->
                val position = bindingAdapterPosition
                if (position > -1 && position < filteredList.size) {
                    val lineItem = filteredList.get(position) as LineItemAttribute
                    lineItem.comment = comment?.toString()

                    run loop@{
                        completeList.forEach {
                            if (filteredList.get(position).fetchCalculatedId()
                                    .equals(it.fetchCalculatedId()) && it is LineItemAttribute
                            ) {
                                it.comment = comment?.toString()
                                return@loop
                            }
                        }
                    }
                    if (lineItem.name?.contains("Customer Contact") ?: false) {
                        customerFeedback?.invoke()
                    } else {
                        notifyItemChanged(position, COMMENT_FORM_VALID)
                    }
                }
            }.launchIn(lifecycleScope)

            binding.commentET.setOnFocusChangeListener { view, hasFocus ->
                if (!hasFocus) {
                    val imm = view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(view.windowToken, 0)
                }
            }

            binding.root.setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    val touchX = event.x.toInt()
                    val touchY = event.y.toInt()

                    val editTextBounds = Rect()
                    binding.commentET.getHitRect(editTextBounds)

                    if (!editTextBounds.contains(touchX, touchY)) {
                        binding.commentET.clearFocus()
                        val imm = v.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                        imm.hideSoftInputFromWindow(binding.commentET.windowToken, 0)
                    }
                }
                false
            }

            binding.ratingSpinner.setOnTouchListener(object : View.OnTouchListener {
                override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                    when (event?.action) {
                        MotionEvent.ACTION_DOWN -> {
                            if (activeStatus.contains("pending")) {
                                binding.commentET.clearFocus()
                                binding.commentET.isFocusable = false
                                binding.commentET.isCursorVisible = false
                                binding.commentET.isFocusableInTouchMode = false
                                binding.ratingSpinner.isEnabled = false
                                binding.ratingSpinner.isClickable = false
                            } else {
                                if (!binding.commentET.hasFocus()) {
                                    binding.commentET.isFocusable = true
                                    binding.commentET.isCursorVisible = true
                                    binding.commentET.isFocusableInTouchMode = true
                                }
                                binding.ratingSpinner.isEnabled = true
                                binding.ratingSpinner.isClickable = true
                            }
                        }
                    }
                    return v?.onTouchEvent(event) ?: true
                }
            })

            binding.customerCB.setOnClickListener {
                val isChecked = binding.customerCB.isChecked
                val item = filteredList.get(bindingAdapterPosition)
                if (item is LineItemAttribute) {
                    item.customerRepAvailable = isChecked
                    if (isChecked) {
                        item.comment = null
                        binding.commentET.clearFocus()
                        binding.commentET.isFocusable = false
                        binding.commentET.isCursorVisible = false
                        binding.commentET.isFocusableInTouchMode = false
                    } else {
                        // Enable but don't force focus
                        binding.commentET.isFocusable = true
                        binding.commentET.isCursorVisible = true
                        binding.commentET.isFocusableInTouchMode = true
                    }

                    run loop@{
                        completeList.forEach {
                            if (it.fetchCalculatedId()
                                    .equals(item.fetchCalculatedId())
                            ) {
                                (it as LineItemAttribute).customerRepAvailable = isChecked
                                if (isChecked) {
                                    it.comment = null
                                }
                                return@loop
                            }
                        }
                    }
                    notifyItemChanged(bindingAdapterPosition)
                }
            }

            binding.naCB.setOnClickListener {
                val isChecked = binding.naCB.isChecked
                val items = filteredList.get(bindingAdapterPosition)

                if (isChecked) {
                    binding.commentET.clearFocus()
                    binding.commentET.isFocusable = false
                    binding.commentET.isCursorVisible = false
                    binding.commentET.isFocusableInTouchMode = false
                    binding.commentET.isEnabled = false
                } else if (!activeStatus.contains("pending")) {
                    binding.commentET.isFocusable = true
                    binding.commentET.isCursorVisible = true
                    binding.commentET.isFocusableInTouchMode = true
                    binding.commentET.isEnabled = true
                } else {
                    binding.commentET.clearFocus()
                    binding.commentET.isFocusable = false
                    binding.commentET.isCursorVisible = false
                    binding.commentET.isFocusableInTouchMode = false
                    binding.commentET.isEnabled = false
                }

                if (items is LineItemAttribute && isChecked) {
                    items.comment = null
                    items.ratingOptionId = null
                    items.ratingOption = null
                    items.ratingOptionName = null
                    binding.commentET.setText("")
                }

                if (::ratingOptionsAdapter.isInitialized) {
                    if (items is LineItemAttribute && !isChecked) {
                        for (i in items.ratingType?.ratingOptionsAttributes?.indices!!) {
                            if (items.ratingType?.ratingOptionsAttributes?.get(i)?.jsonMemberDefault
                                    ?: false
                            ) {
                                val getDefaultId =
                                    items.ratingType?.ratingOptionsAttributes?.get(i)?.id
                                defaultItemId = getDefaultId ?: ""
                                checkDefaultItem = true
                            }
                        }
                    }
                }

                val item = filteredList.get(bindingAdapterPosition)
                item.updateNa(isChecked)

                if (isChecked) {
                    binding.commentET.clearFocus()
                }

                notifyItemChanged(bindingAdapterPosition)
                var sectionHeaderPosition = -1

                run loop2@{
                    filteredList.forEachIndexed { pos, filteredItem ->
                        if (!isChecked && filteredItem.isSection() && filteredItem.fetchSectionId()
                                .equals(item.fetchSectionId())
                        ) {
                            filteredItem.updateNa(isChecked)
                            sectionHeaderPosition = pos
                            return@loop2
                        }
                    }
                }

                var allChecked = true
                if (isChecked) {
                    run loop3@{
                        filteredList.forEach {
                            if (!it.isSection() && it.fetchSectionId()
                                    .equals(item.fetchSectionId()) && it is LineItemAttribute
                            ) {
                                if (!(it.nA ?: false)) {
                                    allChecked = false
                                    return@loop3
                                }
                            }
                        }
                    }
                }

                run loop3@{
                    completeList.forEach {
                        if (it.isSection() && it.fetchSectionId()
                                .equals(item.fetchSectionId())
                        ) {
                            if (!isChecked)
                                it.updateNa(false)
                            else if (allChecked)
                                it.updateNa(true)
                        }
                        if (it.fetchCalculatedId().equals(item.fetchSectionId())) {
                            it.updateNa(isChecked)
                            // Clear data when N/A is selected
                            if (isChecked && it is LineItemAttribute) {
                                it.comment = null
                                it.ratingOptionId = null
                                it.ratingOption = null
                                it.ratingOptionName = null
                            }
                            return@loop3
                        }
                    }
                }

                if (sectionHeaderPosition > -1) {
                    notifyItemChanged(sectionHeaderPosition)
                }
            }

            binding.ratingSpinner.setOnItemSelectedListener(object :
                AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (binding.ratingSpinner.getTag() != null && binding.ratingSpinner.getTag() is RatingOptionAdapter) {
                        val ratingOption = (binding.ratingSpinner.getTag() as RatingOptionAdapter).getItemAtPosition(position)

                        if (!filteredList.get(bindingAdapterPosition).isNa()) {
                            val item = filteredList.get(bindingAdapterPosition) as LineItemAttribute
                            item.ratingOptionId = ratingOption?.id
                            item.ratingOption = ratingOption
                            item.ratingOptionName = ratingOption?.name

                            // Update complete list
                            val completeListItem = completeList.find {
                                it.fetchCalculatedId().equals(filteredList.get(bindingAdapterPosition).fetchCalculatedId())
                            }
                            completeListItem?.let {
                                val lineItem = (it as LineItemAttribute)
                                lineItem.ratingOptionId = ratingOption?.id
                                lineItem.ratingOption = ratingOption
                                lineItem.ratingOptionName = ratingOption?.name
                            }

                            notifyItemChanged(bindingAdapterPosition, COMMENT_FORM_VALID)
                        }
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            })

            //Attachments
            binding.txtAttachment.setOnClickListener {
                if(activeStatus.contains("pending")) {
                    binding.commentET.clearFocus()
                    binding.commentET.isFocusable = false
                    binding.commentET.isCursorVisible = false
                    binding.commentET.isFocusableInTouchMode = false
                }
                else{
                    binding.commentET.isFocusable = true
                    binding.commentET.isCursorVisible = true
                    binding.commentET.isFocusableInTouchMode = true
                    addAttachmentClicked?.invoke(filteredList.get(bindingAdapterPosition) as LineItemAttribute)
                }
            }
        }

        fun clearFocus() {
            binding.commentET.clearFocus()
        }

        fun bindItem(lineItemAttribute: LineItemAttribute, viewHolder: RecyclerView.ViewHolder) {
            // Set visibility based on rating type
            when (lineItemAttribute.ratingType?.category) {
                "boolean" -> {
                    binding.createQuoteButton.visibility = View.GONE
                    binding.createTicketButton.visibility = View.GONE
                    // For boolean types, show comment field only if deficient and has selection
                    if (lineItemAttribute.isDeficient()) {
                        binding.commentET.visibility = View.VISIBLE
                        binding.commentET.hint = "Explain why this failed"
                    } else {
                        binding.commentET.visibility = View.GONE
                    }
                }
                "photo" -> {
                    binding.createQuoteButton.visibility = View.GONE
                    binding.createTicketButton.visibility = View.GONE
                    binding.commentET.visibility = View.GONE
                }
                else -> {
                    binding.createQuoteButton.visibility = View.VISIBLE
                    binding.createTicketButton.visibility = View.VISIBLE
                    binding.commentET.visibility = View.VISIBLE
                }
            }

            if (hideLineItem) {
                if (viewHolder.absoluteAdapterPosition == adapterPositon) {
                    binding.lineItemCard.visibility = View.GONE
                    val params: ViewGroup.LayoutParams =
                        binding.lineItemCard.getLayoutParams()
                    params.height = 0
                    binding.lineItemCard.setLayoutParams(params)
                } else
                    binding.lineItemCard.visibility = View.VISIBLE
            }

            if (lineItemAttribute.ratingType?.category?.equals("text") ?: false && lineItemAttribute.ratingType?.name?.equals(
                    "Name"
                ) ?: false
            ) {
                binding.naCB.isChecked = lineItemAttribute.customerRepAvailable ?: false
            }

            binding.questionTV.text = lineItemAttribute.name

            binding.questionTV.changeListener = object : ReadMoreTextView.ChangeListener {
                @RequiresApi(Build.VERSION_CODES.M)
                override fun onStateChange(state: ReadMoreTextView.State) {
                    if (binding.questionTV.isExpanded) {
                        val color = itemView.context.getColor(R.color.primary)
                        val questionText = SpannableStringBuilder()
                            .append(binding.questionTV.text.toString())
                            .color(color) { append("${" ...Less"}") }
                        binding.questionTV.setText(questionText)
                    }
                }
            }

            binding.naCB.isChecked = lineItemAttribute.nA ?: false

            if (lineItemAttribute.isCustomerContact()) {
                setupCustomerContactItem(lineItemAttribute)
            } else {
                setupRegularItem(lineItemAttribute)
            }

            // Set up create quote/ticket button states
            if (PegDeskApp.getRole(itemView.context) == UserRole.requestor) {
                binding.createQuoteButton.visibility = View.GONE
            }

            if (lineItemAttribute.quoteCreatedForInspection ?: false) {
                binding.createQuoteButton.isEnabled = false
                binding.createQuoteButton.text = "Quote Created"
            } else {
                binding.createQuoteButton.isEnabled = true
                binding.createQuoteButton.text = "Create Quote"
            }

            if (lineItemAttribute.ticketCreatedForInspection ?: false) {
                binding.createTicketButton.isEnabled = false
                binding.createTicketButton.text = "Ticket Created"
            } else {
                binding.createTicketButton.isEnabled = true
                binding.createTicketButton.text = "Create Ticket"
            }
        }

        private fun setupCustomerContactItem(lineItemAttribute: LineItemAttribute) {
            binding.commentInvalidTV.visibility = View.GONE
            binding.photoAttachInvalidTV.visibility = View.GONE
            binding.commentET.hint = "Enter Customer Name Only."
            binding.commentET.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(50))
            binding.attachmentsRV.visibility = View.GONE
            binding.createQuoteButton.visibility = View.GONE
            binding.createTicketButton.visibility = View.GONE
            binding.naCB.visibility = View.GONE
            binding.nALabel.visibility = View.GONE
            binding.customerRepTxt.visibility = View.VISIBLE
            customerContactCout++
            if (customerContactCout == 1) {
                customerContactCount?.invoke(customerContactCout, absoluteAdapterPosition)
            }
            binding.customerCB.visibility = View.VISIBLE
            binding.pinImg.visibility = View.GONE
            binding.txtAttachment.visibility = View.GONE

            binding.customerCB.isChecked = lineItemAttribute.customerRepAvailable ?: false

            if (binding.customerCB.isChecked) {
                binding.commentET.setText("")
                binding.commentET.clearFocus()
                binding.commentET.isFocusable = false
                binding.commentET.isCursorVisible = false
                binding.commentET.isFocusableInTouchMode = false
            } else {
                binding.commentET.setText(lineItemAttribute.comment)
                binding.commentET.isFocusable = true
                binding.commentET.isCursorVisible = true
                binding.commentET.isFocusableInTouchMode = true
            }
            binding.ratingSpinner.visibility = View.GONE
        }

        private fun LineItemAttribute.requiresRatingSelection(): Boolean {
            return when (ratingType?.category) {
                "boolean" -> true
                "percentage" -> true
                "photo" -> false
                "text" -> false
                else -> !ratingType?.ratingOptionsAttributes.isNullOrEmpty()
            }
        }

        // Add this method to check if rating is selected
        private fun LineItemAttribute.hasValidRatingSelection(): Boolean {
            return ratingOptionId != null && ratingOption != null
        }

        private fun shouldShowRatingError(lineItem: LineItemAttribute): Boolean {
            if (!lineItem.requiresRatingSelection()) {
                return false
            }

            return !lineItem.hasValidRatingSelection()
        }

        private fun setupRegularItem(lineItemAttribute: LineItemAttribute) {
            binding.commentET.hint = "Type Your Comment"
            binding.commentET.isEnabled = true
            binding.commentET.setText(lineItemAttribute.comment)
            binding.naCB.visibility = View.VISIBLE
            binding.nALabel.visibility = View.VISIBLE
            binding.customerRepTxt.visibility = View.GONE
            binding.customerCB.visibility = View.GONE

            // Set up critical item positions
            when (lineItemAttribute.name) {
                "Entrance" -> {
                    criticalEntrancePos?.invoke(absoluteAdapterPosition)
                    binding.nALabel.visibility = View.GONE
                    binding.naCB.visibility = View.GONE
                }
                "A Restroom" -> {
                    criticalRestRoom?.invoke(absoluteAdapterPosition)
                    binding.nALabel.visibility = View.GONE
                    binding.naCB.visibility = View.GONE
                }
                else -> {
                    if (lineItemAttribute.name?.contains("A Janitor") == true) {
                        criticalJanitorCloset?.invoke(absoluteAdapterPosition)
                        binding.nALabel.visibility = View.GONE
                        binding.naCB.visibility = View.GONE
                    }
                }
            }

            setupRatingSpinner(lineItemAttribute)

            if (lineItemAttribute.nA ?: false) {
                setupNAState(lineItemAttribute)
            } else {
                setupActiveState(lineItemAttribute)
            }

            bindAttachments(lineItemAttribute)
        }

        private fun setupRatingSpinner(lineItemAttribute: LineItemAttribute) {
            val ratingOptionItems = lineItemAttribute.ratingType?.ratingOptionsAttributes
            var showSpinner = true

            // Check if this is a "General" rating option
            var ratingPosition: Int = -99
            ratingOptionItems?.forEachIndexed { i, option ->
                if (option.name?.contains("General") == true) {
                    PegLog.d(TAG, "${absoluteAdapterPosition}")
                    ratingPosition = absoluteAdapterPosition
                }
            }

//            // ✅ FIX: For percentage fields with no rating options, mark as invalid and hide completely
//            if (lineItemAttribute.ratingType?.category == "percentage" && ratingOptionItems.isNullOrEmpty()) {
//                showSpinner = false
//                // ✅ ADD: Hide the entire line item for percentage fields with no options
//                binding.lineItemCard.visibility = View.GONE
//                val params: ViewGroup.LayoutParams = binding.lineItemCard.layoutParams
//                params.height = 0
//                binding.lineItemCard.layoutParams = params
//                return // Exit early - don't process this invalid field further
//            }

            if ((ratingOptionItems.isNullOrEmpty() || ratingOptionItems.size == 1) && ratingPosition != absoluteAdapterPosition) {
                showSpinner = false
            }

            if (showSpinner && !ratingOptionItems.isNullOrEmpty()) {
                binding.ratingSpinner.visibility = View.VISIBLE
                if (binding.ratingSpinner.getTag() != null && binding.ratingSpinner.getTag() is RatingOptionAdapter) {
                    ratingOptionsAdapter = binding.ratingSpinner.getTag() as RatingOptionAdapter
                } else {
                    ratingOptionsAdapter = RatingOptionAdapter(
                        binding.ratingSpinner.context,
                        ratingOptionItems,
                        formName,
                        checkMandatory,
                        binding.naCB.isChecked
                    )
                    binding.ratingSpinner.setTag(ratingOptionsAdapter)
                }
                binding.ratingSpinner.adapter = ratingOptionsAdapter

                when {
                    lineItemAttribute.ratingOptionId != null -> {
                        val position = ratingOptionsAdapter.getItemPositionWithID(lineItemAttribute.ratingOptionId!!)
                        binding.ratingSpinner.setSelection(position)
                    }
                    lineItemAttribute.defaultRatingItem != null -> {
                        val position = ratingOptionsAdapter.getItemPositionWithID(
                            lineItemAttribute.defaultRatingItem?.id ?: "-99"
                        )
                        binding.ratingSpinner.setSelection(position)
                    }
                    else -> {
                        binding.ratingSpinner.setSelection(0)
                    }
                }
            } else {
                binding.ratingSpinner.visibility = View.GONE
            }
        }

        private fun setupNAState(lineItemAttribute: LineItemAttribute) {
            binding.createQuoteButton.visibility = View.GONE
            binding.createTicketButton.visibility = View.GONE
            binding.txtAttachment.visibility = View.GONE
            binding.pinImg.visibility = View.GONE
            binding.ratingSpinner.isEnabled = false

            if (::ratingOptionsAdapter.isInitialized) {
                val position = binding.ratingSpinner.selectedItemPosition
                val ratingOptionItems = lineItemAttribute.ratingType?.ratingOptionsAttributes
                if (position < ratingOptionItems?.size ?: 0)
                    ratingOptionsAdapter.setItemToHide(position)
                ratingOptionsAdapter.setIsNa(binding.naCB.isChecked)
            }

            binding.commentET.clearFocus()
            binding.commentET.isEnabled = false
            binding.commentET.isFocusable = false
            binding.commentET.isCursorVisible = false
            binding.commentET.isFocusableInTouchMode = false
            binding.commentET.setText("")
            binding.commentET.hint = ""
            binding.commentInvalidTV.visibility = View.GONE
            binding.photoAttachInvalidTV.visibility = View.GONE
            binding.ratingInvalidTV.visibility = View.GONE // Add this line
            binding.ratingSpinner.setSelection(0)
            binding.ratingSpinner.background = null
        }

        private fun setupActiveState(lineItemAttribute: LineItemAttribute) {
            binding.commentET.hint = "Type Your Comment"
            binding.txtAttachment.visibility = View.VISIBLE
            binding.pinImg.visibility = View.VISIBLE

            if (::ratingOptionsAdapter.isInitialized)
                ratingOptionsAdapter.setItemToHide(-10) // avoid hiding when Na is unchecked

            if (checkDefaultItem) {
                binding.ratingSpinner.setSelection(
                    ratingOptionsAdapter.getItemPositionWithID(defaultItemId)
                )
            }

            binding.ratingSpinner.isEnabled = true
            binding.commentET.isEnabled = true

            if (checkMandatory && ::ratingOptionsAdapter.isInitialized &&
                ratingOptionsAdapter.initialSelection(true).height == 0) {
                binding.ratingSpinner.background =
                    itemView.context.getDrawable(R.drawable.card_dash_line_murron)
            }

            validateAndShowErrors(lineItemAttribute)
        }

        internal fun bindAttachments(lineItemAttribute: LineItemAttribute) {
            PegLog.d(TAG, "Bind AttachmentJune 26, 2025s Invoked-->")
            var list = map.get(lineItemAttribute.id)

            if (list == null) {
                list = arrayListOf()
                lineItemAttribute.attachmentsAttributes?.let {
                    list.addAll(it.map { UriAttachmentPojo(null, it, null) })
                }
                map.put(lineItemAttribute.id!!, list)
            }

            val hasAttachments = list.isNotEmpty()

            lineItemAttribute.updateAttachement(hasAttachments)

            updateAttachmentState(lineItemAttribute, hasAttachments)

            if (hasAttachments) {
                setupAttachmentRecyclerView(lineItemAttribute, list)
                binding.attachmentsRV.visibility = View.VISIBLE

                binding.photoAttachInvalidTV.visibility = View.GONE
            } else {
                binding.attachmentsRV.visibility = View.GONE
            }

            validateAndShowErrors(lineItemAttribute)
        }

        private fun setupAttachmentRecyclerView(lineItemAttribute: LineItemAttribute, list: ArrayList<UriAttachmentPojo>) {
            val uriAttachmentAdapter: UriAttachmentImageAdapter
            if (binding.attachmentsRV.getTag() != null && binding.attachmentsRV.getTag() is UriAttachmentImageAdapter) {
                uriAttachmentAdapter = binding.attachmentsRV.getTag() as UriAttachmentImageAdapter
            } else {
                uriAttachmentAdapter = UriAttachmentImageAdapter(true, list)
                PegLog.d(TAG, "ImageList $list")
                uriAttachmentAdapter.inspectionActiveStatus(activeStatus)
            }

            uriAttachmentAdapter.itemRemoved = { uri, pos ->
                binding.commentET.requestFocus()
                binding.commentET.isFocusable = true
                binding.commentET.isCursorVisible = true
                binding.commentET.isFocusableInTouchMode = true

                val lineItem = filteredList.get(bindingAdapterPosition) as LineItemAttribute
                deleteAttachmentItem?.invoke(lineItem.id!!, uri)

                val currentList = map[lineItem.id]
                val hasRemainingAttachments = !currentList.isNullOrEmpty()

                if (!hasRemainingAttachments && lineItemAttribute.nA != true) {
                    updateAttachmentState(lineItemAttribute, false)
                    lineItemAttribute.updateAttachement(false)

                    completeList.find { it.fetchCalculatedId() == lineItemAttribute.fetchCalculatedId() }?.let {
                        if (it is LineItemAttribute) {
                            it.updateAttachement(false)
                        }
                    }

                    binding.photoAttachInvalidTV.text = itemView.context.getString(R.string.attachment_error)
                    binding.photoAttachInvalidTV.visibility = View.VISIBLE
                    binding.attachmentsRV.visibility = View.GONE

                    Log.d("AttachCheck", "All attachments removed for ${lineItemAttribute.name}")
                } else if (hasRemainingAttachments) {
                    // Still has attachments, hide error
                    binding.photoAttachInvalidTV.visibility = View.GONE
                }

                validateAndShowErrors(lineItemAttribute)
            }

            binding.attachmentsRV.adapter = uriAttachmentAdapter
            binding.attachmentsRV.setTag(uriAttachmentAdapter)

            binding.attachmentsRV.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
                override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                    if (e.action == MotionEvent.ACTION_MOVE) {
                        attachmentPositionMovedPos?.invoke(absoluteAdapterPosition)
                        binding.commentET.requestFocus()
                        binding.commentET.isFocusable = true
                        binding.commentET.isCursorVisible = true
                        binding.commentET.isFocusableInTouchMode = true
                    }
                    return false
                }
                override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}
                override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
            })
        }

        internal fun validateAndShowErrors(lineItemAttribute: LineItemAttribute) {
            if (lineItemAttribute.nA == true) {
                binding.commentInvalidTV.visibility = View.GONE
                binding.photoAttachInvalidTV.visibility = View.GONE
                binding.ratingInvalidTV.visibility = View.GONE
                return
            }

            val commentError = shouldShowCommentError(lineItemAttribute)
            val attachmentError = shouldShowAttachmentError(lineItemAttribute)
            val ratingError = shouldShowRatingError(lineItemAttribute) // Add this line

            binding.commentInvalidTV.visibility = if (commentError) View.VISIBLE else View.GONE
            binding.photoAttachInvalidTV.visibility = if (attachmentError) View.VISIBLE else View.GONE
            binding.ratingInvalidTV.visibility = if (ratingError) View.VISIBLE else View.GONE // Add this line

            if (attachmentError) {
                binding.photoAttachInvalidTV.text = itemView.context.getString(R.string.attachment_error)
            }
        }

        private fun shouldShowCommentError(lineItem: LineItemAttribute): Boolean {
            return when (lineItem.ratingType?.category) {
                "boolean", "text", "photo" -> false

                "percentage" -> {
                    val requiresComment = lineItem.ratingOption?.let { option ->
                        val optionName = option.name?.lowercase() ?: ""
                        optionName.contains("significantly below") ||
                                optionName.contains("unacceptable") ||
                                option.deficient ?: false
                    } ?: false

                    requiresComment && lineItem.comment.isNullOrBlank()
                }

                else -> lineItem.isDeficient() && lineItem.comment.isNullOrBlank()
            }
        }


        private fun shouldShowAttachmentError(lineItem: LineItemAttribute): Boolean {
            val hasAttachments = lineItem.hasValidAttachments()
            return when {
                lineItem.ratingType?.category == "boolean" -> !hasAttachments
                lineItem.ratingType?.category == "photo" -> !hasAttachments
                lineItem.ratingType?.category == "text" -> false

                lineItem.isCriticalItem() -> !hasAttachments

                lineItem.ratingType?.category == "percentage" -> {
                    val requiresAttachment = lineItem.ratingOption?.let { option ->
                        val optionName = option.name?.lowercase() ?: ""
                        optionName.contains("significantly below") ||
                                optionName.contains("unacceptable") ||
                                option.deficient ?: false
                    } ?: false

                    requiresAttachment && !hasAttachments
                }

                lineItem.isGeneralRating() -> !hasAttachments
                lineItem.isDeficient() -> !hasAttachments
                else -> false
            }
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (!payloads.isNullOrEmpty()) {
            payloads.forEach {
                if (holder is LineViewHolder) {
                    if (it is String && it.equals(COMMENT_FORM_VALID)) {
                        holder.validateAndShowErrors(filteredList.get(position) as LineItemAttribute)
                    } else if (it is String && it.equals(ATTACHMENTS_UPLOADED)) {
                        holder.bindAttachments(filteredList.get(position) as LineItemAttribute)
                    } else {
                        super.onBindViewHolder(holder, position, payloads)
                    }
                } else {
                    super.onBindViewHolder(holder, position, payloads)
                }
            }
        } else
            super.onBindViewHolder(holder, position, payloads)
    }

    override fun getFilter(): Filter {
        return SectionLineFilter()
    }

    fun addAttachmentsToItem(pair: Pair<LineItemAttribute, List<UriAttachmentPojo>>) {
        val index = filteredList.indexOf(pair.first)
        if (index > -1) {
            val item = filteredList.get(index) as LineItemAttribute
            val list = arrayListOf<UriAttachmentPojo>()
            list.addAll(pair.second)
            updateMap(item.id!!, list, true)

            item.updateAttachement(true)

            completeList.find { it.fetchCalculatedId() == item.fetchCalculatedId() }?.let {
                if (it is LineItemAttribute) {
                    it.updateAttachement(true)
                }
            }

            notifyItemChanged(index, ATTACHMENTS_UPLOADED)
        }
    }

    inner class SectionLineFilter : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            if (constraint == null || constraint.length == 0) {
                results.count = completeList.size
                results.values = completeList
            } else {
                val sectionItemId = constraint.toString()
                val filteredSection = completeList.filter { it.fetchSectionId().equals(sectionItemId) }
                val restOfItems = completeList.filter { !it.fetchSectionId().equals(sectionItemId) }
                val combinedList = arrayListOf<SectionLineMerger>()
                combinedList.addAll(filteredSection)
                combinedList.addAll(restOfItems)
                results.count = combinedList.size
                results.values = combinedList
            }
            return results
        }

        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            setData(results!!.values as List<SectionsAttributesItem>)
        }
    }
}