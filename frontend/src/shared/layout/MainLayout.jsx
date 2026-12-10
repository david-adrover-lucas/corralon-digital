import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../../features/autenticacion/context/useAuth.js'
import { menuPorRol } from '../../features/autenticacion/roles.js'
import { API_URL } from '../../services/apiClient.js'
import BrandLockup from '../components/BrandLockup.jsx'
import styles from '../styles/MainLayout.module.css'

function MainLayout() {
  const [menuAbierto, setMenuAbierto] = useState(false)
  const { usuario, cerrarSesion } = useAuth()
  const navigate = useNavigate()
  const cuentaProveedorPendiente = usuario.rol === 'PROVEEDOR' && usuario.estado !== 'ACTIVO'
  const menu = cuentaProveedorPendiente ? [] : menuPorRol[usuario.rol] ?? []

  async function handleLogout() {
    try {
      await cerrarSesion()
      navigate('/ingresar', { replace: true })
    } catch {
      // Conservamos la sesión de la interfaz si el servidor no pudo cerrarla.
    }
  }

  return (
    <div className={styles.shell}>
      <header className={styles.header}>
        <div className={styles.headerStart}>
          {!cuentaProveedorPendiente && <button
            className={styles.menuToggle}
            type="button"
            aria-label={menuAbierto ? 'Cerrar menú' : 'Abrir menú'}
            aria-expanded={menuAbierto}
            aria-controls="role-menu"
            onClick={() => setMenuAbierto((abierto) => !abierto)}
          >
            <span aria-hidden="true">{menuAbierto ? '×' : '☰'}</span>
          </button>}
          <NavLink className={styles.brand} to="/panel" aria-label="Corralón Digital, panel">
            <BrandLockup size="compact" />
          </NavLink>
        </div>

        <nav className={styles.accountNavigation} aria-label="Cuenta">
          {usuario.fotoUrl ? (
            <img className={styles.userAvatar} src={`${API_URL}${usuario.fotoUrl}`} crossOrigin="use-credentials" alt="" />
          ) : (
            <span className={styles.userAvatarFallback} aria-hidden="true">{usuario.nombre?.charAt(0)?.toUpperCase()}</span>
          )}
          <span className={styles.userName}>{usuario.nombre}</span>
          {!cuentaProveedorPendiente && <NavLink className={({ isActive }) => `${styles.profileLink}${isActive ? ` ${styles.active}` : ''}`} to="/perfil">
            Perfil
          </NavLink>}
          <button className={styles.navButton} type="button" onClick={handleLogout}>Cerrar sesión</button>
        </nav>
      </header>

      <div className={styles.workspace}>
        {menuAbierto && <button className={styles.backdrop} type="button" aria-label="Cerrar menú" onClick={() => setMenuAbierto(false)} />}
        <aside className={styles.sidebar} id="role-menu" aria-label={`Menú ${usuario.rol.toLowerCase()}`} hidden={!menuAbierto}>
          <p className={styles.sidebarCaption}>MENÚ</p>
          <nav className={styles.sideNavigation} aria-label="Secciones">
            {menu.map(({ path, label }) => (
              <NavLink
                key={path}
                to={path}
                end
                onClick={() => setMenuAbierto(false)}
                className={({ isActive }) => `${styles.sideLink}${isActive ? ` ${styles.sideLinkActive}` : ''}`}
              >
                {label}
              </NavLink>
            ))}
          </nav>
        </aside>

        <main className={styles.main}>
          <Outlet />
        </main>
      </div>

      <footer className={styles.footer}>
        <span>Corralón Digital</span>
        <span>Materiales para construir</span>
      </footer>
    </div>
  )
}

export default MainLayout
