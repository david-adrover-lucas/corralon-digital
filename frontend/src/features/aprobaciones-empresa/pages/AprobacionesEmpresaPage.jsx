import { useEffect, useState } from 'react'
import { listarCambiosPendientes, listarEmpresasPendientes, resolverCambioEmpresa, resolverEmpresaPendiente } from '../services/aprobacionesEmpresaService.js'
import styles from '../styles/AprobacionesEmpresaPage.module.css'

const diferencias = [
  ['Razón social', 'razonSocialActual', 'razonSocial'],
  ['CUIT', 'cuitActual', 'cuit'],
  ['Condición IVA', 'condicionIvaActual', 'condicionIva'],
  ['Correo comercial', 'emailComercialActual', 'emailComercial'],
  ['Teléfono comercial', 'telefonoComercialActual', 'telefonoComercial'],
  ['Dirección fiscal', 'direccionFiscalActual', 'direccionFiscal'],
  ['Dirección comercial', 'direccionComercialActual', 'direccionComercial'],
  ['Representante legal', 'representanteLegalActual', 'representanteLegal'],
]

function AprobacionesEmpresaPage({ enPanel = false }) {
  const [solicitudes, setSolicitudes] = useState([])
  const [empresasNuevas, setEmpresasNuevas] = useState([])
  const [motivos, setMotivos] = useState({})
  const [cargando, setCargando] = useState(true)
  const [procesando, setProcesando] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    let activo = true
    Promise.all([listarCambiosPendientes(), listarEmpresasPendientes()])
      .then(([cambios, empresas]) => {
        if (activo) {
          setSolicitudes(cambios)
          setEmpresasNuevas(empresas)
        }
      })
      .catch((cause) => { if (activo) setError(cause.message) })
      .finally(() => { if (activo) setCargando(false) })
    return () => { activo = false }
  }, [])

  async function resolver(solicitud, decision) {
    const motivo = motivos[solicitud.id]?.trim() ?? ''
    if (decision === 'RECHAZAR' && !motivo) {
      setError('Escribí el motivo antes de rechazar la solicitud.')
      return
    }
    setError('')
    setProcesando(solicitud.id)
    try {
      await resolverCambioEmpresa(solicitud.id, decision, motivo)
      setSolicitudes((actuales) => actuales.filter((item) => item.id !== solicitud.id))
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando(null)
    }
  }

  async function resolverEmpresa(empresa, decision) {
    const motivo = motivos[`empresa-${empresa.idEmpresa}`]?.trim() ?? ''
    if (decision === 'RECHAZAR' && !motivo) {
      setError('Escribí el motivo antes de rechazar la solicitud.')
      return
    }
    setError('')
    setProcesando(`empresa-${empresa.idEmpresa}`)
    try {
      await resolverEmpresaPendiente(empresa.idEmpresa, decision, motivo)
      setEmpresasNuevas((actuales) => actuales.filter((item) => item.idEmpresa !== empresa.idEmpresa))
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando(null)
    }
  }

  return (
    <section className={`${styles.page}${enPanel ? ` ${styles.embedded}` : ''}`}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>ADMINISTRACIÓN</span>
        <h1>{enPanel ? 'Solicitudes pendientes' : 'Aprobaciones de empresas'}</h1>
        <p>Revisá los datos actuales y los cambios propuestos antes de aprobar o rechazar cada solicitud.</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {cargando && <p className={styles.feedback} role="status">Cargando solicitudes…</p>}
      {!cargando && solicitudes.length === 0 && !error && (
        <div className={styles.empty}>No hay cambios de empresa pendientes de revisión.</div>
      )}

      <h2 className={styles.sectionTitle}>Altas de empresas</h2>
      {!cargando && empresasNuevas.length === 0 && <div className={styles.empty}>No hay altas de empresas pendientes.</div>}
      <div className={styles.list}>
        {empresasNuevas.map((empresa) => {
          const id = `empresa-${empresa.idEmpresa}`
          return <article className={styles.card} key={id}>
            <div className={styles.cardHeading}>
              <div><h2>{empresa.razonSocial}</h2><p>{empresa.nombreSolicitante} · {empresa.emailSolicitante}</p></div>
              <time dateTime={empresa.fechaSolicitud}>{new Date(empresa.fechaSolicitud).toLocaleString('es-AR')}</time>
            </div>
            <div className={styles.comparison}>
              {[["Tipo", empresa.tipoEmpresa], ["CUIT", empresa.cuit], ["Representante legal", empresa.representanteLegal]].map(([label, value]) =>
                <div className={styles.change} key={label}><span>{label}</span><div><p>{value || '—'}</p></div></div>)}
            </div>
            <label className={styles.reason}>Motivo (obligatorio si rechazás)
              <textarea rows="2" maxLength={255} value={motivos[id] ?? ''} onChange={(event) => setMotivos({ ...motivos, [id]: event.target.value })} />
            </label>
            <div className={styles.actions}>
              <button type="button" onClick={() => resolverEmpresa(empresa, 'RECHAZAR')} disabled={procesando === id} className={styles.rejectButton}>Rechazar</button>
              <button type="button" onClick={() => resolverEmpresa(empresa, 'APROBAR')} disabled={procesando === id} className={styles.approveButton}>{procesando === id ? 'Procesando…' : 'Aprobar empresa'}</button>
            </div>
          </article>
        })}
      </div>

      <h2 className={styles.sectionTitle}>Cambios de empresas</h2>
      {!cargando && solicitudes.length === 0 && <div className={styles.empty}>No hay cambios de empresa pendientes de revisión.</div>}
      <div className={styles.list}>
        {solicitudes.map((solicitud) => (
          <article className={styles.card} key={solicitud.id}>
            <div className={styles.cardHeading}>
              <div>
                <h2>{solicitud.razonSocial}</h2>
                <p>{solicitud.solicitante} · {solicitud.emailSolicitante}</p>
              </div>
              <time dateTime={solicitud.fechaSolicitud}>{new Date(solicitud.fechaSolicitud).toLocaleString('es-AR')}</time>
            </div>

            <div className={styles.comparison}>
              {diferencias.map(([label, actual, propuesto]) => {
                const huboCambio = (solicitud[actual] ?? '') !== (solicitud[propuesto] ?? '')
                return <div className={`${styles.change} ${huboCambio ? styles.changed : ''}`} key={actual}>
                  <span>{label}{huboCambio && <strong className={styles.changedTag}>Cambio solicitado</strong>}</span>
                  <div><small>Actual</small><p>{solicitud[actual] || '—'}</p></div>
                  <div><small>Propuesto</small><p>{solicitud[propuesto] || '—'}</p></div>
                </div>
              })}
            </div>

            <label className={styles.reason}>Motivo (obligatorio si rechazás)
              <textarea
                rows="2"
                value={motivos[solicitud.id] ?? ''}
                maxLength={255}
                onChange={(event) => setMotivos({ ...motivos, [solicitud.id]: event.target.value })}
              />
            </label>
            <div className={styles.actions}>
              <button type="button" onClick={() => resolver(solicitud, 'RECHAZAR')} disabled={procesando === solicitud.id} className={styles.rejectButton}>Rechazar</button>
              <button type="button" onClick={() => resolver(solicitud, 'APROBAR')} disabled={procesando === solicitud.id} className={styles.approveButton}>
                {procesando === solicitud.id ? 'Procesando…' : 'Aprobar cambios'}
              </button>
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default AprobacionesEmpresaPage
