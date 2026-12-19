package br.edu.utfpr.rateio.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import br.edu.utfpr.rateio.R
import br.edu.utfpr.rateio.entity.Pessoa
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class ElementoListaAdapter(
    private val context: Context,
    private val registros: List<Pessoa>,
    private val valoresEmCentavos: Map<Int, Long>
) : BaseAdapter() {

    override fun getCount(): Int = registros.size

    override fun getItem(pos: Int): Pessoa = registros[pos]

    override fun getItemId(pos: Int): Long = registros[pos].id.toLong()

    override fun getView(pos: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.elemento_lista, parent, false)
        val pessoa = registros[pos]
        view.findViewById<TextView>(R.id.tvNome).text = pessoa.nome
        val centavos = valoresEmCentavos[pessoa.id] ?: 0L
        val valor = BigDecimal.valueOf(centavos, 2)
        val formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
        view.findViewById<TextView>(R.id.tvValor).text = context.getString(
            R.string.valor_a_pagar,
            formato.format(valor)
        )
        return view
    }
}
