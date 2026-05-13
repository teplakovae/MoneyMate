package com.lenolium.kidfinanceapp.ui.boxdetails

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import java.time.LocalDate
import androidx.appcompat.app.AlertDialog

class BoxDetailsFragment : Fragment() {

    private val incomeCategories = arrayOf(
        "Карманные деньги",
        "Подарок",
        "Награда",
        "Нашел деньги",
        "Другое"
    )

    private val expenseCategories = arrayOf(
        "Сладости",
        "Игрушки",
        "Еда",
        "Транспорт",
        "Развлечения",
        "Другое"
    )

    private var boxId: Int = -1
    private var childId: Int = -1
    private var boxTitle: String = ""
    private var targetAmount: Double = 0.0
    private var currentAmount: Double = 0.0
    private var isSafe: Boolean = false

    private lateinit var tvTitle: TextView
    private lateinit var tvCurrentAmount: TextView
    private lateinit var tvTargetAmount: TextView
    private lateinit var etAmount: EditText
    private lateinit var btnDelete: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_box_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = UserPreferences(requireContext())
        childId = prefs.getChildId()

        boxId = arguments?.getInt("boxId") ?: -1
        boxTitle = arguments?.getString("boxTitle") ?: ""
        targetAmount = arguments?.getDouble("targetAmount") ?: 0.0
        currentAmount = arguments?.getDouble("currentAmount") ?: 0.0
        isSafe = arguments?.getBoolean("isSafe") ?: false

        val btnBack = view.findViewById<TextView>(R.id.btnBack)
        val btnDeposit = view.findViewById<TextView>(R.id.btnDeposit)
        val btnWithdraw = view.findViewById<TextView>(R.id.btnWithdraw)
        btnDelete = view.findViewById(R.id.btnDelete)

        tvTitle = view.findViewById(R.id.tvTitle)
        tvCurrentAmount = view.findViewById(R.id.tvCurrentAmount)
        tvTargetAmount = view.findViewById(R.id.tvTargetAmount)
        etAmount = view.findViewById(R.id.etAmount)

        tvTitle.text = boxTitle
        tvCurrentAmount.text = "Сейчас: ${currentAmount.toInt()}"

        if (isSafe) {
            tvTargetAmount.text = "Это твой сейф для свободных денег"
            btnDelete.visibility = View.GONE
        } else {
            tvTargetAmount.text = "Цель: ${targetAmount.toInt()}"
            btnDelete.visibility = View.VISIBLE
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnDeposit.setOnClickListener {
            val amount = etAmount.text.toString().trim().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showCategoryDialog(
                title = "Выбери категорию дохода",
                categories = incomeCategories
            ) { category ->
                addIncome(amount, category)
            }
        }

        btnWithdraw.setOnClickListener {
            val amount = etAmount.text.toString().trim().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showCategoryDialog(
                title = "Выбери категорию расхода",
                categories = expenseCategories
            ) { category ->
                addExpense(amount, category)
            }
        }

        btnDelete.setOnClickListener {
            deleteBox()
        }
    }

    private fun showCategoryDialog(
        title: String,
        categories: Array<String>,
        onCategorySelected: (String) -> Unit
    ) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setItems(categories) { dialog, which ->
                onCategorySelected(categories[which])
                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun addIncome(amount: Double, category: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.addIncome(
                    mapOf(
                        "childId" to childId,
                        "boxId" to boxId,
                        "category" to category,
                        "amount" to amount,
                        "comment" to "из экрана копилки",
                        "operationDate" to LocalDate.now().toString()
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Пополнение выполнено", Toast.LENGTH_SHORT).show()
                    currentAmount += amount
                    tvCurrentAmount.text = "Сейчас: ${currentAmount.toInt()}"
                    etAmount.setText("")
                } else {
                    val errorText = response.errorBody()?.string() ?: "Не удалось пополнить"
                    Toast.makeText(requireContext(), errorText, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun addExpense(amount: Double, category: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.addExpense(
                    mapOf(
                        "childId" to childId,
                        "boxId" to boxId,
                        "category" to category,
                        "amount" to amount,
                        "comment" to "из экрана копилки",
                        "operationDate" to LocalDate.now().toString()
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Деньги сняты", Toast.LENGTH_SHORT).show()
                    currentAmount -= amount
                    tvCurrentAmount.text = "Сейчас: ${currentAmount.toInt()}"
                    etAmount.setText("")
                } else {
                    val errorText = response.errorBody()?.string() ?: "Не удалось снять деньги"
                    Toast.makeText(requireContext(), errorText, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun deleteBox() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.deleteBox(boxId)

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Копилка удалена", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                } else {
                    val errorText = response.errorBody()?.string() ?: "Не удалось удалить копилку"
                    Toast.makeText(requireContext(), errorText, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}