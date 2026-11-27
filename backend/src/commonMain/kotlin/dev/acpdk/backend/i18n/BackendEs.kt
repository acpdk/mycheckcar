package dev.acpdk.backend.i18n

internal object BackendEs : BackendMessages {
    override val signInTitle = "Inicia sesión"
    override val signInIntro = "Usa el email y la contraseña de tu cuenta."
    override val email = "Email"
    override val password = "Contraseña"
    override val signIn = "Entrar"
    override val codeTitle = "Verificación en dos pasos"
    override val codeIntro = "Escribe el código de 6 cifras de tu app de autenticación o uno de tus códigos de recuperación."
    override val code = "Código"
    override val verify = "Verificar"
    override val useAnotherAccount = "Usar otra cuenta"
    override val wrongCredentials = "El email o la contraseña no son correctos."
    override val wrongCode = "Ese código no es válido."
    override val notVerified = "Confirma antes tu dirección de email. Te hemos enviado un enlace."
    override val challenge =
        "No hemos podido comprobar este dispositivo. Vuelve a probar más tarde o sigue en la web."
    override val offline = "Sin conexión. Revisa la red y vuelve a probar."
    override val unreachableTitle = "No se puede conectar con el servidor"
    override val unreachableText = "Tu sesión sigue guardada. Vuelve a probar cuando tengas conexión."
    override val retry = "Reintentar"
    override val account = "Cuenta"
    override val signOut = "Cerrar sesión"
    override val devices = "Dispositivos"
    override val thisDevice = "Este dispositivo"
    override val otherDevices = "Otros dispositivos"
    override val noOtherDevices = "No tienes la sesión abierta en ningún otro sitio."
    override val signOutDevice = "Cerrar sesión en este dispositivo"
    override val signOutOthers = "Cerrar sesión en los demás dispositivos"
    override val signOutOthersTitle = "¿Cerrar sesión en los demás dispositivos?"
    override val signOutOthersBody = "Tendrán que volver a iniciar sesión. Este dispositivo sigue con la sesión abierta."
    override val signedOut = "Sesión cerrada"
    override val name = "Nombre"
    override val signUpTitle = "Crea una cuenta"
    override val signUpIntro = "Usa al menos 15 caracteres en la contraseña, u 8 si vas a activar la verificación en dos pasos."
    override val createAccount = "Crear cuenta"
    override val noAccount = "Crear una cuenta"
    override val forgotPassword = "¿Has olvidado la contraseña?"
    override val forgotTitle = "Restablece tu contraseña"
    override val forgotIntro = "Te enviaremos un enlace para elegir una contraseña nueva."
    override val sendLink = "Enviar enlace"
    override val magicLink = "Envíame un enlace para entrar"
    override val magicTitle = "Entra con un enlace"
    override val magicIntro = "Te enviaremos un enlace que te deja entrar en este dispositivo."
    override val checkEmailTitle = "Revisa tu email"
    override val checkEmailBack = "Volver a iniciar sesión"
    override val resetTitle = "Elige una contraseña nueva"
    override val resetIntro = "Tendrás que volver a iniciar sesión en todos tus dispositivos."
    override val newPassword = "Contraseña nueva"
    override val savePassword = "Guardar contraseña"
    override val emailConfirmed = "Tu dirección está confirmada. Inicia sesión para seguir."
    override val passwordChanged = "Tu contraseña ha cambiado. Inicia sesión con la nueva."
    override val linkInvalid = "Ese enlace ha caducado o se abrió en otro dispositivo. Pide uno nuevo aquí."
    override val providerRefused = "Se ha cancelado el inicio de sesión con ese proveedor."
    override val passkeySignIn = "Entrar con una passkey"
    override val stepUpTitle = "Confirma que eres tú"
    override val stepUpIntro = "Escribe tu contraseña para continuar."
    override val confirm = "Confirmar"
    override val security = "Seguridad"
    override val passkeys = "Passkeys"
    override val addPasskey = "Añadir una passkey"
    override val noPasskeys = "Aún no tienes passkeys."
    override val removePasskey = "Quitar passkey"
    override val passkeyAdded = "Passkey añadida"
    override val passkeyName = "Este dispositivo"
    override val profile = "Perfil"
    override val emailLanguage = "Idioma de los emails"
    override val saved = "Guardado"
    override val changePassword = "Cambiar contraseña"
    override val currentPassword = "Contraseña actual"
    override val passwordUpdated = "Contraseña cambiada"
    override val twoFactor = "Verificación en dos pasos"
    override val on = "Activada"
    override val off = "Desactivada"
    override val twoFactorIntro = "Pide un código de una app de autenticación al iniciar sesión."
    override val setUp = "Configurar"
    override val openAuthenticator = "Abrir en la app de autenticación"
    override val setupKey = "Clave de configuración"
    override val setupIntro = "Añade esta cuenta a tu app de autenticación y escribe el código que muestra."
    override val turnOn = "Activar"
    override val turnOff = "Desactivar"
    override val turnOffTitle = "¿Desactivar la verificación en dos pasos?"
    override val turnOffBody = "Para entrar solo hará falta tu contraseña, y se cerrará la sesión en tus otros dispositivos."
    override val recoveryCodes = "Códigos de recuperación"
    override val recoveryIntro =
        "Guarda estos códigos en un lugar seguro. Cada uno te deja entrar una vez si pierdes tu app de autenticación. No se vuelven a mostrar."
    override val copy = "Copiar"
    override val copied = "Copiado"
    override val done = "Hecho"
    override val securityLog = "Registro de seguridad"
    override val noEvents = "Aún no hay actividad."
    override val organization = "Organización"
    override val organizations = "Organizaciones"
    override val personal = "Personal"
    override val newOrganization = "Nueva organización"
    override val organizationName = "Nombre"
    override val create = "Crear"
    override val general = "General"
    override val requireMfa = "Exigir verificación en dos pasos"
    override val requireMfaHint = "Quien no la tenga no podrá entrar en la organización."
    override val deleteOrganization = "Eliminar organización"
    override val deleteOrganizationTitle = "¿Eliminar esta organización?"
    override val deleteOrganizationBody = "Sus miembros pierden el acceso y sus datos se eliminan. No se puede deshacer."
    override val members = "Miembros"
    override val changeRole = "Cambiar rol"
    override val removeMember = "Quitar de la organización"
    override val removeMemberTitle = "¿Quitar a este miembro?"
    override val removeMemberBody = "Pierde el acceso a la organización al momento."
    override val remove = "Quitar"
    override val invitations = "Invitaciones"
    override val invite = "Invitar a alguien"
    override val role = "Rol"
    override val sendInvitation = "Enviar invitación"
    override val invitationSent = "Invitación enviada"
    override val noInvitations = "No hay invitaciones pendientes."
    override val revokeInvitation = "Revocar invitación"
    override val invitationAccepted = "Te has unido a la organización"
    override val invitationWrongAccount = "Esta invitación es para otra dirección de email. Entra con esa cuenta para aceptarla."
    override val moreOnWeb = "Roles, API keys y registro de auditoría"
    override val moreOnWebHint = "Se abre en la web."
    override val yourData = "Tus datos"
    override val privacyChoices = "Opciones de privacidad"
    override val privacyIntro = "Elige para qué podemos usar tus datos. Puedes cambiarlo cuando quieras."
    override val exportData = "Exportar tus datos"
    override val exportIntro =
        "Consigue una copia de tus datos personales en un archivo JSON. Está lista en unos minutos y puedes descargarla durante 7 días."
    override val exportOrganization = "Exportar los datos de la organización"
    override val exportOrganizationIntro =
        "Una copia legible por máquina de todo lo que guarda esta organización, para conservarla o llevarla a otro servicio."
    override val requestExport = "Pedir una copia"
    override val exportRequested = "Copia pedida"
    override val noExports = "No has pedido ninguna copia."
    override val download = "Descargar"
    override val deleteAccount = "Eliminar cuenta"
    override val deleteIntro =
        "Tu cuenta y tus datos personales se eliminan tras un plazo de gracia, y puedes cancelarlo hasta entonces. Las organizaciones de las que eres propietario necesitan otro propietario o eliminarse antes."
    override val deleteTitle = "¿Eliminar tu cuenta?"
    override val deleteBody = "Tu cuenta se elimina al final del plazo de gracia. Puedes cancelarlo hasta entonces."
    override val deleteInProgress = "Tu cuenta se está eliminando."
    override val cancelDeletion = "Conservar mi cuenta"
    override val plan = "Plan"
    override val free = "Gratis"
    override val features = "Funciones"
    override val limits = "Límites"
    override val managePlan = "Gestionar plan"
    override val upgradeNeeded = "No está incluido en el plan de tu organización."
    override val notificationChannel = "Avisos de la cuenta"
    override val notifications = mapOf("privacy.export_ready" to "Tu copia de datos está lista para descargar.")
    override val notifyWhenReady = "Recibe un aviso cuando tu copia esté lista."
    override val notifyMe = "Avisarme"
    override val legalBefore = "Al crear la cuenta aceptas las "
    override val legalTerms = "condiciones de uso"
    override val legalBetween = " y la "
    override val legalPrivacy = "política de privacidad"
    override val legalAfter = "."

