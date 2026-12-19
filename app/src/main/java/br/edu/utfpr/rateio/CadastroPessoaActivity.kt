package br.edu.utfpr.rateio

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.edu.utfpr.rateio.database.DatabaseHandler

class CadastroPessoaActivity : AppCompatActivity() {
    private lateinit var banco: DatabaseHandler
    private lateinit var campoNome: AutoCompleteTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cadastro_pessoa)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)
        campoNome = findViewById(R.id.etNome)
        campoNome.threshold = 1
        campoNome.addTextChangedListener(SimpleTextWatcher { texto ->
            val sugestoes = banco.buscarSugestoesPessoa(texto)
            campoNome.setAdapter(
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sugestoes)
            )
            if (campoNome.hasFocus() && sugestoes.isNotEmpty()) campoNome.showDropDown()
        })

        findViewById<Button>(R.id.btnCadastrar).setOnClickListener {
            val nome = campoNome.text.toString().trim()
            if (nome.isBlank()) {
                campoNome.error = getString(R.string.nome_obrigatorio)
                return@setOnClickListener
            }
            if (banco.inserirPessoa(nome)) {
                Toast.makeText(this, R.string.pessoa_cadastrada, Toast.LENGTH_SHORT).show()
                campoNome.dismissDropDown()
                campoNome.clearFocus()
                campoNome.text.clear()
            } else {
                Toast.makeText(this, R.string.pessoa_ja_cadastrada, Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        if (::campoNome.isInitialized && ::banco.isInitialized) {
            val sugestoes = banco.buscarSugestoesPessoa(campoNome.text.toString())
            campoNome.setAdapter(
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sugestoes)
            )
        }
    }

    override fun onDestroy() {
        if (::banco.isInitialized) banco.close()
        super.onDestroy()
    }
}

private class SimpleTextWatcher(private val onTextChanged: (String) -> Unit) :
    android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        onTextChanged(s?.toString().orEmpty())
    }
    override fun afterTextChanged(s: android.text.Editable?) = Unit
}
