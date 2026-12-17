package com.example.dailytasks

/**
 * Uma tarefa de um dia específico.
 * Imutável: para alterar, use [copy].
 */
data class Task(
    val id: String,
    val title: String,
    val done: Boolean = false
)