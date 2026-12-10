import { useEffect, useMemo, useState } from 'react'
import {
  actualizarEstadoPublicacion,
  actualizarPrecioYStock,
  listarCategorias,
  listarMisPublicaciones,
  listarUnidades,
  obtenerEstadisticasProductos,
  publicarProducto,
} from '../services/panelProductosService.js'
import styles from '../styles/PanelProductos.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS', maximumFractionDigits: 2 })
const cantidad = new Intl.NumberFormat('es-AR', { maximumFractionDigits: 4 })

function PanelProveedor() {
  const [productos, setProductos] = useState([])
  const [estadisticas, setEstadisticas] = useState([])
  const [categorias, setCategorias] = useState([])
  const [unidades, setUnidades] = useState([])
  const [dias, setDias] = useState(30)
  const [filtroEstado, setFiltroEstado] = useState('TODOS')
  const [cargando, setCargando] = useState(true)
  const [cargandoEstadisticas, setCargandoEstadisticas] = useState(true)
  const [formAbierto, setFormAbierto] = useState(false)
  const [editando, setEditando] = useState(null)
  const [procesando, setProcesando] = useState(false)
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')

  useEffect(() => {
    let vigente = true
    Promise.all([listarMisPublicaciones(), listarCategorias(), listarUnidades()])
      .then(([publicaciones, categoriasDisponibles, unidadesDisponibles]) => {
        if (!vigente) return
        setProductos(publicaciones)
        setCategorias(categoriasDisponibles)
        setUnidades(unidadesDisponibles)
      })
      .catch((cause) => { if (vigente) setError(cause.message) })
      .finally(() => { if (vigente) setCargando(false) })
    return () => { vigente = false }
  }, [])

  useEffect(() => {
    let vigente = true
    obtenerEstadisticasProductos(dias)
      .then((datos) => { if (vigente) setEstadisticas(datos) })
      .catch((cause) => { if (vigente) setError(cause.message) })
      .finally(() => { if (vigente) setCargandoEstadisticas(false) })
    return () => { vigente = false }
  }, [dias])

  const estadisticasPorOferta = useMemo(() => new Map(estadisticas.map((item) => [item.idOferta, item])), [estadisticas])
  const productosConEstadisticas = useMemo(() => productos.map((producto) => ({
    ...producto,
    metricas: estadisticasPorOferta.get(producto.idOferta) ?? { unidadesVendidas: 0, pedidos: 0, montoVendido: 0 },
  })), [productos, estadisticasPorOferta])
  const masVendidoId = useMemo(() => {
    const vendidos = productosConEstadisticas.filter((producto) => Number(producto.metricas.unidadesVendidas) > 0)
    return vendidos.length ? [...vendidos].sort((a, b) => Number(b.metricas.unidadesVendidas) - Number(a.metricas.unidadesVendidas))[0].idOferta : null
  }, [productosConEstadisticas])
  const menosVendidoId = useMemo(() => {
    return productosConEstadisticas.length > 1
      ? [...productosConEstadisticas].sort((a, b) => Number(a.metricas.unidadesVendidas) - Number(b.metricas.unidadesVendidas))[0].idOferta
      : null
  }, [productosConEstadisticas])
  const visibles = productosConEstadisticas.filter((producto) => filtroEstado === 'TODOS'
    || (filtroEstado === 'ACTIVOS' && producto.activo)
    || (filtroEstado === 'PAUSADOS' && !producto.activo))
  const activos = productos.filter((producto) => producto.activo).length

  function cambiarPeriodo(event) {
    setCargandoEstadisticas(true)
    setDias(Number(event.target.value))
  }

  async function publicar(event) {
    event.preventDefault()
    const form = event.currentTarget
    const datos = new FormData(form)
    setError('')
    setMensaje('')
    setProcesando(true)
    try {
      const creado = await publicarProducto({
        nombre: datos.get('nombre'),
        descripcion: datos.get('descripcion'),
        marca: datos.get('marca'),
        idCategoria: Number(datos.get('idCategoria')),
        idUnidad: Number(datos.get('idUnidad')),
        precio: Number(datos.get('precio')),
        stock: Number(datos.get('stock')),
      })
      setProductos((actuales) => [creado, ...actuales])
      form.reset()
      setFormAbierto(false)
      setMensaje('El producto quedó publicado y ya aparece en el catálogo de compradores.')
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando(false)
    }
  }

  async function cambiarEstado(producto) {
    setError('')
    setMensaje('')
    try {
      const actualizado = await actualizarEstadoPublicacion(producto.idOferta, !producto.activo)
      setProductos((actuales) => actuales.map((item) => item.idOferta === producto.idOferta ? actualizado : item))
      setMensaje(actualizado.activo ? 'La publicación volvió a estar activa.' : 'La publicación quedó pausada.')
    } catch (cause) {
      setError(cause.message)
    }
  }

  async function guardarInventario(event, producto) {
    event.preventDefault()
    const datos = new FormData(event.currentTarget)
    setError('')
    setMensaje('')
    setProcesando(true)
    try {
      const actualizado = await actualizarPrecioYStock(producto.idOferta, {
        precio: Number(datos.get('precio')),
        stock: Number(datos.get('stock')),
      })
      setProductos((actuales) => actuales.map((item) => item.idOferta === producto.idOferta ? actualizado : item))
      setEditando(null)
      setMensaje(`Se actualizaron el precio y el stock de ${producto.nombre}.`)
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando(false)
    }
  }

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>GESTIÓN DEL CATÁLOGO</span>
        <h1>Productos publicados</h1>
        <p>Administrá el precio, el stock y el estado de tus publicaciones. Las ventas se calculan sobre pedidos confirmados.</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {mensaje && <p className={styles.feedbackSuccess} role="status">{mensaje}</p>}

      <section className={styles.publishCard} aria-labelledby="publish-product-title">
        <button className={styles.publishToggle} type="button" aria-expanded={formAbierto} aria-controls="publish-product-form"
          onClick={() => setFormAbierto((abierto) => !abierto)}>
          <span><strong id="publish-product-title">Publicar un producto</strong><small>Agregá un producto al catálogo con su precio y stock inicial.</small></span>
          <span className={styles.toggleIcon} aria-hidden="true">{formAbierto ? '−' : '+'}</span>
        </button>
        {formAbierto && <form id="publish-product-form" className={styles.formGrid} onSubmit={publicar}>
          <label className={styles.field}>Nombre del producto
            <input name="nombre" maxLength={200} required />
          </label>
          <label className={styles.field}>Marca
            <input name="marca" maxLength={100} />
          </label>
          <label className={styles.field}>Categoría
            <select name="idCategoria" defaultValue="" required>
              <option value="" disabled>Seleccioná una categoría</option>
              {categorias.map((categoria) => <option key={categoria.idCategoria} value={categoria.idCategoria}>{categoria.nombre}</option>)}
            </select>
          </label>
          <label className={styles.field}>Unidad de medida
            <select name="idUnidad" defaultValue="" required>
              <option value="" disabled>Seleccioná una unidad</option>
              {unidades.map((unidad) => <option key={unidad.idUnidad} value={unidad.idUnidad}>{unidad.nombre} ({unidad.abreviatura})</option>)}
            </select>
          </label>
          <label className={`${styles.field} ${styles.spanAll}`}>Descripción
            <textarea name="descripcion" maxLength={500} rows="3" />
          </label>
          <label className={styles.field}>Precio base (ARS)
            <input name="precio" type="number" min="0.01" step="0.01" required />
          </label>
          <label className={styles.field}>Stock inicial
            <input name="stock" type="number" min="0" step="0.0001" required />
          </label>
          <button className={`${styles.primaryButton} ${styles.spanAll}`} type="submit" disabled={procesando || cargando || categorias.length === 0 || unidades.length === 0}>
            {procesando ? 'Publicando…' : 'Publicar producto'}
          </button>
        </form>}
      </section>

      <section className={styles.offerSection} aria-labelledby="published-title">
        <div className={styles.sectionTitle}>
          <div><h2 id="published-title">Tu catálogo</h2><p>{activos} activos · {productos.length - activos} pausados</p></div>
          <label className={styles.filterField}>Mostrar
            <select value={filtroEstado} onChange={(event) => setFiltroEstado(event.target.value)}>
              <option value="TODOS">Todos ({productos.length})</option>
              <option value="ACTIVOS">Activos ({activos})</option>
              <option value="PAUSADOS">Pausados ({productos.length - activos})</option>
            </select>
          </label>
        </div>
        <div className={styles.statsToolbar}>
          <span>Rendimiento por producto</span>
          <label>Período
            <select value={dias} onChange={cambiarPeriodo}>
              <option value={7}>Últimos 7 días</option>
              <option value={30}>Últimos 30 días</option>
            </select>
          </label>
        </div>
        {cargando && <p className={styles.feedback} role="status">Cargando tus publicaciones…</p>}
        {cargandoEstadisticas && <p className={styles.feedback} role="status">Actualizando ventas…</p>}
        {!cargando && productos.length === 0 && !error && (
          <div className={styles.empty}><h2>Todavía no publicaste productos</h2><p>Usá “Publicar un producto” para agregar el primero a tu catálogo.</p></div>
        )}
        {!cargando && productos.length > 0 && visibles.length === 0 && <div className={styles.empty}>No hay publicaciones con este estado.</div>}
        <div className={styles.offerList}>
          {visibles.map((producto) => {
            const metrica = producto.metricas
            const ranking = producto.idOferta === masVendidoId ? 'Más vendido'
              : producto.idOferta === menosVendidoId ? 'Menos vendido' : ''
            return <article className={styles.card} key={producto.idOferta}>
              <div className={styles.cardHeader}>
                <div>
                  <div className={styles.productBadges}>
                    <span className={`${styles.status} ${producto.activo ? styles.statusActive : styles.statusPaused}`}>{producto.activo ? 'Activo' : 'Pausado'}</span>
                    {Number(producto.stock) <= 0 && <span className={styles.stockEmpty}>Sin stock</span>}
                    {ranking && <span className={styles.rankBadge}>{ranking}</span>}
                  </div>
                  <h3>{producto.nombre}</h3>
                  <p className={styles.cardMeta}>{producto.marca ? `${producto.marca} · ` : ''}{producto.categoria} · Se vende por {producto.unidad}</p>
                </div>
                <div className={styles.productPrice}><strong>{moneda.format(producto.precio)}</strong><span>por {producto.unidad}</span></div>
              </div>
              {producto.descripcion && <p className={styles.cardMeta}>{producto.descripcion}</p>}
              <div className={styles.productStats} aria-label={`Ventas de los últimos ${dias} días`}>
                <div><span>Stock disponible</span><strong>{cantidad.format(producto.stock ?? 0)} {producto.unidad}</strong></div>
                <div><span>Unidades vendidas</span><strong>{cantidad.format(metrica.unidadesVendidas)} {producto.unidad}</strong></div>
                <div><span>Pedidos</span><strong>{metrica.pedidos}</strong></div>
                <div><span>Monto vendido</span><strong>{moneda.format(metrica.montoVendido)}</strong></div>
              </div>
              {editando === producto.idOferta ? <form className={styles.inventoryForm} onSubmit={(event) => guardarInventario(event, producto)}>
                <label className={styles.field}>Precio base (ARS)
                  <input name="precio" type="number" min="0.01" step="0.01" defaultValue={producto.precio} required />
                </label>
                <label className={styles.field}>Stock disponible ({producto.unidad})
                  <input name="stock" type="number" min="0" step="0.0001" defaultValue={producto.stock} required />
                </label>
                <div className={styles.cardActions}>
                  <button className={styles.secondaryButton} type="button" onClick={() => setEditando(null)}>Cancelar</button>
                  <button className={styles.primaryButton} type="submit" disabled={procesando}>{procesando ? 'Guardando…' : 'Guardar cambios'}</button>
                </div>
              </form> : <div className={styles.cardActions}>
                <button className={styles.secondaryButton} type="button" onClick={() => setEditando(producto.idOferta)}>Editar precio y stock</button>
                <button className={styles.primaryButton} type="button" onClick={() => cambiarEstado(producto)}>
                  {producto.activo ? 'Pausar publicación' : 'Reactivar publicación'}
                </button>
              </div>}
            </article>
          })}
        </div>
      </section>
    </section>
  )
}

export default PanelProveedor
