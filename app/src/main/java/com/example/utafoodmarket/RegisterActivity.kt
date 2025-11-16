package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * RegisterActivity
 * 
 * This activity handles new student registration for UTA students.
 * Validates all input fields and stores student data in SQLite database.
 */
class RegisterActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout
    private lateinit var tvRegisterError: android.widget.TextView
    private lateinit var btnRegister: MaterialButton
    private lateinit var tvLoginLink: android.widget.TextView

    // Database helper
    private lateinit var dbHelper: UTADatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize database helper
        dbHelper = UTADatabaseHelper(this)

        // Initialize UI components
        initializeViews()

        // Set click listeners
        btnRegister.setOnClickListener {
            handleRegistration()
        }

        tvLoginLink.setOnClickListener {
            // Navigate back to LoginActivity
            finish()
        }
    }

    /**
     * Initializes all UI components by finding their views.
     */
    private fun initializeViews() {
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        tilFullName = findViewById(R.id.tilFullName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword)
        tvRegisterError = findViewById(R.id.tvRegisterError)
        btnRegister = findViewById(R.id.btnRegister)
        tvLoginLink = findViewById(R.id.tvLoginLink)
    }

    /**
     * Handles the registration process:
     * 1. Validates all input fields
     * 2. Validates UTA email format
     * 3. Validates password requirements
     * 4. Checks if email already exists
     * 5. Stores student data in database
     * 6. Navigates to LoginActivity on success
     */
    private fun handleRegistration() {
        // Clear previous errors
        clearErrors()

        // Get input values
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Validate inputs
        if (!validateInputs(fullName, email, password, confirmPassword)) {
            return
        }

        // Validate UTA email format
        if (!isValidUTAEmail(email)) {
            showError("Invalid UTA email. Must end with @mavs.uta.edu")
            tilEmail.error = "Must end with @mavs.uta.edu"
            return
        }

        // Check if email already exists
        if (dbHelper.checkEmailExists(email)) {
            showError("Email already exists. Please login instead.")
            tilEmail.error = "Email already registered"
            return
        }

        // Validate password length
        if (password.length < 8) {
            showError("Password must be at least 8 characters long")
            tilPassword.error = "Minimum 8 characters required"
            return
        }

        // Validate password match
        if (password != confirmPassword) {
            showError("Passwords do not match")
            tilConfirmPassword.error = "Passwords must match"
            return
        }

        // All validations passed - insert student into database
        val result = dbHelper.insertStudent(fullName, email, password)

        if (result != -1L) {
            // Registration successful
            Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show()
            
            // Navigate back to LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("REGISTERED_EMAIL", email) // Pre-fill email in login
            startActivity(intent)
            finish()
        } else {
            // Registration failed (database error)
            showError("Registration failed. Please try again.")
        }
    }

    /**
     * Validates that all input fields are not empty.
     * 
     * @param fullName The full name input
     * @param email The email input
     * @param password The password input
     * @param confirmPassword The confirm password input
     * @return true if all fields are valid, false otherwise
     */
    private fun validateInputs(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        var isValid = true

        if (fullName.isEmpty()) {
            tilFullName.error = "Full name is required"
            isValid = false
        } else {
            tilFullName.error = null
        }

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

        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.error = "Please confirm your password"
            isValid = false
        } else {
            tilConfirmPassword.error = null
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
        tvRegisterError.text = message
        tvRegisterError.visibility = android.view.View.VISIBLE
    }

    /**
     * Clears all error messages and input field errors.
     */
    private fun clearErrors() {
        tvRegisterError.visibility = android.view.View.GONE
        tilFullName.error = null
        tilEmail.error = null
        tilPassword.error = null
        tilConfirmPassword.error = null
    }
}


