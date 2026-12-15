package com.example.rateioconta.entity

data class Despesa(
    val valor: Double,
    val compartilhada: Boolean,
    val quemPaga: Pessoa? = null
)
