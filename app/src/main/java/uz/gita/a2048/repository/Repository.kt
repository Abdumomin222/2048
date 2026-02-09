package uz.gita.a2048.repository

import android.os.Handler
import android.os.Looper
import uz.gita.a2048.source.AppPreferences
import kotlin.random.Random

class Repository {

    private val pref = AppPreferences.getInstance()
    private var matrix = arrayOf(
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0)
    )

    fun getMatrix() = matrix

    fun loadMatrix(savedMatrix: Array<Array<Int>>) {
        matrix = savedMatrix
    }

    fun isMatrixEmpty(): Boolean {
        return matrix.all { row -> row.all { it == 0 } }
    }

    fun newGame() {
        matrix = emptyMatrix()
        addElement()
        addElement()
        startGame()
    }

    private fun addElement() {
        val ls = ArrayList<Int>(16)
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                if (matrix[i][j] == 0) ls.add(i * 4 + j)
            }
        }
        if (ls.isEmpty()) return
        val randomIndex = Random.nextInt(ls.size)
        matrix[ls[randomIndex] / 4][ls[randomIndex] % 4] = 2
    }

    fun moveLeft() {
        val workerMatrix = emptyMatrix()
        for (i in 0 until 4) {
            var isAdded = false
            val ls = ArrayList<Int>()
            for (j in 0 until 4) {
                if (matrix[i][j] != 0) {
                    if (ls.isEmpty()) ls.add(matrix[i][j])
                    else {
                        if (matrix[i][j] == ls.last()) {
                            if (isAdded) {
                                ls.add(matrix[i][j])
                                isAdded = false
                            } else {
                                ls[ls.lastIndex] = 2 * ls.last()
                                isAdded = true
                            }
                        } else {
                            ls.add(matrix[i][j])
                            isAdded = false
                        }
                    }
                }
            }
            for (k in ls.indices) {
                workerMatrix[i][k] = ls[k]
            }
        }
        matrix = workerMatrix
        addElement()
    }

    fun moveRight() {
        val workerMatrix = emptyMatrix()
        for (i in 0 until 4) {
            var isAdded = false
            val ls = ArrayList<Int>()
            for (j in 3 downTo 0) {
                if (matrix[i][j] != 0) {
                    if (ls.isEmpty()) ls.add(matrix[i][j])
                    else {
                        if (matrix[i][j] == ls.last()) {
                            if (isAdded) {
                                ls.add(matrix[i][j])
                                isAdded = false
                            } else {
                                ls[ls.lastIndex] = 2 * ls.last()
                                isAdded = true
                            }
                        } else {
                            ls.add(matrix[i][j])
                            isAdded = false
                        }
                    }
                }
            }
            ls.reverse()
            for (k in ls.indices) {
                workerMatrix[i][4 - ls.size + k] = ls[k]
            }
        }
        matrix = workerMatrix
        addElement()
    }

    fun moveUp() {
        val workerMatrix = emptyMatrix()
        for (j in 0 until 4) {
            var isAdded = false
            val ls = ArrayList<Int>()
            for (i in 0 until 4) {
                if (matrix[i][j] != 0) {
                    if (ls.isEmpty()) {
                        ls.add(matrix[i][j])
                    } else {
                        if (matrix[i][j] == ls.last()) {
                            if (isAdded) {
                                ls.add(matrix[i][j])
                                isAdded = false
                            } else {
                                ls[ls.lastIndex] = 2 * ls.last()
                                isAdded = true
                            }
                        } else {
                            ls.add(matrix[i][j])
                            isAdded = false
                        }
                    }
                }
            }
            for (k in ls.indices) {
                workerMatrix[k][j] = ls[k]
            }
        }
        matrix = workerMatrix
        addElement()
    }

    fun moveDown() {
        val workerMatrix = emptyMatrix()
        for (j in 0 until 4) {
            var isAdded = false
            val ls = ArrayList<Int>()
            for (i in 3 downTo 0) {
                if (matrix[i][j] != 0) {
                    if (ls.isEmpty()) {
                        ls.add(matrix[i][j])
                    } else {
                        if (matrix[i][j] == ls.last()) {
                            if (isAdded) {
                                ls.add(matrix[i][j])
                                isAdded = false
                            } else {
                                ls[ls.lastIndex] = 2 * ls.last()
                                isAdded = true
                            }
                        } else {
                            ls.add(matrix[i][j])
                            isAdded = false
                        }
                    }
                }
            }
            ls.reverse()
            for (k in ls.indices) {
                workerMatrix[4 - ls.size + k][j] = ls[k]
            }
        }
        matrix = workerMatrix
        addElement()
    }

    fun isGameOver(): Boolean {
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                if (matrix[i][j] == 0) return false
            }
        }
        for (i in 0 until 4) {
            for (j in 0 until 3) {
                if (matrix[i][j] == matrix[i][j + 1]) return false
            }
        }
        for (j in 0 until 4) {
            for (i in 0 until 3) {
                if (matrix[i][j] == matrix[i + 1][j]) return false
            }
        }
        return true
    }

    fun checkWin(): Boolean {
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                if (matrix[i][j] == 2048) return true
            }
        }
        return false
    }

    fun restartGame() {
        matrix = emptyMatrix()
        addElement()
        addElement()
        startGame()
    }

    private fun emptyMatrix() = arrayOf(
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0),
        arrayOf(0, 0, 0, 0)
    )

    fun calculateScore(): Int {
        var sum = 0
        for (i in 0 until 4) {
            for (j in 0 until 4) {
                val value = matrix[i][j]
                if (value > 2) {
                    sum += value
                }
            }
        }
        return sum
    }

    var startTime: Long = System.currentTimeMillis()

    fun startGame() {
        startTime = System.currentTimeMillis()
    }

    fun getElapsedTime(): Long = System.currentTimeMillis() - startTime

    fun getElapsedTimeFormatted(): String {
        val elapsedMillis = getElapsedTime()
        val seconds = (elapsedMillis / 1000) % 60
        val minutes = (elapsedMillis / 1000) / 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    fun setStartTimeFromSaved(savedElapsed: Long) {
        startTime = System.currentTimeMillis() - savedElapsed
    }

    private var timerHandler: Handler? = null
    private var timerRunnable: Runnable? = null

    fun startTimerUpdates(callback: (String) -> Unit) {
        stopTimerUpdates()
        timerHandler = Handler(Looper.getMainLooper())
        timerRunnable = object : Runnable {
            override fun run() {
                callback(getElapsedTimeFormatted())
                timerHandler?.postDelayed(this, 1000)
            }
        }
        timerHandler?.post(timerRunnable!!)
    }

    fun stopTimerUpdates() {
        timerHandler?.removeCallbacks(timerRunnable ?: return)
        timerRunnable = null
    }
}