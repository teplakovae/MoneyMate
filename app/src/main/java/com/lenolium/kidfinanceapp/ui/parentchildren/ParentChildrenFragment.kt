package com.lenolium.kidfinanceapp.ui.parentchildren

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
import com.lenolium.kidfinanceapp.data.model.ParentChildDto
import com.lenolium.kidfinanceapp.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class ParentChildrenFragment : Fragment() {

    private lateinit var childrenContainer: LinearLayout
    private lateinit var tvEmptyChildren: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_parent_children, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val prefs = UserPreferences(requireContext())

        val btnLogout = view.findViewById<TextView>(R.id.btnLogout)

        btnLogout.setOnClickListener {
            prefs.clearAll()
            findNavController().navigate(R.id.roleSelectionFragment)
        }

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvSubtitle = view.findViewById<TextView>(R.id.tvSubtitle)
        val btnConnectChild = view.findViewById<TextView>(R.id.btnConnectChild)

        childrenContainer = view.findViewById(R.id.childrenContainer)
        tvEmptyChildren = view.findViewById(R.id.tvEmptyChildren)

        val name = prefs.getParentName() ?: "родитель"
        val role = prefs.getParentFamilyRole() ?: ""

        tvTitle.text = "Мои дети"
        tvSubtitle.text = "Здравствуйте, $name ($role)"

        btnConnectChild.setOnClickListener {
            findNavController().navigate(R.id.action_parentChildrenFragment_to_connectChildFragment)
        }

        loadChildren()
    }

    override fun onResume() {
        super.onResume()
        loadChildren()
    }

    private fun loadChildren() {
        val prefs = UserPreferences(requireContext())
        val parentId = prefs.getParentId()

        if (parentId == -1) {
            Toast.makeText(requireContext(), "Родитель не найден", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getChildrenByParentId(parentId)

                if (response.isSuccessful && response.body() != null) {
                    renderChildren(response.body()!!.children)
                } else {
                    Toast.makeText(requireContext(), "Не удалось загрузить детей", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun renderChildren(children: List<ParentChildDto>) {
        childrenContainer.removeAllViews()

        if (children.isEmpty()) {
            tvEmptyChildren.visibility = View.VISIBLE
            return
        }

        tvEmptyChildren.visibility = View.GONE

        children.forEach { child ->
            val item = TextView(requireContext()).apply {
                text = "${child.name}, ${child.age} лет"
                textSize = 20f
                setTextColor(resources.getColor(R.color.mm_purple, null))
                setBackgroundResource(R.drawable.bg_white_rounded)
                setPadding(20, 18, 20, 18)

                setOnClickListener {
                    val bundle = Bundle().apply {
                        putInt("childId", child.id)
                        putString("childName", child.name)
                        putInt("childAge", child.age)
                        putInt("avatarId", child.avatarId ?: 1)
                    }

                    findNavController().navigate(
                        R.id.action_parentChildrenFragment_to_parentChildDetailsFragment,
                        bundle
                    )
                }
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 14)
            item.layoutParams = params

            childrenContainer.addView(item)
        }
    }
}