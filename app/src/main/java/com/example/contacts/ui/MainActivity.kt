package com.example.contacts.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contacts.databinding.ActivityMainBinding
import com.example.contacts.viewmodel.ContViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val contactViewModel: ContViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ContAdapter { contact ->
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("CONTACT_ID", contact.id)
            startActivity(intent)
        }

        binding.recyclerViewContacts.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewContacts.adapter = adapter

        contactViewModel.allContacts.observe(this) { contacts ->
            adapter.submitList(contacts)
        }

        binding.searchViewContacts.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val text = newText ?: ""

                if (text.isEmpty()) {
                    contactViewModel.allContacts.observe(this@MainActivity) {
                        adapter.submitList(it)
                    }
                } else {
                    contactViewModel.searchContacts(text)
                        .observe(this@MainActivity) {
                            adapter.submitList(it)
                        }
                }
                return true
            }
        })

        binding.fabAddContact.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }
    }
}


