package com.lenolium.kidfinanceapp.ui.choosecat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences

class ChooseCatFragment : Fragment() {

    private var selectedCatId: Int = 1

    private lateinit var catViews: List<ImageView>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_choose_cat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnContinue = view.findViewById<TextView>(R.id.btnContinue)

        val cat1 = view.findViewById<ImageView>(R.id.cat1View)
        val cat2 = view.findViewById<ImageView>(R.id.cat2View)
        val cat3 = view.findViewById<ImageView>(R.id.cat3View)
        val cat4 = view.findViewById<ImageView>(R.id.cat4View)
        val cat5 = view.findViewById<ImageView>(R.id.cat5View)
        val cat6 = view.findViewById<ImageView>(R.id.cat6View)

        catViews = listOf(cat1, cat2, cat3, cat4, cat5, cat6)

        setSelectedCat(1)

        cat1.setOnClickListener { setSelectedCat(1) }
        cat2.setOnClickListener { setSelectedCat(2) }
        cat3.setOnClickListener { setSelectedCat(3) }
        cat4.setOnClickListener { setSelectedCat(4) }
        cat5.setOnClickListener { setSelectedCat(5) }
        cat6.setOnClickListener { setSelectedCat(6) }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnContinue.setOnClickListener {
            val prefs = UserPreferences(requireContext())
            prefs.saveSelectedCat(selectedCatId)

            val name = arguments?.getString("name") ?: ""
            val age = arguments?.getInt("age") ?: 0
            val inviteCode = arguments?.getString("inviteCode") ?: ""

            val bundle = Bundle().apply {
                putString("name", name)
                putInt("age", age)
                putString("inviteCode", inviteCode)
            }

            Toast.makeText(requireContext(), "Друг выбран", Toast.LENGTH_SHORT).show()

            findNavController().navigate(
                R.id.action_chooseCatFragment_to_registrationSuccessFragment,
                bundle
            )
        }
    }

    private fun setSelectedCat(catId: Int) {
        selectedCatId = catId

        catViews.forEachIndexed { index, imageView ->
            val isSelected = (index + 1) == catId
            imageView.alpha = if (isSelected) 1.0f else 0.55f
            imageView.background = if (isSelected) {
                requireContext().getDrawable(R.drawable.bg_cat_selected)
            } else {
                null
            }
        }
    }
}