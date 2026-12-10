import { useEffect, useState } from 'react'
import { API_URL } from '../../../services/apiClient.js'
import { useAuth } from '../../autenticacion/context/useAuth.js'
import {
  actualizarPerfil,
  agregarEmpresaAsociada,
  cargarFotoPerfil,
  obtenerEmpresaPerfil,
  obtenerPerfil,
  solicitarCambioEmpresa,
} from '../services/perfilService.js'
import styles from '../styles/PerfilPage.module.css'
import AlertaCampo from '../../../shared/components/alerts/AlertaCampo.jsx'

const empresaVacia = {
  razonSocial: '', cuit: '', condicionIva: '', emailComercial: '', telefonoComercial: '',
  direccionFiscal: '', direccionComercial: '', representanteLegal: '',
}

function validarEmpresa(valores) {
  const errores = {}
  const obligatorios = {
    razonSocial: ['La razón social es obligatoria.', 200],
    direccionFiscal: ['La dirección fiscal es obligatoria.', 200],
    representanteLegal: ['El representante legal es obligatorio.', 150],
  }
  for (const [campo, [mensaje, maximo]] of Object.entries(obligatorios)) {
    const valor = (valores[campo] ?? '').trim()
    if (!valor) errores[campo] = mensaje
    else if (valor.length > maximo) errores[campo] = `Este campo admite hasta ${maximo} caracteres.`
  }
  const digitosCuit = (valores.cuit ?? '').replace(/\D/g, '')
  if (!digitosCuit) errores.cuit = 'Ingresá el CUIT de la empresa.'
  else if (digitosCuit.length !== 11) errores.cuit = 'El CUIT debe contener exactamente 11 números.'
  if (!valores.condicionIva) errores.condicionIva = 'Seleccioná una condición frente al IVA.'
  const email = (valores.emailComercial ?? '').trim()
  if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) errores.emailComercial = 'Ingresá un correo comercial válido.'
  else if (email.length > 150) errores.emailComercial = 'El correo admite hasta 150 caracteres.'
  if ((valores.telefonoComercial ?? '').trim().length > 30) errores.telefonoComercial = 'El teléfono admite hasta 30 caracteres.'
  if ((valores.direccionComercial ?? '').trim().length > 200) errores.direccionComercial = 'La dirección admite hasta 200 caracteres.'
  return errores
}

function campoDelError(mensaje) {
  const texto = (mensaje ?? '').toLocaleLowerCase('es')
  if (texto.includes('cuit')) return 'cuit'
  if (texto.includes('razón social') || texto.includes('razon social')) return 'razonSocial'
  if (texto.includes('iva')) return 'condicionIva'
  if (texto.includes('correo comercial')) return 'emailComercial'
  if (texto.includes('teléfono comercial') || texto.includes('telefono comercial')) return 'telefonoComercial'
  if (texto.includes('dirección fiscal') || texto.includes('direccion fiscal')) return 'direccionFiscal'
  if (texto.includes('dirección comercial') || texto.includes('direccion comercial')) return 'direccionComercial'
  if (texto.includes('representante legal')) return 'representanteLegal'
  return null
}

