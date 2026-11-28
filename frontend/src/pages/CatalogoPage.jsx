import styles from './PaginaBase.module.css'

function CatalogoPage() {
  return (
    <section className={styles.page}>
      <p className={styles.eyebrow}>PRODUCTOS</p>
      <h1 className={styles.title}>Catálogo</h1>
      <p className={styles.description}>
        Esta pantalla queda preparada para incorporar productos, categorías y
        filtros.
      </p>
    </section>
  )
}

export default CatalogoPage
