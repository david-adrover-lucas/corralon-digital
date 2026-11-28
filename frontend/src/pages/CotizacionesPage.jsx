import styles from './PaginaBase.module.css'

function CotizacionesPage() {
  return (
    <section className={styles.page}>
      <p className={styles.eyebrow}>PRESUPUESTOS</p>
      <h1 className={styles.title}>Cotizaciones</h1>
      <p className={styles.description}>
        Acá se organizarán las solicitudes y respuestas de cotización.
      </p>
    </section>
  )
}

export default CotizacionesPage
