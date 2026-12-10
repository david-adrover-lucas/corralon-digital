import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { useAuth } from '../../autenticacion/context/useAuth.js'
import { roles } from '../../autenticacion/roles.js'
import {
  cancelarOrdenComprador,
  decidirOrdenProveedor,
  listarPedidosComprador,
  listarPedidosProveedor,
} from '../services/pedidosService.js'
import styles from '../styles/PedidosPage.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' })

function PedidosPage() {
  const location = useLocation()
  const { usuario } = useAuth()
  const esProveedor = usuario.rol === roles.proveedor
  const [pedidos, setPedidos] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [notificacion, setNotificacion] = useState(location.state?.notificacion ?? '')
  const [procesando, setProcesando] = useState(null)

  useEffect(() => {
    let activo = true
    const cargar = esProveedor ? listarPedidosProveedor : listarPedidosComprador
    let idsPrevios = null
    async function actualizar() {
      try {
        const datos = await cargar()
        if (!activo) return
        if (esProveedor && idsPrevios) {
          const nuevos = datos.filter((orden) => orden.estado === 'PENDIENTE' && !idsPrevios.has(orden.idOrden)).length
          if (nuevos > 0) setNotificacion(`Lleg${nuevos === 1 ? 'ó' : 'aron'} ${nuevos} pedido${nuevos === 1 ? '' : 's'} nuevo${nuevos === 1 ? '' : 's'} para revisar.`)
        }
        idsPrevios = new Set(datos.map((orden) => orden.idOrden))
        setPedidos(datos)
        setError('')
      } catch (cause) {
        if (activo) setError(cause.message)
      } finally {
        if (activo) setCargando(false)
      }
    }
    actualizar()
    const intervalo = window.setInterval(actualizar, 20000)
    return () => {
      activo = false
      window.clearInterval(intervalo)
    }
  }, [esProveedor])

  async function resolver(orden, decision) {
    setError('')
    setProcesando(orden.idOrden)
    try {
      if (esProveedor) {
        const actualizado = await decidirOrdenProveedor(orden.idOrden, decision)
        setPedidos((actuales) => actuales.map((item) => item.idOrden === actualizado.idOrden ? actualizado : item))
        setNotificacion(decision === 'CONFIRMAR'
          ? `Confirmaste el pedido #${actualizado.idOrden}. El comprador ya puede ver el nuevo estado.`
          : `Rechazaste el pedido #${actualizado.idOrden}. El comprador ya puede ver el nuevo estado.`)
      } else {
        await cancelarOrdenComprador(orden.idOrden)
        setPedidos((actuales) => actuales.map((pedido) => ({
          ...pedido,
          ordenes: pedido.ordenes.map((item) => item.idOrden === orden.idOrden ? { ...item, estado: 'CANCELADO' } : item),
        })))
      }
    } catch (cause) {
      setError(cause.message)
    } finally {
      setProcesando(null)
    }
  }

  const tarjetas = esProveedor
    ? pedidos.map((orden) => ({ id: orden.idOrden, principal: orden.proveedor, estado: orden.estado, esCotizacion: orden.originadaPorCotizacion, total: orden.total, items: orden.items, orden }))
    : pedidos.flatMap((pedido) => pedido.ordenes.map((orden) => ({
      id: orden.idOrden, principal: orden.proveedor, estado: orden.estado, total: orden.total,
      items: orden.items, orden, numeroPedido: pedido.idPedido,
    })))

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>{esProveedor ? 'GESTIÓN DE VENTAS' : 'MIS COMPRAS'}</span>
        <h1>{esProveedor ? 'Pedidos recibidos' : 'Mis pedidos'}</h1>
        <p>{esProveedor ? 'Confirmá los pedidos. Si el comprador retira en el local, marcá Retirado; si lo despachás, marcá En camino y luego Entregado.' : 'Consultá el estado de tus compras y cancelá las que el proveedor todavía no confirmó.'}</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {notificacion && <div className={styles.notification} role="status" aria-live="polite">
        <span>{notificacion}</span>
        <button type="button" onClick={() => setNotificacion('')} aria-label="Descartar aviso">×</button>
      </div>}
      {cargando && <p className={styles.empty} role="status">Cargando pedidos…</p>}
      {!cargando && tarjetas.length === 0 && !error && <p className={styles.empty}>Todavía no hay pedidos para mostrar.</p>}

      <div className={styles.list}>
        {tarjetas.map((tarjeta) => (
          <article className={styles.card} key={tarjeta.id}>
            <div className={styles.cardTop}>
              <div><h2>{tarjeta.principal}</h2><p>{tarjeta.numeroPedido ? `Pedido #${tarjeta.numeroPedido} · Orden #${tarjeta.id}` : `Orden #${tarjeta.id}`}</p></div>
              <span className={`${styles.status} ${styles[`status${tarjeta.estado}`] ?? ''}`}>{tarjeta.estado.replaceAll('_', ' ')}</span>
            </div>
            <div className={styles.lines}>
              {tarjeta.items.map((item, indice) => <div className={styles.line} key={`${tarjeta.id}-${item.idProducto ?? item.producto}-${indice}`}>
                <span>{item.producto} · {item.cantidad} {item.unidad}</span>
                <span className={styles.linePrice}>{moneda.format(item.subtotal)} <small>({moneda.format(item.precioUnitario)} / {item.unidad})</small>
                  {Number(item.descuentoTotal ?? 0) > 0 && <small className={styles.discountDetail}>Precio base: {moneda.format(item.precioBaseUnitario)} / {item.unidad} · Ahorro: {moneda.format(item.descuentoTotal)}{item.promocionAplicada ? ` · ${item.promocionAplicada}` : ''}</small>}
                </span>
              </div>)}
            </div>
            <div className={styles.cardBottom}>
              <strong>Total: {moneda.format(tarjeta.total)}</strong>
              {tarjeta.estado === 'PENDIENTE' && (esProveedor || tarjeta.items.every((item) => item.idOferta != null)) && <div className={styles.actions}>
                {esProveedor && tarjeta.esCotizacion ? <>
                  <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id} onClick={() => resolver(tarjeta.orden, 'RETIRADO')}>
                    {procesando === tarjeta.id ? 'Actualizando…' : 'Marcar como retirado'}
                  </button>
                  <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id} onClick={() => resolver(tarjeta.orden, 'EN_CAMINO')}>
                    {procesando === tarjeta.id ? 'Actualizando…' : 'Despachar · En camino'}
                  </button>
                </> : esProveedor ? <>
                  <button className={styles.reject} type="button" disabled={procesando === tarjeta.id} onClick={() => resolver(tarjeta.orden, 'RECHAZAR')}>Rechazar</button>
                  <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id} onClick={() => resolver(tarjeta.orden, 'CONFIRMAR')}>{procesando === tarjeta.id ? 'Procesando…' : 'Confirmar pedido'}</button>
                </> : <button className={styles.reject} type="button" disabled={procesando === tarjeta.id} onClick={() => resolver(tarjeta.orden, 'CANCELAR')}>{procesando === tarjeta.id ? 'Cancelando…' : 'Cancelar pedido'}</button>}
              </div>}
              {esProveedor && tarjeta.estado === 'CONFIRMADO' && <div className={styles.actions}>
                <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id}
                  onClick={() => resolver(tarjeta.orden, 'RETIRADO')}>
                  {procesando === tarjeta.id ? 'Actualizando…' : 'Marcar como retirado'}
                </button>
                <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id}
                  onClick={() => resolver(tarjeta.orden, 'EN_CAMINO')}>
                  {procesando === tarjeta.id ? 'Actualizando…' : 'Despachar · En camino'}
                </button>
              </div>}
              {esProveedor && tarjeta.estado === 'EN_CAMINO' && <div className={styles.actions}>
                <button className={styles.confirm} type="button" disabled={procesando === tarjeta.id}
                  onClick={() => resolver(tarjeta.orden, 'ENTREGADO')}>
                  {procesando === tarjeta.id ? 'Actualizando…' : 'Marcar como entregado'}
                </button>
              </div>}
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default PedidosPage
