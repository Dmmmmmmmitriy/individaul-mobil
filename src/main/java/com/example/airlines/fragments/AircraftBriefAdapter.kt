package com.example.airlines.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.airlines.R
import com.example.airlines.data.AircraftBrief

// Строка списка: номер + модель + стрелка детализации.
// Долгих нажатий больше нет: тап по строке = доп. информация,
// тап по стрелке = детализация.
class AircraftBriefAdapter(
    private val onTap: (AircraftBrief) -> Unit,
    private val onOpenDetail: (AircraftBrief) -> Unit
) : RecyclerView.Adapter<AircraftBriefAdapter.BriefViewHolder>() {

    private var items: List<AircraftBrief> = emptyList()

    fun submitList(list: List<AircraftBrief>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BriefViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_aircraft, parent, false)
        return BriefViewHolder(view)
    }

    override fun onBindViewHolder(holder: BriefViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class BriefViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNumber: TextView = itemView.findViewById(R.id.tvNumber)
        private val tvModel: TextView = itemView.findViewById(R.id.tvModel)
        private val btnOpen: ImageButton = itemView.findViewById(R.id.btnOpen)

        fun bind(item: AircraftBrief) {
            tvNumber.text = item.tailNumber
            tvModel.text = item.model
            itemView.setOnClickListener { onTap(item) }
            btnOpen.setOnClickListener { onOpenDetail(item) }
        }
    }
}