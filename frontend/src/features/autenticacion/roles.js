export const roles = {
  comprador: 'COMPRADOR',
  proveedor: 'PROVEEDOR',
  administrador: 'ADMIN',
}

export const menuPorRol = {
  [roles.comprador]: [
    { path: '/panel', label: 'Panel' },
    { path: '/mis-listas', label: 'Mis listas de materiales' },
    { path: '/mis-cotizaciones', label: 'Mis cotizaciones' },
    { path: '/mis-pedidos', label: 'Mis pedidos' },
    { path: '/soporte', label: 'Soporte' },
  ],
  [roles.proveedor]: [
    { path: '/panel', label: 'Panel' },
    { path: '/productos-publicados', label: 'Productos publicados' },
    { path: '/mis-ofertas', label: 'Mis ofertas' },
    { path: '/cotizaciones-recibidas', label: 'Cotizaciones recibidas' },
    { path: '/pedidos-entregas', label: 'Pedidos y entregas' },
    { path: '/soporte', label: 'Soporte' },
  ],
  [roles.administrador]: [
    { path: '/panel', label: 'Panel' },
    { path: '/usuarios-empresas', label: 'Usuarios y empresas' },
    { path: '/soporte', label: 'Soporte' },
  ],
}

export const seccionesPorRol = Object.fromEntries(
  Object.entries(menuPorRol).map(([rol, items]) => [rol, items.filter((item) => item.path !== '/panel')]),
)
