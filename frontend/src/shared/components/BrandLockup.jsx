import logoApp from '../../assets/logo-app-320.png'
import styles from '../styles/BrandLockup.module.css'

function BrandLockup({ size = 'default' }) {
  const sizeClass = size === 'prominent' ? styles.prominent : size === 'compact' ? styles.compact : ''

  return (
    <span className={`${styles.brandLockup} ${sizeClass}`}>
      <img className={styles.logo} src={logoApp} alt="" />
      <span className={styles.name}>Corralón Digital</span>
    </span>
  )
}

export default BrandLockup
