package com.techshastri.hvac.ductsizecalculator.ductcalculator.viewpager.unitfragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.techshastri.hvac.ductsizecalculator.R
import kotlinx.android.synthetic.main.fragment_unit_conversion_data.view.*
import kotlinx.android.synthetic.main.items_recyclerview_unit_conversion.view.*


class UnitConversionAdapter(private val unitList: List<Unit>) :
    RecyclerView.Adapter<UnitConversionAdapter.UnitConversionViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UnitConversionAdapter.UnitConversionViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(
            R.layout.items_recyclerview_unit_conversion,
            parent, false
        )
        return UnitConversionViewHolder(itemView)
    }

    override fun getItemCount(): Int = unitList.size

    override fun onBindViewHolder(
        holder: UnitConversionAdapter.UnitConversionViewHolder,
        position: Int
    ) {
       val currentItem = unitList[position]
        holder.unitString.text = currentItem.unitName
        holder.unitValue.text = currentItem.unitValue.toString()
    }

    class UnitConversionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val unitValue = itemView.item_value
        val unitString = itemView.item_unit
    }

}