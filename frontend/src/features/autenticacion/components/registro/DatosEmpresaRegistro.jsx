import CampoRegistro from './CampoRegistro.jsx'
import AlertaCampo from '../../../../shared/components/alerts/AlertaCampo.jsx'
import styles from '../../styles/FormularioRegistro.module.css'

function DatosEmpresaRegistro({ proveedor, camposObligatorios = proveedor, errores }) {
  return (
    <fieldset className={styles.companyFields}>
      <legend>{proveedor ? 'Datos de la empresa proveedora' : 'Datos de tu empresa (opcional)'}</legend>
      <p className={styles.sectionHint}>
        {proveedor
          ? 'Necesitamos estos datos para enviar la empresa a revisión.'
          : 'Completalos si vas a comprar en representación de una empresa.'}
      </p>

      <div className={styles.fieldGrid}>
        <CampoRegistro
          id="razonSocial"
          label="Razón social"
          autoComplete="organization"
          placeholder="Nombre legal de la empresa"
          maxLength={200}
          required={camposObligatorios}
          error={errores.razonSocial}
        />
        <CampoRegistro
          id="cuit"
          label="CUIT"
          inputMode="numeric"
          placeholder="30-12345678-9"
          maxLength={13}
          pattern="(?:[0-9]{11}|[0-9]{2}-[0-9]{8}-[0-9])"
          title="Ingresá un CUIT de 11 dígitos, con o sin guiones"
          required={camposObligatorios}
          error={errores.cuit}
        />
        <label className={styles.field} htmlFor="condicionIva">
          Condición frente al IVA
          <select
            id="condicionIva"
            name="condicionIva"
            required={camposObligatorios}
            defaultValue=""
            aria-invalid={Boolean(errores.condicionIva)}
            aria-describedby={errores.condicionIva ? 'error-condicionIva' : undefined}
          >
            <option value="" disabled>Seleccioná una opción</option>
            <option value="RESPONSABLE_INSCRIPTO">Responsable inscripto</option>
            <option value="MONOTRIBUTO">Monotributo</option>
            <option value="EXENTO">Exento</option>
            <option value="CONSUMIDOR_FINAL">Consumidor final</option>
          </select>
          <AlertaCampo id="condicionIva" mensaje={errores.condicionIva} />
        </label>
        <CampoRegistro
          id="representanteLegal"
          label="Representante legal"
          autoComplete="name"
          placeholder="Nombre completo"
          maxLength={150}
          required={camposObligatorios}
          error={errores.representanteLegal}
        />
        <CampoRegistro
          id="direccionFiscal"
          label="Domicilio fiscal"
          autoComplete="billing street-address"
          placeholder="Calle, número, localidad"
          maxLength={200}
          required={camposObligatorios}
          error={errores.direccionFiscal}
        />
        <CampoRegistro
          id="direccionComercial"
          label="Domicilio comercial"
          autoComplete="street-address"
          placeholder="Calle, número, localidad"
          maxLength={200}
          required={camposObligatorios}
          error={errores.direccionComercial}
        />
      </div>
    </fieldset>
  )
}

export default DatosEmpresaRegistro
