package uz.gita.a2048.screen

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.a2048.R
import uz.gita.a2048.databinding.GameScreen2Binding
import uz.gita.a2048.databinding.GameScreen2Binding.bind
import uz.gita.a2048.databinding.InfoScreenBinding
import kotlin.random.Random
import androidx.core.net.toUri

class InfoScreen : Fragment(R.layout.info_screen){

    private val binding by viewBinding(InfoScreenBinding::bind)


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tgLink.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW)
        intent.data = "https://t.me/Abdumomin_2002".toUri()
        startActivity(intent)
        }
    }

}