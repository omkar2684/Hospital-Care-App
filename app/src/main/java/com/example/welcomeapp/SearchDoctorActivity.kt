package com.example.welcomeapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class SearchDoctorActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var searchBar: EditText
    private lateinit var professionSpinner: Spinner
    private lateinit var hospitalSpinner: Spinner
    private lateinit var doctorRecyclerView: RecyclerView

    private lateinit var doctorAdapter: DoctorAdapter
    private var doctorList = mutableListOf<Doctor>()
    private var filteredList = mutableListOf<Doctor>()

    private val professionSet = mutableSetOf<String>()
    private val hospitalSet = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.search_doctor_screen)

        // Firebase
        db = FirebaseFirestore.getInstance()

        // Views
        searchBar = findViewById(R.id.searchBar)
        professionSpinner = findViewById(R.id.professionSpinner)
        hospitalSpinner = findViewById(R.id.hospitalSpinner)
        doctorRecyclerView = findViewById(R.id.doctorRecyclerView)

        // Adapter with onDoctorClick to open profile
        doctorAdapter = DoctorAdapter(filteredList) { doctor ->
            val intent = Intent(this, DoctorProfileActivity::class.java)
            intent.putExtra("doctor", doctor)
            startActivity(intent)
        }

        doctorRecyclerView.layoutManager = LinearLayoutManager(this)
        doctorRecyclerView.adapter = doctorAdapter

        loadDoctors()
        setupFilters()
    }

    private fun loadDoctors() {
        db.collection("doctors").get().addOnSuccessListener { snapshot ->
            doctorList.clear()
            professionSet.clear()
            hospitalSet.clear()

            for (doc in snapshot.documents) {
                val doctor = doc.toObject(Doctor::class.java)
                doctor?.let {
                    doctorList.add(it)
                    if (it.profession.isNotEmpty()) professionSet.add(it.profession)
                    if (it.hospitalType.isNotEmpty()) hospitalSet.add(it.hospitalType)
                }
            }

            setupSpinners()
            filterDoctors()
        }
    }

    private fun setupSpinners() {
        val professionList = listOf("All") + professionSet.sorted()
        val hospitalList = listOf("All") + hospitalSet.sorted()

        professionSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, professionList)
        hospitalSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, hospitalList)
    }

    private fun setupFilters() {
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = filterDoctors()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        professionSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filterDoctors()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                filterDoctors()
            }
        }

        hospitalSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filterDoctors()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                filterDoctors()
            }
        }
    }

    private fun filterDoctors() {
        val searchText = searchBar.text.toString().lowercase()
        val selectedProfession = professionSpinner.selectedItem.toString()
        val selectedHospital = hospitalSpinner.selectedItem.toString()

        filteredList.clear()

        for (doc in doctorList) {
            val matchesName = doc.name.lowercase().contains(searchText)
            val matchesProfession = selectedProfession == "All" || doc.profession == selectedProfession
            val matchesHospital = selectedHospital == "All" || doc.hospitalType == selectedHospital

            if (matchesName && matchesProfession && matchesHospital) {
                filteredList.add(doc)
            }
        }

        doctorAdapter.notifyDataSetChanged()
    }
}
