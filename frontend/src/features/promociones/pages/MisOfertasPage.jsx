import { useEffect, useMemo, useState } from 'react'
import { listarMisPublicaciones } from '../../panel/services/panelProductosService.js'
import { cambiarEstadoPromocion, crearPromocion, listarMisPromociones } from '../services/promocionesService.js'
import styles from '../styles/MisOfertasPage.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS' })
const estadoNombre = { VIGENTE: 'Vigente', PROGRAMADA: 'Programada', PAUSADA: 'Pausada', VENCIDA: 'Vencida', PRODUCTO_NO_DISPONIBLE: 'Producto pausado' }

function fechaActualLocal() {
  const ahora = new Date()
  ahora.setMinutes(ahora.getMinutes() - ahora.getTimezoneOffset())
  return ahora.toISOString().slice(0, 16)
}

function formatoFecha(valor) {
  if (!valor) return 'Sin vencimiento'
  return new Intl.DateTimeFormat('es-AR', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(valor))
}

function MisOfertasPage() {
  const [publicaciones, setPublicaciones] = useState([])
  const [promociones, setPromociones] = useState([])
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')
  const [recargar, setRecargar] = useState(0)
  const [form, setForm] = useState(() => ({
    idOferta: '', tipoCondicion: 'CANTIDAD', descripcion: '', fechaInicio: fechaActualLocal(), fechaFin: '',
    tramos: [{ clave: 1, minimo: '0', tipoBeneficio: 'PORCENTAJE', valor: '' }],
  }))

  useEffect(() => {
    let activa = true
    Promise.all([listarMisPublicaciones(), listarMisPromociones()])
      .then(([productos, ofertas]) => {
        if (!activa) return
        setPublicaciones(productos)
        setPromociones(ofertas)
      })
      .catch((cause) => { if (activa) setError(cause.message || 'No se pudieron cargar tus publicaciones y ofertas.') })
      .finally(() => { if (activa) setCargando(false) })
    return () => { activa = false }
  }, [recargar])

  const productosDisponibles = useMemo(() => publicaciones.filter((p) => p.activo), [publicaciones])
  const productoSeleccionado = publicaciones.find((p) => String(p.idOferta) === form.idOferta)

  function actualizar(campo, valor) { setForm((actual) => ({ ...actual, [campo]: valor })) }
  function actualizarTramo(clave, campo, valor) {
    setForm((actual) => ({ ...actual, tramos: actual.tramos.map((t) => t.clave === clave ? { ...t, [campo]: valor } : t) }))
  }
  function agregarTramo() {
    setForm((actual) => ({ ...actual, tramos: [...actual.tramos, { clave: Date.now(), minimo: '', tipoBeneficio: 'PORCENTAJE', valor: '' }] }))
  }
  function quitarTramo(clave) {
    setForm((actual) => ({ ...actual, tramos: actual.tramos.filter((t) => t.clave !== clave) }))
  }

  async function guardar(event) {
    event.preventDefault()
    setError(''); setExito(''); setGuardando(true)
    const payload = {
      idOferta: Number(form.idOferta),
      tipoCondicion: form.tipoCondicion,
      descripcion: form.descripcion.trim() || null,
      fechaInicio: form.fechaInicio,
      fechaFin: form.fechaFin || null,
      tramos: form.tramos.map((tramo) => ({
        minimoCantidad: form.tipoCondicion === 'CANTIDAD' ? Number(tramo.minimo) : null,
        minimoImporte: form.tipoCondicion === 'IMPORTE_LINEA' ? Number(tramo.minimo) : null,
        tipoBeneficio: tramo.tipoBeneficio,
        valor: Number(tramo.valor),
      })),
    }
    try {
      await crearPromocion(payload)
      setExito('La promoción quedó guardada. La vigencia y el precio se muestran en el listado.')
      setForm({ idOferta: '', tipoCondicion: 'CANTIDAD', descripcion: '', fechaInicio: fechaActualLocal(), fechaFin: '', tramos: [{ clave: Date.now(), minimo: '0', tipoBeneficio: 'PORCENTAJE', valor: '' }] })
      setRecargar((n) => n + 1)
    } catch (cause) { setError(cause.message || 'No se pudo guardar la promoción.') }
    finally { setGuardando(false) }
  }

  async function pausarOReactivar(promocion) {
    setError(''); setExito(''); setGuardando(true)
    try {
      const actualizada = await cambiarEstadoPromocion(promocion.idPromocion, !promocion.activa)
      setPromociones((actuales) => actuales.map((p) => p.idPromocion === actualizada.idPromocion ? actualizada : p))
      setExito(actualizada.activa ? 'Promoción reactivada.' : 'Promoción pausada.')
    } catch (cause) { setError(cause.message || 'No se pudo actualizar la promoción.') }
    finally { setGuardando(false) }
  }

  function resumenTramo(tramo, promocion) {
    const minimo = promocion.tipoCondicion === 'CANTIDAD'
      ? Number(tramo.minimoCantidad).toLocaleString('es-AR', { maximumFractionDigits: 4 }) + ` ${promocion.unidad}`
      : moneda.format(tramo.minimoImporte)
    const beneficio = tramo.tipoBeneficio === 'PORCENTAJE'
      ? `${Number(tramo.valor).toLocaleString('es-AR')} % de descuento`
      : `${moneda.format(tramo.valor)} por ${promocion.unidad}`
    return { minimo: Number(promocion.tipoCondicion === 'CANTIDAD' ? tramo.minimoCantidad : tramo.minimoImporte) === 0 ? 'Sin mínimo' : `Desde ${minimo}`, beneficio }
  }

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>PANEL PROVEEDOR</span>
        <h1>Mis ofertas</h1>
        <p>Creá promociones para tus productos publicados. El precio base y la unidad de venta se conservan en la publicación.</p>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {exito && <p className={styles.success} role="status">{exito}</p>}

      <section className={styles.formCard} aria-labelledby="crear-promocion-title">
        <div className={styles.sectionHeading}><div><h2 id="crear-promocion-title">Crear una promoción</h2><p>Elegí una publicación activa y definí sus condiciones de precio.</p></div></div>
        {productosDisponibles.length === 0 && !cargando
          ? <p className={styles.notice}>Necesitás una publicación activa para crear una promoción. Podés publicarla en “Productos publicados”.</p>
          : <form className={styles.formGrid} onSubmit={guardar}>
            <label className={`${styles.field} ${styles.full}`}>Producto publicado
              <select value={form.idOferta} onChange={(e) => actualizar('idOferta', e.target.value)} required>
                <option value="">Seleccioná un producto</option>
                {productosDisponibles.map((p) => <option key={p.idOferta} value={p.idOferta}>{p.nombre}{p.marca ? ` · ${p.marca}` : ''}</option>)}
              </select>
            </label>
            {productoSeleccionado && <div className={`${styles.productSummary} ${styles.full}`}><span>Precio base</span><strong>{moneda.format(productoSeleccionado.precio)} / {productoSeleccionado.unidad}</strong><span>Unidad tomada del producto: {productoSeleccionado.unidad}</span></div>}
            <label className={styles.field}>Condición
              <select value={form.tipoCondicion} onChange={(e) => actualizar('tipoCondicion', e.target.value)}>
                <option value="CANTIDAD">Por cantidad del producto</option><option value="IMPORTE_LINEA">Por importe de esta línea</option>
              </select>
            </label>
            <label className={styles.field}>Descripción (opcional)
              <input value={form.descripcion} onChange={(e) => actualizar('descripcion', e.target.value)} maxLength={255} placeholder="Ej.: Descuento por compra mayorista" />
            </label>
            <label className={styles.field}>Desde
              <input type="datetime-local" value={form.fechaInicio} onChange={(e) => actualizar('fechaInicio', e.target.value)} required />
            </label>
            <label className={styles.field}>Hasta (opcional)
              <input type="datetime-local" min={form.fechaInicio} value={form.fechaFin} onChange={(e) => actualizar('fechaFin', e.target.value)} />
            </label>

            <div className={`${styles.tierSection} ${styles.full}`}>
              <div className={styles.tierHeading}><div><h3>Tramos de precio</h3><p>{form.tipoCondicion === 'CANTIDAD' ? `Los mínimos se expresan en ${productoSeleccionado?.unidad || 'la unidad del producto'}.` : 'Los mínimos se calculan sobre el importe base de este producto.'}</p></div><button type="button" className={styles.secondaryButton} onClick={agregarTramo}>Agregar tramo</button></div>
              <div className={styles.tierList}>{form.tramos.map((tramo, index) => <div className={styles.tierRow} key={tramo.clave}>
                <label className={styles.field}>{form.tipoCondicion === 'CANTIDAD' ? `Cantidad mínima${productoSeleccionado ? ` (${productoSeleccionado.unidad})` : ''}` : 'Importe mínimo (ARS)'}
                  <input type="number" min="0" step={form.tipoCondicion === 'CANTIDAD' ? '0.0001' : '0.01'} value={tramo.minimo} onChange={(e) => actualizarTramo(tramo.clave, 'minimo', e.target.value)} required />
                </label>
                <label className={styles.field}>Tipo de beneficio
                  <select value={tramo.tipoBeneficio} onChange={(e) => actualizarTramo(tramo.clave, 'tipoBeneficio', e.target.value)}><option value="PORCENTAJE">Descuento porcentual</option><option value="PRECIO_UNITARIO">Precio promocional por unidad</option></select>
                </label>
                <label className={styles.field}>{tramo.tipoBeneficio === 'PORCENTAJE' ? 'Descuento (%)' : `Precio promocional (ARS / ${productoSeleccionado?.unidad || 'unidad'})`}
                  <input type="number" min="0.01" max={tramo.tipoBeneficio === 'PORCENTAJE' ? '100' : undefined} step="0.01" value={tramo.valor} onChange={(e) => actualizarTramo(tramo.clave, 'valor', e.target.value)} required />
                </label>
                {form.tramos.length > 1 && <button className={styles.removeTier} type="button" onClick={() => quitarTramo(tramo.clave)} aria-label={`Quitar tramo ${index + 1}`}>Quitar</button>}
              </div>)}</div>
            </div>
            <p className={`${styles.helper} ${styles.full}`}>Los tramos deben estar ordenados por mínimo creciente. El tramo con mínimo 0 se aplica sin condición adicional.</p>
            <button className={`${styles.primaryButton} ${styles.full}`} type="submit" disabled={guardando || cargando || productosDisponibles.length === 0}>{guardando ? 'Guardando…' : 'Guardar promoción'}</button>
          </form>}
      </section>

      <section className={styles.listSection} aria-labelledby="mis-promociones-title">
        <div className={styles.sectionHeading}><div><h2 id="mis-promociones-title">Promociones creadas</h2><p>Las promociones vencidas se conservan para consulta y no se eliminan.</p></div><span>{promociones.length} {promociones.length === 1 ? 'promoción' : 'promociones'}</span></div>
        {cargando ? <p className={styles.notice}>Cargando promociones…</p> : promociones.length === 0 ? <p className={styles.empty}>Todavía no creaste promociones.</p> : <div className={styles.promoList}>
          {promociones.map((promo) => <article className={styles.promoCard} key={promo.idPromocion}>
            <div className={styles.promoTop}><div><span className={styles.productName}>{promo.nombreProducto}{promo.marca ? ` · ${promo.marca}` : ''}</span><p>{promo.descripcion || (promo.tipoCondicion === 'CANTIDAD' ? 'Promoción por cantidad' : 'Promoción por importe de línea')}</p></div><span className={`${styles.badge} ${styles[promo.estado]}`}>{estadoNombre[promo.estado] || promo.estado}</span></div>
            <div className={styles.priceLine}><span>Precio base</span><strong>{moneda.format(promo.precioBase)} / {promo.unidad}</strong><span>Stock actual: {Number(promo.stock).toLocaleString('es-AR')} {promo.unidad}</span></div>
            <div className={styles.tierSummary}>{promo.tramos.map((tramo, index) => { const resumen = resumenTramo(tramo, promo); return <div className={styles.summaryRow} key={`${promo.idPromocion}-${index}`}><span>{resumen.minimo}</span><strong>{resumen.beneficio}</strong></div> })}</div>
            <div className={styles.promoBottom}><span>Vigencia: {formatoFecha(promo.fechaInicio)} — {formatoFecha(promo.fechaFin)}</span><button type="button" className={styles.secondaryButton} onClick={() => pausarOReactivar(promo)} disabled={guardando || promo.estado === 'VENCIDA' || (!promo.activa && promo.estado === 'PRODUCTO_NO_DISPONIBLE')}>{promo.activa ? 'Pausar promoción' : 'Reactivar promoción'}</button></div>
          </article>)}
        </div>}
      </section>
    </section>
  )
}

export default MisOfertasPage
