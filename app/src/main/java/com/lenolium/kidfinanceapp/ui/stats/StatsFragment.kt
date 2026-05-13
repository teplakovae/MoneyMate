package com.lenolium.kidfinanceapp.ui.stats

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
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class StatsFragment : Fragment() {

    private enum class PeriodType {
        DAY,
        MONTH,
        YEAR
    }

    private var currentPeriodType = PeriodType.DAY
    private var selectedDate: LocalDate = LocalDate.now()
    private var allTransactions: List<RecentTransactionDto> = emptyList()

    private lateinit var btnDay: TextView
    private lateinit var btnMonth: TextView
    private lateinit var btnYear: TextView
    private lateinit var tvSelectedPeriod: TextView
    private lateinit var tvPeriodSummary: TextView
    private lateinit var tvTopIncome: TextView
    private lateinit var tvTopExpense: TextView
    private lateinit var tvAdvice: TextView
    private lateinit var incomeCategoriesContainer: LinearLayout
    private lateinit var expenseCategoriesContainer: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val tvStatsTitle = view.findViewById<TextView>(R.id.tvStatsTitle)
        val childName = arguments?.getString("childName")

        tvStatsTitle.text = if (childName.isNullOrBlank()) {
            "Моя статистика"
        } else {
            "Статистика $childName"
        }

        val btnPrevPeriod = view.findViewById<TextView>(R.id.btnPrevPeriod)
        val btnNextPeriod = view.findViewById<TextView>(R.id.btnNextPeriod)

        btnDay = view.findViewById(R.id.btnDay)
        btnMonth = view.findViewById(R.id.btnMonth)
        btnYear = view.findViewById(R.id.btnYear)
        tvSelectedPeriod = view.findViewById(R.id.tvSelectedPeriod)
        tvPeriodSummary = view.findViewById(R.id.tvPeriodSummary)
        tvTopIncome = view.findViewById(R.id.tvTopIncome)
        tvTopExpense = view.findViewById(R.id.tvTopExpense)
        tvAdvice = view.findViewById(R.id.tvAdvice)
        incomeCategoriesContainer = view.findViewById(R.id.incomeCategoriesContainer)
        expenseCategoriesContainer = view.findViewById(R.id.expenseCategoriesContainer)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnDay.setOnClickListener {
            currentPeriodType = PeriodType.DAY
            updateStatsForSelectedPeriod()
        }

        btnMonth.setOnClickListener {
            currentPeriodType = PeriodType.MONTH
            updateStatsForSelectedPeriod()
        }

        btnYear.setOnClickListener {
            currentPeriodType = PeriodType.YEAR
            updateStatsForSelectedPeriod()
        }

        btnPrevPeriod.setOnClickListener {
            selectedDate = when (currentPeriodType) {
                PeriodType.DAY -> selectedDate.minusDays(1)
                PeriodType.MONTH -> selectedDate.minusMonths(1)
                PeriodType.YEAR -> selectedDate.minusYears(1)
            }
            updateStatsForSelectedPeriod()
        }

        btnNextPeriod.setOnClickListener {
            selectedDate = when (currentPeriodType) {
                PeriodType.DAY -> selectedDate.plusDays(1)
                PeriodType.MONTH -> selectedDate.plusMonths(1)
                PeriodType.YEAR -> selectedDate.plusYears(1)
            }
            updateStatsForSelectedPeriod()
        }

        loadStats()
    }

    private fun loadStats() {
        val prefs = UserPreferences(requireContext())

        val childId = arguments?.getInt("childId") ?: prefs.getChildId()

        if (childId == -1) {
            Toast.makeText(requireContext(), "Ребенок не найден", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getAllTransactionsByChildId(childId)

                if (response.isSuccessful && response.body() != null) {
                    allTransactions = response.body()!!.transactions
                    updateStatsForSelectedPeriod()
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить статистику", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateStatsForSelectedPeriod() {
        updatePeriodButtons()
        updatePeriodTitle()

        val filtered = allTransactions.filter { transaction ->
            val date = parseDate(transaction.createdAt)
            if (date == null) {
                false
            } else {
                isInSelectedPeriod(date)
            }
        }

        renderStats(filtered)
    }

    private fun isInSelectedPeriod(date: LocalDate): Boolean {
        return when (currentPeriodType) {
            PeriodType.DAY -> date.isEqual(selectedDate)
            PeriodType.MONTH ->
                date.year == selectedDate.year && date.monthValue == selectedDate.monthValue
            PeriodType.YEAR ->
                date.year == selectedDate.year
        }
    }

    private fun updatePeriodTitle() {
        tvSelectedPeriod.text = when (currentPeriodType) {
            PeriodType.DAY -> {
                val day = selectedDate.dayOfMonth.toString().padStart(2, '0')
                val month = selectedDate.monthValue.toString().padStart(2, '0')
                "$day.$month.${selectedDate.year}"
            }

            PeriodType.MONTH -> {
                val monthName = selectedDate.month
                    .getDisplayName(TextStyle.FULL_STANDALONE, Locale("ru"))
                "${monthName.replaceFirstChar { it.uppercase() }} ${selectedDate.year}"
            }

            PeriodType.YEAR -> {
                selectedDate.year.toString()
            }
        }
    }

    private fun updatePeriodButtons() {
        val selectedAlpha = 1.0f
        val unselectedAlpha = 0.55f

        btnDay.alpha = if (currentPeriodType == PeriodType.DAY) selectedAlpha else unselectedAlpha
        btnMonth.alpha = if (currentPeriodType == PeriodType.MONTH) selectedAlpha else unselectedAlpha
        btnYear.alpha = if (currentPeriodType == PeriodType.YEAR) selectedAlpha else unselectedAlpha
    }

    private fun renderStats(transactions: List<RecentTransactionDto>) {
        val incomeTransactions = transactions.filter { it.transactionType == "income" }
        val expenseTransactions = transactions.filter { it.transactionType == "expense" }

        val totalIncome = incomeTransactions.sumOf { it.amount }
        val totalExpense = expenseTransactions.sumOf { it.amount }
        val result = totalIncome - totalExpense

        tvPeriodSummary.text =
            "Доходы: +${totalIncome.toInt()}\nРасходы: -${totalExpense.toInt()}\nИтог: ${result.toInt()}"

        val incomeByCategory = sumByCategory(incomeTransactions)
        val expenseByCategory = sumByCategory(expenseTransactions)

        if (incomeByCategory.isNotEmpty()) {
            val top = incomeByCategory.first()
            tvTopIncome.text = "Главный источник дохода: ${top.first} (+${top.second.toInt()})"
        } else {
            tvTopIncome.text = "Главный источник дохода: пока нет данных"
        }

        if (expenseByCategory.isNotEmpty()) {
            val top = expenseByCategory.first()
            tvTopExpense.text = "Больше всего расходов: ${top.first} (-${top.second.toInt()})"
            tvAdvice.text =
                "Совет: за выбранный период больше всего монеток ушло на «${top.first}». Подумай, можно ли тратить на это чуть меньше."
        } else {
            tvTopExpense.text = "Больше всего расходов: пока нет данных"
            tvAdvice.text =
                "Совет: за выбранный период расходов нет. Это хороший повод продолжать копить!"
        }

        renderCategoryList(incomeCategoriesContainer, incomeByCategory, "+")
        renderCategoryList(expenseCategoriesContainer, expenseByCategory, "-")
    }

    private fun sumByCategory(items: List<RecentTransactionDto>): List<Pair<String, Double>> {
        return items
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
    }

    private fun renderCategoryList(
        container: LinearLayout,
        items: List<Pair<String, Double>>,
        prefix: String
    ) {
        container.removeAllViews()

        if (items.isEmpty()) {
            val emptyView = TextView(requireContext()).apply {
                text = "Пока нет данных"
                textSize = 16f
                setTextColor(resources.getColor(R.color.mm_yellow, null))
            }
            container.addView(emptyView)
            return
        }

        items.forEach { item ->
            val textView = TextView(requireContext()).apply {
                text = "${item.first}: $prefix${item.second.toInt()}"
                textSize = 16f
                setTextColor(resources.getColor(R.color.mm_purple, null))
                setBackgroundResource(R.drawable.bg_yellow_rounded)
                setPadding(14, 14, 14, 14)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 12)
            textView.layoutParams = params

            container.addView(textView)
        }
    }

    private fun parseDate(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null

        return try {
            java.time.OffsetDateTime.parse(value)
                .atZoneSameInstant(java.time.ZoneId.systemDefault())
                .toLocalDate()
        } catch (e: Exception) {
            try {
                java.time.LocalDateTime.parse(value.take(19)).toLocalDate()
            } catch (e2: Exception) {
                try {
                    LocalDate.parse(value.take(10))
                } catch (e3: Exception) {
                    null
                }
            }
        }
    }
}