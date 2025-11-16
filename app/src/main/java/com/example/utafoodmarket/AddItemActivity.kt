package com.example.utafoodmarket

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.utafoodmarket.database.UTADatabaseHelper
import com.example.utafoodmarket.model.Item
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * AddItemActivity
 * 
 * Allows users to add new items or edit existing items.
 * Supports taking pictures of items.
 */
class AddItemActivity : AppCompatActivity() {

    private lateinit var ivItemImage: ImageView
    private lateinit var btnTakePicture: MaterialButton
    private lateinit var etName: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etPrice: TextInputEditText
    private lateinit var etCategory: TextInputEditText
    private lateinit var etExpirationDate: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnHome: MaterialButton
    
    private lateinit var dbHelper: UTADatabaseHelper
    private var studentEmail: String = ""
    private var studentName: String = ""
    private var editingItemId: Long = -1
    private var currentImagePath: String? = null
    private var photoFile: File? = null

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoFile != null) {
            // Load and display the image
            val bitmap = BitmapFactory.decodeFile(photoFile!!.absolutePath)
            ivItemImage.setImageBitmap(bitmap)
            currentImagePath = photoFile!!.absolutePath
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                
                // Save to internal storage
                val savedPath = saveImageToInternalStorage(bitmap)
                if (savedPath != null) {
                    ivItemImage.setImageBitmap(bitmap)
                    currentImagePath = savedPath
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_item)

        studentEmail = intent.getStringExtra("STUDENT_EMAIL") ?: ""
        studentName = intent.getStringExtra("STUDENT_NAME") ?: "Student"
        editingItemId = intent.getLongExtra("ITEM_ID", -1)
        currentImagePath = intent.getStringExtra("IMAGE_PATH")

        dbHelper = UTADatabaseHelper(this)

        initializeViews()
        setupExpirationDatePicker()
        setupImageCapture()

        if (editingItemId != -1L) {
            loadItemForEdit()
        }

        btnSave.setOnClickListener {
            saveItem()
        }
    }

    private fun initializeViews() {
        ivItemImage = findViewById(R.id.ivItemImage)
        btnTakePicture = findViewById(R.id.btnTakePicture)
        etName = findViewById(R.id.etName)
        etDescription = findViewById(R.id.etDescription)
        etPrice = findViewById(R.id.etPrice)
        etCategory = findViewById(R.id.etCategory)
        etExpirationDate = findViewById(R.id.etExpirationDate)
        btnSave = findViewById(R.id.btnSave)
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

    private fun setupImageCapture() {
        btnTakePicture.setOnClickListener {
            showImageSourceDialog()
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
        val imageFileName = "JPEG_${timeStamp}_"
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(imageFileName, ".jpg", storageDir)
    }

    private fun saveImageToInternalStorage(bitmap: Bitmap): String? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val imageFileName = "item_${timeStamp}.jpg"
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

    private fun setupExpirationDatePicker() {
        etExpirationDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth)
                    }
                    val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                    etExpirationDate.setText(dateFormat.format(selectedDate.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Category picker
        etCategory.setOnClickListener {
            val categories = listOf(Item.CATEGORY_FOOD, Item.CATEGORY_DRINKS, Item.CATEGORY_SNACKS, Item.CATEGORY_OTHER)
            android.widget.ArrayAdapter(this, android.R.layout.simple_list_item_1, categories)
                .also { adapter ->
                    AlertDialog.Builder(this)
                        .setTitle("Select Category")
                        .setAdapter(adapter) { _, which ->
                            etCategory.setText(categories[which])
                        }
                        .show()
                }
        }
    }

    private fun loadItemForEdit() {
        val item = dbHelper.getItemById(editingItemId)
        item?.let {
            etName.setText(it.name)
            etDescription.setText(it.description)
            etPrice.setText(it.price.toString())
            etCategory.setText(it.category)
            etExpirationDate.setText(it.expirationDate ?: "")
            
            // Load image if exists (use from intent first, then from item)
            val imagePathToLoad = currentImagePath ?: it.imagePath
            if (!imagePathToLoad.isNullOrBlank()) {
                val imageFile = File(imagePathToLoad)
                if (imageFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(imagePathToLoad)
                    ivItemImage.setImageBitmap(bitmap)
                    currentImagePath = imagePathToLoad
                }
            }
        }
    }

    private fun saveItem() {
        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val priceStr = etPrice.text.toString().trim()
        val category = etCategory.text.toString().trim()
        val expirationDate = etExpirationDate.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val price = try {
            priceStr.toDouble()
        } catch (_: NumberFormatException) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show()
            return
        }

        val item = if (editingItemId != -1L) {
            // Update existing item
            val existingItem = dbHelper.getItemById(editingItemId)
            existingItem?.copy(
                name = name,
                description = description,
                price = price,
                category = category,
                expirationDate = expirationDate.takeIf { it.isNotEmpty() },
                imagePath = currentImagePath
            ) ?: return
        } else {
            // Create new item
            Item(
                id = 0,
                sellerEmail = studentEmail,
                name = name,
                description = description,
                price = price,
                category = category,
                expirationDate = expirationDate.takeIf { it.isNotEmpty() },
                createdAt = System.currentTimeMillis(),
                status = Item.STATUS_AVAILABLE,
                imagePath = currentImagePath
            )
        }

        val success = if (editingItemId != -1L) {
            dbHelper.updateItem(item)
        } else {
            dbHelper.insertItem(item) != -1L
        }

        if (success) {
            Toast.makeText(this, if (editingItemId != -1L) "Item updated" else "Item added", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error saving item", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_CODE = 100
        private const val GALLERY_PERMISSION_CODE = 101
    }
}
