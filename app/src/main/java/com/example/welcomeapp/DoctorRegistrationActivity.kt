package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DoctorRegistrationActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.doctor_registration_screen)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        val nameInput = findViewById<EditText>(R.id.nameInput)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordInput = findViewById<EditText>(R.id.confirmPasswordInput)
        val professionInput = findViewById<EditText>(R.id.professionInput)
        val hospitalTypeInput = findViewById<EditText>(R.id.hospitalTypeInput)
        val hospitalNameInput = findViewById<EditText>(R.id.hospitalNameInput)
        val workHoursInput = findViewById<EditText>(R.id.workHoursInput)
        val experienceInput = findViewById<EditText>(R.id.experienceInput)
        val infoInput = findViewById<EditText>(R.id.infoInput)
        val registerButton = findViewById<Button>(R.id.doctorRegisterButton)

        registerButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "All fields except Info are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (professionInput.text.isNullOrBlank() ||
                hospitalTypeInput.text.isNullOrBlank() ||
                hospitalNameInput.text.isNullOrBlank() ||
                workHoursInput.text.isNullOrBlank() ||
                experienceInput.text.isNullOrBlank()) {
                Toast.makeText(this, "All fields except Info are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerButton.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid ?: return@addOnCompleteListener

                        val doctorData = hashMapOf(
                            "uid" to uid,
                            "email" to email,
                            "name" to name,
                            "profession" to professionInput.text.toString().trim(),
                            "hospitalType" to hospitalTypeInput.text.toString().trim(),
                            "hospitalName" to hospitalNameInput.text.toString().trim(),
                            "workHours" to workHoursInput.text.toString().trim(),
                            "experience" to experienceInput.text.toString().trim(),
                            "info" to infoInput.text.toString().trim(),
                            "userType" to "doctor",
                            "createdAt" to System.currentTimeMillis()
                        )

                        firestore.collection("doctors").document(uid)
                            .set(doctorData)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Doctor registered successfully", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, DoctorDashboardActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener {
                                registerButton.isEnabled = true
                                Toast.makeText(this, "Firestore error: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                    } else {
                        registerButton.isEnabled = true
                        Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
