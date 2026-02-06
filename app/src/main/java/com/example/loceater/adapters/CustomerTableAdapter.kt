package com.example.loceater.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loceater.R
import com.example.loceater.models.TableModel

class CustomerTableAdapter(
    private val list: List<TableModel>,
    private val onTableClick: (TableModel) -> Unit
) : RecyclerView.Adapter<CustomerTableAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardTable) // Make sure ID matches XML
        val tvNumber: TextView = view.findViewById(R.id.tvTableNumber)
        val tvSeats: TextView = view.findViewById(R.id.tvSeats)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusBadge)
        val ivImage: ImageView = view.findViewById(R.id.ivTableImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // We reuse the existing item layout 'item_table_card'
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.tvNumber.text = "Table ${item.tableNumber}"
        holder.tvSeats.text = "${item.seats} Seats"

        // Load Image
        if (!item.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context).load(item.imageUrl).into(holder.ivImage)
        }

        // Status Logic
        if (item.isAvailable) {
            holder.tvStatus.text = "Available"
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50")) // Green
            holder.tvStatus.setBackgroundResource(android.R.drawable.editbox_background_normal)

            // Enable Click
            holder.itemView.alpha = 1.0f
            holder.itemView.setOnClickListener { onTableClick(item) }
        } else {
            holder.tvStatus.text = "Reserved"
            holder.tvStatus.setTextColor(Color.parseColor("#F44336")) // Red

            // Disable Click (Dimmed)
            holder.itemView.alpha = 0.6f
            holder.itemView.setOnClickListener {
                // Optional: Show "Already Booked" toast here
            }
        }
    }

    override fun getItemCount() = list.size
}