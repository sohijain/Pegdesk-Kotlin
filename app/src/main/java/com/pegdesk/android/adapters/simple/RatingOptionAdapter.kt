package com.pegdesk.android.adapters.simple

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.pegdesk.android.R
import com.pegdesk.android.model.retrofit.inner.RatingOptionItem




class RatingOptionAdapter(
    context: Context,
    private val list: List<RatingOptionItem>,
    private val formName: String,
    private val checkMantadory: Boolean,
    private var nA: Boolean
) : ArrayAdapter<RatingOptionItem>(context, R.layout.item_black_textview, list) {
    private var hideItemPostion = -10

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        if (position == 0) {
            return initialSelection(true);
        }
        return getCustomView(position, convertView, parent);
    }


    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        if (position == 0||hideItemPostion==position) {

            return initialSelection(false)
        }
        return getCustomView(position, convertView, parent)
    }


    override fun getCount(): Int {
        return super.getCount() + 1  // Adjust for initial selection item
    }
/*
    fun getViewHeight(height: Int): Int {
        return getViewHeight()
    }
*/

    fun initialSelection(dropdown: Boolean): View {
        val view = TextView(getContext());
        view.setText("Select");

        /* val params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
             LinearLayout.LayoutParams.WRAP_CONTENT,
             LinearLayout.LayoutParams.WRAP_CONTENT
         )
         params.setMargins(10, 0, 0, 0)
         view.setLayoutParams(params)*/
/*
        if (formName.contains("COVID") && checkMantadory) {
            view.background = context.getDrawable(R.drawable.card_dash_line_murron)
        }
        else{
            view.background = null
        }
*/



        if (dropdown) { // Hidden when the dropdown is opened
            view.setHeight(0)

        }


        return view;
    }

    fun setItemToHide(itemToHide: Int) {
        this.hideItemPostion = itemToHide

    }
    fun setIsNa(nA: Boolean) {
        this.nA = nA
    }


    private fun getCustomView(pos: Int, convertView: View?, parent: ViewGroup): View {
        // Distinguish "real" spinner items (that can be reused) from initial selection item
        val row = if (convertView != null && !(convertView is TextView))
            convertView else
            LayoutInflater.from(getContext()).inflate(R.layout.item_spinner_textview, parent, false);

        val textView = row.findViewById(R.id.itemTV) as TextView
        val position = pos - 1; // Adjust for initial selection item
            val item: RatingOptionItem = getItem(position)!!
            textView.text = item.name

        return row;
    }

    fun getItemAtPosition(pos: Int): RatingOptionItem? {
        val position = pos - 1
        if (position > -1 && position < list.size)
            return list.get(pos - 1)
        else
            return null
    }

    fun getItemPositionWithID(ratingOptionId: String): Int {
        val positionInList = list.indexOf(RatingOptionItem(ratingOptionId))
        return positionInList + 1
    }


}