import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../../features/autenticacion/context/useAuth.js'
import { roles } from '../../features/autenticacion/roles.js'

export default function ProtectedRoute({ allowedRoles, children }) {
  const { usuario, cargando } = useAuth()
  const location = useLocation()

  if (cargando) return <p role="status">Comprobando la sesión…</p>
  if (!usuario) return <Navigate to="/ingresar" replace state={{ from: location }} />
  if (allowedRoles && !allowedRoles.includes(usuario.rol)) return <Navigate to="/panel" replace />
  if (usuario.rol === roles.proveedor && usuario.estado !== 'ACTIVO' && location.pathname !== '/panel') {
    return <Navigate to="/panel" replace />
  }
  return children ?? <Outlet />
}
