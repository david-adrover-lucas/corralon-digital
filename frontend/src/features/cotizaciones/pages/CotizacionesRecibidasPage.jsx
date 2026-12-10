import { useEffect, useState } from 'react'
import { listarSolicitudesDisponibles, publicarCotizacion } from '../services/cotizacionesProveedorService.js'
import styles from '../styles/CotizacionesRecibidasPage.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' })

function CotizacionesRecibidasPage() {
  const [solicitudes, setSolicitudes] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [cargando, setCargando] = useState(true)
  const [procesando, setProcesando] = useState(null)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [erroresCampos, setErroresCampos] = useState({})

  useEffect(() => {
    let activo = true
    const actualizar = () => listarSolicitudesDisponibles()
      .then((datos) => {
        if (activo) {
          setSolicitudes(datos)
          setError('')
        }
      })
      .catch((cause) => { if (activo) setError(cause.message) })
      .finally(() => { if (activo) setCargando(false) })
    actualizar()
    const intervalo = window.setInterval(actualizar, 20000)
    return () => {
      activo = false
      window.clearInterval(intervalo)
    }
  }, [])

  async function recargar() {
    setError('')
    setCargando(true)
    try {
      setSolicitudes(await listarSolicitudesDisponibles())
    } catch (cause) {
      setError(cause.message)
    } finally {
      setCargando(false)
    }
  }

  async function responder(event, solicitud) {
    event.preventDefault()
    const form = event.currentTarget
    const seleccionados = [...form.querySelectorAll('input[name="incluirItem"]:checked')]
    const errores = {}
    if (seleccionados.length === 0) {
      errores.seleccion = 'Seleccioná al menos un material para incluir en tu cotización.'
    }
    const horasValidez = Number(form.elements.namedItem('horasValidez').value)
    if (![24, 48, 72, 168].includes(horasValidez)) errores.horasValidez = 'Elegí una duración disponible para la cotización.'
    const items = seleccionados.map((checkbox) => {
      const idItemLista = Number(checkbox.value)
      const precio = form.elements.namedItem(`precio-${idItemLista}`).value.trim()
      const precioUnitario = precio === '' ? Number.NaN : Number(precio)
      if (!Number.isFinite(precioUnitario) || precioUnitario < 0) {
        errores[`precio-${idItemLista}`] = 'Ingresá un precio válido, igual o mayor a cero.'
      }
      const solicitado = solicitud.items.find((item) => item.idItemLista === idItemLista)
      return {
        idItemLista,
        cantidadCotizada: Number(solicitado.cantidad),
        precioUnitario,
      }
    })
    setErroresCampos((actuales) => ({ ...actuales, [solicitud.idSolicitud]: errores }))
    if (Object.keys(errores).length > 0) {
      setError('Revisá los campos marcados antes de publicar la cotización.')
      return
    }

    setError('')
    setMensaje('')
    setProcesando(solicitud.idSolicitud)
    try {
      const cotizacion = await publicarCotizacion(solicitud.idSolicitud, {
        horasValidez,
        items,
      })
      setSolicitudes((actuales) => actuales.filter((actual) => actual.idSolicitud !== solicitud.idSolicitud))
      setErroresCampos((actuales) => { const siguientes = { ...actuales }; delete siguientes[solicitud.idSolicitud]; return siguientes })
      setMensaje(`Cotización publicada para “${solicitud.nombreLista}”. Total: ${moneda.format(cotizacion.total)}.`)
    } catch (cause) {
      setError(cause.message)
      if (cause.status === 409) recargar()
    } finally {
      setProcesando(null)
    }
  }

  const termino = busqueda.trim().toLocaleLowerCase('es-AR')
  const visibles = solicitudes.filter((solicitud) =>
    [solicitud.nombreLista, solicitud.comprador, ...solicitud.items.flatMap((item) => [item.producto, item.categoria])]
      .filter(Boolean).some((valor) => valor.toLocaleLowerCase('es-AR').includes(termino)))

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>VENTAS</span>
        <h1>Cotizaciones recibidas</h1>
        <p>Revisá las listas publicadas por compradores y cotizá todos los materiales que puedas abastecer. Podés responder solo una parte de la lista.</p>
      </header>

      <div className={styles.toolbar}>
        <label className={styles.search}>Buscar solicitudes
          <input value={busqueda} onChange={(event) => setBusqueda(event.target.value)} placeholder="Lista, comprador o material" />
        </label>
        <button className={styles.refresh} type="button" onClick={recargar} disabled={cargando}>{cargando ? 'Actualizando…' : 'Actualizar solicitudes'}</button>
      </div>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {mensaje && <p className={styles.success} role="status">{mensaje}</p>}
      {cargando && solicitudes.length === 0 && <p className={styles.empty} role="status">Cargando solicitudes…</p>}
      {!cargando && solicitudes.length === 0 && !error && <div className={styles.empty}><h2>No hay solicitudes pendientes</h2><p>Cuando un comprador publique una lista, aparecerá acá.</p></div>}
      {!cargando && solicitudes.length > 0 && visibles.length === 0 && <p className={styles.empty}>No hay solicitudes que coincidan con la búsqueda.</p>}

      <div className={styles.list}>
        {visibles.map((solicitud) => {
          const errores = erroresCampos[solicitud.idSolicitud] ?? {}
          return <article className={styles.card} key={solicitud.idSolicitud}>
          <header className={styles.cardHeading}>
            <div><span className={styles.listId}>SOLICITUD #{solicitud.idSolicitud}</span><h2>{solicitud.nombreLista}</h2>
              <p>Comprador: {solicitud.comprador}</p></div>
            <time dateTime={solicitud.fechaSolicitud}>{new Date(solicitud.fechaSolicitud).toLocaleString('es-AR')}</time>
          </header>

          <form className={styles.quoteForm} noValidate onSubmit={(event) => responder(event, solicitud)} onChange={(event) => {
            setError('')
            setErroresCampos((actuales) => {
              const siguientes = { ...actuales }
              const campos = { ...(siguientes[solicitud.idSolicitud] ?? {}) }
              if (event.target.name.startsWith('precio-')) delete campos[event.target.name]
              if (event.target.name === 'incluirItem') {
                delete campos[`precio-${event.target.value}`]
                if (event.target.checked) delete campos.seleccion
              }
              siguientes[solicitud.idSolicitud] = campos
              return siguientes
            })
          }}>
            <div className={styles.items}>
              {errores.seleccion && <p className={styles.fieldError} role="alert">{errores.seleccion}</p>}
              {solicitud.items.map((item) => {
                return <fieldset className={styles.item} key={item.idItemLista}>
                  <label className={styles.include}>
                    <input type="checkbox" name="incluirItem" value={item.idItemLista} defaultChecked />
                    <span>Incluir</span>
                  </label>
                  <div className={styles.itemInfo}>
                    <strong>{item.producto}</strong>
                    <span>{item.marca ? `${item.marca} · ` : ''}{item.categoria} · Solicitado: {item.cantidad} {item.unidad}</span>
                    {item.observaciones && <small>{item.observaciones}</small>}
                  </div>
                  <div className={styles.requestedQuantity}><span>Cantidad solicitada</span><strong>{item.cantidad} {item.unidad}</strong><small>La cotización conserva la cantidad solicitada.</small></div>
                  <label className={errores[`precio-${item.idItemLista}`] ? styles.invalidField : undefined}>Precio por unidad
                    <input name={`precio-${item.idItemLista}`} type="number" min="0" step="0.01" placeholder="0,00" aria-invalid={Boolean(errores[`precio-${item.idItemLista}`])} aria-describedby={errores[`precio-${item.idItemLista}`] ? `error-precio-${solicitud.idSolicitud}-${item.idItemLista}` : undefined} />
                    <small>ARS / {item.unidad}</small>
                    {errores[`precio-${item.idItemLista}`] && <span id={`error-precio-${solicitud.idSolicitud}-${item.idItemLista}`} className={styles.fieldError} role="alert">{errores[`precio-${item.idItemLista}`]}</span>}
                  </label>
                </fieldset>
              })}
            </div>

            <div className={styles.quoteFooter}>
              <label className={errores.horasValidez ? styles.invalidField : undefined}>Validez de la cotización
                <select name="horasValidez" defaultValue="48">
                  <option value="24">24 horas</option>
                  <option value="48">48 horas</option>
                  <option value="72">72 horas</option>
                  <option value="168">7 días</option>
                </select>
                {errores.horasValidez && <span className={styles.fieldError} role="alert">{errores.horasValidez}</span>}
              </label>
              <button className={styles.submit} type="submit" disabled={procesando === solicitud.idSolicitud}>
                {procesando === solicitud.idSolicitud ? 'Publicando…' : 'Publicar cotización'}
              </button>
            </div>
          </form>
          </article>
        })}
      </div>
    </section>
  )
}

export default CotizacionesRecibidasPage
