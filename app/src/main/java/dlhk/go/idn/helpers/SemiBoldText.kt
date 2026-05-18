package dlhk.go.idn.helpers

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet

class SemiBoldText : androidx.appcompat.widget.AppCompatTextView {
    constructor(context: Context?, attrs: AttributeSet?, defStyle: Int) : super(
        context!!,
        attrs,
        defStyle
    ) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context!!, attrs) {
        init()
    }

    constructor(context: Context?) : super(context!!) {
        init()
    }

    private fun init() {
        val tf = Typeface.createFromAsset(context.assets, "Inter_SemiBold.ttf")
        setTypeface(tf, 0)
    }
}
