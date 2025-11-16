package com.example.utafoodmarket.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.utafoodmarket.model.Item

/**
 * SQLite Database Helper for UTA Students
 * 
 * This class manages the local SQLite database for storing student registration and login information.
 * Database name: uta_students.db
 * Table: students
 */
class UTADatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        // Database configuration
        private const val DATABASE_NAME = "uta_students.db"
        private const val DATABASE_VERSION = 6
        
        // Table names
        private const val TABLE_STUDENTS = "students"
        private const val TABLE_ITEMS = "items"
        private const val TABLE_NEEDS_PROGRAM = "needs_program"
        private const val TABLE_CART = "cart"
        
        // Students table columns
        private const val COLUMN_ID = "id"
        private const val COLUMN_FULL_NAME = "full_name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_PROFILE_PICTURE = "profile_picture"
        
        // Items table columns
        private const val ITEM_ID = "id"
        private const val ITEM_SELLER_EMAIL = "seller_email"
        private const val ITEM_NAME = "name"
        private const val ITEM_DESCRIPTION = "description"
        private const val ITEM_PRICE = "price"
        private const val ITEM_CATEGORY = "category"
        private const val ITEM_EXPIRATION_DATE = "expiration_date"
        private const val ITEM_CREATED_AT = "created_at"
        private const val ITEM_STATUS = "status" // 'available', 'sold', 'expired'
        private const val ITEM_IMAGE_PATH = "image_path" // Path to item image
        private const val ITEM_BUYER_EMAIL = "buyer_email" // Email of the buyer
        
        // Needs Program table columns
        private const val NEEDS_STUDENT_EMAIL = "student_email"
        private const val NEEDS_ENROLLED = "enrolled"
        private const val NEEDS_ENROLLMENT_DATE = "enrollment_date"
        
        // Cart table columns
        private const val CART_STUDENT_EMAIL = "student_email"
        private const val CART_ITEM_ID = "item_id"
        private const val CART_QUANTITY = "quantity"
        private const val CART_ADDED_AT = "added_at"
    }

    /**
     * Called when the database is created for the first time.
     * Creates all required tables.
     */
    override fun onCreate(db: SQLiteDatabase) {
        // Create students table
        val createStudentsTable = """
            CREATE TABLE $TABLE_STUDENTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FULL_NAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL
            )
        """.trimIndent()
        
        // Create items table
        val createItemsTable = """
            CREATE TABLE $TABLE_ITEMS (
                $ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $ITEM_SELLER_EMAIL TEXT NOT NULL,
                $ITEM_NAME TEXT NOT NULL,
                $ITEM_DESCRIPTION TEXT,
                $ITEM_PRICE REAL NOT NULL,
                $ITEM_CATEGORY TEXT NOT NULL,
                $ITEM_EXPIRATION_DATE TEXT,
                $ITEM_CREATED_AT INTEGER NOT NULL,
                $ITEM_STATUS TEXT DEFAULT 'available',
                $ITEM_IMAGE_PATH TEXT,
                $ITEM_BUYER_EMAIL TEXT,
                FOREIGN KEY ($ITEM_SELLER_EMAIL) REFERENCES $TABLE_STUDENTS($COLUMN_EMAIL)
            )
        """.trimIndent()
        
        // Create needs program table
        val createNeedsProgramTable = """
            CREATE TABLE $TABLE_NEEDS_PROGRAM (
                $NEEDS_STUDENT_EMAIL TEXT PRIMARY KEY,
                $NEEDS_ENROLLED INTEGER DEFAULT 0,
                $NEEDS_ENROLLMENT_DATE INTEGER,
                FOREIGN KEY ($NEEDS_STUDENT_EMAIL) REFERENCES $TABLE_STUDENTS($COLUMN_EMAIL)
            )
        """.trimIndent()
        
        // Create cart table
        val createCartTable = """
            CREATE TABLE $TABLE_CART (
                $CART_STUDENT_EMAIL TEXT NOT NULL,
                $CART_ITEM_ID INTEGER NOT NULL,
                $CART_QUANTITY INTEGER DEFAULT 1,
                $CART_ADDED_AT INTEGER NOT NULL,
                PRIMARY KEY ($CART_STUDENT_EMAIL, $CART_ITEM_ID),
                FOREIGN KEY ($CART_ITEM_ID) REFERENCES $TABLE_ITEMS($ITEM_ID)
            )
        """.trimIndent()
        
        db.execSQL(createStudentsTable)
        db.execSQL(createItemsTable)
        db.execSQL(createNeedsProgramTable)
        db.execSQL(createCartTable)
    }

    /**
     * Called when the database needs to be upgraded.
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Create new tables for version 2
            val createItemsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_ITEMS (
                    $ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $ITEM_SELLER_EMAIL TEXT NOT NULL,
                    $ITEM_NAME TEXT NOT NULL,
                    $ITEM_DESCRIPTION TEXT,
                    $ITEM_PRICE REAL NOT NULL,
                    $ITEM_CATEGORY TEXT NOT NULL,
                    $ITEM_EXPIRATION_DATE TEXT,
                    $ITEM_CREATED_AT INTEGER NOT NULL,
                    $ITEM_STATUS TEXT DEFAULT 'available',
                    FOREIGN KEY ($ITEM_SELLER_EMAIL) REFERENCES $TABLE_STUDENTS($COLUMN_EMAIL)
                )
            """.trimIndent()
            
            val createNeedsProgramTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_NEEDS_PROGRAM (
                    $NEEDS_STUDENT_EMAIL TEXT PRIMARY KEY,
                    $NEEDS_ENROLLED INTEGER DEFAULT 0,
                    $NEEDS_ENROLLMENT_DATE INTEGER,
                    FOREIGN KEY ($NEEDS_STUDENT_EMAIL) REFERENCES $TABLE_STUDENTS($COLUMN_EMAIL)
                )
            """.trimIndent()
            
            db.execSQL(createItemsTable)
            db.execSQL(createNeedsProgramTable)
        }
        
        if (oldVersion < 3) {
            // Add image_path column for version 3
            db.execSQL("ALTER TABLE $TABLE_ITEMS ADD COLUMN $ITEM_IMAGE_PATH TEXT")
        }
        
        if (oldVersion < 4) {
            // Add profile_picture column for version 4
            db.execSQL("ALTER TABLE $TABLE_STUDENTS ADD COLUMN $COLUMN_PROFILE_PICTURE TEXT")
        }
        
        if (oldVersion < 5) {
            // Create cart table for version 5
            val createCartTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_CART (
                    $CART_STUDENT_EMAIL TEXT NOT NULL,
                    $CART_ITEM_ID INTEGER NOT NULL,
                    $CART_QUANTITY INTEGER DEFAULT 1,
                    $CART_ADDED_AT INTEGER NOT NULL,
                    PRIMARY KEY ($CART_STUDENT_EMAIL, $CART_ITEM_ID),
                    FOREIGN KEY ($CART_ITEM_ID) REFERENCES $TABLE_ITEMS($ITEM_ID)
                )
            """.trimIndent()
            db.execSQL(createCartTable)
        }
        
        if (oldVersion < 6) {
            // Add buyer_email column for version 6
            db.execSQL("ALTER TABLE $TABLE_ITEMS ADD COLUMN $ITEM_BUYER_EMAIL TEXT")
        }
    }

    /**
     * Inserts a new student into the database.
     * 
     * @param fullName The student's full name
     * @param email The student's UTA email (must be @mavs.uta.edu)
     * @param password The student's password (stored as plain text for simplicity)
     * @return The row ID of the newly inserted row, or -1 if an error occurred
     * 
     * Note: In production, passwords should be hashed using algorithms like bcrypt or Argon2.
     * Example: password = BCrypt.hashpw(password, BCrypt.gensalt())
     */
    fun insertStudent(fullName: String, email: String, password: String): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName)
            put(COLUMN_EMAIL, email)
            put(COLUMN_PASSWORD, password) // In production, hash this password
        }
        
        val result = db.insert(TABLE_STUDENTS, null, contentValues)
        db.close()
        return result
    }

    /**
     * Checks if a student with the given email and password exists in the database.
     * 
     * @param email The student's email
     * @param password The student's password
     * @return true if credentials match, false otherwise
     * 
     * Note: In production, compare hashed passwords:
     * Example: BCrypt.checkpw(password, storedHashedPassword)
     */
    fun checkStudentCredentials(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val selection = "$COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ?"
        val selectionArgs = arrayOf(email, password)
        
        val cursor = db.query(
            TABLE_STUDENTS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Checks if an email already exists in the database.
     * 
     * @param email The email to check
     * @return true if email exists, false otherwise
     */
    fun checkEmailExists(email: String): Boolean {
        val db = this.readableDatabase
        val selection = "$COLUMN_EMAIL = ?"
        val selectionArgs = arrayOf(email)
        
        val cursor = db.query(
            TABLE_STUDENTS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Retrieves the full name of a student by their email.
     * 
     * @param email The student's email
     * @return The student's full name, or null if not found
     */
    fun getStudentName(email: String): String? {
        val db = this.readableDatabase
        val selection = "$COLUMN_EMAIL = ?"
        val selectionArgs = arrayOf(email)
        
        val cursor = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_FULL_NAME),
            selection,
            selectionArgs,
            null,
            null,
            null
        )
        
        var name: String? = null
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(COLUMN_FULL_NAME)
            if (nameIndex >= 0) {
                name = cursor.getString(nameIndex)
            }
        }
        
        cursor.close()
        db.close()
        return name
    }

    // ========== ITEM METHODS ==========

    /**
     * Inserts a new item into the marketplace.
     */
    fun insertItem(item: Item): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(ITEM_SELLER_EMAIL, item.sellerEmail)
            put(ITEM_NAME, item.name)
            put(ITEM_DESCRIPTION, item.description)
            put(ITEM_PRICE, item.price)
            put(ITEM_CATEGORY, item.category)
            put(ITEM_EXPIRATION_DATE, item.expirationDate)
            put(ITEM_CREATED_AT, item.createdAt)
            put(ITEM_STATUS, item.status)
            put(ITEM_IMAGE_PATH, item.imagePath)
        }
        val result = db.insert(TABLE_ITEMS, null, contentValues)
        db.close()
        return result
    }

    /**
     * Updates an existing item.
     */
    fun updateItem(item: Item): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(ITEM_NAME, item.name)
            put(ITEM_DESCRIPTION, item.description)
            put(ITEM_PRICE, item.price)
            put(ITEM_CATEGORY, item.category)
            put(ITEM_EXPIRATION_DATE, item.expirationDate)
            put(ITEM_STATUS, item.status)
            put(ITEM_IMAGE_PATH, item.imagePath)
        }
        val result = db.update(TABLE_ITEMS, contentValues, "$ITEM_ID = ?", arrayOf(item.id.toString()))
        db.close()
        return result > 0
    }

    /**
     * Deletes an item by ID.
     */
    fun deleteItem(itemId: Long): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_ITEMS, "$ITEM_ID = ?", arrayOf(itemId.toString()))
        db.close()
        return result > 0
    }

    /**
     * Gets an item by ID.
     */
    fun getItemById(itemId: Long): Item? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_ITEMS, null, "$ITEM_ID = ?", arrayOf(itemId.toString()), null, null, null)
        var item: Item? = null
        if (cursor.moveToFirst()) {
            item = cursorToItem(cursor)
        }
        cursor.close()
        db.close()
        return item
    }

    /**
     * Gets all available items, sorted FIFO (oldest first).
     * Supports search and filtering.
     * 
     * @param excludeSellerEmail If provided, excludes items from this seller (for marketplace view)
     * @param minPrice Minimum price filter (inclusive)
     * @param maxPrice Maximum price filter (inclusive)
     */
    fun getAllItems(
        searchQuery: String? = null,
        category: String? = null,
        needsProgramPrice: Boolean = false,
        studentEmail: String? = null,
        excludeSellerEmail: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null
    ): List<Item> {
        val db = this.readableDatabase
        val items = mutableListOf<Item>()
        
        var selection = "$ITEM_STATUS = ?"
        val selectionArgs = mutableListOf<String>()
        selectionArgs.add(Item.STATUS_AVAILABLE)
        
        // Exclude items from specific seller (to separate user's items from marketplace)
        if (!excludeSellerEmail.isNullOrBlank()) {
            selection += " AND $ITEM_SELLER_EMAIL != ?"
            selectionArgs.add(excludeSellerEmail)
        }
        
        // Add search filter
        if (!searchQuery.isNullOrBlank()) {
            selection += " AND ($ITEM_NAME LIKE ? OR $ITEM_DESCRIPTION LIKE ?)"
            val searchPattern = "%$searchQuery%"
            selectionArgs.add(searchPattern)
            selectionArgs.add(searchPattern)
        }
        
        // Add category filter
        if (!category.isNullOrBlank() && category != "All") {
            selection += " AND $ITEM_CATEGORY = ?"
            selectionArgs.add(category)
        }
        
        // Add price filters
        if (minPrice != null && minPrice >= 0) {
            selection += " AND $ITEM_PRICE >= ?"
            selectionArgs.add(minPrice.toString())
        }
        if (maxPrice != null && maxPrice > 0) {
            selection += " AND $ITEM_PRICE <= ?"
            selectionArgs.add(maxPrice.toString())
        }
        
        // Apply needs program discount (50% off for expiring items)
        var priceMultiplier = 1.0
        if (needsProgramPrice && studentEmail != null && isEnrolledInNeedsProgram(studentEmail)) {
            // Check if item is expiring soon (within 2 days)
            val currentTime = System.currentTimeMillis()
            // This is simplified - in production, parse expirationDate properly
        }
        
        // FIFO sorting: ORDER BY created_at ASC (oldest first)
        val cursor = db.query(
            TABLE_ITEMS,
            null,
            selection,
            selectionArgs.toTypedArray(),
            null,
            null,
            "$ITEM_CREATED_AT ASC" // FIFO: oldest items first
        )
        
        while (cursor.moveToNext()) {
            items.add(cursorToItem(cursor))
        }
        cursor.close()
        db.close()
        return items
    }

    /**
     * Gets items by seller email.
     */
    fun getItemsBySeller(sellerEmail: String): List<Item> {
        val db = this.readableDatabase
        val items = mutableListOf<Item>()
        val cursor = db.query(
            TABLE_ITEMS,
            null,
            "$ITEM_SELLER_EMAIL = ?",
            arrayOf(sellerEmail),
            null,
            null,
            "$ITEM_CREATED_AT DESC"
        )
        while (cursor.moveToNext()) {
            items.add(cursorToItem(cursor))
        }
        cursor.close()
        db.close()
        return items
    }

    /**
     * Marks an item as sold and records the buyer's email.
     */
    fun markItemAsSold(itemId: Long, buyerEmail: String? = null): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(ITEM_STATUS, Item.STATUS_SOLD)
            if (buyerEmail != null) {
                put(ITEM_BUYER_EMAIL, buyerEmail)
            }
        }
        val result = db.update(TABLE_ITEMS, contentValues, "$ITEM_ID = ?", arrayOf(itemId.toString()))
        db.close()
        return result > 0
    }

    /**
     * Helper method to convert cursor to Item object.
     */
    private fun cursorToItem(cursor: android.database.Cursor): Item {
        val imagePathIndex = cursor.getColumnIndex(ITEM_IMAGE_PATH)
        val imagePath = if (imagePathIndex >= 0 && !cursor.isNull(imagePathIndex)) {
            cursor.getString(imagePathIndex)
        } else {
            null
        }
        
        val buyerEmailIndex = cursor.getColumnIndex(ITEM_BUYER_EMAIL)
        val buyerEmail = if (buyerEmailIndex >= 0 && !cursor.isNull(buyerEmailIndex)) {
            cursor.getString(buyerEmailIndex)
        } else {
            null
        }
        
        return Item(
            id = cursor.getLong(cursor.getColumnIndexOrThrow(ITEM_ID)),
            sellerEmail = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_SELLER_EMAIL)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_NAME)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_DESCRIPTION)),
            price = cursor.getDouble(cursor.getColumnIndexOrThrow(ITEM_PRICE)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_CATEGORY)),
            expirationDate = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_EXPIRATION_DATE)),
            createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(ITEM_CREATED_AT)),
            status = cursor.getString(cursor.getColumnIndexOrThrow(ITEM_STATUS)),
            imagePath = imagePath,
            buyerEmail = buyerEmail
        )
    }

    // ========== NEEDS PROGRAM METHODS ==========

    /**
     * Enrolls a student in the Needs Program.
     */
    fun enrollInNeedsProgram(studentEmail: String): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(NEEDS_STUDENT_EMAIL, studentEmail)
            put(NEEDS_ENROLLED, 1)
            put(NEEDS_ENROLLMENT_DATE, System.currentTimeMillis())
        }
        val result = db.insertWithOnConflict(
            TABLE_NEEDS_PROGRAM,
            null,
            contentValues,
            SQLiteDatabase.CONFLICT_REPLACE
        )
        db.close()
        return result != -1L
    }

    /**
     * Checks if a student is enrolled in the Needs Program.
     */
    fun isEnrolledInNeedsProgram(studentEmail: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_NEEDS_PROGRAM,
            arrayOf(NEEDS_ENROLLED),
            "$NEEDS_STUDENT_EMAIL = ?",
            arrayOf(studentEmail),
            null,
            null,
            null
        )
        val enrolled = if (cursor.moveToFirst()) {
            cursor.getInt(cursor.getColumnIndexOrThrow(NEEDS_ENROLLED)) == 1
        } else {
            false
        }
        cursor.close()
        db.close()
        return enrolled
    }

    /**
     * Unenrolls a student from the Needs Program.
     */
    fun unenrollFromNeedsProgram(studentEmail: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_NEEDS_PROGRAM, "$NEEDS_STUDENT_EMAIL = ?", arrayOf(studentEmail))
        db.close()
        return result > 0
    }

    // ========== PROFILE METHODS ==========

    /**
     * Updates the student's profile picture path.
     */
    fun updateProfilePicture(email: String, profilePicturePath: String?): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_PROFILE_PICTURE, profilePicturePath)
        }
        val result = db.update(TABLE_STUDENTS, contentValues, "$COLUMN_EMAIL = ?", arrayOf(email))
        db.close()
        return result > 0
    }

    /**
     * Updates the student's full name.
     */
    fun updateStudentName(email: String, fullName: String): Boolean {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName)
        }
        val result = db.update(TABLE_STUDENTS, contentValues, "$COLUMN_EMAIL = ?", arrayOf(email))
        db.close()
        return result > 0
    }

    /**
     * Gets the student's profile picture path.
     */
    fun getProfilePicturePath(email: String): String? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_PROFILE_PICTURE),
            "$COLUMN_EMAIL = ?",
            arrayOf(email),
            null,
            null,
            null
        )
        var path: String? = null
        if (cursor.moveToFirst()) {
            val pathIndex = cursor.getColumnIndex(COLUMN_PROFILE_PICTURE)
            if (pathIndex >= 0 && !cursor.isNull(pathIndex)) {
                path = cursor.getString(pathIndex)
            }
        }
        cursor.close()
        db.close()
        return path
    }

    // ========== CART METHODS ==========

    /**
     * Checks if an item is already in the cart.
     */
    fun isItemInCart(studentEmail: String, itemId: Long): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_CART,
            arrayOf(CART_ITEM_ID),
            "$CART_STUDENT_EMAIL = ? AND $CART_ITEM_ID = ?",
            arrayOf(studentEmail, itemId.toString()),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        db.close()
        return exists
    }

    /**
     * Adds an item to the cart or updates quantity if already exists.
     */
    fun addToCart(studentEmail: String, itemId: Long, quantity: Int = 1): Boolean {
        val db = this.writableDatabase
        
        // Check if item already in cart
        val cursor = db.query(
            TABLE_CART,
            arrayOf(CART_QUANTITY),
            "$CART_STUDENT_EMAIL = ? AND $CART_ITEM_ID = ?",
            arrayOf(studentEmail, itemId.toString()),
            null, null, null
        )
        
        val exists = cursor.count > 0
        cursor.close()
        
        val contentValues = ContentValues().apply {
            put(CART_STUDENT_EMAIL, studentEmail)
            put(CART_ITEM_ID, itemId)
            put(CART_ADDED_AT, System.currentTimeMillis())
            if (exists) {
                // Update quantity
                val cursor2 = db.query(
                    TABLE_CART,
                    arrayOf(CART_QUANTITY),
                    "$CART_STUDENT_EMAIL = ? AND $CART_ITEM_ID = ?",
                    arrayOf(studentEmail, itemId.toString()),
                    null, null, null
                )
                val currentQuantity = if (cursor2.moveToFirst()) {
                    cursor2.getInt(cursor2.getColumnIndexOrThrow(CART_QUANTITY))
                } else {
                    0
                }
                cursor2.close()
                put(CART_QUANTITY, currentQuantity + quantity)
            } else {
                put(CART_QUANTITY, quantity)
            }
        }
        
        val result = db.insertWithOnConflict(
            TABLE_CART,
            null,
            contentValues,
            SQLiteDatabase.CONFLICT_REPLACE
        )
        db.close()
        return result != -1L
    }

    /**
     * Gets all items in the cart for a student.
     */
    fun getCartItems(studentEmail: String): List<Item> {
        val db = this.readableDatabase
        val items = mutableListOf<Item>()
        
        val query = """
            SELECT i.* FROM $TABLE_ITEMS i
            INNER JOIN $TABLE_CART c ON i.$ITEM_ID = c.$CART_ITEM_ID
            WHERE c.$CART_STUDENT_EMAIL = ? AND i.$ITEM_STATUS = ?
        """.trimIndent()
        
        val cursor = db.rawQuery(query, arrayOf(studentEmail, Item.STATUS_AVAILABLE))
        
        while (cursor.moveToNext()) {
            items.add(cursorToItem(cursor))
        }
        cursor.close()
        db.close()
        return items
    }

    /**
     * Removes an item from the cart.
     */
    fun removeFromCart(studentEmail: String, itemId: Long): Boolean {
        val db = this.writableDatabase
        val result = db.delete(
            TABLE_CART,
            "$CART_STUDENT_EMAIL = ? AND $CART_ITEM_ID = ?",
            arrayOf(studentEmail, itemId.toString())
        )
        db.close()
        return result > 0
    }

    /**
     * Gets the total number of items in the cart.
     */
    fun getCartCount(studentEmail: String): Int {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_CART,
            arrayOf("SUM($CART_QUANTITY) as total"),
            "$CART_STUDENT_EMAIL = ?",
            arrayOf(studentEmail),
            null, null, null
        )
        var count = 0
        if (cursor.moveToFirst()) {
            val totalIndex = cursor.getColumnIndex("total")
            if (totalIndex >= 0 && !cursor.isNull(totalIndex)) {
                count = cursor.getInt(totalIndex)
            }
        }
        cursor.close()
        db.close()
        return count
    }

    /**
     * Clears all items from the cart for a student.
     */
    fun clearCart(studentEmail: String): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_CART, "$CART_STUDENT_EMAIL = ?", arrayOf(studentEmail))
        db.close()
        return result >= 0
    }
}

