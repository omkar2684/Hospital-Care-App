package com.example.welcomeapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class EditProfileActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var birthdayEditText: EditText
    private lateinit var genderSpinner: Spinner
    private lateinit var emailEditText: EditText
    private lateinit var saveButton: Button

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val userId = auth.currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.edit_profile_screen)

        nameEditText = findViewById(R.id.editName)
        phoneEditText = findViewById(R.id.editPhone)
        birthdayEditText = findViewById(R.id.editBirthday)
        genderSpinner = findViewById(R.id.editGenderSpinner)
        emailEditText = findViewById(R.id.editEmail)
        saveButton = findViewById(R.id.saveButton)

        setupGenderSpinner()
        setupBirthdayPicker()
        loadProfile()

        saveButton.setOnClickListener {
            saveProfile()
        }
    }

    private fun setupGenderSpinner() {
        val genders = arrayOf("Select Gender", "Male", "Female", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, genders)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = adapter
    }

    private fun setupBirthdayPicker() {
        birthdayEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    birthdayEditText.setText(String.format("%02d/%02d/%04d", day, month + 1, year))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun loadProfile() {
        val user = auth.currentUser
        if (user == null || userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                nameEditText.setText(doc.getString("name") ?: "")
                phoneEditText.setText(doc.getString("phone") ?: "")
                birthdayEditText.setText(doc.getString("birthday") ?: "")
                emailEditText.setText(user.email ?: "")

                val gender = doc.getString("gender") ?: ""
                val index = (genderSpinner.adapter as ArrayAdapter<String>).getPosition(gender)
                if (index >= 0) genderSpinner.setSelection(index)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfile() {
        val name = nameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val birthday = birthdayEditText.text.toString().trim()
        val gender = genderSpinner.selectedItem.toString()
        val newEmail = emailEditText.text.toString().trim()
        val currentUser = auth.currentUser
        val currentEmail = currentUser?.email

        if (userId == null || currentUser == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isEmpty() || phone.isEmpty() || birthday.isEmpty() || gender == "Select Gender" || newEmail.isEmpty()) {
            Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
            return
        }

        val userMap = mapOf(
            "name" to name,
            "phone" to phone,
            "birthday" to birthday,
            "gender" to gender
        )

        db.collection("users").document(userId).update(userMap)
            .addOnSuccessListener {
                if (newEmail != currentEmail) {
                    val isEmailPasswordUser = currentUser.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
                    if (isEmailPasswordUser) {
                        showReAuthDialog(currentEmail!!, newEmail)
                    } else {
                        Toast.makeText(this, "Email can only be updated for Email/Password accounts", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update profile: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }


    private fun showReAuthDialog(currentEmail: String, newEmail: String) {
        val passwordInput = EditText(this).apply {
            hint = "Enter your current password"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("Re-authenticate to change email")
            .setMessage("Please enter your password to continue.")
            .setView(passwordInput)
            .setPositiveButton("Confirm") { _, _ ->
                val password = passwordInput.text.toString()
                if (password.isNotEmpty()) {
                    reauthenticateAndUpdateEmail(currentEmail, password, newEmail)
                } else {
                    Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun reauthenticateAndUpdateEmail(currentEmail: String, password: String, newEmail: String) {
        val user = auth.currentUser ?: return

        val credential = EmailAuthProvider.getCredential(currentEmail, password)

        user.reauthenticate(credential)
            .addOnCompleteListener { reauthTask ->
                if (reauthTask.isSuccessful) {
                    Log.d("EditProfile", "Re-authentication successful")
                    user.updateEmail(newEmail)
                        .addOnCompleteListener { updateTask ->
                            if (updateTask.isSuccessful) {
                                Log.d("EditProfile", "Email updated successfully")
                                Toast.makeText(this, "Email updated successfully", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Log.e("EditProfile", "Email update failed: ${updateTask.exception?.message}")
                                Toast.makeText(this, "Email update failed: ${updateTask.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Log.e("EditProfile", "Re-authentication failed: ${reauthTask.exception?.message}")
                    Toast.makeText(this, "Re-authentication failed: ${reauthTask.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}
