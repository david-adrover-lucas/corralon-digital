import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { decidirCotizacion, listarCotizacionesComprador } from '../services/cotizacionesCompradorService.js'
import styles from '../styles/MisCotizacionesPage.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' })
const fecha = new Intl.DateTimeFormat('es-AR', { dateStyle: 'medium', timeStyle: 'short' })

function MisCotizacionesPage() {
  const navigate = useNavigate()
  const [cotizaciones, setCotizaciones] = useState([])
  const [cargando, setCargando] = useState(true)
  const [procesando, setProcesando] = useState(null)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState('')

  const cargar = useCallback(async () => {
    setError('')
    setCargando(true)
    try {
      setCotizaciones(await listarCotizacionesComprador())
    } catch (cause) {
      setError(cause.message)
    } finally {
      setCargando(false)
    }
  }, [])

  useEffect(() => {
    let activa = true
    listarCotizacionesComprador()
      .then((datos) => { if (activa) setCotizaciones(datos) })
      .catch((cause) => { if (activa) setError(cause.message) })
      .finally(() => { if (activa) setCargando(false) })
    return () => { activa = false }
  }, [])

  const solicitudes = useMemo(() => {
    const grupos = new Map()
    const propuestasPendientes = cotizaciones.filter((cotizacion) =>
      !['ACEPTADA', 'RECHAZADA'].includes(cotizacion.estado))
    for (const cotizacion of propuestasPendientes) {
      const grupo = grupos.get(cotizacion.idSolicitud) ?? []
      grupo.push(cotizacion)
      grupos.set(cotizacion.idSolicitud, grupo)
    }
    return [...grupos.entries()].map(([idSolicitud, propuestas]) => ({
      idSolicitud,
      propuestas: propuestas.sort((a, b) => Number(a.total) - Number(b.total)),
    }))
  }, [cotizaciones])

  async function resolver(cotizacion, decision) {
    setError('')
    setAviso('')
    setProcesando(cotizacion.idCotizacion)
    try {
      const actualizada = await decidirCotizacion(cotizacion.idCotizacion, decision)
      setCotizaciones((actuales) => actuales.map((item) =>
        item.idCotizacion === actualizada.idCotizacion ? actualizada : item))
      if (decision === 'ACEPTAR') {
        navigate('/mis-pedidos', { state: {
          notificacion: `Aceptaste la cotización de ${actualizada.proveedor}. La orden ya está en Mis pedidos.`,
        } })
      } else {
        setAviso(`Rechazaste la propuesta de ${actualizada.proveedor}.`)
      }
    } catch (cause) {
      setError(cause.message)
      if (cause.status === 409) await cargar()
    } finally {
      setProcesando(null)
    }
  }

  const estadoLegible = (cotizacion) => {
    const vencida = cotizacion.estado === 'RESPONDIDA' && cotizacion.fechaExpiracion
      && new Date(cotizacion.fechaExpiracion) < new Date()
    return vencida ? 'VENCIDA' : cotizacion.estado.replaceAll('_', ' ')
  }

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>COMPRAS</span>
        <h1>Comparar cotizaciones</h1>
        <p>Revisá precios, cantidades disponibles y validez. Al aceptar una propuesta se crea una orden para ese proveedor.</p>
      </header>

      <div className={styles.toolbar}>
        <button className={styles.secondary} type="button" onClick={cargar} disabled={cargando}>
          {cargando ? 'Actualizando…' : 'Actualizar propuestas'}
        </button>
        <Link className={styles.link} to="/mis-pedidos">Ver mis pedidos</Link>
      </div>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {aviso && <p className={styles.success} role="status">{aviso}</p>}
      {cargando && cotizaciones.length === 0 && <p className={styles.empty} role="status">Cargando cotizaciones…</p>}
      {!cargando && solicitudes.length === 0 && cotizaciones.length === 0 && !error && <div className={styles.empty}>
        <h2>Todavía no recibiste propuestas</h2>
        <p>Cuando un proveedor responda a una lista publicada, vas a poder comparar sus precios acá.</p>
        <Link to="/mis-listas">Ir a mis listas</Link>
      </div>}

      {!cargando && solicitudes.length === 0 && cotizaciones.length > 0 && !error && <div className={styles.empty}>
        <h2>No hay cotizaciones pendientes</h2>
        <p>Las propuestas aceptadas o rechazadas ya no aparecen en esta página. Consultá las órdenes aceptadas en Mis pedidos.</p>
        <Link to="/mis-pedidos">Ir a mis pedidos</Link>
      </div>}

      <div className={styles.groups}>
        {solicitudes.map(({ idSolicitud, propuestas }) => {
          const puedeElegir = propuestas.some((item) => item.estado === 'RESPONDIDA'
            && (!item.fechaExpiracion || new Date(item.fechaExpiracion) >= new Date()))
          return <section className={styles.group} key={idSolicitud}>
            <header className={styles.groupHeading}>
              <div><span className={styles.requestId}>SOLICITUD #{idSolicitud}</span>
                <h2>{propuestas[0]?.nombreLista || `Lista de materiales #${idSolicitud}`}</h2></div>
              <span>{propuestas.length} {propuestas.length === 1 ? 'propuesta' : 'propuestas'}</span>
            </header>
            <div className={styles.proposals}>
              {propuestas.map((cotizacion) => {
                const estado = estadoLegible(cotizacion)
                const accionable = cotizacion.estado === 'RESPONDIDA' && estado !== 'VENCIDA'
                return <article className={`${styles.card} ${cotizacion.estado === 'ACEPTADA' ? styles.accepted : ''}`} key={cotizacion.idCotizacion}>
                  <header className={styles.cardHeading}>
                    <div><h3>{cotizacion.proveedor}</h3><p>Cotización #{cotizacion.idCotizacion}</p></div>
                    <span className={`${styles.status} ${styles[`status${estado.replaceAll(' ', '')}`] || ''}`}>{estado}</span>
                  </header>
                  <div className={styles.validity}>
                    <span>Respondida: {cotizacion.fechaRespuesta ? fecha.format(new Date(cotizacion.fechaRespuesta)) : '—'}</span>
                    <span>Válida hasta: {cotizacion.fechaExpiracion ? fecha.format(new Date(cotizacion.fechaExpiracion)) : 'Sin fecha'}</span>
                  </div>
                  <div className={styles.tableWrap}>
                    <table><thead><tr><th>Material</th><th>Ofrecido</th><th>Precio unitario</th><th>Subtotal</th></tr></thead>
                      <tbody>{cotizacion.items.map((item) => <tr key={`${cotizacion.idCotizacion}-${item.idItemLista}`}>
                        <td>{item.producto}</td><td>{item.cantidadCotizada} {item.unidad}<small> de {item.cantidadSolicitada} solicitados</small></td>
                        <td>{moneda.format(item.precioUnitario)} / {item.unidad}</td><td>{moneda.format(item.subtotal)}</td>
                      </tr>)}</tbody>
                    </table>
                  </div>
                  <footer className={styles.cardFooter}>
                    <strong>Total: {moneda.format(cotizacion.total)}</strong>
                    {accionable && <div className={styles.actions}>
                      <button className={styles.reject} type="button" disabled={procesando === cotizacion.idCotizacion}
                        onClick={() => resolver(cotizacion, 'RECHAZAR')}>Rechazar</button>
                      <button className={styles.acceptButton} type="button" disabled={procesando === cotizacion.idCotizacion}
                        onClick={() => resolver(cotizacion, 'ACEPTAR')}>
                        {procesando === cotizacion.idCotizacion ? 'Procesando…' : 'Aceptar y generar orden'}
                      </button>
                    </div>}
                  </footer>
                </article>
              })}
            </div>
            {!puedeElegir && propuestas.every((item) => item.estado !== 'RESPONDIDA')
              && <p className={styles.note}>No hay propuestas vigentes para decidir por ahora.</p>}
          </section>
        })}
      </div>
    </section>
  )
}

export default MisCotizacionesPage
