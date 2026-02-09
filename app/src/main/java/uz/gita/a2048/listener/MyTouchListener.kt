package uz.gita.a2048.listener

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import uz.gita.a2048.utils.SideEnum
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class MyTouchListener(private val context: Context) : View.OnTouchListener {

    private val gestureDetector = GestureDetector(context, MyGestureDetector())
    private var moveListener: ((SideEnum) -> Unit)? = null

    override fun onTouch(p0: View, p1: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(p1)
        return true
    }

    inner class MyGestureDetector : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(
            e1: MotionEvent?,
            e2: MotionEvent,
            velocityX: Float,
            velocityY: Float
        ): Boolean {
            if (e1 == null) return true
            val deltaX = abs(e1.x - e2.x)
            val deltaY = abs(e1.y - e2.y)

            if (sqrt(deltaX.toDouble().pow(2.0) + deltaY.toDouble().pow(2.0)) < 100) return true

            if (deltaX > deltaY) {
                if (e2.x > e1.x) moveListener?.invoke(SideEnum.RIGHT)
                else moveListener?.invoke(SideEnum.LEFT)
            } else {
                if (e2.y > e1.y) moveListener?.invoke(SideEnum.DOWN)
                else moveListener?.invoke(SideEnum.UP)
            }
            return true
        }
    }

    fun setMoveListener(block: (SideEnum) -> Unit) {
        moveListener = block
    }
}
