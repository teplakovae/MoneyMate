package com.lenolium.kidfinanceapp.ui.advicehistory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences

class AdviceHistoryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_advice_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val adviceContainer = view.findViewById<LinearLayout>(R.id.adviceContainer)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val prefs = UserPreferences(requireContext())
        val advices = prefs.getAdvices()

        if (advices.isEmpty()) {
            val textView = TextView(requireContext()).apply {
                text = "Пока советов нет. Покорми котика, и он поделится первым советом!"
                textSize = 18f
                setTextColor(resources.getColor(R.color.mm_yellow, null))
            }
            adviceContainer.addView(textView)
            return
        }

        advices.forEach { advice ->
            val textView = TextView(requireContext()).apply {
                text = "• $advice"
                textSize = 18f
                setTextColor(resources.getColor(R.color.mm_yellow, null))
                setPadding(0, 0, 0, 24)
            }
            adviceContainer.addView(textView)
        }
    }
}