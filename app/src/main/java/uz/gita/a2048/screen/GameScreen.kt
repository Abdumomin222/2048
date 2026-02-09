package uz.gita.a2048.screen

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Looper
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.gita.a2048.R
import uz.gita.a2048.databinding.GameScreen2Binding
import uz.gita.a2048.listener.MyTouchListener
import uz.gita.a2048.repository.Repository
import uz.gita.a2048.source.AppPreferences
import uz.gita.a2048.utils.SideEnum
import uz.gita.a2048.utils.getBackgroundRes
import android.os.Handler
import androidx.appcompat.app.AlertDialog
import androidx.navigation.fragment.findNavController

class GameScreen : Fragment(R.layout.game_screen2) {

    private val views = ArrayList<ArrayList<TextView>>()
    private val repository = Repository()
    private val binding by viewBinding(GameScreen2Binding::bind)
    private var score = 0
    private var bestScore = 0
    private var step = 0
    private var timeUpdateHandler: Handler? = null
    private var timeUpdateRunnable: Runnable? = null
    private val pref: AppPreferences by lazy { AppPreferences.getInstance() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AppPreferences.init(requireContext())
        loadViews()
        loadSavedState()
        showMatrix()
        loadScore()
        startTimeUpdates()
        restartBtn()
        touchListener()

        val newGame = arguments?.getBoolean("newGame")
        if (newGame == true) {
            repository.restartGame()
            restartViews()
            showMatrix()
            saveGameState()
        }
        if (step == 0){
            pref.isContinued = false
        }
    }

    private var isDialogShown = false

    private fun showWinDialog() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Tabriklaymiz! 🎉")
            .setMessage("Siz o‘yinni yutdingiz!")
            .setCancelable(false)
            .setPositiveButton("Yangi o‘yin") { d, _ ->
                repository.restartGame()
                restartViews()
                showMatrix()
                pref.isContinued = false
                isDialogShown = false
                d.dismiss()
            }
            .setNegativeButton("Chiqish") { d, _ ->
                findNavController().popBackStack()
                pref.isContinued = false

            }
            .create()

        dialog.show()
        pref.isContinued = false
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun touchListener() {
        val myTouchListener = MyTouchListener(requireContext())
        myTouchListener.setMoveListener { side ->
            when (side) {
                SideEnum.RIGHT -> repository.moveRight()
                SideEnum.LEFT -> repository.moveLeft()
                SideEnum.UP -> repository.moveUp()
                SideEnum.DOWN -> repository.moveDown()
            }

            step++
            showMatrix()
            score = repository.calculateScore()
            binding.score.text = "Score\n$score"
            binding.moves.text = "$step STEP"
            if (score > bestScore) {
                bestScore = score
                binding.bestScore.text = "Best Score\n$bestScore"
            }

            saveGameState()

//            if (repository.checkWin()) {
////                showWinDialog()
//                return@setMoveListener
//            }

            if (!isDialogShown && repository.isGameOver()) {
                isDialogShown = true
                showWinDialog()
                return@setMoveListener
            }

        }

        binding.container.setOnTouchListener(myTouchListener)
    }

    private fun loadViews() {
        for (i in 0 until 4) {
            val ls = ArrayList<TextView>(4)
            val linearRef = binding.container.getChildAt(i) as LinearLayoutCompat
            for (j in 0 until 4) {
                val textView = linearRef.getChildAt(j) as TextView
                ls.add(textView)
            }
            views.add(ls)
        }
    }


    private fun showMatrix() {
        val matrix = repository.getMatrix()
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                views[i][j].text = if (matrix[i][j] != 0) matrix[i][j].toString() else ""
                views[i][j].setBackgroundResource(matrix[i][j].getBackgroundRes())
            }
        }
    }

    private fun loadScore() {
        binding.score.text = "Score\n$score"
        binding.bestScore.text = "Best Score\n$bestScore"
        binding.moves.text = "$step STEP"
        binding.timee.text = repository.getElapsedTimeFormatted()
    }

    private fun restartBtn() {
        binding.replace.setOnClickListener {
            repository.restartGame()
            restartViews()
            showMatrix()
            saveGameState()
            loadViews()
            pref.isContinued = false
        }
    }

    private fun restartViews() {
        score = 0
        step = 0
        loadScore()
    }

    private fun loadSavedState() {
        repository.loadMatrix(pref.matrix)
        score = pref.score
        bestScore = pref.bestScore
        step = pref.steps
        repository.setStartTimeFromSaved(pref.gameTime)
        if (repository.isMatrixEmpty()) {
            repository.newGame()
        }
    }

    private fun saveGameState() {
        pref.saveGameState(
            score = score,
            bestScore = bestScore,
            time = repository.getElapsedTime(),
            steps = step,
            matrix = repository.getMatrix(),
            isContinued = true
        )
    }

    private fun startTimeUpdates() {
        stopTimeUpdates()
        timeUpdateHandler = Handler(Looper.getMainLooper())
        timeUpdateRunnable = object : Runnable {
            override fun run() {
                binding.timee.text = repository.getElapsedTimeFormatted()
                timeUpdateHandler?.postDelayed(this, 1000)
            }
        }
        timeUpdateHandler?.post(timeUpdateRunnable!!)
    }

    private fun stopTimeUpdates() {
        timeUpdateHandler?.removeCallbacks(timeUpdateRunnable ?: return)
        timeUpdateRunnable = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        saveGameState()
        stopTimeUpdates()
    }
}