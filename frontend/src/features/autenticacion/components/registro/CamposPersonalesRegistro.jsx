import CampoRegistro from './CampoRegistro.jsx'
import styles from '../../styles/FormularioRegistro.module.css'

function CamposPersonalesRegistro({ errores, erroresServidor }) {
  return (
    <fieldset className={styles.section}>
      <legend>Tus datos personales</legend>
      <div className={styles.fieldGrid}>
        <CampoRegistro
          id="nombreCompleto"
          label="Nombre y apellido"
          autoComplete="name"
          placeholder="Tu nombre completo"
          maxLength={150}
          error={errores.nombreCompleto}
        />
        <CampoRegistro
          id="email"
          label="Correo electrónico"
          type="email"
          autoComplete="email"
          placeholder="nombre@correo.com"
          maxLength={150}
          error={errores.email ?? erroresServidor.email}
        />
        <CampoRegistro
          id="dni"
          label="DNI"
          inputMode="numeric"
          autoComplete="off"
          placeholder="Sin puntos"
          minLength={7}
          maxLength={8}
          pattern="[0-9]{7,8}"
          title="Ingresá un DNI de 7 u 8 números"
          error={errores.dni ?? erroresServidor.dni}
        />
        <CampoRegistro
          id="telefono"
          label="Teléfono"
          type="tel"
          autoComplete="tel"
          placeholder="261 555 0123"
          maxLength={30}
          error={errores.telefono}
        />
        <CampoRegistro
          id="direccion"
          label="Domicilio"
          autoComplete="street-address"
          placeholder="Calle, número, localidad"
          maxLength={200}
          error={errores.direccion}
        />
        <CampoRegistro
          id="contrasena"
          label="Contraseña"
          type="password"
          autoComplete="new-password"
          placeholder="Al menos 8 caracteres"
          minLength={8}
          maxLength={72}
          error={errores.contrasena}
        />
        <CampoRegistro
          id="confirmarContrasena"
          label="Repetir contraseña"
          type="password"
          autoComplete="new-password"
          placeholder="Volvé a escribir la contraseña"
          minLength={8}
          maxLength={72}
          error={errores.confirmarContrasena}
        />
      </div>
    </fieldset>
  )
}

export default CamposPersonalesRegistro
