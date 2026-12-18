package br.com.encontreinashopee.core.preferences

import android.content.Context
import androidx.core.content.edit

interface AppPreferences {
    var hasSeenOnboarding: Boolean
}

class SharedAppPreferences(context: Context) : AppPreferences {

    // Mesmo arquivo e chave da versão anterior, para quem já viu o onboarding não ver de novo.
    private val prefs = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

    override var hasSeenOnboarding: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)
        set(value) = prefs.edit { putBoolean(KEY_ONBOARDING, value) }

    private companion object {
        const val KEY_ONBOARDING = "Key"
    }
}
