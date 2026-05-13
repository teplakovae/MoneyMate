package com.lenolium.kidfinanceapp.ui.parentregistration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences
import com.lenolium.kidfinanceapp.data.model.RegisterParentRequest
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class ParentRegistrationFragment : Fragment() {

    private val roles = listOf(
        "мама",
        "папа",
        "бабушка",
        "дедушка",
        "тетя",
        "дядя",
        "брат",
        "сестра"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_parent_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnContinue = view.findViewById<TextView>(R.id.btnContinue)
        val etName = view.findViewById<EditText>(R.id.etParentName)
        val spinnerRole = view.findViewById<Spinner>(R.id.spinnerFamilyRole)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            roles
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRole.adapter = adapter

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            val familyRole = spinnerRole.selectedItem.toString()

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Введите имя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerParent(name, familyRole)
        }
    }

    private fun registerParent(name: String, familyRole: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registerParent(
                    RegisterParentRequest(
                        name = name,
                        familyRole = familyRole
                    )
                )

                if (response.isSuccessful && response.body() != null) {
                    val parent = response.body()!!.parent

                    val prefs = UserPreferences(requireContext())
                    prefs.saveParentData(
                        parentId = parent.id,
                        name = parent.name,
                        familyRole = parent.familyRole
                    )

                    Toast.makeText(requireContext(), "Родитель зарегистрирован", Toast.LENGTH_SHORT).show()

                    findNavController().navigate(
                        R.id.action_parentRegistrationFragment_to_parentChildrenFragment
                    )
                } else {
                    val errorText = response.errorBody()?.string() ?: "Ошибка регистрации родителя"
                    Toast.makeText(requireContext(), errorText, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}