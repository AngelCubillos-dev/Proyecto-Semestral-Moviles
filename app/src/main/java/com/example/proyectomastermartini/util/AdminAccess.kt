package com.example.proyectomastermartini.util

object AdminAccess {
    private const val SALT = "mastermartini-admin-v1"
    private const val KEY_HASH = "c7929bb9f7f4f7016b69736a2dc38a623908d01ca37a19d4b36400f7f794322b"

    fun isValidKey(key: String): Boolean =
        PasswordHasher.matches(KEY_HASH, PasswordHasher.hash(key, SALT))
}
