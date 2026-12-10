import styles from '../../styles/AlertaCampo.module.css'

function AlertaCampo({ id, mensaje }) {
  if (!mensaje) return null

  return (
    <span className={styles.message} id={`error-${id}`} role="alert">
      {mensaje}
    </span>
  )
}

export default AlertaCampo
