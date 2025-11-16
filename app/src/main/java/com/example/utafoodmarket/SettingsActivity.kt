package com.example.utafoodmarket

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.Switch
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * SettingsActivity
 * 
 * Allows users to manage their profile, appearance settings, notifications, and logout.
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var ivProfilePicture: ImageView
    private lateinit var btnChangeProfilePicture: MaterialButton
    private lateinit var tilName: TextInputLayout
    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var switchDarkMode: Switch
    private lateinit var switchPushNotifications: Switch
    private lateinit var switchEmailNotifications: Switch
    private lateinit var btnSave: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var btnHome: MaterialButton
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var dbHelper: UTADatabaseHelper
    
    private var studentEmail: String = ""
    private var studentName: String = ""
    private var currentProfilePicturePath: String? = null
    private var photoFile: File? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoFile != null) {
            try {
                val bitmap = BitmapFactory.decodeFile(photoFile!!.absolutePath)
                if (bitmap != null) {
                    // Save to internal storage to ensure persistence
                    val savedPath = saveImageToInternalStorage(bitmap)
                    if (savedPath != null) {
                        ivProfilePicture.setImageBitmap(bitmap)
                        currentProfilePicturePath = savedPath
                    } else {
                        Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                
                val savedPath = saveImageToInternalStorage(bitmap)
                if (savedPath != null) {
                    ivProfilePicture.setImageBitmap(bitmap)
                    currentProfilePicturePath = savedPath
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        sharedPreferences = getSharedPreferences("UTAFoodMarketPrefs", MODE_PRIVATE)
        dbHelper = UTADatabaseHelper(this)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"

        initializeViews()
        loadSettings()
        loadProfile()
    }

    private fun initializeViews() {
        ivProfilePicture = findViewById(R.id.ivProfilePicture)
        btnChangeProfilePicture = findViewById(R.id.btnChangeProfilePicture)
        tilName = findViewById(R.id.tilName)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        switchDarkMode = findViewById(R.id.switchDarkMode)
        switchPushNotifications = findViewById(R.id.switchPushNotifications)
        switchEmailNotifications = findViewById(R.id.switchEmailNotifications)
        btnSave = findViewById(R.id.btnSave)
        btnLogout = findViewById(R.id.btnLogout)
        btnHome = findViewById(R.id.btnHome)

        btnChangeProfilePicture.setOnClickListener {
            showImageSourceDialog()
        }

        btnSave.setOnClickListener {
            saveSettings()
        }

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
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

    private fun loadProfile() {
        // Load name
        if (studentName.isNotEmpty()) {
            etName.setText(studentName)
        }
        if (studentEmail.isNotEmpty()) {
            etEmail.setText(studentEmail)
        }
        
        // Load profile picture
        if (studentEmail.isNotEmpty()) {
            try {
                val profilePicturePath = dbHelper.getProfilePicturePath(studentEmail)
                if (!profilePicturePath.isNullOrBlank()) {
                    val imageFile = File(profilePicturePath)
                    if (imageFile.exists()) {
                        val bitmap = BitmapFactory.decodeFile(profilePicturePath)
                        if (bitmap != null) {
                            ivProfilePicture.setImageBitmap(bitmap)
                            currentProfilePicturePath = profilePicturePath
                        } else {
                            // Set default profile picture
                            ivProfilePicture.setImageResource(android.R.drawable.ic_menu_gallery)
                        }
                    } else {
                        // Set default profile picture
                        ivProfilePicture.setImageResource(android.R.drawable.ic_menu_gallery)
                    }
                } else {
                    // Set default profile picture
                    ivProfilePicture.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } catch (e: Exception) {
                // Set default profile picture on error
                ivProfilePicture.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            // Set default profile picture
            ivProfilePicture.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private var previousDarkMode: Boolean = false
    
    private fun loadSettings() {
        previousDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        val pushNotifications = sharedPreferences.getBoolean("push_notifications", true)
        val emailNotifications = sharedPreferences.getBoolean("email_notifications", true)
        
        switchDarkMode.isChecked = previousDarkMode
        switchPushNotifications.isChecked = pushNotifications
        switchEmailNotifications.isChecked = emailNotifications
    }

    private fun saveSettings() {
        // Save profile name
        if (studentEmail.isNotEmpty()) {
            val newName = etName.text.toString().trim()
            if (newName.isNotEmpty() && newName != studentName) {
                try {
                    if (dbHelper.updateStudentName(studentEmail, newName)) {
                        studentName = newName
                    } else {
                        Toast.makeText(this, "Error updating profile name", Toast.LENGTH_SHORT).show()
                        return
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error updating profile name", Toast.LENGTH_SHORT).show()
                    return
                }
            }

            // Save profile picture
            if (currentProfilePicturePath != null) {
                try {
                    val success = dbHelper.updateProfilePicture(studentEmail, currentProfilePicturePath)
                    if (!success) {
                        Toast.makeText(this, "Error saving profile picture", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error saving profile picture: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Save appearance settings
        val isDarkMode = switchDarkMode.isChecked
        sharedPreferences.edit().putBoolean("dark_mode", isDarkMode).apply()
        
        // Apply theme immediately
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Save notification settings
        sharedPreferences.edit()
            .putBoolean("push_notifications", switchPushNotifications.isChecked)
            .putBoolean("email_notifications", switchEmailNotifications.isChecked)
            .apply()
        
        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
        
        // Reload profile to ensure it displays correctly after save
        loadProfile()
        
        // Only recreate if theme changed to apply theme immediately
        if (isDarkMode != previousDarkMode) {
            previousDarkMode = isDarkMode
            recreate() // Restart activity to apply theme
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery", "Cancel")
        AlertDialog.Builder(this)
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> takePicture()
                    1 -> selectFromGallery()
                }
            }
            .show()
    }

    private fun takePicture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE)
            return
        }

        try {
            photoFile = createImageFile()
            photoFile?.let { file ->
                val photoURI = FileProvider.getUriForFile(
                    this,
                    "${packageName}.fileprovider",
                    file
                )
                cameraLauncher.launch(photoURI)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun selectFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), GALLERY_PERMISSION_CODE)
                return
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), GALLERY_PERMISSION_CODE)
                return
            }
        }
        galleryLauncher.launch("image/*")
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "PROFILE_${timeStamp}_"
        val storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
        return File.createTempFile(imageFileName, ".jpg", storageDir)
    }

    private fun saveImageToInternalStorage(bitmap: Bitmap): String? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val imageFileName = "profile_${timeStamp}.jpg"
            val file = File(filesDir, imageFileName)
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.close()
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CAMERA_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takePicture()
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
                }
            }
            GALLERY_PERMISSION_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    selectFromGallery()
                } else {
                    Toast.makeText(this, "Storage permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {
        // Clear any session data if needed
        // Navigate to LoginActivity and clear the activity stack
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        private const val GALLERY_PERMISSION_CODE = 101
    }
}
