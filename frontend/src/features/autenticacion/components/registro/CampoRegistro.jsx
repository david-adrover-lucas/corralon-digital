import AlertaCampo from '../../../../shared/components/alerts/AlertaCampo.jsx'
import styles from '../../styles/FormularioRegistro.module.css'

function CampoRegistro({ id, label, error, ...inputProps }) {
  return (
    <label className={styles.field} htmlFor={id}>
      {label}
      <input
        id={id}
        name={id}
        {...inputProps}
        required={inputProps.required ?? true}
        aria-invalid={Boolean(error)}
        aria-describedby={error ? `error-${id}` : undefined}
      />
      <AlertaCampo id={id} mensaje={error} />
    </label>
  )
}

export default CampoRegistro
