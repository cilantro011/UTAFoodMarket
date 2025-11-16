package com.example.utafoodmarket

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.utafoodmarket.adapter.CategoryAdapter
import com.example.utafoodmarket.adapter.HomeItemAdapter
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.example.utafoodmarket.model.Item
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File

/**
 * DashboardActivity
 * 
 * Home page displaying items in a grid layout with search, filters, and dark/light mode toggle.
 */
class DashboardActivity : AppCompatActivity() {

    // UI Components
    private lateinit var tvProfileInitial: TextView
    private lateinit var tvLocation: TextView
    private lateinit var btnThemeToggle: MaterialButton
    private lateinit var btnSettings: MaterialButton
    private lateinit var tvPromoBanner: TextView
    private lateinit var etSearch: TextInputEditText
    private lateinit var btnFilter: MaterialButton
    private lateinit var rvCategories: RecyclerView
    private lateinit var rvItems: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var fabAddItem: FloatingActionButton
    
    // Adapters
    private lateinit var homeItemAdapter: HomeItemAdapter
    private lateinit var categoryAdapter: CategoryAdapter
    
    // Database
    private lateinit var dbHelper: UTADatabaseHelper
    private lateinit var sharedPreferences: SharedPreferences
    
    // Student info
    private var studentEmail: String = ""
    private var studentName: String = ""
    
    // Filters
    private var currentCategory: String? = null
    private var currentSearchQuery: String? = null
    private var currentMinPrice: Double? = null
    private var currentMaxPrice: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize SharedPreferences for theme
        sharedPreferences = getSharedPreferences("UTAFoodMarketPrefs", MODE_PRIVATE)
        
        // Apply saved theme (should already be applied by Application class, but ensure it's set)
        applyTheme()
        
        setContentView(R.layout.activity_dashboard)

        // Get student information from intent
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"
        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""

        // Initialize database
        dbHelper = UTADatabaseHelper(this)

        // Initialize UI components
        initializeViews()

        // Setup RecyclerViews
        setupRecyclerViews()

        // Setup search
        setupSearch()

        // Setup theme toggle
        setupThemeToggle()

