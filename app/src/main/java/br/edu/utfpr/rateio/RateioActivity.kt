package br.edu.utfpr.rateio

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.rateio.adapter.ElementoListaAdapter
import br.edu.utfpr.rateio.database.DatabaseHandler
import br.edu.utfpr.rateio.entity.Pessoa
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

class RateioActivity : AppCompatActivity() {
    private lateinit var banco: DatabaseHandler
    private lateinit var resumo: TextView
    private lateinit var aviso: TextView
    private lateinit var lista: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_rateio)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        resumo = findViewById(R.id.tvResumoRateio)
        aviso = findViewById(R.id.tvAvisoRateio)
        lista = findViewById(R.id.lvPessoasRateio)
        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        if (::banco.isInitialized) calcularRateio()
    }

    private fun calcularRateio() {
        val pessoas = banco.listarPessoas()
        val despesas = banco.listarDespesas()
        val valoresPorPessoa = pessoas.associate { it.id to 0L }.toMutableMap()
        var totalCompartilhado = 0L
        var totalIndividual = 0L

        despesas.forEach { despesa ->
            val centavos = BigDecimal.valueOf(despesa.valor)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
            if (despesa.compartilhada) {
                totalCompartilhado += centavos
            } else {
                totalIndividual += centavos
                val idPagador = despesa.pessoaId
                if (idPagador != null && valoresPorPessoa.containsKey(idPagador)) {
                    valoresPorPessoa[idPagador] = (valoresPorPessoa[idPagador] ?: 0L) + centavos
                }
            }
        }

        if (pessoas.isEmpty()) {
            resumo.text = getString(
                R.string.resumo_sem_pessoas,
                moeda(totalCompartilhado + totalIndividual)
            )
            aviso.visibility = View.VISIBLE
            aviso.text = getString(R.string.cadastre_pessoas_para_ratear)
            lista.visibility = View.GONE
            return
        }

        val valorBase = totalCompartilhado / pessoas.size
        val centavosRestantes = totalCompartilhado % pessoas.size
        pessoas.forEachIndexed { indice, pessoa ->
            valoresPorPessoa[pessoa.id] = (valoresPorPessoa[pessoa.id] ?: 0L) +
                valorBase + if (indice < centavosRestantes) 1 else 0
        }

        val total = totalCompartilhado + totalIndividual
        val parteComum = moeda(valorBase)
        resumo.text = getString(
            R.string.resumo_rateio,
            moeda(total),
            moeda(totalCompartilhado),
            parteComum
        )
        aviso.visibility = if (despesas.isEmpty()) View.VISIBLE else View.GONE
        if (despesas.isEmpty()) aviso.text = getString(R.string.nenhuma_despesa)
        lista.visibility = View.VISIBLE
        lista.adapter = ElementoListaAdapter(this, pessoas, valoresPorPessoa)
    }

    private fun moeda(centavos: Long): String = NumberFormat
        .getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        .format(BigDecimal.valueOf(centavos, 2))

    override fun onDestroy() {
        if (::banco.isInitialized) banco.close()
        super.onDestroy()
    }
}
