package com.example.rateioconta.entity

data class Pessoa(
    val id: Long,
    val nome: String,

) {
    override fun toString(): String {
        return nome
    }
}
