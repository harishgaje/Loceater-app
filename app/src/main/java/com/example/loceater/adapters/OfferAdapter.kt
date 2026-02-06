package com.example.loceater.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.R
import com.example.loceater.models.OfferModel

class OfferAdapter(private val offerList: List<OfferModel>) :
    RecyclerView.Adapter<OfferAdapter.OfferViewHolder>() {

    class OfferViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvOfferTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvOfferDesc)
        val tvTag: TextView = itemView.findViewById(R.id.tvPromoTag)
        val cardTag: CardView = itemView.findViewById(R.id.cardPromoTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OfferViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_offer, parent, false)
        return OfferViewHolder(view)
    }

    override fun onBindViewHolder(holder: OfferViewHolder, position: Int) {
        val offer = offerList[position]
        holder.tvTitle.text = offer.title
        holder.tvDesc.text = offer.description
        holder.tvTag.text = offer.tag

        // Change color based on tag
        val color = when (offer.tag) {
            "PROMO" -> "#673AB7" // Deep Purple
            "BOGO" -> "#FF9800"  // Orange
            "HOT" -> "#F44336"   // Red
            else -> "#4CAF50"    // Green
        }
        holder.cardTag.setCardBackgroundColor(Color.parseColor(color))
    }

    override fun getItemCount(): Int = offerList.size
}