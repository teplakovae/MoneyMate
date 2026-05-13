package com.lenolium.kidfinanceapp.ui.boxes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

class BoxesFragment : Fragment() {

    private var currentGoalBoxesCount = 0
    private lateinit var tvBalanceValue: TextView
    private lateinit var tvSafeBalance: TextView
    private lateinit var btnAddNewBox: TextView

    private lateinit var slotViews: List<View>
    private lateinit var titleViews: List<TextView>
    private lateinit var amountViews: List<TextView>

    private lateinit var safeContainer: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_boxes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvBalanceValue = view.findViewById(R.id.tvBalanceValue)
        tvSafeBalance = view.findViewById(R.id.tvSafeBalance)
        btnAddNewBox = view.findViewById(R.id.btnAddNewBox)
        safeContainer = view.findViewById(R.id.safeContainer)

        slotViews = listOf(
            view.findViewById(R.id.boxSlot1),
            view.findViewById(R.id.boxSlot2),
            view.findViewById(R.id.boxSlot3),
            view.findViewById(R.id.boxSlot4),
            view.findViewById(R.id.boxSlot5),
            view.findViewById(R.id.boxSlot6),
            view.findViewById(R.id.boxSlot7)
        )

        titleViews = listOf(
            view.findViewById(R.id.tvBox1Title),
            view.findViewById(R.id.tvBox2Title),
            view.findViewById(R.id.tvBox3Title),
            view.findViewById(R.id.tvBox4Title),
            view.findViewById(R.id.tvBox5Title),
            view.findViewById(R.id.tvBox6Title),
            view.findViewById(R.id.tvBox7Title)
        )

        amountViews = listOf(
            view.findViewById(R.id.tvBox1Amount),
            view.findViewById(R.id.tvBox2Amount),
            view.findViewById(R.id.tvBox3Amount),
            view.findViewById(R.id.tvBox4Amount),
            view.findViewById(R.id.tvBox5Amount),
            view.findViewById(R.id.tvBox6Amount),
            view.findViewById(R.id.tvBox7Amount)
        )

        val navHome = view.findViewById<View>(R.id.navHome)
        val navBoxes = view.findViewById<View>(R.id.navBoxes)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        btnAddNewBox.setOnClickListener {
            if (currentGoalBoxesCount >= 7) {
                Toast.makeText(
                    requireContext(),
                    "Можно создать максимум 7 копилок",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            findNavController().navigate(R.id.action_boxesFragment_to_createBoxFragment)
        }

        navHome.setOnClickListener {
            findNavController().navigateUp()
        }

        navBoxes.setOnClickListener {
            Toast.makeText(requireContext(), "Ты уже в шкафу-копилке", Toast.LENGTH_SHORT).show()
        }

        navProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        loadBoxes()
    }

    private fun loadBoxes() {
        val prefs = UserPreferences(requireContext())
        val childId = prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Ребенок не найден", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getBoxesByChildId(childId)

                if (response.isSuccessful && response.body() != null) {
                    val boxes = response.body()!!.boxes
                    currentGoalBoxesCount = boxes.count { it.boxType == "goal" }
                    renderBoxes(boxes)
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить копилки", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderBoxes(boxes: List<BoxDto>) {
        val safe = boxes.find { it.boxType == "safe" }
        val goals = boxes.filter { it.boxType == "goal" && !it.isCompleted }.take(7)

        val totalBalance = boxes.sumOf { it.currentAmount }
        tvBalanceValue.text = totalBalance.toInt().toString()

        tvSafeBalance.text = safe?.currentAmount?.toInt()?.toString() ?: "0"

        slotViews.forEach { it.visibility = View.GONE }

        goals.forEachIndexed { index, box ->
            if (index < slotViews.size) {
                slotViews[index].visibility = View.VISIBLE
                titleViews[index].text = box.title
                amountViews[index].text = box.currentAmount.toInt().toString()

                slotViews[index].setOnClickListener {
                    val bundle = Bundle().apply {
                        putInt("boxId", box.id)
                        putString("boxTitle", box.title)
                        putDouble("targetAmount", box.targetAmount ?: 0.0)
                        putDouble("currentAmount", box.currentAmount)
                        putBoolean("isSafe", false)
                    }

                    findNavController().navigate(
                        R.id.action_boxesFragment_to_boxDetailsFragment,
                        bundle
                    )
                }
            }
        }

        if (safe != null) {
            safeContainer.setOnClickListener {
                val bundle = Bundle().apply {
                    putInt("boxId", safe.id)
                    putString("boxTitle", "Сейф")
                    putDouble("targetAmount", 0.0)
                    putDouble("currentAmount", safe.currentAmount)
                    putBoolean("isSafe", true)
                }

                findNavController().navigate(
                    R.id.action_boxesFragment_to_boxDetailsFragment,
                    bundle
                )
            }
        }
    }
}