function CamposEmpresa({ values, onChange, errores = {} }) {
  const errorProps = (campo) => ({ 'aria-invalid': Boolean(errores[campo]), 'aria-describedby': errores[campo] ? `error-${campo}` : undefined })
  return (
    <div className={styles.grid}>
      <label className={styles.field}>Razón social
        <input name="razonSocial" value={values.razonSocial} onChange={onChange} maxLength={200} required {...errorProps('razonSocial')} />
        <AlertaCampo id="razonSocial" mensaje={errores.razonSocial} />
      </label>
      <label className={styles.field}>CUIT
        <input name="cuit" value={values.cuit} onChange={onChange} placeholder="30-12345678-9" maxLength={13} required {...errorProps('cuit')} />
        <AlertaCampo id="cuit" mensaje={errores.cuit} />
      </label>
      <label className={styles.field}>Condición frente al IVA
        <select name="condicionIva" value={values.condicionIva} onChange={onChange} required {...errorProps('condicionIva')}>
          <option value="">Seleccioná una opción</option>
          <option value="RESPONSABLE_INSCRIPTO">Responsable inscripto</option>
          <option value="MONOTRIBUTO">Monotributo</option>
          <option value="EXENTO">Exento</option>
          <option value="CONSUMIDOR_FINAL">Consumidor final</option>
        </select>
        <AlertaCampo id="condicionIva" mensaje={errores.condicionIva} />
      </label>
      <label className={styles.field}>Representante legal
        <input name="representanteLegal" value={values.representanteLegal} onChange={onChange} maxLength={150} required {...errorProps('representanteLegal')} />
        <AlertaCampo id="representanteLegal" mensaje={errores.representanteLegal} />
      </label>
      <label className={styles.field}>Correo comercial
        <input name="emailComercial" type="email" value={values.emailComercial} onChange={onChange} maxLength={150} {...errorProps('emailComercial')} />
        <AlertaCampo id="emailComercial" mensaje={errores.emailComercial} />
      </label>
      <label className={styles.field}>Teléfono comercial
        <input name="telefonoComercial" type="tel" value={values.telefonoComercial} onChange={onChange} maxLength={30} {...errorProps('telefonoComercial')} />
        <AlertaCampo id="telefonoComercial" mensaje={errores.telefonoComercial} />
      </label>
      <label className={`${styles.field} ${styles.fullWidth}`}>Dirección fiscal
        <input name="direccionFiscal" value={values.direccionFiscal} onChange={onChange} maxLength={200} required {...errorProps('direccionFiscal')} />
        <AlertaCampo id="direccionFiscal" mensaje={errores.direccionFiscal} />
      </label>
      <label className={`${styles.field} ${styles.fullWidth}`}>Dirección comercial
        <input name="direccionComercial" value={values.direccionComercial} onChange={onChange} maxLength={200} {...errorProps('direccionComercial')} />
        <AlertaCampo id="direccionComercial" mensaje={errores.direccionComercial} />
      </label>
    </div>
  )
}

