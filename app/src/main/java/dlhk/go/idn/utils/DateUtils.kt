package dlhk.go.idn.utils

import android.os.Build
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

class DateUtils {
    companion object {
        val FORMAT_DATE_TIME = "dd-MMM-yyyy HH:mm"
        val FORMAT_DATE_SOURCE = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"

        fun formatFullDate(d: String): String {
            var result = ""
            result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val formatter = DateTimeFormatter.ofPattern("dd, MMMM yyyy")
                val date = LocalDate.parse(d)
                date.format(formatter)
            } else {
                d
            }
            return result
        }

        fun generateMillis(da: String) : Long{
            var date = Date()
            val format = SimpleDateFormat(FORMAT_DATE_TIME)
            try {
                date = format.parse(da)
            } catch (e: ParseException) {
                e.printStackTrace()
            }
            return date.time
        }

        fun stringToDate(da: String) : Date{
            val format = SimpleDateFormat(FORMAT_DATE_TIME)
            var date = Date()
            try {
                date = format.parse(da)
            } catch (e: ParseException) {
                e.printStackTrace()
            }

            return date
        }

        fun dateToString(da: Date) : String{
            val format = SimpleDateFormat(FORMAT_DATE_TIME)
            var date = ""
            try {
                date = format.format(da)
            } catch (e: ParseException) {
                e.printStackTrace()
            }

            return date
        }

        fun fullDateTime(da: String) : String{
            val format = SimpleDateFormat(FORMAT_DATE_SOURCE)
            val formatResult = SimpleDateFormat(FORMAT_DATE_TIME)
            var dateTime: String? = ""
            try {
                val date: Date = format.parse(da)
                dateTime  = formatResult.format(date)
            } catch (e: ParseException) {
                e.printStackTrace()
            }
            dateTime?.let {
                var hour = 0
                var time = ""
                val dt = it.substring(it.length - 5, it.length).split(":")
                if (dt.size > 1){
                    hour = dt[0].toInt() + 7
                    time = hour.toString()+":"+dt[1]
                }
                return it.replace(it.substring(it.length - 5, it.length), time)
            }?: return ""
        }

        fun durationFromNow(startDate: Date): String? {
            var different = System.currentTimeMillis() - startDate.time
            val secondsInMilli: Long = 1000
            val minutesInMilli = secondsInMilli * 60
            val hoursInMilli = minutesInMilli * 60
            val daysInMilli = hoursInMilli * 24
            val elapsedDays = different / daysInMilli
            different %= daysInMilli
            val elapsedHours = different / hoursInMilli
            different %= hoursInMilli
            val elapsedMinutes = different / minutesInMilli
            different %= minutesInMilli
            val elapsedSeconds = different / secondsInMilli
            var output = ""
            if (elapsedDays > 30) output = dateToString(startDate)
            else if (elapsedDays > 0) output = elapsedDays.toString() + "hari lalu"
            else if (elapsedDays > 0 || elapsedHours > 0) output = "$elapsedHours jam lalu"
            else if (elapsedHours > 0 || elapsedMinutes > 0) output = "$elapsedMinutes menit lalu"
            else if (elapsedMinutes > 0 || elapsedSeconds > 0) output = "beberapa detik lalu"
            return output
        }


        fun month(v: Int) : String {
            var value = ""
            when (v) {
                0 -> value = "Januari"
                1 -> value = "Pebruari"
                2 -> value = "Maret"
                3 -> value = "April"
                4 -> value = "Mei"
                5 -> value = "Juni"
                6 -> value = "Juli"
                7 -> value = "Agustus"
                8 -> value = "September"
                9 -> value = "Oktober"
                10 -> value = "November"
                11 -> value = "Desember"
            }
            return value
        }
    }


}