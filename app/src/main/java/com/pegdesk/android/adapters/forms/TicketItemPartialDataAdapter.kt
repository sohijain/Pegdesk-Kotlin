package com.pegdesk.android.repository.com.pegdesk.android.adapters.forms

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.R
import com.pegdesk.android.databinding.AddMoreItemsBulkStorageBinding
import com.pegdesk.android.repository.com.pegdesk.android.model.pojo.TicketItemPartialData
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.ProductsData


class TicketItemPartialDataAdapter(
    val context: Context,
    private val list: ArrayList<TicketItemPartialData>) : RecyclerView.Adapter<TicketItemPartialDataAdapter.ViewHolder>() {

    var onDeleteClicked : ((Int) -> (Unit))? = null
    var onInTimeClicked: ((Int) -> (Unit))? = null
    var onOutTimeClicked: ((Int) -> (Unit))? = null
    private lateinit var autoCompleteAdapter: ArrayAdapter<String>
    private lateinit var packagedAdapter: ArrayAdapter<String>
    private val itemLists: MutableList<ProductsData> = mutableListOf()
    private var availableQuantity = 0
    var selectedItemIds = mutableListOf<Int>()

    private val packagedDummyData =
        arrayOf("Carton", "Case", "Each")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AddMoreItemsBulkStorageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TicketItemPartialDataAdapter.ViewHolder, position: Int) {
        holder.bind(position)
      // holder.onlyUpdateTextViews(position)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
        /*if(payloads.size>0){
            payloads.forEach {
                if(it is String && it == "TIMES"){
                    holder.onlyUpdateTextViews(position)
                }else{
                    super.onBindViewHolder(holder, position, payloads)
                }
            }
        }else {*/
            super.onBindViewHolder(holder, position, payloads)
      //  }
    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun setItemsData(itemList: MutableList<ProductsData>) {
        itemLists.clear()
        itemLists.addAll(itemList)
        val userNames = itemList.map { it.name}
        autoCompleteAdapter.clear()
        autoCompleteAdapter.addAll(userNames)
        autoCompleteAdapter.notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: AddMoreItemsBulkStorageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            autoCompleteAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line)
            packagedAdapter = ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line,packagedDummyData)
            packagedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.packagedSpinner.setAdapter(packagedAdapter)

            val itemNames = itemLists.map { it.name}
            val selectedItemsNames = itemLists.filter { it.id in selectedItemIds }.map { it.name }
// Filter out the selected items from the list of item names
            val filteredItemNames = itemNames.filter { it !in selectedItemsNames }
// Set the filtered item names to the adapter
            autoCompleteAdapter.clear()
            autoCompleteAdapter.addAll(filteredItemNames)

            //  autoCompleteAdapter.clear()
          //  autoCompleteAdapter.addAll(itemNames)
            binding.itemEt.setText("")
            binding.itemDescriptionEt.setText("")
            binding.quantityEt.setText("")
            binding.itemEt.setAdapter(autoCompleteAdapter)
            binding.itemEt.setOnClickListener {
                //val userNames = userlist.map { it.firstName + " " + it.lastName}
                //  autoCompleteAdapter.clear()
                // autoCompleteAdapter.addAll(userNames)
                binding.itemEt.requestFocus()
                binding.itemEt.showDropDown()
            }
            binding.itemEt.setOnItemClickListener { _, _, position1, _ ->
                Log.d("Selection", "Item selected at position $position1")

                // Find the selected user in the original frontline list
                val selectedUser = itemLists.firstOrNull { user ->
                    user.name == autoCompleteAdapter.getItem(position1)
                }

                if (selectedUser != null) {
                    Log.d("Manager User", "ID: ${selectedUser.id}")

                    val userId = selectedUser.id
                    list.get(position).id= userId!!
                    selectedItemIds.add(userId)

                    availableQuantity = selectedUser.item.initial_quantity
                    // Remove or comment out the line below if "manager_name" is not allowed
                    // arrTeamChecklistLog[position].manager_name = "${selectedUser.firstName} ${selectedUser.lastName}"
                    if(availableQuantity==0){
                        binding.quantityLabel.setText(context.getString(R.string.quantity_label)+" (Item not available)")
                        binding.quantityEt.isEnabled= false
                    }
                    else{
                        binding.quantityLabel.setText(context.getString(R.string.quantity_label)+" ("+selectedUser.item.initial_quantity+" Quantity Available)")
                        binding.quantityEt.isEnabled= true
                    }

                } else {
                    Log.e("Selected Details", "Selected index is out of bounds")
                }
            }
            binding.packagedSpinner.setOnItemClickListener { _, _, position1, _ ->
                Log.d("Selection", "Item selected at position $position1")
                val selectedItem = packagedDummyData[position]
                list.get(position).packaged = selectedItem
            }

