package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * LoginActivity
 * 
 * This activity handles user login for UTA students.
 * Validates UTA email format and checks credentials against SQLite database.
 */
class LoginActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tvLoginError: android.widget.TextView
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvRegisterLink: android.widget.TextView

    // Database helper
    private lateinit var dbHelper: UTADatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            setContentView(R.layout.activity_login)

            // Initialize database helper
            dbHelper = UTADatabaseHelper(this)

            // Initialize UI components
            initializeViews()

            // Set click listeners
            btnLogin.setOnClickListener {
                handleLogin()
            }

            tvRegisterLink.setOnClickListener {
                // Navigate to RegisterActivity
                val intent = Intent(this, RegisterActivity::class.java)
                startActivity(intent)
            }

            // Pre-fill email if coming from registration
            val registeredEmail = intent.getStringExtra("REGISTERED_EMAIL")
            if (!registeredEmail.isNullOrEmpty()) {
                etEmail.setText(registeredEmail)
            }
        } catch (e: Exception) {
            // Log error for debugging
            android.util.Log.e("LoginActivity", "Error in onCreate: ${e.message}", e)
            // Show error to user
            android.widget.Toast.makeText(this, "Error loading app: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
            finish()
        }
    }

    /**
     * Initializes all UI components by finding their views.
     */
    private fun initializeViews() {
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tvLoginError = findViewById(R.id.tvLoginError)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegisterLink = findViewById(R.id.tvRegisterLink)
    }

    /**
     * Handles the login process:
     * 1. Validates input fields
     * 2. Validates UTA email format
     * 3. Checks credentials against database
     * 4. Navigates to DashboardActivity on success
     */
    private fun handleLogin() {
        // Clear previous errors
        clearErrors()

        // Get input values
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validate inputs
        if (!validateInputs(email, password)) {
            return
        }

        // Validate UTA email format
        if (!isValidUTAEmail(email)) {
            showError("Invalid UTA email. Must end with @mavs.uta.edu")
            return
        }

        // Check credentials in database
        if (dbHelper.checkStudentCredentials(email, password)) {
            // Login successful - get student name and navigate to dashboard
            val studentName = dbHelper.getStudentName(email)
            
            val intent = Intent(this, DashboardActivity::class.java).apply {
                putExtra("STUDENT_NAME", studentName ?: "Student")
                putExtra("STUDENT_EMAIL", email)
            }
            startActivity(intent)
            finish() // Close login activity
        } else {
            // Login failed
            showError("Wrong password or email not found")
        }
    }

    /**
     * Validates that email and password fields are not empty.
     * 
     * @param email The email input
     * @param password The password input
     * @return true if both fields are valid, false otherwise
     */
    private fun validateInputs(email: String, password: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            tilEmail.error = "Email is required"
            isValid = false
        } else {
            tilEmail.error = null
        }

        if (password.isEmpty()) {
            tilPassword.error = "Password is required"
            isValid = false
        } else {
            tilPassword.error = null
        }

        return isValid
    }

    /**
     * Validates that the email ends with @mavs.uta.edu (UTA domain).
     * 
     * @param email The email to validate
     * @return true if email is a valid UTA email, false otherwise
     */
    private fun isValidUTAEmail(email: String): Boolean {
        return email.endsWith("@mavs.uta.edu", ignoreCase = true) && 
               email.length > "@mavs.uta.edu".length
    }

    /**
     * Displays an error message below the input fields.
     * 
     * @param message The error message to display
     */
    private fun showError(message: String) {
        tvLoginError.text = message
        tvLoginError.visibility = android.view.View.VISIBLE
    }

    /**
     * Clears all error messages and input field errors.
     */
    private fun clearErrors() {
        tvLoginError.visibility = android.view.View.GONE
        tilEmail.error = null
        tilPassword.error = null
    }
}

