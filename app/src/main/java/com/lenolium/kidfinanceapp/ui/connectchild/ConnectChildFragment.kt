package com.lenolium.kidfinanceapp.ui.connectchild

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
import com.lenolium.kidfinanceapp.data.model.ConnectChildRequest
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class ConnectChildFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_connect_child, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnContinue = view.findViewById<TextView>(R.id.btnContinue)
        val etInviteCode = view.findViewById<EditText>(R.id.etInviteCode)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnContinue.setOnClickListener {
            val code = etInviteCode.text.toString().trim()

            if (code.isEmpty()) {
                Toast.makeText(requireContext(), "Введите код приглашения", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            connectChild(code)
        }
    }

    private fun connectChild(inviteCode: String) {
        val prefs = UserPreferences(requireContext())
        val parentId = prefs.getParentId()

        if (parentId == -1) {
            Toast.makeText(requireContext(), "Родитель не найден", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.connectChildToParent(
                    ConnectChildRequest(
                        parentId = parentId,
                        inviteCode = inviteCode
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Ребенок подключен", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    val errorText = response.errorBody()?.string() ?: "Не удалось подключить ребенка"
                    Toast.makeText(requireContext(), errorText, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}