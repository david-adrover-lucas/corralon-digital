import { useAuth } from '../../autenticacion/context/useAuth.js'
import { roles } from '../../autenticacion/roles.js'
import PanelComprador from './PanelComprador.jsx'
import PanelProveedorDashboard from './PanelProveedorDashboard.jsx'
import PanelAdministrador from './PanelAdministrador.jsx'
import EstadoCuentaProveedor from '../../autenticacion/components/EstadoCuentaProveedor.jsx'

function PanelPrincipal() {
  const { usuario } = useAuth()
  if (usuario.rol === roles.comprador) return <PanelComprador />
  if (usuario.rol === roles.proveedor && usuario.estado !== 'ACTIVO') return <EstadoCuentaProveedor />
  if (usuario.rol === roles.proveedor) return <PanelProveedorDashboard />
  if (usuario.rol === roles.administrador) return <PanelAdministrador />
  return null
}

export default PanelPrincipal
