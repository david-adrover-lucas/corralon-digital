import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { obtenerResumenProveedor } from '../services/providerPanelService.js'
import styles from '../styles/PanelProveedorDashboard.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS', maximumFractionDigits: 0 })
const cantidad = new Intl.NumberFormat('es-AR', { maximumFractionDigits: 2 })
const diaMes = new Intl.DateTimeFormat('es-AR', { day: '2-digit', month: 'short', timeZone: 'America/Argentina/Buenos_Aires' })

function PanelProveedorDashboard() {
  const [dias, setDias] = useState(7)
  const [resumen, setResumen] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let vigente = true
    obtenerResumenProveedor(dias)
      .then((datos) => { if (vigente) setResumen(datos) })
      .catch((cause) => { if (vigente) setError(cause.message) })
      .finally(() => { if (vigente) setCargando(false) })
    return () => { vigente = false }
  }, [dias])

  function cambiarPeriodo(event) {
    setError('')
    setCargando(true)
    setDias(Number(event.target.value))
  }

  const metricas = resumen?.metricas
  const ventas = resumen?.ventasDiarias ?? []
  const compradores = resumen?.compradoresFrecuentes ?? []
  const maximo = Math.max(1, ...ventas.map((dia) => Number(dia.monto) || 0))

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <div>
          <span className={styles.eyebrow}>PANEL DEL PROVEEDOR</span>
          <h1>Resumen del negocio</h1>
          <p>Consultá tus ventas, pedidos y productos con actividad confirmada.</p>
        </div>
        <label className={styles.periodField}>Período
          <select value={dias} onChange={cambiarPeriodo} aria-label="Período del resumen">
            <option value={7}>Últimos 7 días</option>
            <option value={30}>Últimos 30 días</option>
          </select>
        </label>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {cargando && <p className={styles.feedback} role="status">Actualizando resumen…</p>}

      {metricas && <>
        <section className={styles.metricGrid} aria-label="Indicadores del período">
          <article className={`${styles.metric} ${styles.primaryMetric}`}>
            <span>Ventas confirmadas</span><strong>{moneda.format(metricas.ventasConfirmadas)}</strong>
            <small>Pedidos confirmados y completados</small>
          </article>
          <article className={styles.metric}><span>Pedidos</span><strong>{metricas.pedidosConfirmados}</strong><small>Confirmados o completados</small></article>
          <article className={styles.metric}><span>Pendientes de confirmar</span><strong>{metricas.pedidosPendientes}</strong><small>Requieren una decisión</small></article>
          <article className={styles.metric}><span>Productos publicados</span><strong>{metricas.productosActivos}</strong><small>{metricas.productosPausados} pausados</small></article>
        </section>

        <section className={styles.chartCard} aria-labelledby="sales-chart-title">
          <div className={styles.sectionHeading}><div><h2 id="sales-chart-title">Ventas por día</h2><p>Importes de pedidos en estados confirmados.</p></div>
            <strong>{moneda.format(ventas.reduce((total, dia) => total + (Number(dia.monto) || 0), 0))}</strong></div>
          {ventas.length === 0 ? <p className={styles.empty}>No hay ventas para este período.</p> : (
            <div className={styles.chart} role="list" aria-label="Monto vendido por día">
              {ventas.map((dia) => {
                const monto = Number(dia.monto) || 0
                const altura = monto === 0 ? 2 : Math.max(5, monto / maximo * 100)
                return <div className={styles.chartDay} role="listitem" key={dia.fecha}
                  aria-label={`${dia.fecha}: ${moneda.format(monto)}, ${dia.pedidos} pedidos`}>
                  <div className={styles.barArea}><span className={styles.bar} style={{ height: `${altura}%` }} title={moneda.format(monto)} /></div>
                  <time dateTime={dia.fecha}>{diaMes.format(new Date(`${dia.fecha}T12:00:00-03:00`))}</time>
                </div>
              })}
            </div>
          )}
        </section>

        <div className={styles.insightGrid}>
          <section className={styles.listCard} aria-labelledby="frequent-buyers-title">
            <div className={styles.sectionHeading}><div><h2 id="frequent-buyers-title">Compradores frecuentes</h2><p>Ordenados por pedidos confirmados.</p></div></div>
            {compradores.length === 0 ? <p className={styles.empty}>Todavía no hay compradores frecuentes en este período.</p> : (
              <ul className={styles.rows}>{compradores.map((comprador) => <li key={comprador.idUsuario}>
                <div><strong>{comprador.nombre}</strong><span>{comprador.empresa || 'Sin empresa asociada'}</span></div>
                <div className={styles.rowValue}><strong>{comprador.pedidos} {comprador.pedidos === 1 ? 'pedido' : 'pedidos'}</strong><span>{moneda.format(comprador.montoComprado)}</span></div>
              </li>)}</ul>
            )}
          </section>

          <Ranking titulo="Más vendidos" productos={resumen.masVendidos ?? []} orden="desc" />
          <Ranking titulo="Menos vendidos" productos={resumen.menosVendidos ?? []} orden="asc" />
        </div>

        <nav className={styles.quickLinks} aria-label="Gestión del proveedor">
          <Link to="/productos-publicados">Administrar productos</Link>
          <Link to="/pedidos-entregas">Ver pedidos</Link>
          <Link to="/mis-ofertas">Gestionar ofertas</Link>
        </nav>
      </>}
    </section>
  )
}

function Ranking({ titulo, productos, orden }) {
  const ordenados = [...productos].sort((a, b) => orden === 'desc'
    ? Number(b.unidadesVendidas) - Number(a.unidadesVendidas)
    : Number(a.unidadesVendidas) - Number(b.unidadesVendidas))
  return <section className={styles.listCard} aria-label={titulo}>
    <div className={styles.sectionHeading}><div><h2>{titulo}</h2><p>Por unidades vendidas en el período.</p></div></div>
    {ordenados.length === 0 ? <p className={styles.empty}>No hay productos publicados para mostrar.</p> : (
      <ul className={styles.rows}>{ordenados.map((producto) => <li key={producto.idOferta}>
        <div><strong>{producto.nombre}</strong><span>{producto.marca || 'Sin marca'} · {producto.activo ? 'Publicado' : 'Pausado'}</span></div>
        <div className={styles.rowValue}><strong>{cantidad.format(producto.unidadesVendidas)} {producto.unidad}</strong><span>{producto.pedidos} pedidos · {moneda.format(producto.montoVendido)}</span></div>
      </li>)}</ul>
    )}
  </section>
}

export default PanelProveedorDashboard
