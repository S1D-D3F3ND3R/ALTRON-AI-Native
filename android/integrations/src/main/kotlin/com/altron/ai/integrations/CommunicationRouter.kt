package com.altron.ai.integrations

/**
 * Configurable app routing for professional vs personal communication (Spec Section 13).
 * Never hardcodes unchangeable assumptions; preferences can be updated at runtime.
 */
data class CommunicationPreferences(
    val professionalEmailPackage: String = "com.microsoft.office.outlook",
    val personalEmailPackage: String = "com.google.android.gm",
    val messagingPackage: String = "com.whatsapp"
)

class CommunicationRouter(
    var preferences: CommunicationPreferences = CommunicationPreferences()
) {
    fun resolveEmailPackage(isProfessional: Boolean): Pair<String, String> {
        return if (isProfessional) {
            preferences.professionalEmailPackage to "Outlook (Professional)"
        } else {
            preferences.personalEmailPackage to "Gmail (Personal)"
        }
    }
}
