import { useEffect, useState } from 'react'
import { listarUsuariosEmpresas, obtenerDetalleUsuario } from '../services/usuariosEmpresasService.js'
import styles from '../styles/UsuariosEmpresasPage.module.css'

const fecha = (valor) => valor ? new Intl.DateTimeFormat('es-AR', { dateStyle: 'medium' }).format(new Date(valor)) : '—'
const texto = (valor) => valor || 'No informado'

function Campo({ etiqueta, valor }) {
  return <div className={styles.field}><dt>{etiqueta}</dt><dd>{texto(valor)}</dd></div>
}

function UsuariosEmpresasPage() {
  const [filtros, setFiltros] = useState({ rol: '', estado: '', asociacion: '', q: '' })
  const [consulta, setConsulta] = useState(filtros)
  const [usuarios, setUsuarios] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [seleccionado, setSeleccionado] = useState(null)
  const [cargandoDetalle, setCargandoDetalle] = useState(false)

  useEffect(() => {
    let activa = true
    listarUsuariosEmpresas(consulta)
      .then((data) => { if (activa) setUsuarios(data) })
      .catch((err) => { if (activa) setError(err.message || 'No se pudo cargar el listado.') })
      .finally(() => { if (activa) setCargando(false) })
    return () => { activa = false }
  }, [consulta])

  const cambiarFiltro = (event) => setFiltros((actuales) => ({ ...actuales, [event.target.name]: event.target.value }))
  const buscar = (event) => { event.preventDefault(); setError(''); setCargando(true); setConsulta({ ...filtros }) }

  async function verDetalle(id) {
    setCargandoDetalle(true)
    setError('')
    try { setSeleccionado(await obtenerDetalleUsuario(id)) }
    catch (err) { setError(err.message || 'No se pudo cargar el perfil.') }
    finally { setCargandoDetalle(false) }
  }

  return (
    <main className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>GESTIÓN DE CUENTAS</span>
        <h1>Usuarios y empresas</h1>
        <p>Consultá compradores y proveedores, con o sin empresa asociada.</p>
      </header>

      <form className={styles.filters} onSubmit={buscar}>
        <label className={styles.search}>Buscar
          <input name="q" value={filtros.q} onChange={cambiarFiltro} placeholder="Nombre, correo, DNI, empresa o CUIT" />
        </label>
        <label>Rol
          <select name="rol" value={filtros.rol} onChange={cambiarFiltro}>
            <option value="">Todos</option><option value="COMPRADOR">Comprador</option><option value="PROVEEDOR">Proveedor</option>
          </select>
        </label>
        <label>Estado de usuario
          <select name="estado" value={filtros.estado} onChange={cambiarFiltro}>
            <option value="">Todos</option><option value="ACTIVO">Activo</option><option value="INACTIVO">Inactivo</option><option value="PENDIENTE_APROBACION">Pendiente de aprobación</option><option value="RECHAZADO">Rechazado</option>
          </select>
        </label>
        <label>Empresa asociada
          <select name="asociacion" value={filtros.asociacion} onChange={cambiarFiltro}>
            <option value="">Todas</option><option value="CON_EMPRESA">Con empresa</option><option value="SIN_EMPRESA">Sin empresa</option>
          </select>
        </label>
        <button className={styles.searchButton} type="submit">Aplicar filtros</button>
      </form>

      {error && <p className={styles.error} role="alert">{error}</p>}
      {cargando ? <p className={styles.notice}>Cargando usuarios…</p> : usuarios.length === 0 ?
        <p className={styles.notice}>No hay usuarios que coincidan con estos filtros.</p> : (
          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead><tr><th>Usuario</th><th>Rol</th><th>Estado</th><th>Empresa</th><th>Alta de cuenta</th><th><span className={styles.srOnly}>Acciones</span></th></tr></thead>
              <tbody>{usuarios.map((usuario) => <tr key={usuario.idUsuario}>
                <td><strong>{usuario.nombreCompleto}</strong><span>{usuario.email}</span></td>
                <td>{usuario.rol === 'COMPRADOR' ? 'Comprador' : 'Proveedor'}</td>
                <td><span className={styles.badge}>{usuario.estado || 'Sin estado'}</span></td>
                <td>{usuario.tieneEmpresa ? <><strong>{usuario.razonSocial}</strong><span>{usuario.estadoAprobacionEmpresa || 'Estado no informado'}</span></> : 'Sin empresa asociada'}</td>
                <td>{fecha(usuario.fechaRegistro)}</td>
                <td><button className={styles.detailButton} type="button" onClick={() => verDetalle(usuario.idUsuario)}>Ver perfil</button></td>
              </tr>)}</tbody>
            </table>
          </div>
        )}

      {seleccionado && <div className={styles.backdrop} role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) setSeleccionado(null) }}>
        <section className={styles.dialog} role="dialog" aria-modal="true" aria-labelledby="detail-title">
          <button className={styles.close} type="button" onClick={() => setSeleccionado(null)} aria-label="Cerrar detalle">×</button>
          <span className={styles.eyebrow}>FICHA DE CUENTA</span>
          <h2 id="detail-title">{seleccionado.usuario.nombreCompleto}</h2>
          {cargandoDetalle ? <p className={styles.notice}>Cargando detalle…</p> : <>
            <h3>Datos personales</h3>
            <dl className={styles.details}>
              <Campo etiqueta="Correo" valor={seleccionado.usuario.email} /><Campo etiqueta="DNI" valor={seleccionado.usuario.dni} />
              <Campo etiqueta="Teléfono" valor={seleccionado.usuario.telefono} /><Campo etiqueta="Dirección" valor={seleccionado.usuario.direccion} />
              <Campo etiqueta="Rol" valor={seleccionado.usuario.rol} /><Campo etiqueta="Estado" valor={seleccionado.usuario.estado} />
              <Campo etiqueta="Fecha de registro" valor={fecha(seleccionado.usuario.fechaRegistro)} />
            </dl>
            <h3>Datos comerciales</h3>
            {!seleccionado.empresa ? <p className={styles.noCompany}>Este usuario todavía no tiene una empresa asociada.</p> : <dl className={styles.details}>
              <Campo etiqueta="Razón social" valor={seleccionado.empresa.razonSocial} /><Campo etiqueta="CUIT" valor={seleccionado.empresa.cuit} />
              <Campo etiqueta="Tipo" valor={seleccionado.empresa.tipoEmpresa} /><Campo etiqueta="Condición IVA" valor={seleccionado.empresa.condicionIva} />
              <Campo etiqueta="Correo comercial" valor={seleccionado.empresa.emailComercial} /><Campo etiqueta="Teléfono comercial" valor={seleccionado.empresa.telefonoComercial} />
              <Campo etiqueta="Dirección fiscal" valor={seleccionado.empresa.direccionFiscal} /><Campo etiqueta="Dirección comercial" valor={seleccionado.empresa.direccionComercial} />
              <Campo etiqueta="Representante legal" valor={seleccionado.empresa.representanteLegal} /><Campo etiqueta="Aprobación" valor={seleccionado.empresa.estadoAprobacion} />
              <Campo etiqueta="Fecha de solicitud" valor={fecha(seleccionado.empresa.fechaSolicitud)} /><Campo etiqueta="Fecha de aprobación" valor={fecha(seleccionado.empresa.fechaAprobacion)} />
              {seleccionado.empresa.motivoRechazo && <Campo etiqueta="Motivo de rechazo" valor={seleccionado.empresa.motivoRechazo} />}
            </dl>}
          </>}
        </section>
      </div>}
    </main>
  )
}

export default UsuariosEmpresasPage
