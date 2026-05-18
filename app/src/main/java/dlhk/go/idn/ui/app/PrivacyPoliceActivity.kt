package dlhk.go.idn.ui.app

import android.os.Bundle
import android.view.View
import android.webkit.*
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseActivity
import dlhk.go.idn.configs.ApplicationSystem
import dlhk.go.idn.configs.ProtocolCode
import dlhk.go.idn.databinding.ActivityWebViewActiityBinding
import dlhk.go.idn.models.PrivacyPolice
import dlhk.go.idn.ui.app.component.WebViewModel

class PrivacyPoliceActivity : BaseActivity() {
    private lateinit var binding: ActivityWebViewActiityBinding
    private val viewModel: WebViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_web_view_actiity)

        init()
    }

    private fun init() {
        setToolbar("")
        setObserve()
        apiPrivacyPolice()
        initListener()
    }

    private fun initListener() {
        binding.btAgree.setOnClickListener {
            setResult(ProtocolCode.RESULT_PRIVACY_POLICE_CODE)
            finish()
        }
    }


    private fun setWebView(url: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.webView.webViewClient = object : WebViewClient() {

            override fun onPageFinished(view: WebView?, url: String?) {
                binding.progressBar.visibility = View.GONE
                binding.btAgree.visibility = View.VISIBLE
            }
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                url?.let { view?.loadUrl(it) }
                return true
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                Snackbar.make(binding.cntainer,"Gagal memuat konten", Snackbar.LENGTH_SHORT).show()
            }
        }
        binding.webView.loadUrl(url)
    }

    /**Api*/
    private fun setObserve() {
        viewModel.getLoading().observe(this, Observer {
            if (it)
                binding.progressBar.visibility = View.VISIBLE
            else
                binding.progressBar.visibility = View.GONE
        })

        viewModel.getPrivacyPolice().observe(this, Observer {
            val pp = Gson().fromJson(it.body(), PrivacyPolice::class.java)
            pp?.let{ us ->
                us.applicationSystem?.code?.let { code ->
                    if (ApplicationSystem.success(code)){
                        us.data?.url?.let { it1 -> setWebView(it1) }
                    }
                }
            }
        })
    }

    private fun apiPrivacyPolice() {
        viewModel.apiPrivacyPolice(this)
    }
}