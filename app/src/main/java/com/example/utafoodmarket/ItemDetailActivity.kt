package com.example.utafoodmarket

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton
import android.widget.TextView
import java.io.File

/**
 * ItemDetailActivity
 * 
 * Displays item details and allows buying items.
 */
class ItemDetailActivity : AppCompatActivity() {

    private lateinit var ivItemImage: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvExpiration: TextView
    private lateinit var tvSeller: TextView
    private lateinit var btnBuy: MaterialButton
    private lateinit var btnAddToCart: MaterialButton
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnDelete: MaterialButton
    private lateinit var btnHome: MaterialButton
    
    private lateinit var dbHelper: UTADatabaseHelper
    private var itemId: Long = -1
    private var studentEmail: String = ""
    private var studentName: String = ""
    private var isOwner: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_detail)

        itemId = intent.getLongExtra("ITEM_ID", -1)
        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"

        dbHelper = UTADatabaseHelper(this)

        initializeViews()
        loadItem()
    }

    private fun initializeViews() {
        ivItemImage = findViewById(R.id.ivItemImage)
        tvName = findViewById(R.id.tvName)
        tvPrice = findViewById(R.id.tvPrice)
        tvCategory = findViewById(R.id.tvCategory)
        tvDescription = findViewById(R.id.tvDescription)
        tvExpiration = findViewById(R.id.tvExpiration)
        tvSeller = findViewById(R.id.tvSeller)
        btnBuy = findViewById(R.id.btnBuy)
        btnAddToCart = findViewById(R.id.btnAddToCart)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)
        btnHome = findViewById(R.id.btnHome)

        btnBuy.setOnClickListener { buyItem() }
        btnAddToCart.setOnClickListener { addToCart() }
        btnEdit.setOnClickListener { editItem() }
        btnDelete.setOnClickListener { deleteItem() }
        btnHome.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java).apply {
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun loadItem() {
        val item = dbHelper.getItemById(itemId) ?: run {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        isOwner = item.sellerEmail == studentEmail
        val isNeedsProgram = dbHelper.isEnrolledInNeedsProgram(studentEmail)
        val displayPrice = if (isNeedsProgram && isItemExpiringSoon(item)) {
            item.price * 0.5 // 50% discount
        } else {
            item.price
        }

        // Load and display image if available
        if (!item.imagePath.isNullOrBlank()) {
            val imageFile = File(item.imagePath)
            if (imageFile.exists()) {
                val bitmap = BitmapFactory.decodeFile(item.imagePath)
                ivItemImage.setImageBitmap(bitmap)
                ivItemImage.visibility = ImageView.VISIBLE
            } else {
                ivItemImage.visibility = ImageView.GONE
            }
        } else {
            ivItemImage.visibility = ImageView.GONE
        }
        
        tvName.text = item.name
        tvPrice.text = String.format("$%.2f", displayPrice)
        if (isNeedsProgram && isItemExpiringSoon(item)) {
            tvPrice.text = "${tvPrice.text} (50% off - Needs Program)"
        }
        tvCategory.text = "Category: ${item.category}"
        tvDescription.text = item.description
        tvExpiration.text = "Expires: ${item.expirationDate ?: "N/A"}"
        tvSeller.text = "Seller: ${item.sellerEmail}"

        // Show/hide buttons based on ownership and item status
        val isSold = item.status == com.example.utafoodmarket.model.Item.STATUS_SOLD
        
        if (isOwner) {
            btnBuy.visibility = android.view.View.GONE
            btnAddToCart.visibility = android.view.View.GONE
            // Disable edit/delete if item is sold
            if (isSold) {
                btnEdit.visibility = android.view.View.GONE
                btnDelete.visibility = android.view.View.GONE
                // Show buyer info if sold
                if (!item.buyerEmail.isNullOrBlank()) {
                    tvSeller.text = "Bought by: ${item.buyerEmail}"
                    tvSeller.setTextColor(getColor(R.color.uta_orange))
                }
            } else {
                btnEdit.visibility = android.view.View.VISIBLE
                btnDelete.visibility = android.view.View.VISIBLE
            }
        } else {
            // For items from others, show Buy and Add to Cart buttons (only if not sold)
            if (isSold) {
                btnBuy.visibility = android.view.View.GONE
                btnAddToCart.visibility = android.view.View.GONE
            } else {
                btnBuy.visibility = android.view.View.VISIBLE
                btnAddToCart.visibility = android.view.View.VISIBLE
            }
            btnEdit.visibility = android.view.View.GONE
            btnDelete.visibility = android.view.View.GONE
        }
    }

    private fun isItemExpiringSoon(item: com.example.utafoodmarket.model.Item): Boolean {
        return !item.expirationDate.isNullOrBlank()
    }

    private fun buyItem() {
        val item = dbHelper.getItemById(itemId) ?: run {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            return
        }

        val isNeedsProgram = dbHelper.isEnrolledInNeedsProgram(studentEmail)
        val finalPrice = if (isNeedsProgram && isItemExpiringSoon(item)) {
            item.price * 0.5 // 50% discount
        } else {
            item.price
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Purchase")
            .setMessage("Proceed to payment for ${item.name}?")
            .setPositiveButton("Continue") { _, _ ->
                val intent = Intent(this, PaymentActivity::class.java).apply {
                    putExtra("ITEM_ID", itemId)
                    putExtra("ITEM_NAME", item.name)
                    putExtra("ITEM_PRICE", finalPrice)
                    putExtra("STUDENT_EMAIL", studentEmail)
                    putExtra("STUDENT_NAME", studentName)
                }
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun editItem() {
        val item = dbHelper.getItemById(itemId)
        if (item?.status == com.example.utafoodmarket.model.Item.STATUS_SOLD) {
            Toast.makeText(this, "Cannot edit item that has been sold", Toast.LENGTH_SHORT).show()
            return
        }
        
        val intent = Intent(this, AddItemActivity::class.java).apply {
            putExtra("ITEM_ID", itemId)
            putExtra("STUDENT_EMAIL", studentEmail)
            putExtra("IMAGE_PATH", item?.imagePath)
        }
        startActivity(intent)
    }

    private fun deleteItem() {
        val item = dbHelper.getItemById(itemId)
        if (item?.status == com.example.utafoodmarket.model.Item.STATUS_SOLD) {
            Toast.makeText(this, "Cannot delete item that has been sold", Toast.LENGTH_SHORT).show()
            return
        }
        
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete this item?")
            .setPositiveButton("Delete") { _, _ ->
                if (dbHelper.deleteItem(itemId)) {
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error deleting item", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun addToCart() {
        val item = dbHelper.getItemById(itemId) ?: run {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (item.status == com.example.utafoodmarket.model.Item.STATUS_SOLD) {
            Toast.makeText(this, "This item has already been sold", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Check if item is already in cart
        if (dbHelper.isItemInCart(studentEmail, item.id)) {
            Toast.makeText(this, "Item already in cart", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (dbHelper.addToCart(studentEmail, item.id, 1)) {
            Toast.makeText(this, "${item.name} added to cart", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to add item to cart", Toast.LENGTH_SHORT).show()
        }
    }
}

