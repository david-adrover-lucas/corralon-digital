import styles from '../../styles/FormularioRegistro.module.css'

const perfiles = [
  {
    value: 'COMPRADOR',
    title: 'Quiero comprar',
    description: 'Buscá materiales y compará cotizaciones.',
  },
  {
    value: 'PROVEEDOR',
    title: 'Quiero vender',
    description: 'Publicá tus ofertas y recibí solicitudes.',
  },
]

function SelectorPerfilRegistro({ perfil, onChange }) {
  return (
    <fieldset className={styles.roleFields}>
      <legend>¿Cómo querés participar?</legend>
      <div className={styles.roleChoices}>
        {perfiles.map((opcion) => (
          <label
            className={`${styles.roleChoice}${perfil === opcion.value ? ` ${styles.selected}` : ''}`}
            key={opcion.value}
          >
            <input
              type="radio"
              name="perfil"
              value={opcion.value}
              checked={perfil === opcion.value}
              onChange={() => onChange(opcion.value)}
            />
            <span className={styles.roleTitle}>{opcion.title}</span>
            <span className={styles.roleDescription}>{opcion.description}</span>
          </label>
        ))}
      </div>
    </fieldset>
  )
}

export default SelectorPerfilRegistro
