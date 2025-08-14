package vcmsa.projects.studyspark20

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {
    var motivateBtn: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val motivateBtn = findViewById<Button>(R.id.motivateBtn)

        motivateBtn.setOnClickListener(View.OnClickListener {
            val i = Intent(
                this@MainActivity,
                MotivationActivity::class.java
            )
            startActivity(i)
        })
    }
}