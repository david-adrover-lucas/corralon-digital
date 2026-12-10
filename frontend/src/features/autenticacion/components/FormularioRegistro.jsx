import { Link } from 'react-router-dom'
import BrandLockup from '../../../shared/components/BrandLockup.jsx'
import CamposPersonalesRegistro from './registro/CamposPersonalesRegistro.jsx'
import DatosEmpresaRegistro from './registro/DatosEmpresaRegistro.jsx'
import SelectorPerfilRegistro from './registro/SelectorPerfilRegistro.jsx'
import useRegistroForm from '../hooks/useRegistroForm.js'
import styles from '../styles/FormularioRegistro.module.css'

function FormularioRegistro() {
  const registro = useRegistroForm()
  const erroresEmpresa = {
    ...registro.errores,
    cuit: registro.errores.cuit ?? registro.erroresServidor.cuit,
  }

  return (
    <div className={styles.card}>
      <Link className={styles.backLink} to="/ingresar">
        ← Ya tengo una cuenta
      </Link>

      <header className={styles.heading}>
        <BrandLockup size="prominent" />
        <h1 className={styles.title}>Crear una cuenta</h1>
        <p className={styles.description}>
          Elegí cómo vas a usar la plataforma. El administrador no se registra desde aquí.
        </p>
      </header>

      <form className={styles.form} onSubmit={registro.handleSubmit} onChange={registro.handleFormChange} noValidate>
        <SelectorPerfilRegistro perfil={registro.perfil} onChange={registro.cambiarPerfil} />
        <CamposPersonalesRegistro errores={registro.errores} erroresServidor={registro.erroresServidor} />

        {registro.proveedor ? (
          <DatosEmpresaRegistro proveedor errores={erroresEmpresa} />
        ) : (
          <div className={styles.optionalCompany}>
            <label className={styles.optionalToggle}>
              <input
                type="checkbox"
                name="empresaCompradora"
                checked={registro.empresaCompradora}
                onChange={(event) => registro.setEmpresaCompradora(event.target.checked)}
              />
              <span>Voy a comprar en representación de una empresa</span>
            </label>
            {registro.empresaCompradora && (
              <DatosEmpresaRegistro proveedor={false} camposObligatorios errores={erroresEmpresa} />
            )}
          </div>
        )}

        {registro.proveedor && (
          <p className={styles.approvalNote}>
            La cuenta proveedora y su empresa quedarán pendientes de aprobación antes de poder publicar ofertas.
          </p>
        )}

        <button className={styles.submitButton} type="submit" disabled={registro.enviando}>
          {registro.enviando ? 'Creando cuenta…' : 'Crear cuenta'}
        </button>
        {registro.mensaje && (
          <p
            className={`${styles.notice} ${registro.tipoMensaje === 'error' ? styles.error : styles.success}`}
            role={registro.tipoMensaje === 'error' ? 'alert' : 'status'}
            aria-live={registro.tipoMensaje === 'error' ? 'assertive' : 'polite'}
          >
            {registro.mensaje}
          </p>
        )}
      </form>

      <p className={styles.loginPrompt}>
        ¿Ya tenés cuenta? <Link to="/ingresar">Iniciá sesión</Link>
      </p>
    </div>
  )
}

export default FormularioRegistro
