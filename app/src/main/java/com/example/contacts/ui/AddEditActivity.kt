package com.example.contacts.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.contacts.data.Contact
import com.example.contacts.databinding.ActivityAddEditContactBinding
import com.example.contacts.viewmodel.ContViewModel

class AddEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditContactBinding
    private val contactViewModel: ContViewModel by viewModels()

    private var contact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEditContactBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val contactId = intent.getIntExtra("CONTACT_ID", -1).takeIf { it != -1 }

        if (contactId != null) {
            title = "Edit Contact"
            loadContact(contactId)
        } else {
            title = "Add Contact"
        }

        binding.btnSave.setOnClickListener {
            saveContact()
        }

        binding.btnDelete.setOnClickListener {
            deleteContact()
        }
    }

    private fun loadContact(id: Int) {
        contactViewModel.getContactById(id).observe(this) { contact ->
            this.contact = contact
            contact?.let {
                binding.etName.setText(it.name)
                binding.etSurname.setText(it.surname)
                binding.etEmail.setText(it.email)
                binding.etPhone.setText(it.phone)
            }
        }
    }

    private fun saveContact() {
        val name = binding.etName.text.toString().trim()
        val surname = binding.etSurname.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show()
            return
        }

        val contactToSave = contact?.copy(
            name = name,
            surname = surname,
            email = email,
            phone = phone
        ) ?: Contact(
            name = name,
            surname = surname,
            email = email,
            phone = phone
        )

        if (contact == null) {
            contactViewModel.insert(contactToSave)
        } else {
            contactViewModel.update(contactToSave)
        }

        finish()
    }

    private fun deleteContact() {
        contact?.let {
            contactViewModel.delete(it)
            finish()
        }
    }
}