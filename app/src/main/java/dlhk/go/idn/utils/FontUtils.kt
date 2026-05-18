package dlhk.go.idn.utils

import android.app.Activity
import android.graphics.Typeface

class FontUtils {
    companion object {
        fun fontInterBold(activity: Activity): Typeface {
            return Typeface.createFromAsset(activity.getAssets(),
                "Inter_Bold.ttf");
        }

        fun fontInterMedium(activity: Activity): Typeface {
            return Typeface.createFromAsset(activity.getAssets(),
                "Inter_Medium.ttf");
        }

        fun fontInterReguler(activity: Activity): Typeface {
            return Typeface.createFromAsset(activity.getAssets(),
                "Inter_Regular.ttf");
        }
    }
}