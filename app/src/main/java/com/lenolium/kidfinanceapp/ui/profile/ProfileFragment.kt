package com.lenolium.kidfinanceapp.ui.profile

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import com.lenolium.kidfinanceapp.data.local.UserPreferences
import com.lenolium.kidfinanceapp.data.model.BoxDto
import com.lenolium.kidfinanceapp.data.model.RecentTransactionDto
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var ivCatAvatar: ImageView
    private lateinit var tvNameValue: TextView
    private lateinit var tvAgeValue: TextView
    private lateinit var tvInviteCodeValue: TextView
    private lateinit var tvBalanceValue: TextView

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
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = UserPreferences(requireContext())

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        ivCatAvatar = view.findViewById(R.id.ivCatAvatar)
        tvNameValue = view.findViewById(R.id.tvNameValue)
        tvAgeValue = view.findViewById(R.id.tvAgeValue)
        tvInviteCodeValue = view.findViewById(R.id.tvInviteCodeValue)
        val btnCopyCode = view.findViewById<TextView>(R.id.btnCopyCode)

        tvBalanceValue = view.findViewById(R.id.tvBalanceValue)

        tvGoal1 = view.findViewById(R.id.tvGoal1)
        tvGoal2 = view.findViewById(R.id.tvGoal2)
        tvGoal3 = view.findViewById(R.id.tvGoal3)
        val btnMoreGoals = view.findViewById<TextView>(R.id.btnMoreGoals)

        tvAction1 = view.findViewById(R.id.tvAction1)
        tvAction2 = view.findViewById(R.id.tvAction2)
        tvAction3 = view.findViewById(R.id.tvAction3)
        tvAction4 = view.findViewById(R.id.tvAction4)
        tvAction5 = view.findViewById(R.id.tvAction5)
        val btnMoreActions = view.findViewById<TextView>(R.id.btnMoreActions)

        val navHome = view.findViewById<View>(R.id.navHome)
        val navBoxes = view.findViewById<View>(R.id.navBoxes)
        val navProfile = view.findViewById<View>(R.id.navProfile)
        val btnLogout = view.findViewById<TextView>(R.id.btnLogout)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        tvNameValue.text = prefs.getChildName() ?: "-"
        tvAgeValue.text = "${prefs.getChildAge()}"
        tvInviteCodeValue.text = prefs.getInviteCode() ?: "-"

        setCurrentCatImage(ivCatAvatar, prefs.getSelectedCat(), prefs.isCatHappy())

        btnCopyCode.setOnClickListener {
            val text = prefs.getInviteCode() ?: ""
            val clipboard =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("invite_code", text))
            Toast.makeText(requireContext(), "Код скопирован", Toast.LENGTH_SHORT).show()
        }

        btnMoreGoals.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_goalsFragment)
        }

        btnMoreActions.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_activityFragment)
        }

        btnLogout.setOnClickListener {
            prefs.clearAll()
            findNavController().navigate(R.id.roleSelectionFragment)
        }

        navHome.setOnClickListener {
            findNavController().navigate(R.id.homeFragment)
        }

        navBoxes.setOnClickListener {
            findNavController().navigate(R.id.boxesFragment)
        }

        navProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Ты уже в профиле", Toast.LENGTH_SHORT).show()
        }

        loadProfileDataFromBackend()
    }

    private fun loadProfileDataFromBackend() {
        val prefs = UserPreferences(requireContext())
        val childId = prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Не найден ребенок", Toast.LENGTH_SHORT).show()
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
                    renderProfileBoxes(boxesResponse.body()!!.boxes)
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить цели и баланс", Toast.LENGTH_SHORT).show()
                }

                if (transactionsResponse.isSuccessful && transactionsResponse.body() != null) {
                    renderRecentTransactions(transactionsResponse.body()!!.transactions)
                } else {
                    fillEmptyTransactions()
                }

            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderProfileBoxes(boxes: List<BoxDto>) {
        val totalBalance = boxes.sumOf { it.currentAmount }
        tvBalanceValue.text = totalBalance.toInt().toString()

        val goals = boxes
            .filter { it.boxType == "goal" }
            .filter { !(it.isCompleted) }
            .take(3)

        val goalViews = listOf(tvGoal1, tvGoal2, tvGoal3)
        goalViews.forEach { it.visibility = View.GONE }

        goals.forEachIndexed { index, box ->
            if (index < goalViews.size) {
                goalViews[index].visibility = View.VISIBLE
                val current = box.currentAmount.toInt()
                val target = (box.targetAmount ?: 0.0).toInt()
                goalViews[index].text = "${box.title} $current/$target"
            }
        }

        if (goals.isEmpty()) {
            tvGoal1.visibility = View.VISIBLE
            tvGoal1.text = "Пока нет активных целей накопления"
        }
    }

    private fun renderRecentTransactions(transactions: List<RecentTransactionDto>) {
        val views = listOf(tvAction1, tvAction2, tvAction3, tvAction4, tvAction5)
        views.forEach { it.visibility = View.GONE }

        if (transactions.isEmpty()) {
            tvAction1.visibility = View.VISIBLE
            tvAction1.text = "Пока действий нет"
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

    private fun fillEmptyTransactions() {
        tvAction1.text = "Пока действий нет"
        tvAction2.visibility = View.GONE
        tvAction3.visibility = View.GONE
        tvAction4.visibility = View.GONE
        tvAction5.visibility = View.GONE
    }

    private fun setCurrentCatImage(ivCat: ImageView, selectedCat: Int, isHappy: Boolean) {
        val resId = when (selectedCat) {
            1 -> if (isHappy) R.drawable.cat1_happy else R.drawable.cat1
            2 -> if (isHappy) R.drawable.cat2_happy else R.drawable.cat2
            3 -> if (isHappy) R.drawable.cat3_happy else R.drawable.cat3
            4 -> if (isHappy) R.drawable.cat4_happy else R.drawable.cat4
            5 -> if (isHappy) R.drawable.cat5_happy else R.drawable.cat5
            6 -> if (isHappy) R.drawable.cat6_happy else R.drawable.cat6
            else -> if (isHappy) R.drawable.cat1_happy else R.drawable.cat1
        }

        ivCat.setImageResource(resId)
    }
}