package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pegdesk.android.adapters.simple.TAG
import com.pegdesk.android.databinding.AddMoreRecyclerviewCreateDailyKittyBinding
import com.pegdesk.android.model.response.Product
import com.pegdesk.android.onTextChanged
import com.pegdesk.android.repository.com.pegdesk.android.adapters.simple.DailyKitAdapter.*
import com.pegdesk.android.repository.com.pegdesk.android.model.retrofit.inner.DailyKittyItem
import com.pegdesk.android.utils.PegLog

class DailyKitAdapter(
    val ctx: Context,
    var createDailyKitItems: ArrayList<DailyKittyItem>,
    var specialistList: ArrayList<String>,
    var productList: ArrayList<Product>

) : RecyclerView.Adapter<DailyKitViewHolder>() {
    var lastPos:Int?=0
    var itemsAdapter: SimpleItemsAdapter? = null
    var specialistAdapter: SpecialistAdapter? = null
    var count: Int? = 0
    var onDeleteClicked: ((Int) -> (Unit))? = null
    var newItemAdded: Boolean = false

    private var specalistName: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyKitViewHolder {
        val binding = AddMoreRecyclerviewCreateDailyKittyBinding.inflate(LayoutInflater.from(ctx), parent, false)
        return DailyKitViewHolder(binding)
    }

    override fun getItemCount(): Int {
        PegLog.d(TAG, "DailyKitItemSize " + createDailyKitItems.size)
        return createDailyKitItems.size
    }

    override fun onBindViewHolder(holder: DailyKitViewHolder, position: Int) {
        holder.bindItem(position)
    }

    fun updateSpecialist(list: ArrayList<String>) {
        specialistList.clear()
        specialistList = list
        notifyDataSetChanged()
    }

    fun updateProductList(list: ArrayList<Product>) {
        productList = list
        notifyDataSetChanged()
    }

    fun updateDailyKitItems(list: ArrayList<DailyKittyItem>,lastPosition:Int) {
        val startPos =list.indexOf(list.first())
        createDailyKitItems = list
        this.lastPos =lastPosition
        this.newItemAdded = true
        PegLog.d(TAG, "UpdateDailyKitItem " + createDailyKitItems.size)
        notifyItemInserted(lastPosition)
    }

    fun updateSpecialistAfterDeletion() {
        if (createDailyKitItems.isNotEmpty()) {
            val lastItem = createDailyKitItems.lastOrNull()
            val lastSpecialist = lastItem?.section?.specialist
            if (!lastSpecialist.isNullOrEmpty()) {
                specalistName = lastSpecialist
                PegLog.d(TAG, "Updated specialist after deletion: $specalistName")
            } else {
                val itemWithSpecialist = createDailyKitItems.findLast {
                    !it.section.specialist.isNullOrEmpty()
                }
                specalistName = itemWithSpecialist?.section?.specialist
                PegLog.d(TAG, "Updated specialist from available items: $specalistName")
            }
        } else {
            specalistName = null
            PegLog.d(TAG, "No items remaining, reset specialist")
        }
    }

    inner class DailyKitViewHolder(private val binding: AddMoreRecyclerviewCreateDailyKittyBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bindItem(position: Int) {

            try {
                binding.etSpecialist.setOnItemClickListener { parent, view, specialistPosition, id ->
                    try {
                        val selectedSpecialist = specialistAdapter?.getItemAt(specialistPosition)
                        if (selectedSpecialist != null) {
                            specalistName = selectedSpecialist
                            PegLog.d(TAG, "Updated Specialist: $specalistName")
                            PegLog.d(TAG,"After updating specialist "+createDailyKitItems.size)

                            val targetIndex = if (position >= createDailyKitItems.size) position - 1 else position
                            if (targetIndex >= 0 && targetIndex < createDailyKitItems.size) {
                                createDailyKitItems[targetIndex].section.specialist = selectedSpecialist
                            } else {
                                PegLog.e(TAG, "Invalid targetIndex: $targetIndex, createDailyKitItems size: ${createDailyKitItems.size}")
                            }
                        }
                    } catch (e: Exception) {
                        PegLog.e(TAG, "Error in specialist selection: ${e.message}")
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            PegLog.d(TAG, "BindItemPos $position" + "DailyKittyItem" + createDailyKitItems.size)

            if (position > 0) {
                binding.deleteKitty.visibility = View.VISIBLE
                binding.deleteKitty.setOnClickListener {
                    onDeleteClicked?.invoke(position)
                    newItemAdded = false
                }
            } else binding.deleteKitty.visibility = View.GONE

            if (position > 0) {
                if (newItemAdded && absoluteAdapterPosition == lastPos) {
                    binding.etItem.setText("")
                    binding.etSpecialist.setText(specalistName)
                    binding.etQuantity.setText("")

                    val targetIndex = if (position >= createDailyKitItems.size) position - 1 else position
                    val currentSpecialistName = specalistName

                    if (targetIndex >= 0 && targetIndex < createDailyKitItems.size && !currentSpecialistName.isNullOrEmpty()) {
                        createDailyKitItems[targetIndex].section.specialist = currentSpecialistName
                        PegLog.d(TAG, "Auto-filled specialist in data model: $currentSpecialistName for position $targetIndex")
                    }
                }
            }
            // Create adapters once and reuse them
            if (itemsAdapter == null) {
                itemsAdapter = SimpleItemsAdapter(itemView.context, arrayListOf())
            }
            if (specialistAdapter == null) {
                specialistAdapter = SpecialistAdapter(ctx, specialistList)
            }

            itemsAdapter?.updateProductList(productList)
            specialistAdapter?.updateList(specialistList)
            binding.etItem.setAdapter(itemsAdapter)
            binding.etSpecialist.setAdapter(specialistAdapter)

            binding.etItem.setOnClickListener {
                binding.etItem.showDropDown()
                binding.etItem.requestFocus()
                binding.etItem.isFocusable = true
                binding.etItem.isCursorVisible = true
            }

            binding.etItem.onTextChanged {
                itemsAdapter?.filter?.filter(it)
            }

            try {
                binding.etItem.setOnItemClickListener { parent, view, itemPosition, id ->
                    try {
                        val selectedItem = itemsAdapter?.getItemAt(itemPosition)
                        if (selectedItem != null && selectedItem.id > 0) { // FIXED: Check for > 0 instead of != 0
                            PegLog.d(TAG, "Selected Items " + selectedItem.name + " with ID: " + selectedItem.id)

                            val targetIndex = if (position >= createDailyKitItems.size) position - 1 else position
                            if (targetIndex >= 0 && targetIndex < createDailyKitItems.size) {
                                // ADDED: Store product details for better tracking
                                createDailyKitItems[targetIndex].section.item = selectedItem.id
                                createDailyKitItems[targetIndex].section.product.name = selectedItem.name
                                createDailyKitItems[targetIndex].section.product.type = selectedItem.type

                                PegLog.d(TAG, "Item assigned: ID=${selectedItem.id}, Name=${selectedItem.name}")
                            } else {
                                PegLog.e(TAG, "Invalid targetIndex: $targetIndex, createDailyKitItems size: ${createDailyKitItems.size}")
                            }
                        } else {
                            PegLog.w(TAG, "Invalid item selected - ID is 0 or null for position: $itemPosition")
                            // ADDED: Show user feedback for invalid selection
                            // You could add a Toast or Snackbar here to inform user
                        }
                    } catch (e: Exception) {
                        PegLog.e(TAG, "Error in item selection: ${e.message}")
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            binding.etSpecialist.setOnClickListener {
                binding.etSpecialist.showDropDown()
            }

            binding.etSpecialist.onTextChanged {
                specialistAdapter?.filter?.filter(it)
            }

            binding.etQuantity.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(quantity: Editable?) {
                    if (!quantity.toString().isNullOrEmpty()) {
                        try {
                            val targetIndex = if (position >= createDailyKitItems.size) position - 1 else position
                            if (targetIndex >= 0 && targetIndex < createDailyKitItems.size) {
                                createDailyKitItems[targetIndex].section.quantity = quantity.toString()
                            } else {
                                PegLog.e(TAG, "Invalid targetIndex: $targetIndex, createDailyKitItems size: ${createDailyKitItems.size}")
                            }
                        } catch (e: Exception) {
                            PegLog.e(TAG, "Error updating quantity: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            })
        }
    }
}