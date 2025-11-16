package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView

/**
 * PaymentActivity
 * 
 * Handles payment processing for item purchases.
 * Collects credit/debit card information and processes payment.
 */
class PaymentActivity : AppCompatActivity() {

    private lateinit var tvItemNameSummary: TextView
    private lateinit var tvItemPriceSummary: TextView
    private lateinit var etCardNumber: TextInputEditText
    private lateinit var etExpiry: TextInputEditText
    private lateinit var etCVV: TextInputEditText
    private lateinit var etCardholderName: TextInputEditText
    private lateinit var btnPay: MaterialButton
    private lateinit var btnHome: MaterialButton

    private lateinit var dbHelper: UTADatabaseHelper
    private var itemId: Long = -1
    private var itemPrice: Double = 0.0
    private var itemName: String = ""
    private var studentEmail: String = ""
    private var studentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        // Get item information from intent
        itemId = intent.getLongExtra("ITEM_ID", -1)
        itemPrice = intent.getDoubleExtra("ITEM_PRICE", 0.0)
        itemName = intent.getStringExtra("ITEM_NAME") ?: ""
        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"

        dbHelper = UTADatabaseHelper(this)

        initializeViews()
        setupCardNumberFormatter()
        setupExpiryFormatter()
        loadItemSummary()
    }

    private fun initializeViews() {
        tvItemNameSummary = findViewById(R.id.tvItemNameSummary)
        tvItemPriceSummary = findViewById(R.id.tvItemPriceSummary)
        etCardNumber = findViewById(R.id.etCardNumber)
        etExpiry = findViewById(R.id.etExpiry)
        etCVV = findViewById(R.id.etCVV)
        etCardholderName = findViewById(R.id.etCardholderName)
        btnPay = findViewById(R.id.btnPay)
        btnHome = findViewById(R.id.btnHome)

        btnPay.setOnClickListener {
            processPayment()
        }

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

    private fun loadItemSummary() {
        tvItemNameSummary.text = itemName
        tvItemPriceSummary.text = String.format("Total: $%.2f", itemPrice)
    }

    private fun setupCardNumberFormatter() {
        etCardNumber.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isFormatting) return
                
                val text = s.toString().replace(" ", "")
                if (text.length > 0) {
                    isFormatting = true
                    val formatted = text.chunked(4).joinToString(" ")
                    if (formatted != s.toString()) {
                        etCardNumber.setText(formatted)
                        etCardNumber.setSelection(formatted.length)
                    }
                    isFormatting = false
                }
            }
        })
    }

    private fun setupExpiryFormatter() {
        etExpiry.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val text = s.toString().replace("/", "")
                if (text.length == 2 && !s.toString().contains("/")) {
                    val formatted = "$text/"
                    etExpiry.setText(formatted)
                    etExpiry.setSelection(formatted.length)
                } else if (text.length > 2 && !s.toString().contains("/")) {
                    val formatted = "${text.substring(0, 2)}/${text.substring(2)}"
                    etExpiry.setText(formatted)
                    etExpiry.setSelection(formatted.length)
                }
            }
        })
    }

    private fun processPayment() {
        val cardNumber = etCardNumber.text.toString().replace(" ", "").trim()
        val expiry = etExpiry.text.toString().trim()
        val cvv = etCVV.text.toString().trim()
        val cardholderName = etCardholderName.text.toString().trim()

        // Validate inputs
        if (cardNumber.length < 13 || cardNumber.length > 19) {
            Toast.makeText(this, "Please enter a valid card number", Toast.LENGTH_SHORT).show()
            return
        }

        if (expiry.length != 5 || !expiry.matches(Regex("\\d{2}/\\d{2}"))) {
            Toast.makeText(this, "Please enter a valid expiry date (MM/YY)", Toast.LENGTH_SHORT).show()
            return
        }

        if (cvv.length < 3 || cvv.length > 4) {
            Toast.makeText(this, "Please enter a valid CVV", Toast.LENGTH_SHORT).show()
            return
        }

        if (cardholderName.isEmpty()) {
            Toast.makeText(this, "Please enter cardholder name", Toast.LENGTH_SHORT).show()
            return
        }

        // Mark item as sold
        if (dbHelper.markItemAsSold(itemId)) {
            // Navigate to purchase success screen
            val intent = Intent(this, PurchaseSuccessActivity::class.java).apply {
                putExtra("ITEM_NAME", itemName)
                putExtra("ITEM_PRICE", itemPrice)
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
            }
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Error processing payment", Toast.LENGTH_SHORT).show()
        }
    }
}

