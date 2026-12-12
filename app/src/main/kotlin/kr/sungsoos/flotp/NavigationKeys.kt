package kr.sungsoos.flotp

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data object SignIn : NavKey

@Serializable data object SessionSettings : NavKey

@Serializable data object CalculatorDisguise : NavKey

@Serializable data object QrScanner : NavKey
