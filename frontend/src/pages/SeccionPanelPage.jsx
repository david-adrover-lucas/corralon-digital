import { useLocation } from 'react-router-dom'
import { menuPorRol } from '../features/autenticacion/roles.js'
import { useAuth } from '../features/autenticacion/context/useAuth.js'
import styles from './styles/SeccionPanelPage.module.css'

function SeccionPanelPage() {
  const { usuario } = useAuth()
  const { pathname } = useLocation()
  const seccion = menuPorRol[usuario.rol]?.find((item) => item.path === pathname)
  const esPanel = pathname === '/panel'
  const esPerfil = pathname === '/perfil'
  const titulo = esPanel ? 'Panel' : esPerfil ? 'Perfil' : seccion?.label ?? 'Sección'

  return (
    <section className={styles.page}>
      <span className={styles.eyebrow}>{usuario.rol}</span>
      <h1 className={styles.title}>{titulo}</h1>
      <p className={styles.description}>
        {esPanel
          ? `Bienvenido, ${usuario.nombre}. Este es tu espacio de trabajo.`
          : esPerfil
            ? 'Aquí estará la información de tu cuenta. Vamos a definir su contenido en el próximo paso.'
            : 'Esta sección ya está disponible en tu menú. Vamos a definir su contenido en el próximo paso.'}
      </p>
    </section>
  )
}

export default SeccionPanelPage
