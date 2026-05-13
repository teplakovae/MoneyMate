package com.lenolium.kidfinanceapp.ui.createbox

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
import com.lenolium.kidfinanceapp.data.local.UserPreferences
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class CreateBoxFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_create_box, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnDone = view.findViewById<TextView>(R.id.btnDone)
        val etGoalTitle = view.findViewById<EditText>(R.id.etGoalTitle)
        val etTargetAmount = view.findViewById<EditText>(R.id.etTargetAmount)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnDone.setOnClickListener {
            val title = etGoalTitle.text.toString().trim()
            val amountText = etTargetAmount.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Введите цель накопления", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (amountText.isEmpty()) {
                Toast.makeText(requireContext(), "Введите сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val targetAmount = amountText.toDoubleOrNull()
            if (targetAmount == null || targetAmount <= 0) {
                Toast.makeText(requireContext(), "Сумма должна быть больше 0", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createBox(title, targetAmount)
        }
    }

    private fun createBox(title: String, targetAmount: Double) {
        val prefs = UserPreferences(requireContext())
        val childId = prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Не найден ребенок", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.createBox(
                    mapOf(
                        "childId" to childId,
                        "title" to title,
                        "targetAmount" to targetAmount
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Копилка создана", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    Toast.makeText(requireContext(), "Не удалось создать копилку", Toast.LENGTH_SHORT).show()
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