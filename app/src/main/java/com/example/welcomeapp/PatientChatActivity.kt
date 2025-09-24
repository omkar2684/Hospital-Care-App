package com.example.welcomeapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import com.google.firebase.storage.FirebaseStorage
import java.util.*

class PatientChatActivity : AppCompatActivity() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: Button
    private lateinit var imageButton: ImageView
    private lateinit var chatTitleText: TextView

    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<Message>()

    private lateinit var patientId: String
    private lateinit var doctorId: String
    private lateinit var doctorName: String

    private val PICK_IMAGE_REQUEST = 101
    private val db = FirebaseFirestore.getInstance()
    private val storageRef = FirebaseStorage.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_chat)

        patientId = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            Toast.makeText(this, "Patient not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        doctorId = intent.getStringExtra("receiverId") ?: run {
            Toast.makeText(this, "Missing doctor ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        doctorName = intent.getStringExtra("receiverName") ?: "Doctor"

        chatRecyclerView = findViewById(R.id.messageRecyclerView)
        messageInput = findViewById(R.id.messageEditText)
        sendButton = findViewById(R.id.sendButton)
        imageButton = findViewById(R.id.imageAttach)
        chatTitleText = findViewById(R.id.chatWithText)

        chatTitleText.text = "Chat with Dr. $doctorName"

        chatAdapter = ChatAdapter(messageList, patientId)
        chatRecyclerView.layoutManager = LinearLayoutManager(this)
        chatRecyclerView.adapter = chatAdapter

        sendButton.setOnClickListener { sendMessage() }
        imageButton.setOnClickListener { selectImageFromGallery() }

        listenForMessages()
    }

    private fun sendMessage() {
        val text = messageInput.text.toString().trim()
        if (text.isEmpty()) return

        val message = Message(
            senderId = patientId,
            receiverId = doctorId,
            message = text,
            timestamp = System.currentTimeMillis()
        )

        db.collection("messages").add(message)
        messageInput.setText("")
    }

    private fun listenForMessages() {
        db.collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) return@addSnapshotListener

                messageList.clear()
                snapshots?.forEach { doc ->
                    val msg = doc.toObject(Message::class.java)
                    if ((msg.senderId == patientId && msg.receiverId == doctorId) ||
                        (msg.senderId == doctorId && msg.receiverId == patientId)) {
                        messageList.add(msg)
                    }
                }
                chatAdapter.notifyDataSetChanged()
                chatRecyclerView.scrollToPosition(messageList.size - 1)
            }
    }

    private fun selectImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val imageUri: Uri? = data.data
            imageUri?.let { uploadImageToStorage(it) }
        }
    }

    private fun uploadImageToStorage(imageUri: Uri) {
        val imageRef = storageRef.child("chat_images/${UUID.randomUUID()}.jpg")
        imageRef.putFile(imageUri)
            .addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    val message = Message(
                        senderId = patientId,
                        receiverId = doctorId,
                        imageUrl = uri.toString(),
                        timestamp = System.currentTimeMillis()
                    )

                    db.collection("messages").add(message)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show()
            }
    }
}
