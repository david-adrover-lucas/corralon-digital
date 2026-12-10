export function mapearConflictoRegistro(error) {
  if (error.status !== 409) return null

  const mensaje = error.message.toLocaleLowerCase('es-AR')
  if (mensaje.includes('correo') || mensaje.includes('email')) {
    return { campo: 'email', mensaje: 'Este correo ya tiene una cuenta. Iniciá sesión o probá con otro correo.' }
  }
  if (mensaje.includes('dni')) {
    return { campo: 'dni', mensaje: 'Este DNI ya está registrado. Revisalo o ingresá el DNI de la persona titular.' }
  }
  if (mensaje.includes('cuit')) {
    return { campo: 'cuit', mensaje: 'Este CUIT ya está asociado a una empresa. Verificá el número o consultá al administrador.' }
  }
  return null
}
