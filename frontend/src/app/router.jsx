import { createBrowserRouter } from 'react-router-dom'
import MainLayout from '../shared/layout/MainLayout.jsx'
import CatalogoPage from '../pages/CatalogoPage.jsx'
import CotizacionesPage from '../pages/CotizacionesPage.jsx'
import InicioPage from '../pages/InicioPage.jsx'
import NoEncontradaPage from '../pages/NoEncontradaPage.jsx'
import PedidosPage from '../pages/PedidosPage.jsx'

export const router = createBrowserRouter([
  {
    path: '/',
    element: <MainLayout />,
    children: [
      { index: true, element: <InicioPage /> },
      { path: 'catalogo', element: <CatalogoPage /> },
      { path: 'pedidos', element: <PedidosPage /> },
      { path: 'cotizaciones', element: <CotizacionesPage /> },
    ],
  },
  { path: '*', element: <NoEncontradaPage /> },
])
