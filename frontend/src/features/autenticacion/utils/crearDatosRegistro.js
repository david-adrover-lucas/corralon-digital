export function crearDatosRegistro(formData, perfil, incluirEmpresa) {
  return {
    perfil,
    nombreCompleto: formData.get('nombreCompleto'),
    email: formData.get('email'),
    contrasena: formData.get('contrasena'),
    dni: formData.get('dni'),
    telefono: formData.get('telefono'),
    direccion: formData.get('direccion'),
    empresa: incluirEmpresa
      ? {
          razonSocial: formData.get('razonSocial'),
          cuit: formData.get('cuit'),
          condicionIva: formData.get('condicionIva'),
          direccionFiscal: formData.get('direccionFiscal'),
          direccionComercial: formData.get('direccionComercial'),
          representanteLegal: formData.get('representanteLegal'),
        }
      : null,
  }
}
