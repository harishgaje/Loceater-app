package com.example.loceater.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.R
import com.example.loceater.models.RestaurantModel

// ✅ FIX: Added 'onClick' parameter to constructor to match HomeActivity
class RestaurantAdapter(
    private val context: Context,
    private var list: List<RestaurantModel>,
    private val onClick: (RestaurantModel) -> Unit
) : RecyclerView.Adapter<RestaurantAdapter.RestViewHolder>() {

    class RestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvRestName)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvCuisineDist: TextView = itemView.findViewById(R.id.tvCuisineDist)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvSpecial: TextView = itemView.findViewById(R.id.tvSpecial)
        // If you have an ImageView in your XML, add it here:
        // val ivImage: ImageView = itemView.findViewById(R.id.ivRestImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_restaurant, parent, false)
        return RestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RestViewHolder, position: Int) {
        val item = list[position]

        // 1. Bind Data
        holder.tvName.text = item.name
        holder.tvRating.text = "${item.rating} ★"

        // Handle nullable cuisine list safely
        val cuisineText = item.cuisine?.joinToString(", ") ?: "General"
        holder.tvCuisineDist.text = "$cuisineText • ${item.distance ?: "0 km"}"

        // Handle Price Range safely
        val price = item.priceRange
        holder.tvPrice.text = "₹${price?.min ?: 100} - ₹${price?.max ?: 500}"

        holder.tvSpecial.text = "👑 ${item.specialItem ?: "Daily Special"}"

        // 2. Handle Click using the Callback
        // This fixes the error in HomeActivity by letting HomeActivity decide where to go
        holder.itemView.setOnClickListener {
            onClick(item)
        }
    }

    override fun getItemCount() = list.size

    // Helper to refresh list for Search
    fun updateData(newList: List<RestaurantModel>) {
        this.list = newList
        notifyDataSetChanged()
    }
}