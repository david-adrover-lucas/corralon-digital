import { NavLink, Outlet } from 'react-router-dom'
import styles from './MainLayout.module.css'

const navigation = [
  { to: '/', label: 'Inicio', end: true },
  { to: '/catalogo', label: 'Catálogo' },
  { to: '/pedidos', label: 'Pedidos' },
  { to: '/cotizaciones', label: 'Cotizaciones' },
]

function MainLayout() {
  return (
    <div className={styles.shell}>
      <header className={styles.header}>
        <NavLink className={styles.brand} to="/" aria-label="Corralón Digital, inicio">
          <span className={styles.brandMark} aria-hidden="true">CD</span>
          <span>Corralón Digital</span>
        </NavLink>

        <nav className={styles.navigation} aria-label="Navegación principal">
          {navigation.map(({ to, label, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) =>
                `${styles.navLink}${isActive ? ` ${styles.active}` : ''}`
              }
            >
              {label}
            </NavLink>
          ))}
        </nav>
      </header>

      <main className={styles.main}>
        <Outlet />
      </main>

      <footer className={styles.footer}>
        <span>Corralón Digital</span>
        <span>Materiales para construir</span>
      </footer>
    </div>
  )
}

export default MainLayout
