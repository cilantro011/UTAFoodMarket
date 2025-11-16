package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import android.widget.TextView

/**
 * PurchaseSuccessActivity
 * 
 * Displays a confirmation screen after successful purchase.
 */
class PurchaseSuccessActivity : AppCompatActivity() {

    private lateinit var tvItemName: TextView
    private lateinit var tvItemPrice: TextView
    private lateinit var btnBackToMarketplace: MaterialButton
    private lateinit var btnHome: MaterialButton

    private var studentEmail: String = ""
    private var studentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase_success)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"

        initializeViews()

        // Get item information from intent
        val itemName = intent.getStringExtra("ITEM_NAME") ?: ""
        val itemPrice = intent.getDoubleExtra("ITEM_PRICE", 0.0)

        tvItemName.text = itemName
        tvItemPrice.text = String.format("$%.2f", itemPrice)

        btnBackToMarketplace.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java).apply {
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun initializeViews() {
        tvItemName = findViewById(R.id.tvItemName)
        tvItemPrice = findViewById(R.id.tvItemPrice)
        btnBackToMarketplace = findViewById(R.id.btnBackToMarketplace)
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
    }
}


