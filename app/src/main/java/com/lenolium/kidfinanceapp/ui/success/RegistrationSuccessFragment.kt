package com.lenolium.kidfinanceapp.ui.success

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences

class RegistrationSuccessFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_registration_success, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val tvChildInfo = view.findViewById<TextView>(R.id.tvChildInfo)
        val tvCode = view.findViewById<TextView>(R.id.tvCode)
        val btnCopy = view.findViewById<TextView>(R.id.btnCopy)
        val btnContinue = view.findViewById<TextView>(R.id.btnContinue)

        val name = arguments?.getString("name") ?: ""
        val age = arguments?.getInt("age") ?: 0
        val inviteCode = arguments?.getString("inviteCode") ?: ""

        tvChildInfo.text = "$name, $age лет"
        tvCode.text = inviteCode

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnCopy.setOnClickListener {
            copyToClipboard(inviteCode)
        }

        btnContinue.setOnClickListener {
            findNavController().navigate(R.id.action_registrationSuccessFragment_to_homeFragment)
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard =
            requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("invite_code", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(requireContext(), "Код скопирован", Toast.LENGTH_SHORT).show()
    }
}