    override fun checkEmailText(email: String) = "Si $email tiene una cuenta, le hemos enviado un enlace. Vale 15 minutos."

    override fun continueWith(provider: String) = "Continuar con ${provider.replaceFirstChar { it.uppercase() }}"

    override fun deleteScheduled(date: String) = "Tu cuenta se eliminará el $date."

    override fun renews(date: String) = "Se renueva el $date"

    override val purposes = PURPOSES

    override val exportStatuses = EXPORTS

    override val subscriptionStatuses = SUBSCRIPTIONS

    override fun expires(date: String) = "Caduca el $date"

    override fun event(action: String) = EVENTS[action] ?: action

    override fun tooManyAttempts(seconds: Long) = "Demasiados intentos. Vuelve a probar en ${minutes(seconds)} min."

    override fun failed(reference: String?) = "Algo ha fallado." + reference?.let { " Referencia: $it" }.orEmpty()

    override fun deviceCount(count: Int) = if (count == 1) "1 dispositivo" else "$count dispositivos"

    override fun lastActive(date: String) = "Última actividad: $date"
}

private val EVENTS =
    mapOf(
        "identity.login" to "Inicio de sesión",
        "identity.login_failed" to "Intento de entrada fallido",
        "identity.logout" to "Cierre de sesión",
        "identity.signup" to "Cuenta creada",
        "identity.password_changed" to "Contraseña cambiada",
        "identity.password_reset" to "Contraseña restablecida",
        "identity.totp_enabled" to "Verificación en dos pasos activada",
        "identity.totp_disabled" to "Verificación en dos pasos desactivada",
        "identity.recovery_code_used" to "Código de recuperación usado",
        "identity.session_revoked" to "Sesión cerrada en un dispositivo",
        "identity.passkey_added" to "Passkey añadida",
        "identity.passkey_removed" to "Passkey quitada",
        "identity.provider_linked" to "Proveedor vinculado",
        "identity.provider_unlinked" to "Proveedor desvinculado",
    )

private val PURPOSES =
    mapOf(
        "marketing_email" to "Emails de marketing",
        "product_analytics" to "Analítica del producto",
        "personalized_ads" to "Anuncios personalizados",
    )

private val EXPORTS = mapOf("pending" to "Preparándose", "ready" to "Lista", "expired" to "Caducada", "failed" to "Fallida")

private val SUBSCRIPTIONS =
    mapOf("active" to "Activa", "trialing" to "Prueba", "past_due" to "Pago pendiente", "paused" to "En pausa", "canceled" to "Cancelada")
