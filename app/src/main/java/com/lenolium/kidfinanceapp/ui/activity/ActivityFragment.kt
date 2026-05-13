package com.lenolium.kidfinanceapp.ui.activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences
import com.lenolium.kidfinanceapp.data.model.RecentTransactionDto
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class ActivityFragment : Fragment() {

    private lateinit var activityContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_activity, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)

        val tvActivityTitle = view.findViewById<TextView>(R.id.tvActivityTitle)
        val childName = arguments?.getString("childName")

        tvActivityTitle.text = if (childName.isNullOrBlank()) {
            "Моя активность"
        } else {
            "Активность $childName"
        }

        activityContainer = view.findViewById(R.id.activityContainer)

        val navHome = view.findViewById<View>(R.id.navHome)
        val navBoxes = view.findViewById<View>(R.id.navBoxes)
        val navProfile = view.findViewById<View>(R.id.navProfile)
        val btnStats = view.findViewById<TextView>(R.id.btnStats)

        btnStats.setOnClickListener {
            findNavController().navigate(R.id.action_activityFragment_to_statsFragment)
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        navHome.setOnClickListener {
            findNavController().navigate(R.id.homeFragment)
        }

        navBoxes.setOnClickListener {
            findNavController().navigate(R.id.boxesFragment)
        }

        navProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        loadAllTransactions()
    }

    private fun loadAllTransactions() {
        val prefs = UserPreferences(requireContext())

        val childId = arguments?.getInt("childId") ?: prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Не найден ребенок", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getAllTransactionsByChildId(childId)

                if (response.isSuccessful && response.body() != null) {
                    renderTransactions(response.body()!!.transactions)
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить активность", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderTransactions(transactions: List<RecentTransactionDto>) {
        activityContainer.removeAllViews()

        if (transactions.isEmpty()) {
            val emptyView = TextView(requireContext()).apply {
                text = "Пока действий нет"
                textSize = 18f
                setTextColor(resources.getColor(R.color.mm_yellow, null))
            }
            activityContainer.addView(emptyView)
            return
        }

        transactions.forEach { item ->
            val card = layoutInflater.inflate(R.layout.item_activity, activityContainer, false)

            val tvTitle = card.findViewById<TextView>(R.id.tvActivityTitle)
            val tvAmount = card.findViewById<TextView>(R.id.tvActivityAmount)
            val tvCategory = card.findViewById<TextView>(R.id.tvActivityCategory)
            val tvDate = card.findViewById<TextView>(R.id.tvActivityDate)

            val sign = if (item.transactionType == "income") "+" else "-"
            val target = when {
                item.boxType == "safe" -> "Сейф"
                item.boxTitle != null -> item.boxTitle
                else -> "Копилка"
            }

            tvTitle.text = target
            tvAmount.text = "$sign${item.amount.toInt()}"
            tvCategory.text = item.category
            tvDate.text = item.operationDate

            activityContainer.addView(card)
        }
    }
}