import { useEffect, useMemo, useState } from 'react'
import AprobacionesEmpresaPage from '../../aprobaciones-empresa/pages/AprobacionesEmpresaPage.jsx'
import { obtenerResumenAdmin } from '../services/adminPanelService.js'
import styles from '../styles/PanelAdministrador.module.css'

const moneda = new Intl.NumberFormat('es-AR', { style: 'currency', currency: 'ARS', maximumFractionDigits: 0 })
const diaMes = new Intl.DateTimeFormat('es-AR', { day: '2-digit', month: '2-digit', timeZone: 'America/Argentina/Buenos_Aires' })

function PanelAdministrador() {
  const [resumen, setResumen] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let activo = true
    obtenerResumenAdmin()
      .then((datos) => { if (activo) setResumen(datos) })
      .catch((cause) => { if (activo) setError(cause.message) })
      .finally(() => { if (activo) setCargando(false) })
    return () => { activo = false }
  }, [])

  const usuariosActivos = useMemo(() => resumen?.usuariosActivosPorRol ?? [], [resumen])
  const volumen = useMemo(() => resumen?.volumenDiario ?? [], [resumen])
  const maximo = Math.max(1, ...volumen.map((dia) => Number(dia.montoPedidos) || 0))
  const totalPeriodo = volumen.reduce((total, dia) => total + (Number(dia.montoPedidos) || 0), 0)

  return (
    <section className={styles.page}>
      <header className={styles.heading}>
        <div><span className={styles.eyebrow}>ADMINISTRACIÓN</span>
          <h1>Panel de administración</h1>
          <p>Aprobaciones y actividad general de Corralón Digital.</p></div>
        <button className={styles.refresh} type="button" disabled={cargando} onClick={() => {
          setError('')
          setCargando(true)
          obtenerResumenAdmin().then(setResumen).catch((cause) => setError(cause.message)).finally(() => setCargando(false))
        }}>{cargando ? 'Actualizando…' : 'Actualizar resumen'}</button>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {cargando && !resumen && <p className={styles.feedback} role="status">Cargando resumen…</p>}

      {resumen && <>
        <div className={styles.metrics}>
          <a className={styles.metric} href="#solicitudes">
            <span className={styles.metricLabel}>Altas de empresas pendientes</span>
            <strong>{resumen.altasEmpresasPendientes}</strong>
            <span className={styles.metricHint}>Revisar solicitudes</span>
          </a>
          <a className={styles.metric} href="#solicitudes">
            <span className={styles.metricLabel}>Cambios de empresa pendientes</span>
            <strong>{resumen.cambiosEmpresaPendientes}</strong>
            <span className={styles.metricHint}>Revisar solicitudes</span>
          </a>
          <article className={styles.metric}>
            <span className={styles.metricLabel}>Usuarios activos</span>
            <strong>{usuariosActivos.reduce((total, rol) => total + rol.cantidad, 0)}</strong>
            <span className={styles.metricHint}>Compradores, proveedores y administradores</span>
          </article>
        </div>

        <section className={styles.roles} aria-labelledby="users-by-role-title">
          <div className={styles.sectionHeading}><div><h2 id="users-by-role-title">Usuarios activos por rol</h2>
            <p>Cuentas habilitadas actualmente.</p></div></div>
          <div className={styles.roleGrid}>
            {usuariosActivos.map((rol) => <article className={styles.roleCard} key={rol.rol}>
              <span>{rol.rol === 'ADMIN' ? 'Administradores' : rol.rol === 'PROVEEDOR' ? 'Proveedores' : 'Compradores'}</span>
              <strong>{rol.cantidad}</strong>
            </article>)}
          </div>
        </section>

        <section className={styles.chartCard} aria-labelledby="daily-volume-title">
          <div className={styles.sectionHeading}>
            <div><h2 id="daily-volume-title">Volumen diario de pedidos</h2>
              <p>Últimos 14 días · órdenes no canceladas ni rechazadas</p></div>
            <strong className={styles.periodTotal}>{moneda.format(totalPeriodo)}</strong>
          </div>
          <div className={styles.chart} role="list" aria-label="Monto de pedidos por día">
            {volumen.map((dia) => {
              const monto = Number(dia.montoPedidos) || 0
              const alto = monto === 0 ? 2 : Math.max(5, monto / maximo * 100)
              return <div className={styles.day} role="listitem" key={dia.fecha}
                aria-label={`${dia.fecha}: ${moneda.format(monto)}, ${dia.cantidadPedidos} pedidos`}>
                <span className={styles.barValue}>{monto > 0 ? moneda.format(monto) : ''}</span>
                <div className={styles.barTrack}><span className={styles.bar} style={{ height: `${alto}%` }}>
                  <span className={styles.tooltip}>{dia.fecha}: {moneda.format(monto)} · {dia.cantidadPedidos} pedidos</span>
                </span></div>
                <time dateTime={dia.fecha}>{diaMes.format(new Date(`${dia.fecha}T12:00:00-03:00`))}</time>
              </div>
            })}
          </div>
          <p className={styles.chartNote}>El monto representa el valor de las órdenes registradas, no pagos acreditados.</p>
        </section>
      </>}

      <div id="solicitudes" className={styles.approvals}>
        <AprobacionesEmpresaPage enPanel />
      </div>
    </section>
  )
}

export default PanelAdministrador
