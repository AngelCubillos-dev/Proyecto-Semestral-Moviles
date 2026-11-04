package com.example.proyectomastermartini.model.contact

/** Estado del formulario de contacto (lo observa ContactViewModel). */
data class ContactUiState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val topic: String = "",
    val subject: String = "",
    val message: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val topicError: String? = null,
    val subjectError: String? = null,
    val messageError: String? = null,
    val sending: Boolean = false,
    val sent: Boolean = false
)
