package com.example.proyectomastermartini.model.auth

data class FormularioErrores(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
)
