import styles from './PaginaBase.module.css'

function InicioPage() {
  return (
    <section className={styles.page}>
      <p className={styles.eyebrow}>CORRALÓN DIGITAL</p>
      <h1 className={styles.title}>La base de tu próximo proyecto</h1>
      <p className={styles.description}>
        El front-end ya está organizado. Desde acá vamos a construir el catálogo,
        los pedidos y las cotizaciones conectados con el sistema.
      </p>
    </section>
  )
}

export default InicioPage
