package com.example.utafoodmarket.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.utafoodmarket.R
import com.example.utafoodmarket.model.Item
import com.google.android.material.button.MaterialButton
import java.io.File

/**
 * Adapter for displaying cart items
 */
class CartItemAdapter(
    private val items: MutableList<Item>,
    private val onDeleteClick: (Item) -> Unit
) : RecyclerView.Adapter<CartItemAdapter.CartItemViewHolder>() {

    class CartItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartItemViewHolder, position: Int) {
        val item = items[position]
        
        // Load and display image if available
        if (!item.imagePath.isNullOrBlank()) {
            val imageFile = File(item.imagePath)
            if (imageFile.exists()) {
                val bitmap = BitmapFactory.decodeFile(item.imagePath)
                holder.ivItemImage.setImageBitmap(bitmap)
                holder.ivItemImage.visibility = View.VISIBLE
            } else {
                holder.ivItemImage.visibility = View.GONE
            }
        } else {
            holder.ivItemImage.visibility = View.GONE
        }
        
        holder.tvItemName.text = item.name
        holder.tvItemPrice.text = String.format("$%.2f", item.price)
        
        holder.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<Item>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun removeItem(item: Item) {
        val position = items.indexOf(item)
        if (position != -1) {
            items.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, items.size)
        }
    }
}

