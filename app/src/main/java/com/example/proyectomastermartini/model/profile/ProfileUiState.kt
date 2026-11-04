package com.example.proyectomastermartini.model.profile

/** Estado del formulario de perfil (lo observa ProfileViewModel). */
data class ProfileUiState(
    val loaded: Boolean = false,
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val companyRut: String = "",
    val address: String = "",
    val businessType: String = "",
    val businessSize: String = "",
    val interests: Set<String> = emptySet(),
    val photoPath: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val nameError: String? = null,
    val phoneError: String? = null,
    val rutError: String? = null,
    val addressError: String? = null,
    val typeError: String? = null,
    val sizeError: String? = null,
    val interestsError: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false
)
