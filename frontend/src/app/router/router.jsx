import { createBrowserRouter, Navigate } from 'react-router-dom'
import MainLayout from '../../shared/layout/MainLayout.jsx'
import IniciarSesionPage from '../../features/autenticacion/pages/IniciarSesionPage.jsx'
import NoEncontradaPage from '../../pages/NoEncontradaPage.jsx'
import RegistroPage from '../../features/autenticacion/pages/RegistroPage.jsx'
import SeccionPanelPage from '../../pages/SeccionPanelPage.jsx'
import PerfilPage from '../../features/perfil/pages/PerfilPage.jsx'
import PanelPrincipal from '../../features/panel/pages/PanelPrincipal.jsx'
import PanelProveedor from '../../features/panel/pages/PanelProveedor.jsx'
import PedidosPage from '../../features/pedidos/pages/PedidosPage.jsx'
import MisListasPage from '../../features/listas-materiales/pages/MisListasPage.jsx'
import CotizacionesRecibidasPage from '../../features/cotizaciones/pages/CotizacionesRecibidasPage.jsx'
import MisCotizacionesPage from '../../features/cotizaciones/pages/MisCotizacionesPage.jsx'
import UsuariosEmpresasPage from '../../features/usuarios-empresas/pages/UsuariosEmpresasPage.jsx'
import SoportePage from '../../features/soporte/pages/SoportePage.jsx'
import MisOfertasPage from '../../features/promociones/pages/MisOfertasPage.jsx'
import { roles, seccionesPorRol } from '../../features/autenticacion/roles.js'
import ProtectedRoute from '../guards/ProtectedRoute.jsx'

const todosLosRoles = Object.values(roles)
const permisosPorRuta = Object.entries(seccionesPorRol).reduce((rutas, [rol, secciones]) => {
  secciones.forEach(({ path }) => {
    rutas[path] ??= []
    rutas[path].push(rol)
  })
  return rutas
}, {})
const rutasDeRol = Object.entries(permisosPorRuta).map(([path, allowedRoles]) =>
  seccion(path.slice(1), allowedRoles),
)

function seccion(path, allowedRoles) {
  const pagina = path === 'perfil'
    ? <PerfilPage />
    : path === 'panel'
      ? <PanelPrincipal />
    : path === 'aprobaciones'
      ? <Navigate to="/panel#solicitudes" replace />
      : path === 'productos-publicados'
        ? <PanelProveedor />
      : path === 'mis-ofertas'
        ? <MisOfertasPage />
      : path === 'mis-pedidos' || path === 'pedidos-entregas'
        ? <PedidosPage />
      : path === 'mis-listas'
        ? <MisListasPage />
      : path === 'cotizaciones-recibidas'
        ? <CotizacionesRecibidasPage />
      : path === 'mis-cotizaciones'
        ? <MisCotizacionesPage />
      : path === 'usuarios-empresas'
        ? <UsuariosEmpresasPage />
      : path === 'soporte'
        ? <SoportePage />
      : <SeccionPanelPage />
  return {
    path,
    element: <ProtectedRoute allowedRoles={allowedRoles}>{pagina}</ProtectedRoute>,
  }
}

export const router = createBrowserRouter([
  { path: '/ingresar', element: <IniciarSesionPage /> },
  { path: '/registro', element: <RegistroPage /> },
  {
    path: '/',
    element: <ProtectedRoute />,
    children: [
      {
        element: <MainLayout />,
        children: [
          { index: true, element: <Navigate to="/panel" replace /> },
          seccion('panel', todosLosRoles),
          ...rutasDeRol,
          seccion('aprobaciones', [roles.administrador]),
          seccion('perfil', todosLosRoles),
        ],
      },
    ],
  },
  { path: '*', element: <ProtectedRoute><NoEncontradaPage /></ProtectedRoute> },
])
