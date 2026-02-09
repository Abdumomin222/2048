package uz.gita.a2048.source

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private const val PREF_NAME = "app_pref"
private const val PREF_SCORE = "pref_score"
private const val PREF_BEST_SCORE = "pref_best_score"
private const val PREF_TIME = "pref_time"
private const val PREF_STEP = "pref_step"
private const val PREF_MATRIX = "pref_matrix"

private const val PREF_IS_CONTINUED = "pref_is_continued"

class AppPreferences private constructor() {

    companion object {
        @Volatile
        private var instance: AppPreferences? = null
        private lateinit var pref: SharedPreferences
        private val gson = Gson()
        private val matrixType = object : TypeToken<Array<Array<Int>>>() {}.type

        fun init(context: Context) {
            if (!this::pref.isInitialized) {
                pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            }
        }

        fun getInstance(): AppPreferences {
            return instance ?: synchronized(this) {
                instance ?: AppPreferences().also { instance = it }
            }
        }
    }

    // Score uchun
    var score: Int
        get() = pref.getInt(PREF_SCORE, 0)
        set(value) = pref.edit().putInt(PREF_SCORE, value).apply()

    // Best score uchun
    var bestScore: Int
        get() = pref.getInt(PREF_BEST_SCORE, 0)
        set(value) = pref.edit().putInt(PREF_BEST_SCORE, value).apply()

    var gameTime: Long
        get() = pref.getLong(PREF_TIME, 0L)
        set(value) = pref.edit().putLong(PREF_TIME, value).apply()

    var steps: Int
        get() = pref.getInt(PREF_STEP, 0)
        set(value) = pref.edit().putInt(PREF_STEP, value).apply()

    var matrix: Array<Array<Int>>
        get() {
            val json = pref.getString(PREF_MATRIX, null)
            return if (json != null) {
                gson.fromJson(json, matrixType)
            } else {
                arrayOf(
                    arrayOf(0, 0, 0, 0),
                    arrayOf(0, 0, 0, 0),
                    arrayOf(0, 0, 0, 0),
                    arrayOf(0, 0, 0, 0)
                )
            }
        }
        set(value) {
            val json = gson.toJson(value)
            pref.edit().putString(PREF_MATRIX, json).apply()
        }

    var isContinued: Boolean
        get() = pref.getBoolean(PREF_IS_CONTINUED, false)
        set(value) = pref.edit().putBoolean(PREF_IS_CONTINUED, value).apply()


    fun clearAll() {
        pref.edit().clear().apply()
    }

    fun saveGameState(
        score: Int,
        bestScore: Int,
        time: Long,
        steps: Int,
        matrix: Array<Array<Int>>,
        isContinued: Boolean
    ) {
        this.score = score
        this.bestScore = bestScore
        this.gameTime = time
        this.steps = steps
        this.matrix = matrix
        this.isContinued = isContinued
    }
}