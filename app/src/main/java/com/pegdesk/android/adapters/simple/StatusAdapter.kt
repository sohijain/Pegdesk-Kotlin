package com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import com.pegdesk.android.R
import com.pegdesk.android.enums.StatusType
import com.pegdesk.android.utils.PegLog

class StatusAdapter(context: Context,
                    private val list: List<StatusType> = StatusType.values().asList()
                        .filter { !it.title.isEmpty() }
) : ArrayAdapter<StatusType>(context, R.layout.item_black_textview, list) {
    var hideItemPos: Int = 0
    var hideAccepted: Int = 0
    var hideResolved: Int = 0
    var hideCancelled: Int = 0
    var hideReadyForPickup: Int = 0
    var hidePicked: Int = 0
    var hideDelivered: Int = 0
    var hideReturned: Int = 0
    var hideCompleted: Int = 0
    var hidePickup: Int = 0
    var hideDeleivered: Int = 0
    var hideOpen: Int = 0
    var hideRejected: Int = 0


    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        /*  if (position == 0) {
            return initialSelection(true);
        }*/
        return getCustomDropView(position, convertView, parent);
    }


    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        /*if (position == 0) {
            return initialSelection(false);
        }*/
        return getCustomView(position, convertView, parent);
    }


    override fun getCount(): Int {
        return super.getCount()
    }

    /*  private fun initialSelection(dropdown:Boolean):View {
        val view =  TextView(getContext());
        view.setText("Select");
        val spacing = getContext().getResources().getDimensionPixelSize(R.dimen.spacing_smaller);
        view.setPadding(0, spacing, 0, spacing);

        if (dropdown) { // Hidden when the dropdown is opened
            view.setHeight(0);
        }


        return view;
    }*/

    private fun getCustomView(pos: Int, convertView: View?, parent: ViewGroup): View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if (convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext())
                .inflate(R.layout.item_primary_textview, parent, false);

        val textView = row.findViewById(R.id.itemTV) as TextView

        val position = pos
        val item = getItem(position)!!;

        textView.text = capitalizeString(item.title)
        return row;
    }

    private fun getCustomDropView(pos: Int, convertView: View?, parent: ViewGroup): View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if (convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext()).inflate(R.layout.item_black_textview, parent, false);

        val textView = row.findViewById(R.id.itemTV) as TextView

        val position = pos
        val item = getItem(position)!!;

        textView.text = capitalizeString(item.title)
        if (hideItemPos == position || hideAccepted == position || hideResolved == position || hideCancelled == position || hideReadyForPickup == position || hidePicked == position || hideDelivered == position || hideReturned == position || hideCompleted == position||hideOpen == position || hidePickup == position || hidePicked == position || hideCompleted == position || hideDeleivered == position || hideReturned == position) {
            textView.visibility = View.GONE
        }

        else
            textView.visibility = View.VISIBLE
        return row;
    }

fun getThisItemPosition(it: String): Int {
    return list.indexOf(StatusType.from(it))
}

fun capitalizeString(str: String): String {
    var retStr = str
    try { // We can face index out of bound exception if the string is null
        retStr = str.substring(0, 1).toUpperCase() + str.substring(1)
    } catch (e: Exception) {
    }
    return retStr
}

fun setItemToHide(pos: Int) {
    this.hideItemPos = pos
}

fun hideResolvedandAccepted(
    resolved: Int,
    accepted: Int,
    cancelled: Int,
    readyforPickup: Int,
    picked: Int,
    delivered: Int,
    returned: Int,
    completed: Int) {
    this.hideAccepted = accepted
    this.hideResolved = resolved
    this.hideCancelled = cancelled
    this.hideReadyForPickup = readyforPickup
    this.hidePicked = picked
    this.hideDelivered = delivered
    this.hideReturned = returned
    this.hideCompleted = completed

}

    fun hideResolvedandAccepted1(
        resolved: Int,
        accepted: Int,
        cancelled: Int,
        readyforPickup: Int,
        picked: Int,
        delivered: Int,
        returned: Int,
        completed: Int,
        rejected: Int
    ) {
        this.hideAccepted = accepted
        this.hideResolved = resolved
        this.hideCancelled = cancelled
        this.hideReadyForPickup = readyforPickup
        this.hidePicked = picked
        this.hideDelivered = delivered
        this.hideReturned = returned
        this.hideCompleted = completed
        this.hideRejected = rejected

    }
fun hideandshowPickupDeliveredStatus(
    open: Int,
    pickup: Int,
    picked: Int,
    delivered: Int,
    returned: Int,
    completed: Int
) {
    this.hideOpen = open
    this.hidePickup = pickup
    this.hidePicked = picked
    this.hideDeleivered = delivered
    this.hideReturned = returned
    this.hideCompleted = completed

}

    fun fullfilment(
        open: Int,
        accepted: Int,
        readyforPickup: Int
    ) {
        this.hideOpen = open
        this.hideAccepted = accepted
        this.hideReadyForPickup = readyforPickup

    }

}