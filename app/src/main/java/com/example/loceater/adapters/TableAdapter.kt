package com.example.loceater.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loceater.R
import com.example.loceater.models.TableModel

// ✅ Added 'onClick' listener so you can handle clicks in the Activity
class TableAdapter(
    private val list: List<TableModel>,
    private val onClick: (TableModel) -> Unit
) : RecyclerView.Adapter<TableAdapter.TableViewHolder>() {

    class TableViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: TextView = view.findViewById(R.id.tvTableNumber)
        val tvSeats: TextView = view.findViewById(R.id.tvSeats)
        val tvSpeciality: TextView = view.findViewById(R.id.tvSpeciality)
        // ✅ Matches the ID in the new XML layout
        val tvStatusBadge: TextView = view.findViewById(R.id.tvStatusBadge)
        val ivImage: ImageView = view.findViewById(R.id.ivTableImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        // ✅ Make sure this layout name matches your XML file name
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table_card, parent, false)
        return TableViewHolder(view)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        val item = list[position]

        // 1. Set Basic Info
        holder.tvNumber.text = "Table ${item.tableNumber}"
        holder.tvSeats.text = "${item.seats} Seats"

        // Handle optional speciality text
        if (item.speciality.isNullOrEmpty() || item.speciality == "N/A") {
            holder.tvSpeciality.text = "Standard Table"
        } else {
            holder.tvSpeciality.text = item.speciality
        }

        // 2. Load Image (Separated from Status Logic)
        if (!item.imageUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(item.imageUrl)
                .centerCrop()
                .placeholder(android.R.drawable.ic_menu_gallery) // Placeholder while loading
                .into(holder.ivImage)
        } else {
            holder.ivImage.setImageResource(android.R.color.darker_gray)
        }

        // 3. ✅ STATUS & AVAILABILITY LOGIC
        if (item.isReserved) {
            // 🔴 BUSY / RESERVED STYLE
            holder.tvStatusBadge.text = "Busy until ${item.availableTime}"
            holder.tvStatusBadge.setTextColor(Color.parseColor("#C62828")) // Dark Red
            holder.tvStatusBadge.setBackgroundColor(Color.parseColor("#FFEBEE")) // Light Red BG

            // Dim the image slightly to indicate unavailability
            holder.ivImage.alpha = 0.5f
        } else {
            // 🟢 AVAILABLE STYLE
            holder.tvStatusBadge.text = "Available Now"
            holder.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32")) // Dark Green
            holder.tvStatusBadge.setBackgroundColor(Color.parseColor("#E8F5E9")) // Light Green BG

            // Restore full brightness
            holder.ivImage.alpha = 1.0f
        }

        // 4. Click Listener
        holder.itemView.setOnClickListener {
            onClick(item) // Pass the click back to the Activity
        }
    }

    override fun getItemCount() = list.size
}