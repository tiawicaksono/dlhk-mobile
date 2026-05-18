package dlhk.go.idn.utils

import android.graphics.Bitmap
import android.os.Environment
import android.widget.ImageView
import com.squareup.picasso.Picasso
import dlhk.go.idn.R
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream


class MediaUtils {
    companion object {
        fun isImage(extension: String) : Boolean {
            var image = false
            when (extension) {
                "JPG","JPEG","PNG","SVG" -> {
                    image = true
                }
            }
            return image
        }

        fun isVideo(extension: String) : Boolean {
            var video = false
            when (extension) {
                "MP4","MOV","WMV","AVI","MKV" -> {
                    video = true
                }
            }
            return video
        }


        fun saveVideo(): File? {
            val extStorageDirectory: String =
                Environment.getExternalStorageDirectory().toString()
            var outStream: OutputStream? = null

            var file = File(extStorageDirectory, "temp.mp4")
            if (file.exists()) {
                file.delete()
                file = File(extStorageDirectory, "temp.mp4")
            }

            try {
                outStream = FileOutputStream(file)
                outStream.flush()
                outStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }

            return file
        }
        fun savebitmap(bitmap: Bitmap): File? {
            val extStorageDirectory: String =
                Environment.getExternalStorageDirectory().toString()
            var outStream: OutputStream? = null
            // String temp = null;
            // String temp = null;
            var file = File(extStorageDirectory, "temp.png")
            if (file.exists()) {
                file.delete()
                file = File(extStorageDirectory, "temp.png")
            }

            try {
                outStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)
                outStream.flush()
                outStream.close()
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
            return file
        }

        fun showImage( url: String , to: ImageView) {
            Picasso.get().load(url)
                .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(to)
        }
    }
}