package com.example.welcomeapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class DocProfileView : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    private lateinit var nameInput: TextInputEditText
    private lateinit var professionInput: TextInputEditText
    private lateinit var hospitalTypeInput: TextInputEditText
    private lateinit var hospitalNameInput: TextInputEditText
    private lateinit var workHoursInput: TextInputEditText
    private lateinit var experienceInput: TextInputEditText
    private lateinit var infoInput: TextInputEditText
    private lateinit var editSaveButton: Button

    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_profile)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        nameInput = findViewById(R.id.nameInput)
        professionInput = findViewById(R.id.professionInput)
        hospitalTypeInput = findViewById(R.id.hospitalTypeInput)
        hospitalNameInput = findViewById(R.id.hospitalNameInput)
        workHoursInput = findViewById(R.id.workHoursInput)
        experienceInput = findViewById(R.id.experienceInput)
        infoInput = findViewById(R.id.infoInput)
        editSaveButton = findViewById(R.id.editSaveButton)

        val uid = auth.currentUser?.uid

        if (uid != null) {
            loadProfile(uid)
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
        }

        editSaveButton.setOnClickListener {
            if (isEditMode) {
                uid?.let { saveProfile(it) }
            } else {
                toggleEditMode(true)
            }
        }

        toggleEditMode(false)
    }

    private fun toggleEditMode(enabled: Boolean) {
        isEditMode = enabled
        nameInput.isEnabled = enabled
        professionInput.isEnabled = enabled
        hospitalTypeInput.isEnabled = enabled
        hospitalNameInput.isEnabled = enabled
        workHoursInput.isEnabled = enabled
        experienceInput.isEnabled = enabled
        infoInput.isEnabled = enabled
        editSaveButton.text = if (enabled) "Save Changes" else "Edit Profile"
    }

    private fun loadProfile(uid: String) {
        firestore.collection("doctors").document(uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    nameInput.setText(document.getString("name") ?: "")
                    professionInput.setText(document.getString("profession") ?: "")
                    hospitalTypeInput.setText(document.getString("hospitalType") ?: "")
                    hospitalNameInput.setText(document.getString("hospitalName") ?: "")
                    workHoursInput.setText(document.getString("workHours") ?: "")
                    experienceInput.setText(document.getString("experience") ?: "")
                    infoInput.setText(document.getString("info") ?: "")
                } else {
                    Toast.makeText(this, "Profile not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfile(uid: String) {
        val updatedProfile = mapOf(
            "name" to nameInput.text.toString().trim(),
            "profession" to professionInput.text.toString().trim(),
            "hospitalType" to hospitalTypeInput.text.toString().trim(),
            "hospitalName" to hospitalNameInput.text.toString().trim(),
            "workHours" to workHoursInput.text.toString().trim(),
            "experience" to experienceInput.text.toString().trim(),
            "info" to infoInput.text.toString().trim()
        )

        // Try to update first
        firestore.collection("doctors").document(uid)
            .update(updatedProfile)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                toggleEditMode(false)
            }
            .addOnFailureListener { e ->
                // If update fails (e.g., doc doesn't exist), fallback to set with merge
                firestore.collection("doctors").document(uid)
                    .set(updatedProfile, SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(this, "Profile created/updated", Toast.LENGTH_SHORT).show()
                        toggleEditMode(false)
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to save profile", Toast.LENGTH_SHORT).show()
                    }
            }
    }
}
