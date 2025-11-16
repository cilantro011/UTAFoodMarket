package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.utafoodmarket.adapter.CartItemAdapter
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.example.utafoodmarket.model.Item
import com.google.android.material.button.MaterialButton

/**
 * CartActivity
 * 
 * Displays items in the shopping cart with ability to delete items and checkout.
 */
class CartActivity : AppCompatActivity() {

    private lateinit var rvCartItems: RecyclerView
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvEmptyState: TextView
    private lateinit var btnCheckout: MaterialButton
    private lateinit var btnHome: MaterialButton
    
    private lateinit var dbHelper: UTADatabaseHelper
    private lateinit var cartItemAdapter: CartItemAdapter
    private var studentEmail: String = ""
    private var studentName: String = ""
    
    private var cartItems: List<Item> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"
        dbHelper = UTADatabaseHelper(this)

        initializeViews()
        setupRecyclerView()
        loadCartItems()
    }

    override fun onResume() {
        super.onResume()
        loadCartItems()
    }

    private fun initializeViews() {
        rvCartItems = findViewById(R.id.rvCartItems)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        btnCheckout = findViewById(R.id.btnCheckout)
        btnHome = findViewById(R.id.btnHome)

        btnHome.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java).apply {
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }

        btnCheckout.setOnClickListener {
            checkout()
        }
    }

    private fun setupRecyclerView() {
        cartItemAdapter = CartItemAdapter(mutableListOf()) { item ->
            deleteItem(item)
        }
        
        rvCartItems.layoutManager = LinearLayoutManager(this)
        rvCartItems.adapter = cartItemAdapter
    }

    private fun loadCartItems() {
        cartItems = dbHelper.getCartItems(studentEmail)
        cartItemAdapter.updateItems(cartItems)
        updateTotalPrice()
        updateEmptyState()
    }

    private fun deleteItem(item: Item) {
        if (dbHelper.removeFromCart(studentEmail, item.id)) {
            cartItemAdapter.removeItem(item)
            cartItems = cartItems.filter { it.id != item.id }
            updateTotalPrice()
            updateEmptyState()
            Toast.makeText(this, "${item.name} removed from cart", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Failed to remove item", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTotalPrice() {
        val total = cartItems.sumOf { it.price }
        tvTotalPrice.text = String.format("Total: $%.2f", total)
    }

    private fun updateEmptyState() {
        if (cartItems.isEmpty()) {
            tvEmptyState.visibility = TextView.VISIBLE
            rvCartItems.visibility = RecyclerView.GONE
            btnCheckout.isEnabled = false
        } else {
            tvEmptyState.visibility = TextView.GONE
            rvCartItems.visibility = RecyclerView.VISIBLE
            btnCheckout.isEnabled = true
        }
    }

    private fun checkout() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            return
        }

        // For now, we'll process items one by one or create a multi-item checkout
        // For simplicity, let's navigate to payment for the first item
        // In a real app, you'd want to create a multi-item checkout flow
        val firstItem = cartItems.first()
        val totalPrice = cartItems.sumOf { it.price }
        
        // Navigate to payment (you may want to create a multi-item payment activity)
        val intent = Intent(this, PaymentActivity::class.java).apply {
            putExtra("ITEM_ID", firstItem.id)
            putExtra("ITEM_NAME", "Cart Items (${cartItems.size})")
            putExtra("ITEM_PRICE", totalPrice)
            putExtra("STUDENT_EMAIL", studentEmail)
            putExtra("STUDENT_NAME", studentName)
            putExtra("IS_CART_CHECKOUT", true) // Flag to indicate cart checkout
        }
        startActivity(intent)
    }
}

