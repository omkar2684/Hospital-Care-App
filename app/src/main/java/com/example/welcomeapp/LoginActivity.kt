package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var socialLoginButton: Button
    private lateinit var signupLink: TextView
    private lateinit var rememberMeCheckbox: CheckBox
    private lateinit var otpLoginButton: Button
    private lateinit var switchToDoctorLoginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_screen)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        signupLink = findViewById(R.id.signupLink)
        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox)
        socialLoginButton = findViewById(R.id.socialLoginButton)
        otpLoginButton = findViewById(R.id.otpLoginButton)
        switchToDoctorLoginButton = findViewById(R.id.switchToDoctorLoginButton)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                        fetchUserProfile(uid)
                    } else {
                        Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        socialLoginButton.setOnClickListener {
            Toast.makeText(this, "Google Sign-In not implemented yet", Toast.LENGTH_SHORT).show()
        }

        otpLoginButton.setOnClickListener {
            startActivity(Intent(this, OtpLoginActivity::class.java))
        }

        switchToDoctorLoginButton.setOnClickListener {
            startActivity(Intent(this, DoctorLoginActivity::class.java))
            finish()
        }
    }

    private fun fetchUserProfile(uid: String) {
        firestore.collection("users").document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val userType = document.getString("userType")
                    if (userType != "patient") {
                        Toast.makeText(this, "Please use the Doctor login screen.", Toast.LENGTH_SHORT).show()
                        auth.signOut()
                        return@addOnSuccessListener
                    }

                    // ✅ Save role to SharedPreferences
                    val sharedPref = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    sharedPref.edit().putString("user_role", "patient").apply()

                    val name = document.getString("name") ?: ""
                    Toast.makeText(this, "Welcome $name", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Patient profile not found. Please register again.", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                    startActivity(Intent(this, RegistrationActivity::class.java))
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile: ${it.message}", Toast.LENGTH_SHORT).show()
                auth.signOut()
                startActivity(Intent(this, RegistrationActivity::class.java))
                finish()
            }
    }
}
