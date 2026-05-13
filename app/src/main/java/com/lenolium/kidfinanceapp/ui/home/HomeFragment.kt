package com.lenolium.kidfinanceapp.ui.home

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

class HomeFragment : Fragment() {

    private var isBowlFilled = false

    private val catAdvices = listOf(
        "Откладывай часть денег сразу после получения.",
        "Сначала подумай, нужна ли тебе эта покупка.",
        "Если копить понемногу, цель станет ближе.",
        "Сравнивай цены перед покупкой.",
        "Планируй, на что хочешь накопить заранее.",
        "Не трать все сразу — оставляй часть на важное.",
        "Даже маленькие накопления со временем становятся большими.",
        "Перед покупкой спроси себя: это желание или необходимость?"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = UserPreferences(requireContext())

        val btnOpenCloset = view.findViewById<TextView>(R.id.btnOpenCloset)
        val tvAdviceText = view.findViewById<TextView>(R.id.tvAdviceText)
        val adviceCard = view.findViewById<View>(R.id.homeAdviceCard)

        val ivBowl = view.findViewById<ImageView>(R.id.ivBowl)
        val ivCookie1 = view.findViewById<ImageView>(R.id.ivCookie1)
        val ivCookie2 = view.findViewById<ImageView>(R.id.ivCookie2)
        val ivCookie3 = view.findViewById<ImageView>(R.id.ivCookie3)
        val ivCat = view.findViewById<ImageView>(R.id.ivCat)

        val navHome = view.findViewById<View>(R.id.navHome)
        val navBoxes = view.findViewById<View>(R.id.navBoxes)
        val navProfile = view.findViewById<View>(R.id.navProfile)

        tvAdviceText.text =
            "Привет друг! Научись со мной контролировать свои финансы! А еще, скажу по секрету, если меня покормить, то я дам тебе ценный совет о том, как распоряжаться монетками!"

        setCurrentCatImage(ivCat, prefs.getSelectedCat(), prefs.isCatHappy())

        btnOpenCloset.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_boxesFragment)
        }

        ivBowl.setOnClickListener {
            isBowlFilled = !isBowlFilled

            val visibility = if (isBowlFilled) View.VISIBLE else View.GONE
            ivCookie1.visibility = visibility
            ivCookie2.visibility = visibility
            ivCookie3.visibility = visibility

            if (isBowlFilled) {
                prefs.setCatHappy(true)
                setCurrentCatImage(ivCat, prefs.getSelectedCat(), true)

                val newAdvice = catAdvices.random()
                tvAdviceText.text = newAdvice
                prefs.saveAdvice(newAdvice)

                Toast.makeText(requireContext(), "Котик счастлив и дал тебе совет", Toast.LENGTH_SHORT).show()
            } else {
                prefs.setCatHappy(false)
                setCurrentCatImage(ivCat, prefs.getSelectedCat(), false)

                tvAdviceText.text =
                    "Привет друг! Научись со мной контролировать свои финансы! А еще, скажу по секрету, если меня покормить, то я дам тебе ценный совет о том, как распоряжаться монетками!"

                Toast.makeText(requireContext(), "Миска снова пустая", Toast.LENGTH_SHORT).show()
            }
        }

        adviceCard.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_adviceHistoryFragment)
        }

        navHome.setOnClickListener {
            Toast.makeText(requireContext(), "Ты уже на главном экране", Toast.LENGTH_SHORT).show()
        }

        navBoxes.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_boxesFragment)
        }

        navProfile.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_profileFragment)
        }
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