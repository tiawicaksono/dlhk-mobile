package dlhk.go.idn.helpers

import android.content.Context
import android.os.Handler
import android.view.View
import android.view.animation.AnimationUtils
import dlhk.go.idn.R

class Transition {
    companion object {
        fun fadeIn(view: View, context: Context) {
            view.visibility = View.VISIBLE
            val animation = AnimationUtils.loadAnimation(context, R.anim.fade_in)
            view.startAnimation(animation)
        }

        fun fadeOut(view: View, context: Context) {
            val animation = AnimationUtils.loadAnimation(context, R.anim.fade_out)
            view.startAnimation(animation)
            Handler().postDelayed({
                view.visibility = View.GONE
            }, 1000)
        }

        fun fastFadeIn(view: View, context: Context) {
            view.visibility = View.VISIBLE
            val animation = AnimationUtils.loadAnimation(context, R.anim.fast_fade_in)
            view.startAnimation(animation)
        }

        fun fastFadeOut(view: View, context: Context, delay: Long) {
            val animation = AnimationUtils.loadAnimation(context, R.anim.fast_fade_out)
            view.startAnimation(animation)
            Handler().postDelayed({
                view.visibility = View.GONE
            }, delay)
        }
    }
}