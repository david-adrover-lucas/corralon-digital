const camposPersonales = [
  ['nombreCompleto', 'Ingresá tu nombre y apellido.'],
  ['email', 'Ingresá tu correo electrónico.'],
  ['dni', 'Ingresá tu DNI.'],
  ['telefono', 'Ingresá tu teléfono.'],
  ['direccion', 'Ingresá tu domicilio.'],
  ['contrasena', 'Ingresá una contraseña.'],
  ['confirmarContrasena', 'Repetí la contraseña.'],
]

const camposEmpresa = [
  ['razonSocial', 'Ingresá la razón social.'],
  ['cuit', 'Ingresá el CUIT.'],
  ['condicionIva', 'Seleccioná la condición frente al IVA.'],
  ['representanteLegal', 'Ingresá el representante legal.'],
  ['direccionFiscal', 'Ingresá el domicilio fiscal.'],
  ['direccionComercial', 'Ingresá el domicilio comercial.'],
]

export function validarRegistro(formData, incluirEmpresa) {
  const errores = {}
  const campos = incluirEmpresa ? [...camposPersonales, ...camposEmpresa] : camposPersonales
  const valor = (id) => String(formData.get(id) ?? '')

  for (const [id, mensaje] of campos) {
    if (!valor(id).trim()) errores[id] = mensaje
  }

  const email = valor('email').trim()
  if (!errores.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    errores.email = 'Revisá el formato del correo, por ejemplo nombre@correo.com.'
  }

  const dni = valor('dni').trim()
  if (!errores.dni && !/^[0-9]{7,8}$/.test(dni)) {
    errores.dni = 'El DNI debe tener 7 u 8 números y no llevar puntos.'
  }

  if (!errores.nombreCompleto && valor('nombreCompleto').trim().length > 150) {
    errores.nombreCompleto = 'El nombre y apellido admiten hasta 150 caracteres.'
  }
  if (!errores.email && email.length > 150) {
    errores.email = 'El correo admite hasta 150 caracteres.'
  }
  if (!errores.telefono && valor('telefono').trim().length > 30) {
    errores.telefono = 'El teléfono admite hasta 30 caracteres.'
  }
  if (!errores.direccion && valor('direccion').trim().length > 200) {
    errores.direccion = 'El domicilio admite hasta 200 caracteres.'
  }

  const contrasena = valor('contrasena')
  if (!errores.contrasena) {
    const bytes = new TextEncoder().encode(contrasena).length
    if (contrasena.length < 8) {
      errores.contrasena = 'Usá al menos 8 caracteres.'
    } else if (bytes > 72) {
      errores.contrasena = 'La contraseña no puede superar 72 bytes.'
    }
  }

  if (!errores.confirmarContrasena && valor('confirmarContrasena') !== contrasena) {
    errores.confirmarContrasena = 'Las contraseñas no coinciden.'
  }

  if (incluirEmpresa) {
    const cuit = valor('cuit').trim()
    if (!errores.cuit && !/^(?:[0-9]{11}|[0-9]{2}-[0-9]{8}-[0-9])$/.test(cuit)) {
      errores.cuit = 'Ingresá 11 números, con o sin guiones: 30123456789 o 30-12345678-9.'
    }

    if (!errores.razonSocial && valor('razonSocial').trim().length > 200) {
      errores.razonSocial = 'La razón social admite hasta 200 caracteres.'
    }

    if (!errores.representanteLegal && valor('representanteLegal').trim().length > 150) {
      errores.representanteLegal = 'El representante legal admite hasta 150 caracteres.'
    }

    for (const id of ['direccionFiscal', 'direccionComercial']) {
      if (!errores[id] && valor(id).trim().length > 200) {
        errores[id] = 'Este domicilio admite hasta 200 caracteres.'
      }
    }
  }

  return errores
}
