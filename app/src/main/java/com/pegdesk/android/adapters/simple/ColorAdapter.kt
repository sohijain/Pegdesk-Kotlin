package com.pegdesk.android.repository.com.pegdesk.android.adapters.simple

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.pegdesk.android.R

class ColorAdapter(context: Context, private val items: List<Pair<String, Int>>) :
    ArrayAdapter<Pair<String, Int>>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.dropdown_item_car_wash, parent, false)
        val colorCircle = view.findViewById<View>(R.id.color_circle)
        val colorName = view.findViewById<TextView>(R.id.color_name)

        // Set color and name
        val (name, color) = items[position]
        colorCircle.backgroundTintList = ColorStateList.valueOf(color)
        colorName.text = name

        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return getView(position, convertView, parent)
    }
}