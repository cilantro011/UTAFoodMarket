package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.utafoodmarket.adapter.ItemAdapter
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton

/**
 * MyItemsActivity
 * 
 * Displays items listed by the current user.
 */
class MyItemsActivity : AppCompatActivity() {

    private lateinit var rvItems: RecyclerView
    private lateinit var dbHelper: UTADatabaseHelper
    private lateinit var itemAdapter: ItemAdapter
    private lateinit var btnHome: MaterialButton
    private var studentEmail: String = ""
    private var studentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_items)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"
        dbHelper = UTADatabaseHelper(this)

        rvItems = findViewById(R.id.rvItems)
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
        
        itemAdapter = ItemAdapter(mutableListOf()) { item ->
            val intent = Intent(this, ItemDetailActivity::class.java).apply {
                putExtra("ITEM_ID", item.id)
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
            }
            startActivity(intent)
        }
        
        rvItems.layoutManager = LinearLayoutManager(this)
        rvItems.adapter = itemAdapter
        
        loadMyItems()
    }

    override fun onResume() {
        super.onResume()
        loadMyItems()
    }

    private fun loadMyItems() {
        val items = dbHelper.getItemsBySeller(studentEmail)
        itemAdapter.updateItems(items)
    }
}


