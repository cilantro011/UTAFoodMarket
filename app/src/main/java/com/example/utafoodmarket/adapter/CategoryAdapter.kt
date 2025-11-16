package com.example.utafoodmarket.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.utafoodmarket.R
import com.google.android.material.chip.Chip

/**
 * Adapter for displaying category chips
 */
class CategoryAdapter(
    private val categories: List<String>,
    private val onCategoryClick: (String?) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private var selectedCategory: String? = null

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val chip: Chip = itemView.findViewById(R.id.chipCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category_chip, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.chip.text = category
        
        // Highlight selected category
        val context = holder.chip.context
        if (category == selectedCategory || (category == "All" && selectedCategory == null)) {
            holder.chip.setChipBackgroundColorResource(R.color.uta_orange)
            holder.chip.setTextColor(context.getColor(R.color.uta_white))
        } else {
            holder.chip.setChipBackgroundColorResource(R.color.uta_gray_light)
            holder.chip.setTextColor(context.getColor(R.color.uta_black))
        }
        
        holder.chip.setOnClickListener {
            selectedCategory = if (category == "All") null else category
            notifyDataSetChanged()
            onCategoryClick(selectedCategory)
        }
    }

    override fun getItemCount(): Int = categories.size
    
    fun selectCategory(category: String) {
        selectedCategory = if (category == "All") null else category
        notifyDataSetChanged()
    }
}

