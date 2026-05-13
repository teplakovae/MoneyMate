package com.lenolium.kidfinanceapp.ui.role

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import android.widget.TextView

class RoleSelectionFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_role_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnChild = view.findViewById<TextView>(R.id.btnChild)
        val btnParent = view.findViewById<TextView>(R.id.btnParent)

        btnChild.setOnClickListener {
            findNavController().navigate(R.id.action_roleSelectionFragment_to_registrationFragment)
        }

        btnParent.setOnClickListener {
            findNavController().navigate(R.id.action_roleSelectionFragment_to_parentRegistrationFragment)
        }
    }
}