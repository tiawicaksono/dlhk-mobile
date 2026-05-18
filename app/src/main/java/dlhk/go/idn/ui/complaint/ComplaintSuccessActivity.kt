package dlhk.go.idn.ui.complaint

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.utils.FontUtils

class ComplaintSuccessActivity : BaseActivity() {
    private lateinit var tvPesan: TextView
    private lateinit var btnKembali: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaduan_sukses)
        supportActionBar?.hide()
        setView()
    }

    private fun setView() {
        tvPesan = findViewById(R.id.tvNoResultMessage)
        tvPesan.typeface = FontUtils.fontInterMedium(this@ComplaintSuccessActivity)
        btnKembali = findViewById(R.id.btnKembali)
        btnKembali.setOnClickListener { finish() }
    }
}