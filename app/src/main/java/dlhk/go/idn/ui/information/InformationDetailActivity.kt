package dlhk.go.idn.ui.information

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.widget.ImageView
import android.widget.TextView
import com.squareup.picasso.Picasso
import com.stfalcon.imageviewer.StfalconImageViewer
import dlhk.go.idn.R
import dlhk.go.idn.configs.ApplicationConfig
import dlhk.go.idn.models.Photos

class InformationDetailActivity : AppCompatActivity() {
    private lateinit var image: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var webView: WebView

    private var imgName = ""
    private var title = ""
    private var description = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_information_detail)
        supportActionBar?.title = getString(R.string.title_information_detail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        initView()
    }

    private fun initView() {
        image = findViewById(R.id.image)
        tvTitle = findViewById(R.id.title)
        webView = findViewById(R.id.webview)

        initValue()
    }

    private fun initValue() {
        intent.extras?.let {
            imgName = it.getString("imgName", "")
            title = it.getString("title","")
            description = it.getString("description", "")

            setImage()
            setTitle()
            setDescription()
        }
    }

    private fun setImage() {
        if (imgName.isNotEmpty()) {
            Picasso.get().load(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + imgName)
                .placeholder(R.drawable.placeholder_img).fit().centerCrop().into(image)
            image.setOnClickListener {
                openImage()
            }
        } else {
            image.visibility = View.GONE
        }
    }

    fun openImage() {
        StfalconImageViewer.Builder<Photos>(this , listOf(Photos(ApplicationConfig.BASE_MEDIA_URL + ApplicationConfig.MEDIA_NEWS + imgName))) { view, image ->
            Picasso.get().load(image.url).into(view)
        }.show()
    }

    private fun setTitle() {
        tvTitle.text = title
    }

    private fun setDescription() {
        webView.loadData(description, "text/html; charset=utf-8", "UTF-8")
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}