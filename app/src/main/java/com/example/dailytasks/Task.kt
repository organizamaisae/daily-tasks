package com.example.dailytasks

/**
 * Uma tarefa de um dia especifico.
 * Imutavel: para alterar, use [copy].
 */
data class Task(
    val id: String,
    val title: String,
    val done: Boolean = false
)