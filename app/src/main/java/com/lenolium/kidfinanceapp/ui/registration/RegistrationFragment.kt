package com.lenolium.kidfinanceapp.ui.registration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.model.RegisterChildRequest
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import com.lenolium.kidfinanceapp.data.local.UserPreferences

class RegistrationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnContinue = view.findViewById<TextView>(R.id.btnContinue)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etAge = view.findViewById<EditText>(R.id.etAge)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            val ageText = etAge.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Введите имя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (ageText.isEmpty()) {
                Toast.makeText(requireContext(), "Введите возраст", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val age = ageText.toIntOrNull()
            if (age == null) {
                Toast.makeText(requireContext(), "Возраст должен быть числом", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerChild(name, age)
        }
    }

    private fun registerChild(name: String, age: Int) {
        val request = RegisterChildRequest(
            name = name,
            age = age,
            avatarId = 1
        )

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.registerChild(request)

                if (response.isSuccessful && response.body() != null) {
                    val child = response.body()!!.child

                    val prefs = UserPreferences(requireContext())
                    prefs.saveChildData(
                        childId = child.id,
                        name = child.name,
                        age = child.age,
                        inviteCode = child.inviteCode
                    )

                    val bundle = Bundle().apply {
                        putString("name", child.name)
                        putInt("age", child.age)
                        putString("inviteCode", child.inviteCode)
                    }

                    findNavController().navigate(
                        R.id.action_registrationFragment_to_chooseCatFragment,
                        bundle
                    )

                } else {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка регистрации",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Ошибка сети: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}