/*
            itemView.quantityEt.addTextChangedListener {
                if(availableQuantity>it?.toString()?.toInt()!!){
                    itemView.quantityEt.setText(availableQuantity.toString())
                }
                list.get(position).quantity = itemView.quantityEt?.toString()?.toInt()
            }
*/
            setTextWithWatcher(binding.quantityEt) {
                if(it.equals("")){
                    list[position].quantity= null
                }
                else{
                    list[position].quantity= it.toInt()
                }
               // list[position].quantity = itemView.quantityEt.toString().toInt()
            }

/*
            itemView.quantityEt.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    // This method is called to notify you that the text in the EditText is about to change
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // This method is called to notify you that the text in the EditText has changed
                }

                override fun afterTextChanged(s: Editable?) {
                    // This method is called to notify you that the text in the EditText has changed
                    val inputQuantity = s?.toString()?.toIntOrNull() ?: 0

                    // Check if the input quantity is greater than the available quantity
                    if (availableQuantity > inputQuantity) {
                        // If it's greater, set the quantity EditText to the available quantity
                        itemView.quantityEt.setText(availableQuantity.toString())
                    }

                    // Update the quantity in the list at the corresponding position
                }
            })
*/

            binding.itemDescriptionEt.addTextChangedListener{
                list.get(position).description = it?.toString()
            }


            list.get(position).let {
                binding.deleteBulk.visibility = if(it.showDelete ) View.VISIBLE else View.GONE

/*                val adapter = LogbookCheckboxItemAdapter(null, it.lineItemsList,true, object: LogbookCheckboxItemAdapter.OnItemCLick{
                    override fun onCheckboxCheck(
                        teamCheckListData: CreateRestroomLineItemRequestData?,
                        pos: Int,
                        isCheck: Boolean
                    ) {
                    }

                } )

                itemView.rvCheckBoxes.adapter = adapter*/

            }

            binding.deleteBulk.setOnClickListener {
                if(list.get(position).id!=null)
                selectedItemIds.remove(list.get(position).id!!)
                onDeleteClicked?.invoke(position)
            }

          /*  itemView.etInTime.setOnClickListener{
                onInTimeClicked?.invoke(position)
            }
            itemView.etOutTime.setOnClickListener{
                onOutTimeClicked?.invoke(position)

            }*/

        }

/*
        fun onlyUpdateTextViews(position: Int) {
            list.get(position).let {
                if (it.inTime!= null){
                    itemView.etInTime.setText(it.inTime)
                }else{
                    itemView.etInTime.setText(null)
                }

                if(it.outTime != null) {
                    itemView.etOutTime.setText(it.outTime)
                }else{
                    itemView.etOutTime.setText(null)
                }

                itemView.etRestRoomConditionCrowdSafety.setText(it.restroomConditionCrowdSafety)
                itemView.etNextRoom.setText(it.nextRestroom)
                itemView.etInitial.setText(it.inital)
                itemView.etComments.setText(it.comments)
                itemView.etMeasureTaken.setText(it.measureTaken)
                itemView.etRestroomEdit.setText(it.restroom)
                itemView.etDiscrepancies.setText(it.discrepencies)
            }



        }
*/

    }
    private fun setTextWithWatcher(
        editText: EditText,
        afterTextChanged: (String) -> Unit
    ) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val inputQuantity = s?.toString()?.toIntOrNull() ?: 0
                // Check if the input quantity is greater than the available quantity
                if (availableQuantity < inputQuantity) {
                    // If it's greater, set the quantity EditText to the available quantity
                    editText.setText(availableQuantity.toString())
                }
                afterTextChanged(editText.text.toString())
            }

            // ... other methods ...
        })
    }

}