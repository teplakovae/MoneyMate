package com.lenolium.kidfinanceapp.ui.goals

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
import com.lenolium.kidfinanceapp.data.model.BoxDto
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class GoalsFragment : Fragment() {

    private lateinit var activeGoalsContainer: LinearLayout
    private lateinit var archivedGoalsContainer: LinearLayout
    private lateinit var tvNoActiveGoals: TextView
    private lateinit var tvNoArchivedGoals: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_goals, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)

        activeGoalsContainer = view.findViewById(R.id.activeGoalsContainer)
        archivedGoalsContainer = view.findViewById(R.id.archivedGoalsContainer)
        tvNoActiveGoals = view.findViewById(R.id.tvNoActiveGoals)
        tvNoArchivedGoals = view.findViewById(R.id.tvNoArchivedGoals)

        val navHome = view.findViewById<View>(R.id.navHome)
        val navBoxes = view.findViewById<View>(R.id.navBoxes)
        val navProfile = view.findViewById<View>(R.id.navProfile)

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

        loadGoals()
    }

    private fun loadGoals() {
        val prefs = UserPreferences(requireContext())
        val childId = prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Не найден ребенок", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getBoxesByChildId(childId)

                if (response.isSuccessful && response.body() != null) {
                    renderGoals(response.body()!!.boxes)
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить цели", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderGoals(boxes: List<BoxDto>) {
        activeGoalsContainer.removeAllViews()
        archivedGoalsContainer.removeAllViews()

        val goals = boxes.filter { it.boxType == "goal" }
        val activeGoals = goals.filter { !it.isCompleted }
        val archivedGoals = goals.filter { it.isCompleted }

        if (activeGoals.isEmpty()) {
            tvNoActiveGoals.visibility = View.VISIBLE
        } else {
            tvNoActiveGoals.visibility = View.GONE
            activeGoals.forEach { box ->
                val item = createGoalItem(box)
                activeGoalsContainer.addView(item)
            }
        }

        if (archivedGoals.isEmpty()) {
            tvNoArchivedGoals.visibility = View.VISIBLE
        } else {
            tvNoArchivedGoals.visibility = View.GONE
            archivedGoals.forEach { box ->
                val item = createGoalItem(box)
                archivedGoalsContainer.addView(item)
            }
        }
    }

    private fun createGoalItem(box: BoxDto): View {
        val itemView = layoutInflater.inflate(R.layout.item_goal, null)

        val tvGoalTitle = itemView.findViewById<TextView>(R.id.tvGoalTitle)
        val tvGoalAmount = itemView.findViewById<TextView>(R.id.tvGoalAmount)
        val tvGoalStatus = itemView.findViewById<TextView>(R.id.tvGoalStatus)

        val current = box.currentAmount.toInt()
        val target = (box.targetAmount ?: 0.0).toInt()

        tvGoalTitle.text = box.title
        tvGoalAmount.text = "$current/$target"
        tvGoalStatus.text = if (box.isCompleted) "Архивная цель" else "Активная цель"

        return itemView
    }
}