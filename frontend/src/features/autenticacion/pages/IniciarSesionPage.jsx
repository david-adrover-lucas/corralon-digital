import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth.js'
import BrandLockup from '../../../shared/components/BrandLockup.jsx'
import styles from '../styles/IniciarSesionPage.module.css'

function IniciarSesionPage() {
  const [mensaje, setMensaje] = useState('')
  const [mostrarContrasena, setMostrarContrasena] = useState(false)
  const [enviando, setEnviando] = useState(false)
  const { iniciarSesion } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  async function handleSubmit(event) {
    event.preventDefault()
    setMensaje('')
    setEnviando(true)
    const formData = new FormData(event.currentTarget)
    try {
      await iniciarSesion({ email: formData.get('email'), password: formData.get('password') })
      navigate(location.state?.from?.pathname ?? '/panel', { replace: true })
    } catch {
      setMensaje('No pudimos iniciar sesión. Revisá el correo y la contraseña, y confirmá que tu cuenta esté activa.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className={styles.page}>
      <div className={styles.card}>
        <div className={styles.heading}>
          <BrandLockup size="prominent" />
          <h1 className={styles.title}>Qué bueno verte de nuevo</h1>
          <p className={styles.description}>Ingresá a tu cuenta para continuar con tus materiales y compras.</p>
        </div>

        <form className={styles.form} onSubmit={handleSubmit}>
          <label className={styles.field} htmlFor="email">
            Correo electrónico
            <input id="email" name="email" type="email" autoComplete="email" placeholder="nombre@empresa.com" required />
          </label>

          <label className={styles.field} htmlFor="password">
            Contraseña
            <span className={styles.passwordField}>
              <input
                id="password"
                name="password"
                type={mostrarContrasena ? 'text' : 'password'}
                autoComplete="current-password"
                placeholder="Ingresá tu contraseña"
                required
              />
              <button
                className={styles.passwordToggle}
                type="button"
                onClick={() => setMostrarContrasena((visible) => !visible)}
                aria-label={mostrarContrasena ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                aria-pressed={mostrarContrasena}
              >
                {mostrarContrasena ? 'Ocultar' : 'Mostrar'}
              </button>
            </span>
          </label>

          <button className={styles.submitButton} type="submit" disabled={enviando}>
            {enviando ? 'Ingresando…' : 'Ingresar'}
          </button>
          <p className={styles.notice} role="status" aria-live="polite">{mensaje}</p>
        </form>

        <p className={styles.registerPrompt}>
          ¿Todavía no tenés cuenta?{' '}
          <Link className={styles.registerLink} to="/registro">Crear una cuenta</Link>
        </p>
      </div>
    </section>
  )
}

export default IniciarSesionPage
