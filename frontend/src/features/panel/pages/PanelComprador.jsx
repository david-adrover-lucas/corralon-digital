import { useEffect, useMemo, useState } from 'react'
import { comprarDirectamente, listarOfertasCatalogo } from '../services/panelProductosService.js'
import styles from '../styles/PanelProductos.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' })
const cantidadFormato = new Intl.NumberFormat('es-AR', { maximumFractionDigits: 4 })

function condicionTramo(promocion, tramo, unidad) {
  const minimo = promocion.tipoCondicion === 'CANTIDAD'
    ? Number(tramo.minimoCantidad)
    : Number(tramo.minimoImporte)
  if (minimo === 0) return 'Sin mínimo'
  return promocion.tipoCondicion === 'CANTIDAD'
    ? `Desde ${cantidadFormato.format(minimo)} ${unidad}`
    : `Desde ${moneda.format(minimo)} en este producto`
}

function beneficioTramo(tramo, unidad) {
  return tramo.tipoBeneficio === 'PORCENTAJE'
    ? `${cantidadFormato.format(Number(tramo.valor))} % de descuento · ${moneda.format(tramo.precioUnitarioPromocional)} / ${unidad}`
    : `${moneda.format(tramo.precioUnitarioPromocional)} / ${unidad}`
}

function PanelComprador() {
  const [productos, setProductos] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [productoDetalle, setProductoDetalle] = useState(null)
  const [cantidad, setCantidad] = useState('1')
  const [comprando, setComprando] = useState(false)
  const [errorCompra, setErrorCompra] = useState('')
  const [mensajeCompra, setMensajeCompra] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let activo = true
    listarOfertasCatalogo()
      .then((datos) => { if (activo) setProductos(datos) })
      .catch((cause) => { if (activo) setError(cause.message) })
      .finally(() => { if (activo) setCargando(false) })
    return () => { activo = false }
  }, [])

  useEffect(() => {
    if (!productoDetalle) return undefined
    function cerrarConEscape(event) {
      if (event.key === 'Escape') setProductoDetalle(null)
    }
    window.addEventListener('keydown', cerrarConEscape)
    return () => window.removeEventListener('keydown', cerrarConEscape)
  }, [productoDetalle])

  const visibles = useMemo(() => {
    const termino = busqueda.trim().toLocaleLowerCase('es-AR')
    if (!termino) return productos
    return productos.filter((producto) => [producto.nombre, producto.marca, producto.categoria, producto.proveedor, producto.razonSocial]
      .filter(Boolean).some((valor) => valor.toLocaleLowerCase('es-AR').includes(termino)))
  }, [productos, busqueda])

  const unidadActual = productoDetalle?.unidad?.toLocaleLowerCase('es-AR')
  const unidadFraccionable = ['kg', 'l', 'm2', 'm3', 'ml', 'tn', 'm'].includes(unidadActual)
  const pasoCantidad = unidadFraccionable ? '0.01' : '1'
  const stockDisponible = Number(productoDetalle?.stock ?? 0)
  const cantidadNumerica = Number(cantidad)
  const cantidadValida = Number.isFinite(cantidadNumerica)
    && cantidadNumerica > 0
    && cantidadNumerica <= stockDisponible
    && (unidadFraccionable || Number.isInteger(cantidadNumerica))
  const subtotalBaseEstimado = Number((Number(productoDetalle?.precio ?? 0) * cantidadNumerica).toFixed(2))
  const condicionEstimacion = productoDetalle?.promocion?.tipoCondicion === 'CANTIDAD'
    ? cantidadNumerica
    : subtotalBaseEstimado
  const tramoEstimado = productoDetalle?.promocion?.tramos
    ?.filter((tramo) => Number(productoDetalle.promocion.tipoCondicion === 'CANTIDAD'
      ? tramo.minimoCantidad : tramo.minimoImporte) <= condicionEstimacion)
    .sort((a, b) => Number(productoDetalle.promocion.tipoCondicion === 'CANTIDAD'
      ? a.minimoCantidad : a.minimoImporte) - Number(productoDetalle.promocion.tipoCondicion === 'CANTIDAD'
      ? b.minimoCantidad : b.minimoImporte))
    .at(-1)
  const precioUnitarioEstimado = Number(tramoEstimado?.precioUnitarioPromocional ?? productoDetalle?.precio ?? 0)
  const subtotalEstimado = Number((precioUnitarioEstimado * cantidadNumerica).toFixed(2))
  const ahorroEstimado = Math.max(0, subtotalBaseEstimado - subtotalEstimado)

  async function confirmarCompra() {
    if (!productoDetalle || !cantidadValida) return
    setComprando(true)
    setErrorCompra('')
    setMensajeCompra('')
    try {
      const pedido = await comprarDirectamente(productoDetalle.idOferta, cantidadNumerica)
      setProductos((actuales) => actuales.map((item) => item.idOferta === productoDetalle.idOferta
        ? { ...item, stock: Number(item.stock) - cantidadNumerica }
        : item))
      setMensajeCompra(`Pedido #${pedido.idPedido} enviado al proveedor. El stock quedó reservado mientras confirma.`)
      setProductoDetalle(null)
    } catch (cause) {
      setErrorCompra(cause.message)
      if (cause.status === 409) {
        listarOfertasCatalogo().then(setProductos).catch(() => {})
      }
    } finally {
      setComprando(false)
    }
  }

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>PANEL COMPRADOR</span>
        <h1>Productos publicados</h1>
        <p>Explorá productos con publicaciones activas de proveedores aprobados.</p>
      </header>

      <label className={styles.search}>
        <span>Buscar productos</span>
        <input value={busqueda} onChange={(event) => setBusqueda(event.target.value)} placeholder="Nombre, marca, categoría o proveedor" />
      </label>

      {mensajeCompra && <p className={styles.feedbackSuccess} role="status">{mensajeCompra}</p>}
      {error && <p className={styles.error} role="alert">{error}</p>}
      {cargando && <p className={styles.feedback} role="status">Cargando productos…</p>}
      {!cargando && !error && productos.length === 0 && (
        <div className={styles.empty}>
          <h2>Todavía no hay productos publicados</h2>
          <p>Cuando los proveedores publiquen sus productos, van a aparecer acá.</p>
        </div>
      )}
      {!cargando && !error && productos.length > 0 && visibles.length === 0 && (
        <div className={styles.empty}>No encontramos productos que coincidan con la búsqueda.</div>
      )}

      <div className={styles.productGrid}>
        {visibles.map((producto) => (
          <article className={styles.productCard} key={producto.idOferta}>
            <div className={styles.productTopline}>
              <span className={styles.category}>{producto.categoria}</span>
              <span className={styles.stock}>{producto.stock} {producto.unidad} disponibles</span>
            </div>
            <h2>{producto.nombre}</h2>
            {producto.marca && <p className={styles.brand}>{producto.marca}</p>}
            {producto.descripcion && <p className={styles.description}>{producto.descripcion}</p>}
            <div className={styles.productFooter}>
              {producto.promocion ? <div className={styles.catalogPromotion}>
                <span className={styles.promotionBadge}>Oferta vigente</span>
                <del>Precio base: {moneda.format(producto.precio)} / {producto.unidad}</del>
                <small>El precio promocional depende del mínimo indicado en cada tramo.</small>
                {producto.promocion.descripcion && <span className={styles.promotionDescription}>{producto.promocion.descripcion}</span>}
                <div className={styles.catalogTiers}>{producto.promocion.tramos.map((tramo, index) => <div className={styles.catalogTier} key={`${producto.idOferta}-${index}`}>
                  <span>{condicionTramo(producto.promocion, tramo, producto.unidad)}</span>
                  <strong>{beneficioTramo(tramo, producto.unidad)}</strong>
                </div>)}</div>
                {producto.promocion.fechaFin && <small>Válida hasta {new Date(producto.promocion.fechaFin).toLocaleString('es-AR')}</small>}
              </div> : <strong>{moneda.format(producto.precio)} <small>/ {producto.unidad}</small></strong>}
              <span>Publicado por {producto.razonSocial || producto.proveedor}</span>
            </div>
            <button className={styles.detailButton} type="button" onClick={() => {
              setProductoDetalle(producto)
              setCantidad(String(Math.min(1, Number(producto.stock))))
            }}>Ver detalles y disponibilidad</button>
          </article>
        ))}
      </div>

      {productoDetalle && (
        <div className={styles.modalBackdrop} onMouseDown={(event) => {
          if (event.target === event.currentTarget) setProductoDetalle(null)
        }}>
          <section className={styles.detailModal} role="dialog" aria-modal="true" aria-labelledby="detail-title">
            <button className={styles.closeButton} type="button" onClick={() => setProductoDetalle(null)} aria-label="Cerrar detalles">×</button>
            <span className={styles.category}>{productoDetalle.categoria}</span>
            <h2 id="detail-title">{productoDetalle.nombre}</h2>
            {productoDetalle.marca && <p className={styles.brand}>Marca: {productoDetalle.marca}</p>}
            <p className={styles.description}>{productoDetalle.descripcion || 'El proveedor no agregó una descripción.'}</p>
            <dl className={styles.detailList}>
              <div><dt>Proveedor</dt><dd>{productoDetalle.razonSocial || productoDetalle.proveedor}</dd></div>
              <div><dt>Precio base por {productoDetalle.unidad}</dt><dd>{moneda.format(productoDetalle.precio)}</dd></div>
              <div><dt>Stock disponible</dt><dd>{productoDetalle.stock} {productoDetalle.unidad}</dd></div>
              <div><dt>Última actualización del stock</dt><dd>{productoDetalle.stockActualizadoEn ? new Date(productoDetalle.stockActualizadoEn).toLocaleString('es-AR') : 'Sin fecha disponible'}</dd></div>
            </dl>
            {productoDetalle.promocion && <section className={styles.promotionDetails} aria-label="Oferta vigente">
              <h3>Oferta vigente</h3>
              {productoDetalle.promocion.descripcion && <p>{productoDetalle.promocion.descripcion}</p>}
              {productoDetalle.promocion.tramos.map((tramo, index) => <div className={styles.promotionDetailTier} key={`detalle-${productoDetalle.idOferta}-${index}`}>
                <span>{condicionTramo(productoDetalle.promocion, tramo, productoDetalle.unidad)}</span>
                <strong>{beneficioTramo(tramo, productoDetalle.unidad)}</strong>
              </div>)}
              {productoDetalle.promocion.fechaFin && <small>Válida hasta {new Date(productoDetalle.promocion.fechaFin).toLocaleString('es-AR')}</small>}
            </section>}
            <label className={styles.quantityField} htmlFor="quantity-request">Cantidad a cotizar ({productoDetalle.unidad})
              <input
                id="quantity-request"
                type="number"
                min={pasoCantidad}
                max={stockDisponible}
                step={pasoCantidad}
                value={cantidad}
                onChange={(event) => setCantidad(event.target.value)}
                disabled={stockDisponible <= 0}
              />
            </label>
            {stockDisponible <= 0 ? (
              <p className={styles.stockWarning} role="status">Este producto no tiene stock disponible.</p>
            ) : !cantidadValida ? (
              <p className={styles.stockWarning} role="alert">Ingresá una cantidad {unidadFraccionable ? 'mayor a cero' : 'entera y mayor a cero'} que no supere los {productoDetalle.stock} {productoDetalle.unidad} disponibles.</p>
            ) : (
              <p className={styles.estimatedTotal} aria-live="polite">Importe estimado: <strong>{moneda.format(subtotalEstimado)}</strong>
                {ahorroEstimado > 0 && <small className={styles.estimateNote}>Ahorro estimado: {moneda.format(ahorroEstimado)} · {tramoEstimado ? 'Se aplicaría el tramo promocional alcanzado.' : 'El precio base se mantiene porque no alcanzás el mínimo promocional.'} El backend recalcula el valor al confirmar.</small>}
              </p>
            )}
            <p className={styles.stockNote}>Al confirmar la compra, el stock se reserva para este pedido. Si el proveedor lo rechaza o lo cancelás mientras está pendiente, vuelve al inventario.</p>
            {errorCompra && <p className={styles.error} role="alert">{errorCompra}</p>}
            <button className={styles.buyButton} type="button" onClick={confirmarCompra}
              disabled={!cantidadValida || comprando}>
              {comprando ? 'Confirmando…' : 'Confirmar compra'}
            </button>
          </section>
        </div>
      )}
    </section>
  )
}

export default PanelComprador
