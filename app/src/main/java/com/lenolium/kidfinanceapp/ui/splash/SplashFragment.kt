package com.lenolium.kidfinanceapp.ui.splash

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.lenolium.kidfinanceapp.R
import com.lenolium.kidfinanceapp.data.local.UserPreferences

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            val prefs = UserPreferences(requireContext())

            when {
                prefs.isChildLoggedIn() -> {
                    findNavController().navigate(R.id.action_splashFragment_to_homeFragment)
                }

                prefs.isParentLoggedIn() -> {
                    findNavController().navigate(R.id.action_splashFragment_to_parentChildrenFragment)
                }

                else -> {
                    findNavController().navigate(R.id.action_splashFragment_to_roleSelectionFragment)
                }
            }
        }, 1500)
    }
}