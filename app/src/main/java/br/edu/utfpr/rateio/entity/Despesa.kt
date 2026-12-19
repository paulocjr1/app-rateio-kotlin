package br.edu.utfpr.rateio.entity

data class Despesa(
    val id: Int,
    val valor: Double,
    val compartilhada: Boolean,
    val pessoaId: Int?
)