package com.example.loceater.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loceater.R
import com.example.loceater.models.MenuModel

class MenuAdapter(
    private val menuList: List<MenuModel>,
    private val onCartUpdate: () -> Unit // Callback to update Total Price
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvFoodName)
        val tvPrice: TextView = view.findViewById(R.id.tvFoodPrice)
        val btnAdd: Button = view.findViewById(R.id.btnAdd)
        val btnMinus: Button = view.findViewById(R.id.btnMinus)
        val tvQty: TextView = view.findViewById(R.id.tvQty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuList[position]

        holder.tvName.text = item.name
        holder.tvPrice.text = "$${item.price}"
        holder.tvQty.text = item.quantity.toString()

        // ADD BUTTON
        holder.btnAdd.setOnClickListener {
            item.quantity++
            notifyItemChanged(position)
            onCartUpdate() // Tell Activity to update total
        }

        // MINUS BUTTON
        holder.btnMinus.setOnClickListener {
            if (item.quantity > 0) {
                item.quantity--
                notifyItemChanged(position)
                onCartUpdate()
            }
        }
    }

    override fun getItemCount() = menuList.size
}