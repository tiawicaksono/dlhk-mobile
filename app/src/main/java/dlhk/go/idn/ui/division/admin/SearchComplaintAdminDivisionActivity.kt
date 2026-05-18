package dlhk.go.idn.ui.division.admin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.widget.Toolbar
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.configs.ProtocolCode


class SearchComplaintAdminDivisionActivity : BaseActivity() {
    private lateinit var toolbar: Toolbar
    private lateinit var etCari: EditText
    private var status: String? = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_search)
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.monitor_pengaduan)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        status = intent.getStringExtra("type")
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.container,
                    SearchComplaintAdminDivisionFragment.newInstance(
                        "",
                        status!!
                    ), "pengaduan")
                .commit()
        }
        setView()
    }

    private fun setView() {
        etCari = findViewById(R.id.etCari)
        etCari.requestFocus()
        etCari.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.container,
                        SearchComplaintAdminDivisionFragment.newInstance(
                            s.toString(),
                            status!!
                        ), "pengaduan")
                    .commit()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    override fun onBackPressed() {
        setResult(ProtocolCode.RESULT_CODE)
        finish()
    }

}