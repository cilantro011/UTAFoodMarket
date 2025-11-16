# UTA Food Market - Android App

An Android application built with Kotlin for University of Texas at Arlington (UTA) students. The app provides a secure login and registration system using SQLite for local data storage.

## 📋 Features

- **Student Registration**: Register with UTA email (@mavs.uta.edu) validation
- **Student Login**: Secure login with credential verification
- **Dashboard**: Welcome screen displaying student information
- **SQLite Database**: Local data storage for student information
- **Material Design**: Clean, modern UI using Material Design components

## 🏗️ Project Structure

```
UTAFoodMarket/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/utafoodmarket/
│   │       │   ├── LoginActivity.kt          # Login screen activity
│   │       │   ├── RegisterActivity.kt        # Registration screen activity
│   │       │   ├── DashboardActivity.kt      # Dashboard/welcome screen activity
│   │       │   └── database/
│   │       │       └── UTADatabaseHelper.kt   # SQLite database helper class
│   │       ├── res/
│   │       │   └── layout/
│   │       │       ├── activity_login.xml     # Login screen layout
│   │       │       ├── activity_register.xml  # Registration screen layout
│   │       │       └── activity_dashboard.xml # Dashboard screen layout
│   │       └── AndroidManifest.xml            # App configuration
│   └── build.gradle.kts                      # App dependencies
└── README.md                                  # This file
```

## 🛠️ Technologies Used

- **Kotlin**: Programming language
- **AndroidX**: Modern Android libraries
- **SQLiteOpenHelper**: Local database management
- **Material Design Components**: UI components
- **ConstraintLayout**: Layout management

## 📱 Activities

### 1. LoginActivity
- **Purpose**: Student authentication
- **Features**:
  - Email and password input fields
  - UTA email domain validation (@mavs.uta.edu)
  - Credential verification against SQLite database
  - Navigation to registration screen
  - Error message display

### 2. RegisterActivity
- **Purpose**: New student registration
- **Features**:
  - Full name input
  - UTA email input with domain validation
  - Password input (minimum 8 characters)
  - Confirm password validation
  - Email uniqueness check
  - Data storage in SQLite database
  - Navigation to login screen after successful registration

### 3. DashboardActivity
- **Purpose**: Welcome screen after successful login
- **Features**:
  - Personalized welcome message with student name
  - Student email display
  - Logout functionality

## 🗄️ Database Schema

### Database: `uta_students.db`

### Table: `students`

| Column      | Type    | Constraints                    |
|-------------|---------|--------------------------------|
| id          | INTEGER | PRIMARY KEY AUTOINCREMENT      |
| full_name   | TEXT    | NOT NULL                       |
| email       | TEXT    | UNIQUE NOT NULL                |
| password    | TEXT    | NOT NULL                       |

### Database Functions

- `insertStudent(fullName, email, password)`: Inserts a new student record
- `checkStudentCredentials(email, password)`: Validates login credentials
- `checkEmailExists(email)`: Checks if email is already registered
- `getStudentName(email)`: Retrieves student name by email

## 📝 Step-by-Step Guide to Run the Project

