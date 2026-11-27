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
        "Para entrar hace falta una comprobación que esta app aún no puede hacer. Vuelve a probar más tarde o entra desde la web."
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

    override fun tooManyAttempts(seconds: Long) = "Demasiados intentos. Vuelve a probar en ${minutes(seconds)} min."

    override fun failed(reference: String?) = "Algo ha fallado." + reference?.let { " Referencia: $it" }.orEmpty()

    override fun deviceCount(count: Int) = if (count == 1) "1 dispositivo" else "$count dispositivos"

    override fun lastActive(date: String) = "Última actividad: $date"
}
