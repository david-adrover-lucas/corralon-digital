import { Link } from 'react-router-dom'
import styles from './styles/PaginaBase.module.css'

function NoEncontradaPage() {
  return (
    <main className={styles.page}>
      <p className={styles.eyebrow}>ERROR 404</p>
      <h1 className={styles.title}>No encontramos esa página</h1>
      <p className={styles.description}>
        Puede que la dirección haya cambiado o no exista.
      </p>
      <Link className={styles.backLink} to="/">
        Volver al inicio
      </Link>
    </main>
  )
}

export default NoEncontradaPage
