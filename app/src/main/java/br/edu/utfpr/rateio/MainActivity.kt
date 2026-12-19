package br.edu.utfpr.rateio

import android.os.Bundle
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<android.view.View>(R.id.btnPessoas).setOnClickListener {
            startActivity(Intent(this, CadastroPessoaActivity::class.java))
        }
        findViewById<android.view.View>(R.id.btnDespesas).setOnClickListener {
            startActivity(Intent(this, DespesaActivity::class.java))
        }
        findViewById<android.view.View>(R.id.btnRateio).setOnClickListener {
            startActivity(Intent(this, RateioActivity::class.java))
        }
    }
}