function PerfilPage() {
  const { usuario, actualizarUsuario } = useAuth()
  const [perfil, setPerfil] = useState(null)
  const [empresa, setEmpresa] = useState(null)
  const [empresaForm, setEmpresaForm] = useState(empresaVacia)
  const [fotoPreview, setFotoPreview] = useState('')
  const [actualizando, setActualizando] = useState(false)
  const [subiendoFoto, setSubiendoFoto] = useState(false)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [erroresEmpresa, setErroresEmpresa] = useState({})

  useEffect(() => {
    let activo = true
    async function cargar() {
      try {
        const datos = await obtenerPerfil()
        if (!activo) return
        setPerfil(datos)
        actualizarUsuario(datos)
        if (usuario.rol !== 'ADMIN') {
          try {
            const datosEmpresa = await obtenerEmpresaPerfil()
            if (!activo) return
            setEmpresa(datosEmpresa)
            setEmpresaForm({
              razonSocial: datosEmpresa.razonSocial ?? '',
              cuit: datosEmpresa.cuit ?? '',
              condicionIva: datosEmpresa.condicionIva ?? '',
              emailComercial: datosEmpresa.emailComercial ?? '',
              telefonoComercial: datosEmpresa.telefonoComercial ?? '',
              direccionFiscal: datosEmpresa.direccionFiscal ?? '',
              direccionComercial: datosEmpresa.direccionComercial ?? '',
              representanteLegal: datosEmpresa.representanteLegal ?? '',
            })
          } catch (cause) {
            if (activo && cause.status === 404) setEmpresa(null)
            else if (activo) setError(cause.message)
          }
        }
      } catch (cause) {
        if (activo) setError(cause.message)
      } finally {
        if (activo) setCargando(false)
      }
    }
    cargar()
    return () => { activo = false }
  }, [usuario.rol, actualizarUsuario])

  useEffect(() => {
    let objetoUrl
    let activo = true
    if (!perfil?.fotoUrl) {
      return undefined
    }
    fetch(`${API_URL}${perfil.fotoUrl}`, { credentials: 'include' })
      .then((response) => {
        if (!response.ok) throw new Error('No se pudo cargar la foto.')
        return response.blob()
      })
      .then((blob) => {
        if (activo) {
          objetoUrl = URL.createObjectURL(blob)
          setFotoPreview(objetoUrl)
        }
      })
      .catch(() => { if (activo) setFotoPreview('') })
    return () => {
      activo = false
      if (objetoUrl) URL.revokeObjectURL(objetoUrl)
    }
  }, [perfil?.fotoUrl])

  async function guardarPerfil(event) {
    event.preventDefault()
    setError('')
    setMensaje('')
    setActualizando(true)
    const datos = new FormData(event.currentTarget)
    try {
      const actualizado = await actualizarPerfil({
        nombreCompleto: datos.get('nombreCompleto'),
        email: datos.get('email'),
        telefono: datos.get('telefono'),
        dni: datos.get('dni'),
        direccion: datos.get('direccion'),
      })
      setPerfil(actualizado)
      actualizarUsuario(actualizado)
      setMensaje('Tus datos personales se actualizaron.')
    } catch (cause) {
      setError(cause.message)
    } finally {
      setActualizando(false)
    }
  }

  async function subirFoto(event) {
    const archivo = event.currentTarget.files?.[0]
    event.currentTarget.value = ''
    if (!archivo) return
    setError('')
    setMensaje('')
    if (!['image/jpeg', 'image/png'].includes(archivo.type)) {
      setError('La foto debe estar en formato JPG o PNG.')
      return
    }
    if (archivo.size > 3 * 1024 * 1024) {
      setError('La foto debe pesar 3 MB o menos.')
      return
    }
    setSubiendoFoto(true)
    try {
      const actualizado = await cargarFotoPerfil(archivo)
      setPerfil(actualizado)
      actualizarUsuario(actualizado)
      setMensaje('La foto de perfil se actualizó.')
    } catch (cause) {
      setError(cause.message)
    } finally {
      setSubiendoFoto(false)
    }
  }

  async function enviarCambioEmpresa(event) {
    event.preventDefault()
    const valores = Object.fromEntries(new FormData(event.currentTarget).entries())
    const errores = validarEmpresa(valores)
    setErroresEmpresa(errores)
    if (Object.keys(errores).length) return
    setError('')
    setMensaje('')
    setActualizando(true)
    const datos = new FormData(event.currentTarget)
    try {
      const respuesta = await solicitarCambioEmpresa(Object.fromEntries(datos.entries()))
      setEmpresa(respuesta)
      setMensaje('La solicitud quedó pendiente. Los datos actuales siguen vigentes hasta que el administrador la resuelva.')
    } catch (cause) {
      const campo = campoDelError(cause.message)
      if (campo) setErroresEmpresa((actual) => ({ ...actual, [campo]: cause.message }))
      else setError(cause.message)
    } finally {
      setActualizando(false)
    }
  }

  async function asociarEmpresa(event) {
    event.preventDefault()
    const valores = Object.fromEntries(new FormData(event.currentTarget).entries())
    const errores = validarEmpresa(valores)
    setErroresEmpresa(errores)
    if (Object.keys(errores).length) return
    setError('')
    setMensaje('')
    setActualizando(true)
    const datos = new FormData(event.currentTarget)
    try {
      const respuesta = await agregarEmpresaAsociada(Object.fromEntries(datos.entries()))
      setEmpresa(respuesta)
      setEmpresaForm({
        razonSocial: respuesta.razonSocial,
        cuit: respuesta.cuit,
        condicionIva: respuesta.condicionIva,
        emailComercial: respuesta.emailComercial ?? '',
        telefonoComercial: respuesta.telefonoComercial ?? '',
        direccionFiscal: respuesta.direccionFiscal,
        direccionComercial: respuesta.direccionComercial ?? '',
        representanteLegal: respuesta.representanteLegal,
      })
      setMensaje('La empresa quedó asociada a tu cuenta.')
    } catch (cause) {
      const campo = campoDelError(cause.message)
      if (campo) setErroresEmpresa((actual) => ({ ...actual, [campo]: cause.message }))
      else setError(cause.message)
    } finally {
      setActualizando(false)
    }
  }

  function cambiarCampoEmpresa(event) {
    const { name, value } = event.target
    setEmpresaForm((actual) => ({ ...actual, [name]: value }))
    setErroresEmpresa((actual) => ({ ...actual, [name]: undefined }))
  }

  if (cargando) return <p className={styles.loading} role="status">Cargando perfil…</p>
  if (error && !perfil) return <p className={styles.feedbackError} role="alert">{error}</p>
  if (!perfil) return null

  const solicitudPendiente = empresa?.estadoUltimaSolicitud === 'PENDIENTE'

  return (
    <section className={styles.page}>
      <header className={styles.pageHeading}>
        <span className={styles.eyebrow}>MI CUENTA</span>
        <h1>Perfil</h1>
        <p>Actualizá tus datos personales y, si tenés una empresa asociada, enviá sus cambios a revisión.</p>
      </header>

      {error && <p className={styles.feedbackError} role="alert">{error}</p>}
      {mensaje && <p className={styles.feedbackSuccess} role="status">{mensaje}</p>}

      <section className={styles.card} aria-labelledby="personal-title">
        <div className={styles.sectionHeading}>
          <div>
            <h2 id="personal-title">Datos personales</h2>
            <p>Esta información identifica tu cuenta.</p>
          </div>
          <div className={styles.photoControl}>
            <div className={styles.avatar}>
              {fotoPreview ? <img src={fotoPreview} alt="Foto de perfil" /> : <span aria-hidden="true">{perfil.nombreCompleto.charAt(0).toUpperCase()}</span>}
            </div>
            <label className={styles.photoButton}>
              {subiendoFoto ? 'Subiendo…' : 'Cambiar foto'}
              <input type="file" accept="image/jpeg,image/png" onChange={subirFoto} disabled={subiendoFoto} />
            </label>
            <small>JPG o PNG · hasta 3 MB</small>
          </div>
        </div>

        <form className={styles.form} onSubmit={guardarPerfil}>
          <div className={styles.grid}>
            <label className={styles.field}>Nombre completo
              <input name="nombreCompleto" defaultValue={perfil.nombreCompleto} maxLength={150} required />
            </label>
            <label className={styles.field}>Correo electrónico
              <input name="email" type="email" defaultValue={perfil.email} maxLength={150} required />
            </label>
            <label className={styles.field}>Teléfono
              <input name="telefono" type="tel" defaultValue={perfil.telefono} maxLength={30} required />
            </label>
            <label className={styles.field}>DNI
              <input name="dni" defaultValue={perfil.dni} maxLength={15} required />
            </label>
            <label className={`${styles.field} ${styles.fullWidth}`}>Domicilio
              <input name="direccion" defaultValue={perfil.direccion ?? ''} maxLength={200} />
            </label>
          </div>
          <button className={styles.primaryButton} type="submit" disabled={actualizando}>
            {actualizando ? 'Guardando…' : 'Guardar datos personales'}
          </button>
        </form>
      </section>

      {usuario.rol !== 'ADMIN' && (
        <section className={styles.card} aria-labelledby="company-title">
          <div className={styles.sectionHeading}>
            <div>
              <h2 id="company-title">Perfil comercial</h2>
              <p>Los cambios se revisan antes de modificar los datos vigentes de la empresa.</p>
            </div>
            {empresa && <span className={styles.status}>{solicitudPendiente ? 'Cambios pendientes' : `Empresa ${empresa.estadoAprobacion.toLowerCase()}`}</span>}
          </div>

          {!empresa ? (
            usuario.rol === 'COMPRADOR' ? (
              <>
                <p className={styles.emptyCompany}>Todavía no tenés una empresa vinculada. Completá estos datos para asociarla a tu cuenta.</p>
                <form className={styles.form} onSubmit={asociarEmpresa} noValidate>
                  <fieldset className={styles.fieldset} disabled={actualizando}>
                    <CamposEmpresa values={empresaForm} onChange={cambiarCampoEmpresa} errores={erroresEmpresa} />
                  </fieldset>
                  <button className={styles.primaryButton} type="submit" disabled={actualizando}>
                    {actualizando ? 'Asociando…' : 'Agregar empresa asociada'}
                  </button>
                </form>
              </>
            ) : (
              <p className={styles.emptyCompany}>Tu cuenta no tiene una empresa asociada.</p>
            )
          ) : (
            <>
              {solicitudPendiente && <p className={styles.notice}>Ya enviaste cambios. Podrás volver a solicitar una modificación cuando el administrador resuelva esta solicitud.</p>}
              {empresa.estadoUltimaSolicitud === 'RECHAZADA' && empresa.motivoUltimaSolicitud && (
                <p className={styles.rejection}>La última solicitud fue rechazada: {empresa.motivoUltimaSolicitud}</p>
              )}
              <form className={styles.form} onSubmit={enviarCambioEmpresa} noValidate>
                <fieldset className={styles.fieldset} disabled={solicitudPendiente || actualizando}>
                  <CamposEmpresa values={empresaForm} onChange={cambiarCampoEmpresa} errores={erroresEmpresa} />
                </fieldset>
                {!solicitudPendiente && empresa.estadoAprobacion === 'APROBADA' && (
                  <button className={styles.primaryButton} type="submit" disabled={actualizando}>
                    {actualizando ? 'Enviando…' : 'Solicitar revisión de cambios'}
                  </button>
                )}
              </form>
            </>
          )}
        </section>
      )}
    </section>
  )
}

export default PerfilPage