        // Load items
        loadItems()
    }

    override fun onResume() {
        super.onResume()
        // Reload items when returning to this activity
        loadItems()
        // Update theme button
        updateThemeButton()
    }

    private fun initializeViews() {
        tvProfileInitial = findViewById(R.id.tvProfileInitial)
        tvLocation = findViewById(R.id.tvLocation)
        btnThemeToggle = findViewById(R.id.btnThemeToggle)
        btnSettings = findViewById(R.id.btnSettings)
        tvPromoBanner = findViewById(R.id.tvPromoBanner)
        etSearch = findViewById(R.id.etSearch)
        btnFilter = findViewById(R.id.btnFilter)
        rvCategories = findViewById(R.id.rvCategories)
        rvItems = findViewById(R.id.rvItems)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        fabAddItem = findViewById(R.id.fabAddItem)

        // Set profile initial
        tvProfileInitial.text = studentName.take(1).uppercase()

        // Setup FAB
        fabAddItem.setOnClickListener {
            val intent = Intent(this, AddItemActivity::class.java).apply {
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
            }
            startActivity(intent)
        }

        // Setup filter button - opens filter dialog
        btnFilter.setOnClickListener {
            showFilterDialog()
        }

        // Setup settings button
        btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java).apply {
                putExtra("STUDENT_EMAIL", studentEmail)
                putExtra("STUDENT_NAME", studentName)
            }
            startActivity(intent)
        }
    }

    private fun setupRecyclerViews() {
        // Setup categories
        val categories = listOf("All", Item.CATEGORY_FOOD, Item.CATEGORY_DRINKS, Item.CATEGORY_SNACKS, Item.CATEGORY_OTHER)
        categoryAdapter = CategoryAdapter(categories) { category ->
            currentCategory = category
            loadItems()
        }
        rvCategories.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        rvCategories.adapter = categoryAdapter

        // Setup items grid (2 columns)
        homeItemAdapter = HomeItemAdapter(mutableListOf(),
            onItemClick = { item ->
                // Navigate to item detail
                val intent = Intent(this, ItemDetailActivity::class.java).apply {
                    putExtra("ITEM_ID", item.id)
                    putExtra("STUDENT_EMAIL", studentEmail)
                    putExtra("STUDENT_NAME", studentName)
                }
                startActivity(intent)
            },
            onAddToCartClick = { item ->
                // Navigate to item detail (same as click)
                val intent = Intent(this, ItemDetailActivity::class.java).apply {
                    putExtra("ITEM_ID", item.id)
                    putExtra("STUDENT_EMAIL", studentEmail)
                    putExtra("STUDENT_NAME", studentName)
                }
                startActivity(intent)
            }
        )
        rvItems.layoutManager = GridLayoutManager(this, 2)
        rvItems.adapter = homeItemAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                currentSearchQuery = s?.toString()?.trim()?.takeIf { it.isNotEmpty() }
                loadItems()
            }
        })
    }

    private fun setupThemeToggle() {
        updateThemeButton()
        btnThemeToggle.setOnClickListener {
            toggleTheme()
        }
    }

    private fun updateThemeButton() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        btnThemeToggle.text = if (isDarkMode) "☀️" else "🌙"
    }

    private fun toggleTheme() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        val newDarkMode = !isDarkMode
        
        // Save preference immediately
        sharedPreferences.edit().putBoolean("dark_mode", newDarkMode).commit()
        
        // Apply theme immediately - this affects all activities
        if (newDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        
        // Recreate activity to apply theme changes immediately
        recreate()
    }

    private fun applyTheme() {
        val isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    private fun loadItems() {
        val isNeedsProgram = dbHelper.isEnrolledInNeedsProgram(studentEmail)
        // Exclude user's own items from marketplace view - they should only appear in "Your Listing"
        val items = dbHelper.getAllItems(
            searchQuery = currentSearchQuery,
            category = currentCategory,
            needsProgramPrice = isNeedsProgram,
            studentEmail = studentEmail,
            excludeSellerEmail = studentEmail,
            minPrice = currentMinPrice,
            maxPrice = currentMaxPrice
        )
        
        // Apply needs program discount (50% off for expiring items)
        val processedItems = items.map { item ->
            if (isNeedsProgram && isItemExpiringSoon(item)) {
                item.copy(price = item.price * 0.5) // 50% discount
            } else {
                item
            }
        }
        
        homeItemAdapter.updateItems(processedItems)
        
        // Show/hide empty state
        if (processedItems.isEmpty()) {
            tvEmptyState.visibility = TextView.VISIBLE
            rvItems.visibility = RecyclerView.GONE
        } else {
            tvEmptyState.visibility = TextView.GONE
            rvItems.visibility = RecyclerView.VISIBLE
        }
    }

    private fun isItemExpiringSoon(item: Item): Boolean {
        return !item.expirationDate.isNullOrBlank()
    }
    
    private fun showFilterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_filter, null)
        
        val etMinPrice = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMinPrice)
        val etMaxPrice = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMaxPrice)
        val spinnerCategory = dialogView.findViewById<android.widget.Spinner>(R.id.spinnerCategory)
        
        // Set current values
        currentMinPrice?.let { etMinPrice.setText(it.toString()) }
        currentMaxPrice?.let { etMaxPrice.setText(it.toString()) }
        
        // Setup category spinner
        val categories = listOf("All", Item.CATEGORY_FOOD, Item.CATEGORY_DRINKS, Item.CATEGORY_SNACKS, Item.CATEGORY_OTHER)
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter
        
        // Set current category selection
        val currentCategoryIndex = categories.indexOfFirst { it == (currentCategory ?: "All") }
        if (currentCategoryIndex >= 0) {
            spinnerCategory.setSelection(currentCategoryIndex)
        }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Filter Items")
            .setView(dialogView)
            .setPositiveButton("Apply") { _, _ ->
                // Get selected category
                val selectedCategory = spinnerCategory.selectedItem.toString()
                currentCategory = if (selectedCategory == "All") null else selectedCategory
                
                // Get price filters
                val minPriceText = etMinPrice.text.toString().trim()
                val maxPriceText = etMaxPrice.text.toString().trim()
                
                currentMinPrice = if (minPriceText.isNotEmpty()) {
                    try {
                        minPriceText.toDouble().takeIf { it >= 0 }
                    } catch (e: NumberFormatException) {
                        null
                    }
                } else {
                    null
                }
                
                currentMaxPrice = if (maxPriceText.isNotEmpty()) {
                    try {
                        maxPriceText.toDouble().takeIf { it > 0 }
                    } catch (e: NumberFormatException) {
                        null
                    }
                } else {
                    null
                }
                
                // Validate price range
                if (currentMinPrice != null && currentMaxPrice != null && currentMinPrice!! > currentMaxPrice!!) {
                    Toast.makeText(this, "Minimum price cannot be greater than maximum price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                // Update category chip selection
                categoryAdapter.selectCategory(selectedCategory)
                
                // Reload items with new filters
                loadItems()
            }
            .setNegativeButton("Clear") { _, _ ->
                // Clear all filters
                currentCategory = null
                currentMinPrice = null
                currentMaxPrice = null
                categoryAdapter.selectCategory("All")
                loadItems()
            }
            .setNeutralButton("Cancel", null)
            .show()
    }
}
