import { useState } from 'react'
import { registrarCuenta } from '../services/autenticacionService.js'
import { mapearConflictoRegistro } from '../validations/mapearConflictoRegistro.js'
import { validarRegistro } from '../validations/validarRegistro.js'
import { crearDatosRegistro } from '../utils/crearDatosRegistro.js'

function useRegistroForm() {
  const [perfil, setPerfil] = useState('COMPRADOR')
  const [empresaCompradora, setEmpresaCompradora] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [tipoMensaje, setTipoMensaje] = useState('')
  const [errores, setErrores] = useState({})
  const [erroresServidor, setErroresServidor] = useState({})
  const [mostrarErrores, setMostrarErrores] = useState(false)
  const [enviando, setEnviando] = useState(false)
  const proveedor = perfil === 'PROVEEDOR'

  function limpiarMensajesError() {
    if (tipoMensaje === 'error') {
      setMensaje('')
      setTipoMensaje('')
    }
  }

  function cambiarPerfil(nuevoPerfil) {
    setPerfil(nuevoPerfil)
    setEmpresaCompradora(false)
    setErrores({})
    setErroresServidor({})
    setMostrarErrores(false)
    setMensaje('')
    setTipoMensaje('')
  }

  function handleFormChange(event) {
    limpiarMensajesError()
    if (!mostrarErrores || event.target.name === 'perfil') return

    if (event.target.name === 'empresaCompradora') {
      setErrores({})
      setErroresServidor({})
      setMostrarErrores(false)
      return
    }

    if (erroresServidor[event.target.name]) {
      setErroresServidor((actuales) => {
        const siguientes = { ...actuales }
        delete siguientes[event.target.name]
        return siguientes
      })
    }
    setErrores(validarRegistro(new FormData(event.currentTarget), proveedor || empresaCompradora))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    const form = event.currentTarget
    const formData = new FormData(form)
    const incluirEmpresa = proveedor || empresaCompradora
    const erroresValidacion = validarRegistro(formData, incluirEmpresa)
    setErrores(erroresValidacion)
    setErroresServidor({})
    setMostrarErrores(true)
    if (Object.keys(erroresValidacion).length > 0) {
      setMensaje('')
      setTipoMensaje('')
      form.elements.namedItem(Object.keys(erroresValidacion)[0])?.focus()
      return
    }

    setEnviando(true)
    setMensaje('')
    setTipoMensaje('')
    setErrores({})
    setErroresServidor({})
    try {
      const resultado = await registrarCuenta(crearDatosRegistro(formData, perfil, incluirEmpresa))
      setTipoMensaje('success')
      setMensaje(
        resultado.estadoEmpresa === 'PENDIENTE'
          ? 'Registramos tu cuenta. Ya podés ingresar para consultar el estado; las funciones de proveedor quedarán disponibles cuando el administrador apruebe la empresa.'
          : 'Registramos tu cuenta correctamente. El inicio de sesión se conectará en el siguiente paso.',
      )
      form.reset()
      setPerfil('COMPRADOR')
      setEmpresaCompradora(false)
      setMostrarErrores(false)
    } catch (error) {
      setTipoMensaje('error')
      const conflicto = mapearConflictoRegistro(error)
      if (conflicto) {
        setErroresServidor({ [conflicto.campo]: conflicto.mensaje })
        setMensaje('Encontramos un dato que ya está registrado. Corregí el campo marcado para continuar.')
        window.requestAnimationFrame(() => form.elements.namedItem(conflicto.campo)?.focus())
      } else {
        setMensaje(error.message || 'No pudimos completar el registro. Intentá de nuevo.')
      }
    } finally {
      setEnviando(false)
    }
  }

  return {
    perfil,
    proveedor,
    empresaCompradora,
    setEmpresaCompradora,
    mensaje,
    tipoMensaje,
    errores,
    erroresServidor,
    enviando,
    cambiarPerfil,
    handleFormChange,
    handleSubmit,
  }
}

export default useRegistroForm
