package br.com.encontreinashopee.core.common

import java.io.IOException

/** Tipos de erro que a interface sabe mostrar. */
enum class UiError { Network, Generic }

fun Throwable.toUiError(): UiError = if (this is IOException) UiError.Network else UiError.Generic
