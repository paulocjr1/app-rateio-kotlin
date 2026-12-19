package br.edu.utfpr.rateio

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.rateio.database.DatabaseHandler
import br.edu.utfpr.rateio.entity.Despesa
import br.edu.utfpr.rateio.entity.Pessoa
import java.math.BigDecimal
import java.math.RoundingMode

class DespesaActivity : AppCompatActivity() {
    private lateinit var banco: DatabaseHandler
    private lateinit var campoValor: EditText
    private lateinit var compartilhada: CheckBox
    private lateinit var quemPaga: Spinner
    private var pessoas: List<Pessoa> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_despesa)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        campoValor = findViewById(R.id.etValorDespesa)
        compartilhada = findViewById(R.id.cbCompartilhada)
        quemPaga = findViewById(R.id.spQuemPaga)
        compartilhada.setOnCheckedChangeListener { _, marcada ->
            atualizarEstadoPagador(marcada)
        }

        findViewById<Button>(R.id.btnAdicionarDespesa).setOnClickListener {
            adicionarDespesa()
        }
        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        if (::banco.isInitialized) carregarPessoas()
    }

    private fun carregarPessoas() {
        pessoas = banco.listarPessoas()
        val opcoes = listOf(getString(R.string.selecione_quem_paga)) + pessoas.map { it.nome }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, opcoes).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        quemPaga.adapter = adapter
        atualizarEstadoPagador(compartilhada.isChecked)
    }

    private fun atualizarEstadoPagador(despesaCompartilhada: Boolean) {
        quemPaga.isEnabled = !despesaCompartilhada && pessoas.isNotEmpty()
        quemPaga.alpha = if (quemPaga.isEnabled) 1f else 0.55f
    }

    private fun adicionarDespesa() {
        val valor = converterValor(campoValor.text.toString())
        if (valor == null || valor <= BigDecimal.ZERO) {
            campoValor.error = getString(R.string.valor_invalido)
            return
        }

        val pessoaId = if (compartilhada.isChecked) {
            null
        } else {
            val posicao = quemPaga.selectedItemPosition - 1
            if (posicao !in pessoas.indices) {
                Toast.makeText(this, R.string.selecione_pagador, Toast.LENGTH_SHORT).show()
                return
            }
            pessoas[posicao].id
        }
        val valorArredondado = valor.setScale(2, RoundingMode.HALF_UP)
        val novaDespesa = Despesa(
            id = 0,
            valor = valorArredondado.toDouble(),
            compartilhada = compartilhada.isChecked,
            pessoaId = pessoaId
        )

        if (banco.inserirDespesa(novaDespesa) != -1L) {
            Toast.makeText(this, R.string.despesa_adicionada, Toast.LENGTH_SHORT).show()
            campoValor.text.clear()
            campoValor.clearFocus()
            compartilhada.isChecked = false
            quemPaga.setSelection(0)
        } else {
            Toast.makeText(this, R.string.erro_salvar_despesa, Toast.LENGTH_SHORT).show()
        }
    }

    private fun converterValor(texto: String): BigDecimal? {
        val limpo = texto.trim().replace("R$", "").replace(" ", "")
        if (limpo.isBlank()) return null
        val normalizado = when {
            limpo.contains(',') && limpo.contains('.') ->
                limpo.replace(".", "").replace(',', '.')
            limpo.contains(',') -> limpo.replace(',', '.')
            else -> limpo
        }
        return normalizado.toBigDecimalOrNull()
    }

    override fun onDestroy() {
        if (::banco.isInitialized) banco.close()
        super.onDestroy()
    }
}
