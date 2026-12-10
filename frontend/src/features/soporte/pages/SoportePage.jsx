import { useEffect, useMemo, useState } from 'react'
import { useAuth } from '../../autenticacion/context/useAuth.js'
import { cambiarEstado, crearConversacion, enviarMensaje, listarConversaciones, obtenerConversacion } from '../services/soporteService.js'
import styles from '../styles/SoportePage.module.css'

const estados = ['NUEVO', 'EN_ATENCION', 'ESPERANDO_RESPUESTA', 'RESUELTO']
const categorias = ['BUG', 'RECLAMO', 'CONSULTA']
const nombresEstado = { NUEVO: 'Nuevo', EN_ATENCION: 'En atención', ESPERANDO_RESPUESTA: 'Esperando respuesta', RESUELTO: 'Resuelto' }
const nombresCategoria = { BUG: 'Bug', RECLAMO: 'Reclamo', CONSULTA: 'Consulta' }
const fecha = (valor) => valor ? new Intl.DateTimeFormat('es-AR', { dateStyle: 'short', timeStyle: 'short' }).format(new Date(valor)) : ''

function SoportePage() {
  const { usuario } = useAuth()
  const esAdmin = usuario?.rol === 'ADMIN'
  const [conversaciones, setConversaciones] = useState([])
  const [seleccionada, setSeleccionada] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [actualizar, setActualizar] = useState(0)
  const [formNueva, setFormNueva] = useState(false)
  const [categoriaFiltro, setCategoriaFiltro] = useState('')
  const [estadoFiltro, setEstadoFiltro] = useState('')
  const [categoria, setCategoria] = useState('CONSULTA')
  const [asunto, setAsunto] = useState('')
  const [mensajeInicial, setMensajeInicial] = useState('')
  const [respuesta, setRespuesta] = useState('')
  const [estadoElegido, setEstadoElegido] = useState('')
  const [guardando, setGuardando] = useState(false)

  useEffect(() => {
    let activa = true
    listarConversaciones()
      .then((data) => { if (activa) setConversaciones(data) })
      .catch((err) => { if (activa) setError(err.message || 'No se pudo cargar la bandeja.') })
      .finally(() => { if (activa) setCargando(false) })
    return () => { activa = false }
  }, [actualizar])

  useEffect(() => {
    const id = seleccionada?.idConversacion
    if (!id) return undefined
    const intervalo = window.setInterval(() => {
      obtenerConversacion(id).then((detalle) => {
        setSeleccionada(detalle)
        setEstadoElegido(detalle.estado)
      }).catch(() => { /* Se volverá a intentar en la siguiente actualización. */ })
    }, 10000)
    return () => window.clearInterval(intervalo)
  }, [seleccionada?.idConversacion])

  const filtradas = useMemo(() => conversaciones.filter((item) =>
    (!categoriaFiltro || item.categoria === categoriaFiltro) && (!estadoFiltro || item.estado === estadoFiltro)),
  [conversaciones, categoriaFiltro, estadoFiltro])

  async function abrir(id) {
    setError('')
    setGuardando(true)
    try {
      const detalle = await obtenerConversacion(id)
      setSeleccionada(detalle)
      setEstadoElegido(detalle.estado)
      setFormNueva(false)
    } catch (err) { setError(err.message || 'No se pudo abrir la conversación.') }
    finally { setGuardando(false) }
  }

  async function enviarNuevo(event) {
    event.preventDefault()
    setGuardando(true); setError('')
    try {
      const creada = await crearConversacion({ categoria, asunto, mensaje: mensajeInicial })
      setSeleccionada(creada); setEstadoElegido(creada.estado); setFormNueva(false)
      setAsunto(''); setMensajeInicial(''); setActualizar((n) => n + 1)
    } catch (err) { setError(err.message || 'No se pudo iniciar la conversación.') }
    finally { setGuardando(false) }
  }

  async function enviarRespuesta(event) {
    event.preventDefault()
    if (!seleccionada || !respuesta.trim()) return
    setGuardando(true); setError('')
    try {
      const detalle = await enviarMensaje(seleccionada.idConversacion, respuesta)
      setSeleccionada(detalle); setEstadoElegido(detalle.estado); setRespuesta(''); setActualizar((n) => n + 1)
    } catch (err) { setError(err.message || 'No se pudo enviar el mensaje.') }
    finally { setGuardando(false) }
  }

  async function actualizarEstado(event) {
    event.preventDefault()
    if (!seleccionada) return
    setGuardando(true); setError('')
    try {
      const detalle = await cambiarEstado(seleccionada.idConversacion, estadoElegido)
      setSeleccionada(detalle); setActualizar((n) => n + 1)
    } catch (err) { setError(err.message || 'No se pudo cambiar el estado.') }
    finally { setGuardando(false) }
  }

  return (
    <main className={styles.page}>
      <header className={styles.heading}>
        <span className={styles.eyebrow}>{esAdmin ? 'ATENCIÓN A CUENTAS' : 'AYUDA Y ACOMPAÑAMIENTO'}</span>
        <div className={styles.headingRow}><div><h1>{esAdmin ? 'Bandeja de soporte' : 'Soporte'}</h1><p>{esAdmin ? 'Revisá consultas y respondé desde cada conversación.' : 'Escribinos por un problema, reclamo o consulta. El historial queda asociado a tu cuenta.'}</p></div>
          {!esAdmin && <button type="button" className={styles.primaryButton} onClick={() => { setSeleccionada(null); setFormNueva(true); setError('') }}>Nueva conversación</button>}
        </div>
      </header>

      {error && <p className={styles.error} role="alert">{error}</p>}

      <section className={styles.workspace}>
        <aside className={styles.inbox} aria-label="Conversaciones">
          <div className={styles.inboxHeading}><h2>{esAdmin ? 'Bandeja común' : 'Mis conversaciones'}</h2><span>{filtradas.length}</span></div>
          <div className={styles.filters}>
            <label>Categoría<select value={categoriaFiltro} onChange={(e) => setCategoriaFiltro(e.target.value)}><option value="">Todas</option>{categorias.map((item) => <option key={item} value={item}>{nombresCategoria[item]}</option>)}</select></label>
            <label>Estado<select value={estadoFiltro} onChange={(e) => setEstadoFiltro(e.target.value)}><option value="">Todos</option>{estados.map((item) => <option key={item} value={item}>{nombresEstado[item]}</option>)}</select></label>
          </div>
          {cargando ? <p className={styles.helper}>Cargando conversaciones…</p> : filtradas.length === 0 ? <p className={styles.helper}>Todavía no hay conversaciones para mostrar.</p> : <div className={styles.threadList}>
            {filtradas.map((item) => <button type="button" key={item.idConversacion} className={`${styles.threadButton}${seleccionada?.idConversacion === item.idConversacion ? ` ${styles.threadActive}` : ''}`} onClick={() => abrir(item.idConversacion)}>
              <span className={styles.threadTop}><strong>{item.asunto}</strong><span className={`${styles.status} ${styles[item.estado]}`}>{nombresEstado[item.estado]}</span></span>
              <span className={styles.threadMeta}>{nombresCategoria[item.categoria]}{esAdmin ? ` · ${item.nombreUsuario}` : ''}</span>
              <time>{fecha(item.fechaActualizacion)}</time>
            </button>)}
          </div>}
        </aside>

        <section className={styles.conversation} aria-label="Detalle de soporte">
          {formNueva ? <form className={styles.newForm} onSubmit={enviarNuevo}>
            <span className={styles.eyebrow}>NUEVO CASO</span><h2>¿En qué podemos ayudarte?</h2>
            <label>Categoría<select value={categoria} onChange={(e) => setCategoria(e.target.value)}>{categorias.map((item) => <option key={item} value={item}>{nombresCategoria[item]}</option>)}</select></label>
            <label>Asunto<input value={asunto} onChange={(e) => setAsunto(e.target.value)} maxLength={120} required minLength={4} placeholder="Resumí el motivo del contacto" /></label>
            <label>Mensaje<textarea value={mensajeInicial} onChange={(e) => setMensajeInicial(e.target.value)} maxLength={5000} required minLength={2} rows={6} placeholder="Contanos los detalles para que podamos ayudarte" /></label>
            <button className={styles.primaryButton} disabled={guardando}>{guardando ? 'Enviando…' : 'Enviar a soporte'}</button>
          </form> : seleccionada ? <>
            <header className={styles.conversationHeader}><div><span className={styles.eyebrow}>{nombresCategoria[seleccionada.categoria]} · #{seleccionada.idConversacion}</span><h2>{seleccionada.asunto}</h2><p>{esAdmin ? `Cuenta: ${seleccionada.nombreUsuario} · ${seleccionada.emailUsuario}` : 'Esta conversación está vinculada a tu cuenta.'}</p></div><span className={`${styles.status} ${styles[seleccionada.estado]}`}>{nombresEstado[seleccionada.estado]}</span></header>
            <div className={styles.messages}>
              {seleccionada.mensajes.map((item) => <article key={item.idMensaje} className={`${styles.message} ${item.enviadoPorSoporte ? styles.supportMessage : styles.userMessage}`}>
                <div className={styles.messageMeta}><strong>{item.enviadoPorSoporte ? 'Soporte' : item.nombreAutor}</strong><time>{fecha(item.fechaCreacion)}</time></div><p>{item.mensaje}</p>
              </article>)}
            </div>
            {esAdmin && <form className={styles.stateForm} onSubmit={actualizarEstado}><label>Estado<select value={estadoElegido} onChange={(e) => setEstadoElegido(e.target.value)}>{estados.map((item) => <option key={item} value={item}>{nombresEstado[item]}</option>)}</select></label><button type="submit" className={styles.secondaryButton} disabled={guardando || estadoElegido === seleccionada.estado}>Actualizar estado</button></form>}
            <form className={styles.replyForm} onSubmit={enviarRespuesta}><label htmlFor="soporte-respuesta">Responder</label><textarea id="soporte-respuesta" value={respuesta} onChange={(e) => setRespuesta(e.target.value)} rows={3} maxLength={5000} required placeholder="Escribí tu mensaje…" /><button type="submit" className={styles.primaryButton} disabled={guardando || !respuesta.trim()}>{guardando ? 'Enviando…' : 'Enviar mensaje'}</button></form>
          </> : <div className={styles.placeholder}><span aria-hidden="true">✉</span><h2>{esAdmin ? 'Elegí una conversación' : 'Tu espacio de soporte'}</h2><p>{esAdmin ? 'Seleccioná un caso de la bandeja para leer el historial y responder.' : 'Iniciá una conversación y vas a poder seguir acá las respuestas de administración.'}</p></div>}
        </section>
      </section>
    </main>
  )
}

export default SoportePage
