import { useState } from 'react'
import { useAuth } from '../context/useAuth.js'
import styles from '../styles/EstadoCuentaProveedor.module.css'

function EstadoCuentaProveedor() {
  const { usuario, actualizarSesion } = useAuth()
  const [actualizando, setActualizando] = useState(false)
  const [error, setError] = useState('')
  const rechazada = usuario.estadoEmpresa === 'RECHAZADA' || usuario.estado === 'RECHAZADO'

  async function revisarEstado() {
    setError('')
    setActualizando(true)
    try {
      await actualizarSesion()
    } catch (cause) {
      setError(cause.message || 'No pudimos consultar el estado de la solicitud.')
    } finally {
      setActualizando(false)
    }
  }

  return (
    <section className={styles.page}>
      <article className={`${styles.card} ${rechazada ? styles.rejected : ''}`}>
        <span className={styles.eyebrow}>CUENTA PROVEEDORA</span>
        <div className={styles.statusIcon} aria-hidden="true">{rechazada ? '!' : '…'}</div>
        <h1>{rechazada ? 'Solicitud de proveedor rechazada' : 'Estamos revisando tu solicitud'}</h1>
        {rechazada ? (
          <>
            <p>El administrador revisó los datos de tu empresa y no aprobó la solicitud.</p>
            {usuario.motivoRechazo && <div className={styles.reason}><strong>Motivo informado</strong><span>{usuario.motivoRechazo}</span></div>}
            <p>Si necesitás aclarar o corregir la información, contactá al administrador por un canal alternativo.</p>
          </>
        ) : (
          <p>Tu cuenta se creó correctamente. Cuando el administrador apruebe la empresa, vas a poder acceder a las funciones de proveedor.</p>
        )}
        {usuario.estadoEmpresa && <p className={styles.statusLine}>Estado de la empresa: <strong>{usuario.estadoEmpresa}</strong></p>}
        {error && <p className={styles.error} role="alert">{error}</p>}
        <button type="button" onClick={revisarEstado} disabled={actualizando}>
          {actualizando ? 'Consultando…' : 'Actualizar estado'}
        </button>
      </article>
    </section>
  )
}

export default EstadoCuentaProveedor
