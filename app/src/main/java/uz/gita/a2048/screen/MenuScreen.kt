package uz.gita.a2048.screen

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.a2048.R
import uz.gita.a2048.databinding.MenuScreenBinding
import uz.gita.a2048.source.AppPreferences
private const val NEW_GAME = "newGame"

class MenuScreen : Fragment(R.layout.menu_screen) {
    private val binding by viewBinding(MenuScreenBinding::bind)
    private val pref: AppPreferences by lazy { AppPreferences.getInstance() }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppPreferences.init(requireContext())


        binding.infoButton.setOnClickListener {
            findNavController().navigate(R.id.action_menuScreen_to_infoScreen)
        }

        binding.newGameButton.setOnClickListener {
            findNavController().navigate(R.id.action_menuScreen_to_gameScreen, bundleOf(NEW_GAME to true))
            pref.isContinued = false
        }



        if (pref.isContinued) {

            binding.continueButton.visibility = View.VISIBLE
        } else {
            binding.continueButton.visibility = View.INVISIBLE

        }
            binding.continueButton.setOnClickListener {
                findNavController().navigate(R.id.action_menuScreen_to_gameScreen)
            }


    }

}