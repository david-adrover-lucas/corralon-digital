import { useEffect, useState } from 'react'
import { listarUnidades } from '../../panel/services/panelProductosService.js'
import {
  agregarItemLista,
  crearLista,
  enviarListaACotizar,
  listarMisListas,
  quitarItemLista,
  retirarPublicacionLista,
} from '../services/listasService.js'
import styles from '../styles/MisListasPage.module.css'

const unidadesFraccionables = new Set(['kg', 'l', 'm2', 'm3', 'ml', 'tn'])

function MisListasPage() {
  const [listas, setListas] = useState([])
  const [unidades, setUnidades] = useState([])
  const [nombre, setNombre] = useState('')
  const [cargando, setCargando] = useState(true)
  const [procesando, setProcesando] = useState('')
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [unidadElegida, setUnidadElegida] = useState({})

  useEffect(() => {
    let activo = true
    Promise.all([listarMisListas(), listarUnidades()])
      .then(([listasUsuario, unidadesDisponibles]) => {
        if (!activo) return
        setListas(listasUsuario)
        setUnidades(unidadesDisponibles)
      })
      .catch((cause) => { if (activo) setError(cause.message) })
      .finally(() => { if (activo) setCargando(false) })
    const intervalo = window.setInterval(() => {
      listarMisListas()
        .then((listasActualizadas) => { if (activo) setListas(listasActualizadas) })
        .catch((cause) => { if (activo) setError(cause.message) })
    }, 20000)
    return () => {
      activo = false
      window.clearInterval(intervalo)
    }
  }, [])

  async function nuevaLista(event) {
    event.preventDefault()
    setError('')
    setMensaje('')
    setProcesando('crear')
    try {
      const lista = await crearLista(nombre.trim())
      setListas((actuales) => [lista, ...actuales])
      setNombre('')
      setMensaje('Lista creada. Ahora agregá los materiales que necesitás.')
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando('')
    }
  }

  async function agregarItem(event, lista) {
    event.preventDefault()
    const form = event.currentTarget
    const datos = new FormData(form)
    setError('')
    setMensaje('')
    setProcesando(`item-${lista.idLista}`)
    try {
      const item = await agregarItemLista(lista.idLista, {
        nombreProducto: datos.get('nombreProducto').trim(),
        idUnidad: Number(datos.get('idUnidad')),
        cantidad: Number(datos.get('cantidad')),
        observaciones: datos.get('observaciones') || null,
      })
      setListas((actuales) => actuales.map((actual) => actual.idLista === lista.idLista
        ? { ...actual, items: [...actual.items, item] }
        : actual))
      form.reset()
      setUnidadElegida((actual) => ({ ...actual, [lista.idLista]: '' }))
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando('')
    }
  }

  async function quitarItem(lista, item) {
    setError('')
    setProcesando(`quitar-${item.idItemLista}`)
    try {
      await quitarItemLista(lista.idLista, item.idItemLista)
      setListas((actuales) => actuales.map((actual) => actual.idLista === lista.idLista
        ? { ...actual, items: actual.items.filter((linea) => linea.idItemLista !== item.idItemLista) }
        : actual))
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando('')
    }
  }

  async function solicitarCotizaciones(lista) {
    setError('')
    setMensaje('')
    setProcesando(`solicitud-${lista.idLista}`)
    try {
      const solicitud = await enviarListaACotizar(lista.idLista)
      setListas((actuales) => actuales.map((actual) => actual.idLista === lista.idLista
        ? { ...actual, idSolicitudCotizacion: solicitud.idSolicitud, estadoSolicitudCotizacion: 'PUBLICADA', fechaSolicitudCotizacion: solicitud.fechaSolicitud }
        : actual))
      setMensaje(`La lista “${lista.nombre}” ya está disponible para los proveedores.`)
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando('')
    }
  }

  async function eliminarPublicacion(lista) {
    const confirmar = window.confirm('¿Eliminar esta publicación? Dejará de aparecer para todos los proveedores y no podrás recibir más cotizaciones para esta lista.')
    if (!confirmar) return
    setError('')
    setMensaje('')
    setProcesando(`eliminar-publicacion-${lista.idLista}`)
    try {
      await retirarPublicacionLista(lista.idLista)
      setListas((actuales) => actuales.filter((actual) => actual.idLista !== lista.idLista))
      setMensaje(`Se retiró la publicación de “${lista.nombre}”. Ya no aparece para los proveedores.`)
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando('')
    }
  }

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>COMPRAS</span>
        <h1>Mis listas de materiales</h1>
        <p>Describí los materiales que necesitás, elegí la unidad y la cantidad. No hace falta que ya estén publicados por un proveedor.</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {mensaje && <p className={styles.success} role="status">{mensaje}</p>}

      <form className={styles.createForm} onSubmit={nuevaLista}>
        <label htmlFor="list-name">Nombre de la lista</label>
        <div>
          <input id="list-name" value={nombre} onChange={(event) => setNombre(event.target.value)} maxLength={150} required placeholder="Ej.: Materiales para el baño" />
          <button type="submit" disabled={procesando === 'crear'}>{procesando === 'crear' ? 'Creando…' : 'Crear lista'}</button>
        </div>
      </form>

      {cargando && <p className={styles.empty} role="status">Cargando tus listas…</p>}
      {!cargando && listas.length === 0 && <div className={styles.empty}><h2>Todavía no creaste listas</h2><p>Creá una lista para reunir los materiales que necesitás.</p></div>}
      {!cargando && unidades.length === 0 && <p className={styles.hint}>No hay unidades de medida disponibles. Contactá al administrador para cargar las unidades del sistema.</p>}

      <div className={styles.list}>
        {listas.map((lista) => {
          const enviada = Boolean(lista.idSolicitudCotizacion)
          const esperandoProveedor = lista.estadoSolicitudCotizacion === 'PENDIENTE_PROVEEDOR'
          const unidadActual = unidades.find((unidad) => unidad.idUnidad === Number(unidadElegida[lista.idLista]))
          const unidadFraccionable = unidadesFraccionables.has(unidadActual?.abreviatura?.toLocaleLowerCase('es-AR'))
          const pasoCantidad = unidadFraccionable ? '0.01' : '1'
          return <article className={styles.card} key={lista.idLista}>
            <header className={styles.cardHeading}>
              <div><span className={styles.listNumber}>LISTA #{lista.idLista}</span><h2>{lista.nombre}</h2>
                <p>Creada el {new Date(lista.fechaCreacion).toLocaleDateString('es-AR')}</p></div>
              {enviada ? <div className={styles.cardControls}>
                <span className={`${styles.badge} ${styles.sent}`}>{esperandoProveedor ? 'Esperando confirmación del proveedor' : 'Enviada a cotizar'}</span>
                {!esperandoProveedor && <button className={styles.removeButton} type="button"
                  disabled={procesando === `eliminar-publicacion-${lista.idLista}`}
                  onClick={() => eliminarPublicacion(lista)}>
                  {procesando === `eliminar-publicacion-${lista.idLista}` ? 'Retirando…' : 'Eliminar publicación'}
                </button>}
              </div> : <span className={styles.badge}>Borrador</span>}
            </header>

            {lista.items.length > 0 ? <ul className={styles.items}>
              {lista.items.map((item) => <li key={item.idItemLista}>
                <div><strong>{item.producto}</strong><span>{item.marca ? `${item.marca} · ` : ''}{item.categoria} · {item.cantidad} {item.unidad}</span>
                  {item.observaciones && <small>{item.observaciones}</small>}</div>
                {!enviada && <button className={styles.removeButton} type="button" disabled={procesando === `quitar-${item.idItemLista}`} onClick={() => quitarItem(lista, item)}>Quitar</button>}
              </li>)}
            </ul> : <p className={styles.noItems}>Todavía no hay materiales en esta lista. Usá el formulario para agregar el primero.</p>}

            {!enviada && <>
              <form className={styles.itemForm} onSubmit={(event) => agregarItem(event, lista)}>
                <label>Material o producto
                  <input name="nombreProducto" maxLength={200} required placeholder="Ej.: Ladrillo hueco de 12" />
                </label>
                <label>Unidad de medida
                  <select name="idUnidad" value={unidadElegida[lista.idLista] ?? ''} onChange={(event) => setUnidadElegida((actual) => ({ ...actual, [lista.idLista]: event.target.value }))} required disabled={unidades.length === 0}>
                    <option value="" disabled>Elegí la unidad que necesitás</option>
                    {unidades.map((unidad) => <option key={unidad.idUnidad} value={unidad.idUnidad}>{unidad.nombre} ({unidad.abreviatura})</option>)}
                  </select>
                </label>
                <label>Cantidad
                  <input name="cantidad" type="number" min={unidadFraccionable ? '0.01' : '1'} step={pasoCantidad} required />
                </label>
                <label className={styles.observation}>Observaciones (opcional)
                  <input name="observaciones" maxLength={255} placeholder="Medidas, color u otra especificación" />
                </label>
                <button type="submit" disabled={procesando === `item-${lista.idLista}` || unidades.length === 0}>
                  {procesando === `item-${lista.idLista}` ? 'Agregando…' : 'Agregar producto'}
                </button>
              </form>
              <div className={styles.listActions}>
                <span>{lista.items.length} {lista.items.length === 1 ? 'producto' : 'productos'}</span>
                <button type="button" disabled={lista.items.length === 0 || procesando === `solicitud-${lista.idLista}`} onClick={() => solicitarCotizaciones(lista)}>
                  {procesando === `solicitud-${lista.idLista}` ? 'Publicando…' : 'Publicar cotización'}
                </button>
              </div>
            </>}
            {enviada && <p className={styles.sentDate}>{esperandoProveedor
              ? 'Elegiste una cotizacion. La lista desaparecera de aqui cuando el proveedor confirme la orden; mientras tanto, podes seguir el pedido en Mis pedidos.'
              : `Solicitud enviada el ${new Date(lista.fechaSolicitudCotizacion).toLocaleString('es-AR')}. La lista esta publicada para los proveedores.`}</p>}
          </article>
        })}
      </div>
    </section>
  )
}

export default MisListasPage
