package dlhk.go.idn.ui.app

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import dlhk.go.idn.R

class MaintenanceActivity : AppCompatActivity() {
    lateinit var title: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maintenence)
        title = findViewById(R.id.title)

        title.text = "${resources.getString(R.string.app_name)} ${resources.getString(R.string.title_maintenance)}"
    }
}