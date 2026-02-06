package com.example.loceater.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.R
import com.example.loceater.models.ReservationModel
import com.google.android.material.button.MaterialButton

class ReservationAdapter(
    private val list: List<ReservationModel>,
    private val onAction: (String, String) -> Unit // (ReservationID, NewStatus)
) : RecyclerView.Adapter<ReservationAdapter.ResViewHolder>() {

    class ResViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvTable: TextView = view.findViewById(R.id.tvTableNo)
        val tvDetails: TextView = view.findViewById(R.id.tvDateTime)

        // Actions Layout (Accept/Reject Buttons)
        val layoutActions: LinearLayout = view.findViewById(R.id.layoutActions)
        val btnAccept: MaterialButton = view.findViewById(R.id.btnAccept)
        val btnReject: MaterialButton = view.findViewById(R.id.btnReject)

        // Status Text (Shown after action is taken)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reservation_card, parent, false)
        return ResViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResViewHolder, position: Int) {
        val item = list[position]

        // 🛠️ FIX: Get data from the Nested Objects (Backend .populate)
        val customerName = item.userId?.name ?: "Unknown Customer"
        val tableNum = item.tableId?.tableNumber ?: "?"

        holder.tvName.text = customerName
        holder.tvTable.text = "Table $tableNum"

        // Note: Backend sends 'timeSlot', but checks if your model uses 'time' or 'timeSlot'
        holder.tvDetails.text = "${item.date} • ${item.timeSlot} (${item.guests} Guests)"

        // Logic to show Buttons OR Status Text
        if (item.status == "Pending") {
            holder.layoutActions.visibility = View.VISIBLE
            holder.tvStatus.visibility = View.GONE

            holder.btnAccept.setOnClickListener { onAction(item._id, "Confirmed") }
            holder.btnReject.setOnClickListener { onAction(item._id, "Rejected") }
        } else {
            holder.layoutActions.visibility = View.GONE
            holder.tvStatus.visibility = View.VISIBLE
            holder.tvStatus.text = item.status

            if (item.status == "Confirmed") {
                holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")) // Green
            } else {
                holder.tvStatus.setTextColor(Color.parseColor("#D32F2F")) // Red
            }
        }
    }

    override fun getItemCount() = list.size
}