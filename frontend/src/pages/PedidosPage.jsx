import styles from './PaginaBase.module.css'

function PedidosPage() {
  return (
    <section className={styles.page}>
      <p className={styles.eyebrow}>COMPRAS</p>
      <h1 className={styles.title}>Pedidos</h1>
      <p className={styles.description}>
        Acá se organizará la consulta y gestión de pedidos.
      </p>
    </section>
  )
}

export default PedidosPage
