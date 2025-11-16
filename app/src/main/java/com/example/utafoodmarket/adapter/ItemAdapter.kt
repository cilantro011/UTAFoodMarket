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
import java.io.File

/**
 * Adapter for displaying items in the marketplace RecyclerView
 */
class ItemAdapter(
    private val items: MutableList<Item>,
    private val onItemClick: (Item) -> Unit
) : RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvExpiration: TextView = itemView.findViewById(R.id.tvExpiration)
        val tvSeller: TextView = itemView.findViewById(R.id.tvSeller)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_marketplace_card, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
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
        holder.tvPrice.text = String.format("$%.2f", item.price)
        holder.tvCategory.text = item.category
        holder.tvDescription.text = item.description
        
        // Format expiration date
        if (!item.expirationDate.isNullOrBlank()) {
            holder.tvExpiration.text = "Expires: ${item.expirationDate}"
        } else {
            holder.tvExpiration.text = "Expires: N/A"
        }
        
        // Show buyer info if sold, otherwise show seller info
        if (item.status == Item.STATUS_SOLD && !item.buyerEmail.isNullOrBlank()) {
            holder.tvSeller.text = "Bought by: ${item.buyerEmail}"
            holder.tvSeller.setTextColor(holder.itemView.context.getColor(R.color.uta_orange))
        } else {
            holder.tvSeller.text = "Seller: ${item.sellerEmail}"
            holder.tvSeller.setTextColor(holder.itemView.context.getColor(R.color.uta_gray_dark))
        }
        
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<Item>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}

