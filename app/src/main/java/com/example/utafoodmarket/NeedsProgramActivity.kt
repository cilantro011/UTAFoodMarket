package com.example.utafoodmarket

import android.content.Intent
import android.os.Bundle
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton

/**
 * NeedsProgramActivity
 * 
 * Allows low-income students to enroll in the Needs Program
 * to get expiring food at reduced cost (50% off).
 */
class NeedsProgramActivity : AppCompatActivity() {

    private lateinit var switchEnroll: Switch
    private lateinit var tvDescription: TextView
    private lateinit var btnSave: MaterialButton
    private lateinit var btnHome: MaterialButton
    private lateinit var dbHelper: UTADatabaseHelper
    private var studentEmail: String = ""
    private var studentName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_needs_program)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"
        dbHelper = UTADatabaseHelper(this)

        initializeViews()
        loadEnrollmentStatus()
    }

    private fun initializeViews() {
        switchEnroll = findViewById(R.id.switchEnroll)
        tvDescription = findViewById(R.id.tvDescription)
        btnSave = findViewById(R.id.btnSave)
        btnHome = findViewById(R.id.btnHome)

        tvDescription.text = """
            The Needs Program provides eligible low-income students with:
            
            • 50% discount on items expiring within 2 days
            • Priority access to expiring food items
            • Support for food-insecure students
            
            Enroll to access discounted expiring food items in the marketplace.
        """.trimIndent()

        btnSave.setOnClickListener {
            saveEnrollment()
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

    private fun loadEnrollmentStatus() {
        val isEnrolled = dbHelper.isEnrolledInNeedsProgram(studentEmail)
        switchEnroll.isChecked = isEnrolled
    }

    private fun saveEnrollment() {
        val enroll = switchEnroll.isChecked
        
        val success = if (enroll) {
            dbHelper.enrollInNeedsProgram(studentEmail)
        } else {
            dbHelper.unenrollFromNeedsProgram(studentEmail)
        }

        if (success) {
            Toast.makeText(
                this,
                if (enroll) "Enrolled in Needs Program" else "Unenrolled from Needs Program",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        } else {
            Toast.makeText(this, "Error updating enrollment", Toast.LENGTH_SHORT).show()
        }
    }
}


