package com.example.loceater.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.R
import com.example.loceater.models.PartyRequestModel

class PartyRequestAdapter(
    private val list: List<PartyRequestModel>,
    private val onAction: (String, String) -> Unit // Callback: (RequestId, NewStatus)
) : RecyclerView.Adapter<PartyRequestAdapter.PartyViewHolder>() {

    class PartyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvType: TextView = view.findViewById(R.id.tvPartyType)
        val tvBudget: TextView = view.findViewById(R.id.tvBudget)
        val tvName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvDate: TextView = view.findViewById(R.id.tvDateGuests)
        val layoutActions: LinearLayout = view.findViewById(R.id.layoutActions)
        val btnAccept: Button = view.findViewById(R.id.btnAccept)
        val btnReject: Button = view.findViewById(R.id.btnReject)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_party_request, parent, false)
        return PartyViewHolder(view)
    }

    override fun onBindViewHolder(holder: PartyViewHolder, position: Int) {
        val item = list[position]

        // 1. Bind Data
        holder.tvType.text = item.eventType
        holder.tvBudget.text = "Budget: ${item.budget}"
        holder.tvName.text = "Host: ${item.customerName}"
        holder.tvDate.text = "${item.date} • ${item.guestCount} Guests"

        // 2. Handle Status Logic
        if (item.status == "Pending") {
            // Show Actions, Hide Status Text
            holder.layoutActions.visibility = View.VISIBLE
            holder.tvStatus.visibility = View.GONE

            // Setup Click Listeners
            holder.btnAccept.setOnClickListener { onAction(item._id, "Approved") }
            holder.btnReject.setOnClickListener { onAction(item._id, "Rejected") }
        } else {
            // Hide Actions, Show Status Text
            holder.layoutActions.visibility = View.GONE
            holder.tvStatus.visibility = View.VISIBLE
            holder.tvStatus.text = item.status

            // Color Coding
            if (item.status == "Approved") {
                holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")) // Green
            } else {
                holder.tvStatus.setTextColor(Color.parseColor("#D32F2F")) // Red
            }
        }
    }

    override fun getItemCount() = list.size
}