### Prerequisites
1. **Android Studio**: Download and install [Android Studio](https://developer.android.com/studio) (latest version recommended)
2. **JDK**: Java Development Kit 11 or higher
3. **Android SDK**: Minimum SDK 24 (Android 7.0), Target SDK 36

### Setup Instructions

1. **Open the Project**
   - Launch Android Studio
   - Click "Open" or "File" → "Open"
   - Navigate to the `UTAFoodMarket` folder
   - Click "OK" to open the project

2. **Sync Gradle Files**
   - Android Studio will automatically prompt to sync Gradle files
   - If not, click "Sync Now" or go to "File" → "Sync Project with Gradle Files"
   - Wait for the sync to complete (this may take a few minutes on first run)

3. **Check Dependencies**
   - The following dependencies should be automatically downloaded:
     - `androidx.appcompat:appcompat:1.6.1`
     - `com.google.android.material:material:1.11.0`
     - `androidx.constraintlayout:constraintlayout:2.1.4`
     - `androidx.core:core-ktx:1.10.1`

4. **Set Up Emulator or Physical Device**
   
   **Option A: Android Emulator**
   - Click "Tools" → "Device Manager"
   - Click "Create Device"
   - Select a device (e.g., Pixel 5)
   - Download a system image (API 24 or higher recommended)
   - Click "Finish" to create the emulator

   **Option B: Physical Device**
   - Enable Developer Options on your Android device:
     - Go to "Settings" → "About Phone"
     - Tap "Build Number" 7 times
   - Enable USB Debugging:
     - Go to "Settings" → "Developer Options"
     - Enable "USB Debugging"
   - Connect device via USB
   - Allow USB debugging when prompted

5. **Run the App**
   - Select your device/emulator from the device dropdown (top toolbar)
   - Click the green "Run" button (▶) or press `Shift + F10`
   - Wait for the app to build and install
   - The app will launch automatically

## 🧪 Testing the App

### Test Registration
1. Launch the app (LoginActivity opens first)
2. Click "Don't have an account? Register"
3. Fill in the registration form:
   - **Full Name**: Enter your name (e.g., "John Doe")
   - **UTA Email**: Enter email ending with @mavs.uta.edu (e.g., "john.doe@mavs.uta.edu")
   - **Password**: Enter password (minimum 8 characters, e.g., "password123")
   - **Confirm Password**: Re-enter the same password
4. Click "Register"
5. You should see a success message and be redirected to the login screen

### Test Login
1. On the login screen, enter:
   - **Email**: The email you registered with
   - **Password**: The password you used during registration
2. Click "Login"
3. You should be redirected to the Dashboard showing "Welcome, [Your Name]!"

### Test Validation
Try these scenarios to test validation:
- **Invalid Email**: Try registering with a non-UTA email (should show error)
- **Short Password**: Try password less than 8 characters (should show error)
- **Mismatched Passwords**: Enter different passwords in confirm field (should show error)
- **Duplicate Email**: Try registering the same email twice (should show error)
- **Wrong Credentials**: Try logging in with wrong password (should show error)

## 🔒 Security Notes

**Important**: The current implementation stores passwords as plain text for simplicity. In a production environment, you should:

1. **Hash Passwords**: Use secure hashing algorithms like bcrypt or Argon2
   ```kotlin
   // Example (requires bcrypt library):
   val hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt())
   ```

2. **Compare Hashed Passwords**: When checking credentials:
   ```kotlin
   // Example:
   BCrypt.checkpw(inputPassword, storedHashedPassword)
   ```

3. **Add Additional Security**: Consider implementing:
   - Password strength requirements
   - Account lockout after failed attempts
   - Session management
   - Data encryption at rest

## 📚 Code Comments

All major code sections are commented to explain:
- Purpose of each class and function
- Database operations
- Validation logic
- Navigation flow
- Security considerations

## 🐛 Troubleshooting

### Build Errors
- **Gradle Sync Failed**: 
  - Check internet connection
  - Go to "File" → "Invalidate Caches" → "Invalidate and Restart"
  - Try "File" → "Sync Project with Gradle Files"

### App Crashes
- **Database Errors**: Clear app data:
  - Go to device "Settings" → "Apps" → "UTAFoodMarket" → "Clear Data"
- **Layout Errors**: Ensure all XML files are properly formatted

### Emulator Issues
- **Slow Performance**: 
  - Enable hardware acceleration in AVD settings
  - Allocate more RAM to the emulator
  - Use a physical device for better performance

## 📄 License

This project is created for educational purposes.

## 👨‍💻 Development

### Key Components Explained

#### UTADatabaseHelper.kt
- Extends `SQLiteOpenHelper` to manage database operations
- Creates `uta_students.db` database on first launch
- Provides methods for CRUD operations on student data

#### LoginActivity.kt
- Validates UTA email format
- Checks credentials against database
- Handles navigation to registration and dashboard

#### RegisterActivity.kt
- Validates all input fields
- Enforces password requirements
- Checks email uniqueness
- Stores new student data

#### DashboardActivity.kt
- Displays personalized welcome message
- Shows student information
- Provides logout functionality

## 📞 Support

For issues or questions, please refer to the code comments or Android Studio documentation.

---

**Built with ❤️ for UTA Students**


