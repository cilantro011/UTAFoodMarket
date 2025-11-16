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
 * Adapter for displaying items in a grid layout on the home page
 */
class HomeItemAdapter(
    private val items: MutableList<Item>,
    private val onItemClick: (Item) -> Unit,
    private val onAddToCartClick: (Item) -> Unit
) : RecyclerView.Adapter<HomeItemAdapter.HomeItemViewHolder>() {

    class HomeItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val btnAddToCart: MaterialButton = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_grid, parent, false)
        return HomeItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeItemViewHolder, position: Int) {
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
        holder.tvCategory.text = item.category
        holder.tvPrice.text = String.format("$%.2f", item.price)
        
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
        
        holder.btnAddToCart.setOnClickListener {
            onAddToCartClick(item)
        }
        
        // Favorite icon click (placeholder - can be implemented later)
        holder.ivFavorite.setOnClickListener {
            // Toggle favorite state
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<Item>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}


