package com.lenolium.kidfinanceapp.ui.parentchilddetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.model.BoxDto
import com.lenolium.kidfinanceapp.data.model.RecentTransactionDto
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ParentChildDetailsFragment : Fragment() {

    private var childId: Int = -1
    private var childName: String = ""
    private var childAge: Int = 0
    private var avatarId: Int = 1

    private lateinit var ivCat: ImageView
    private lateinit var tvChildName: TextView
    private lateinit var tvChildAge: TextView
    private lateinit var tvBalance: TextView
    private lateinit var tvGoal1: TextView
    private lateinit var tvGoal2: TextView
    private lateinit var tvGoal3: TextView
    private lateinit var tvAction1: TextView
    private lateinit var tvAction2: TextView
    private lateinit var tvAction3: TextView
    private lateinit var tvAction4: TextView
    private lateinit var tvAction5: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_parent_child_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        childId = arguments?.getInt("childId") ?: -1
        childName = arguments?.getString("childName") ?: ""
        childAge = arguments?.getInt("childAge") ?: 0
        avatarId = arguments?.getInt("avatarId") ?: 1

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnActivity = view.findViewById<TextView>(R.id.btnActivity)
        val btnStats = view.findViewById<TextView>(R.id.btnStats)

        ivCat = view.findViewById(R.id.ivCat)
        tvChildName = view.findViewById(R.id.tvChildName)
        tvChildAge = view.findViewById(R.id.tvChildAge)
        tvBalance = view.findViewById(R.id.tvBalance)

        tvGoal1 = view.findViewById(R.id.tvGoal1)
        tvGoal2 = view.findViewById(R.id.tvGoal2)
        tvGoal3 = view.findViewById(R.id.tvGoal3)

        tvAction1 = view.findViewById(R.id.tvAction1)
        tvAction2 = view.findViewById(R.id.tvAction2)
        tvAction3 = view.findViewById(R.id.tvAction3)
        tvAction4 = view.findViewById(R.id.tvAction4)
        tvAction5 = view.findViewById(R.id.tvAction5)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        tvChildName.text = childName
        tvChildAge.text = "$childAge лет"
        setCatImage()

        btnActivity.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("childId", childId)
                putString("childName", childName)
            }

            findNavController().navigate(
                R.id.action_parentChildDetailsFragment_to_activityFragment,
                bundle
            )
        }

        btnStats.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("childId", childId)
                putString("childName", childName)
            }

            findNavController().navigate(
                R.id.action_parentChildDetailsFragment_to_statsFragment,
                bundle
            )
        }

        loadChildData()
    }

    private fun setCatImage() {
        val resId = when (avatarId) {
            1 -> R.drawable.cat1
            2 -> R.drawable.cat2
            3 -> R.drawable.cat3
            4 -> R.drawable.cat4
            5 -> R.drawable.cat5
            6 -> R.drawable.cat6
            else -> R.drawable.cat1
        }

        ivCat.setImageResource(resId)
    }

    private fun loadChildData() {
        if (childId == -1) {
            Toast.makeText(requireContext(), "Ребенок не найден", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val boxesDeferred = async {
                    RetrofitClient.apiService.getBoxesByChildId(childId)
                }

                val transactionsDeferred = async {
                    RetrofitClient.apiService.getRecentTransactionsByChildId(childId)
                }

                val boxesResponse = boxesDeferred.await()
                val transactionsResponse = transactionsDeferred.await()

                if (boxesResponse.isSuccessful && boxesResponse.body() != null) {
                    renderBoxes(boxesResponse.body()!!.boxes)
                }

                if (transactionsResponse.isSuccessful && transactionsResponse.body() != null) {
                    renderTransactions(transactionsResponse.body()!!.transactions)
                } else {
                    renderEmptyTransactions()
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderBoxes(boxes: List<BoxDto>) {
        val totalBalance = boxes.sumOf { it.currentAmount }
        tvBalance.text = "Баланс: ${totalBalance.toInt()}"

        val goals = boxes
            .filter { it.boxType == "goal" }
            .filter { !it.isCompleted }
            .take(3)

        val goalViews = listOf(tvGoal1, tvGoal2, tvGoal3)
        goalViews.forEach { it.visibility = View.GONE }

        if (goals.isEmpty()) {
            tvGoal1.visibility = View.VISIBLE
            tvGoal1.text = "Активных целей пока нет"
            return
        }

        goals.forEachIndexed { index, box ->
            goalViews[index].visibility = View.VISIBLE
            val current = box.currentAmount.toInt()
            val target = (box.targetAmount ?: 0.0).toInt()
            goalViews[index].text = "${box.title}: $current/$target"
        }
    }

    private fun renderTransactions(transactions: List<RecentTransactionDto>) {
        val views = listOf(tvAction1, tvAction2, tvAction3, tvAction4, tvAction5)
        views.forEach { it.visibility = View.GONE }

        if (transactions.isEmpty()) {
            tvAction1.visibility = View.VISIBLE
            tvAction1.text = "Действий пока нет"
            return
        }

        transactions.forEachIndexed { index, item ->
            if (index < views.size) {
                views[index].visibility = View.VISIBLE
                val sign = if (item.transactionType == "income") "+" else "-"
                val target = when {
                    item.boxType == "safe" -> "сейф"
                    item.boxTitle != null -> item.boxTitle
                    else -> "копилка"
                }
                views[index].text = "${item.category} $sign${item.amount.toInt()} ($target)"
            }
        }
    }

    private fun renderEmptyTransactions() {
        tvAction1.text = "Действий пока нет"
        tvAction2.visibility = View.GONE
        tvAction3.visibility = View.GONE
        tvAction4.visibility = View.GONE
        tvAction5.visibility = View.GONE
    }
}