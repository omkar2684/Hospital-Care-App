package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ViewProfileActivity : AppCompatActivity() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.view_profile_screen)

        val nameText = findViewById<TextView>(R.id.profileName)
        val emailText = findViewById<TextView>(R.id.profileEmail)
        val phoneText = findViewById<TextView>(R.id.profilePhone)
        val birthdayText = findViewById<TextView>(R.id.profileBirthday)
        val genderText = findViewById<TextView>(R.id.profileGender)

        val uid = auth.currentUser?.uid ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                nameText.text = doc.getString("name") ?: "N/A"
                emailText.text = doc.getString("email") ?: "N/A"
                phoneText.text = doc.getString("phone") ?: "N/A"
                birthdayText.text = doc.getString("birthday") ?: "N/A"
                genderText.text = doc.getString("gender") ?: "N/A"
            }

        findViewById<TextView>(R.id.editProfileButton).setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
    }
}
