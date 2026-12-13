package com.example.firebaseapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.firebaseapp.databinding.ActivityAddEmployeeBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEmployeeBinding
    private lateinit var dbRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbRef = FirebaseDatabase.getInstance().getReference("Employees")

        binding.btnSave.setOnClickListener {
            saveEmployeeData()
        }
    }

    private fun saveEmployeeData() {
        val empName = binding.etName.text.toString()
        val empEmail = binding.etEmail.text.toString()
        val empAge = binding.etAge.text.toString()
        val empSalary = binding.etSalary.text.toString()

        var error = false

        if (empName.isEmpty()) {
            binding.etName.error = "Nama tidak boleh kosong!"
            error = true
        }
        if (empEmail.isEmpty()) {
            binding.etEmail.error = "Email tidak boleh kosong!"
            error = true
        }
        if (empAge.isEmpty()) {
            binding.etAge.error = "Umur tidak boleh kosong!"
            error = true
        }
        if (empSalary.isEmpty()) {
            binding.etSalary.error = "Pendapatan tidak boleh kosong!"
            error = true
        }

        if (error) return

        fun isValidEmail(email: String): Boolean {
            return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        }

        if (!isValidEmail(empEmail)) {
            binding.etEmail.error = "Email tidak valid"
            return
        }

        val intAge: Int
        val longSalary: Long
        try {
            intAge = empAge.toInt()
            longSalary = empSalary.toLong()
        } catch (_: NumberFormatException) {
            Toast.makeText(
                this, "Data umur atau pendapatan bukan angka!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val empID = dbRef.push().key!!
        val employee = EmployeeModel(
            empID, empName, empEmail, intAge,
            longSalary
        )

        dbRef.child(empID).setValue(employee)
            .addOnCompleteListener {
                Toast.makeText(
                    this, "Data inserted successfully",
                    Toast.LENGTH_SHORT
                ).show()
                binding.etName.text.clear()
                binding.etEmail.text.clear()
                binding.etAge.text.clear()
                binding.etSalary.text.clear()
            }
            .addOnFailureListener { err ->
                Toast.makeText(
                    this, "Error : ${err.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
