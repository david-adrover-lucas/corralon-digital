# Páginas y paneles de Corralón Digital

## Para qué sirve este documento

Este documento propone las páginas y la navegación que debería tener el front-end de Corralón Digital. Está pensado como guía para decidir qué pantallas construir y qué responsabilidad tiene cada una.

Los informes describen el objetivo del producto y sus funcionalidades esperadas. Se toman como contexto y requisitos del sistema; no son instrucciones para modificar el código. La propuesta también considera los modelos y controladores que existen hoy en el backend.

## Resumen del sistema

Corralón Digital es un marketplace B2B que conecta compradores de materiales con proveedores. El recorrido principal del comprador es:

1. Explorar productos y ofertas.
2. Armar una lista de materiales o cargar un plano.
3. Solicitar cotizaciones a proveedores.
4. Comparar respuestas y elegir una o varias.
5. Seguir el pedido, sus pagos y entregas.
6. Calificar al proveedor cuando se completa la compra.

El sistema tiene tres perfiles principales: **Comprador**, **Proveedor** y **Administrador**. Cada uno debería ver un menú y un panel diferentes.

## Navegación general

```text
Público
├── Inicio
├── Catálogo
├── Detalle del producto
├── Ingresar
└── Crear cuenta

Comprador
├── Panel
├── Mis listas de materiales
├── Mis cotizaciones
├── Mis pedidos
└── Mi perfil

Proveedor
├── Panel
├── Mis ofertas
├── Cotizaciones recibidas
├── Pedidos y entregas
├── Beneficios
└── Perfil comercial

Administrador
├── Panel
├── Aprobaciones
├── Usuarios y empresas
├── Catálogo maestro
└── Operaciones
```

Los paneles son páginas de resumen. Las tareas detalladas —por ejemplo responder una cotización o revisar un pedido— se realizan en sus páginas propias.

## Páginas públicas

### Inicio — `/`

**Responsabilidad:** explicar qué ofrece la plataforma y llevar al usuario al catálogo o al registro.

**Debería incluir:** una presentación breve del servicio, acceso visible al catálogo y opciones para ingresar o crear una cuenta. Como el primer alcance es regional, puede comunicar la disponibilidad inicial en Mendoza y Gran Mendoza.

**Justificación:** el sistema necesita atraer tanto a compradores como a proveedores locales. La página de inicio presenta el valor del marketplace antes de pedirle al visitante que se registre.

### Catálogo — `/catalogo`

**Responsabilidad:** permitir encontrar materiales y comparar las ofertas publicadas por proveedores.

**Debería incluir:** búsqueda, filtros por categoría, productos, proveedor, precio y stock. Cada oferta debe dejar claro quién la publica y cuándo se actualizó su disponibilidad.

**Justificación:** comparar precios y disponibilidad es uno de los problemas que el proyecto busca resolver. El backend ya contempla productos, categorías, unidades de medida y ofertas de proveedores.

**A tener en cuenta:** el catálogo maestro de productos y las ofertas comerciales son conceptos distintos. Un producto es, por ejemplo, un tipo de material; cada proveedor publica su propia oferta con precio y stock.

### Detalle del producto — `/catalogo/productos/:id`

**Responsabilidad:** mostrar la información de un material y las ofertas disponibles para ese producto.

**Debería incluir:** nombre, descripción, marca, categoría, unidad de medida, proveedores, precios, stock y beneficios aplicables.

**Justificación:** facilita comparar varias ofertas del mismo material en una vista común, una de las ventajas principales del marketplace.

**A tener en cuenta:** los informes mencionan comparar tiempos de entrega, pero la entidad actual de oferta no guarda el plazo estimado. El backend registra fechas estimadas de entrega cuando ya existe un envío asociado a una orden. Para mostrar plazos antes de comprar habría que ampliar el modelo o definir otra fuente de esos datos.

### Ingresar y crear cuenta — `/ingresar` y `/registro`

**Responsabilidad:** identificar a la persona y registrar si participa como comprador o proveedor.

**Debería incluir:** datos de acceso y un flujo de registro diferenciado. El alta de proveedor debe solicitar los datos comerciales y fiscales de su empresa.

**Justificación:** los roles del sistema tienen permisos y tareas diferentes. Los proveedores también requieren aprobación antes de operar.

**A tener en cuenta:** el backend tiene modelos de usuario, rol y empresa, pero no se encontró un flujo de autenticación. Estas pantallas necesitan endpoints de registro e inicio de sesión, manejo de sesión y protección de rutas.

## Panel y páginas del comprador

### Panel del comprador — `/comprador`

**Responsabilidad:** dar una vista rápida de la actividad del comprador.

**Debería resumir:** cotizaciones por responder o comparar, listas recientes y pedidos en curso.

**Justificación:** el recorrido de compra pasa por varias etapas y entidades. Un resumen ayuda a retomar una gestión pendiente sin recorrer cada módulo.

**A tener en cuenta:** es una vista agregada; los controladores actuales no ofrecen un resumen de métricas preparado para el panel.

### Mis listas — `/comprador/listas`

**Responsabilidad:** crear y mantener listas de materiales.

**Debería incluir:** listas guardadas, creación manual, productos, cantidades y observaciones. La carga de un plano puede iniciar el procesamiento y mostrar estados como pendiente, procesando, procesado o error.

**Justificación:** la lista es el punto de partida de la solicitud de cotización. El modelo incluye listas, ítems y planos.

**A tener en cuenta:** los modelos permiten representar el plano y guardar un resultado, pero eso por sí solo no implementa la carga del archivo ni el procesamiento con IA. Esos flujos deben confirmarse o desarrollarse en el backend.

### Cotizaciones del comprador — `/comprador/cotizaciones`

**Responsabilidad:** consultar solicitudes enviadas a proveedores y comparar sus respuestas.

**Debería incluir:** proveedor, productos cotizados, cantidades, precios, descuentos, total, vigencia y estado. Desde el detalle, el comprador debería poder aceptar o rechazar una respuesta.

**Justificación:** automatizar y reducir el tiempo de cotización es uno de los objetivos centrales del proyecto. El backend tiene modelos para solicitudes, cotizaciones de proveedores e ítems cotizados.

**A tener en cuenta:** hay que conectar las entidades en un flujo de negocio completo. Un conjunto de operaciones CRUD no garantiza por sí mismo el envío simultáneo, la comparación ni la aceptación segura de cotizaciones.

### Mis pedidos — `/comprador/pedidos` y `/comprador/pedidos/:id`

**Responsabilidad:** consultar una compra y hacer seguimiento de sus órdenes por proveedor.

**Debería incluir:** estado general del pedido, órdenes asociadas, detalle de materiales, importes, estado de pago, historial de estados y fechas de envío y entrega. Cuando una orden se entregue, se puede habilitar la calificación del proveedor.

**Justificación:** un pedido puede distribuirse entre varios proveedores. El comprador necesita una vista que reúna la compra completa y permita seguir cada parte.

### Mi perfil — `/comprador/perfil`

**Responsabilidad:** actualizar los datos personales y, si corresponde, los datos de una empresa compradora.

**Justificación:** el sistema contempla usuarios y empresas; algunos compradores pueden operar como empresa y otros como personas independientes.

## Panel y páginas del proveedor

### Panel del proveedor — `/proveedor`

**Responsabilidad:** resumir el trabajo pendiente del proveedor.

**Debería resumir:** cotizaciones nuevas, órdenes por preparar, envíos en curso y estado de aprobación de la empresa.

**Justificación:** el proveedor necesita gestionar varias actividades comerciales y logísticas desde un mismo lugar.

**A tener en cuenta:** indicadores de ventas o analítica premium aparecen como posibilidad del modelo de negocio, pero no hay endpoints actuales de métricas. Conviene comenzar con pendientes y estados reales.

### Mis ofertas — `/proveedor/ofertas`

**Responsabilidad:** administrar qué productos ofrece la empresa y en qué condiciones.

**Debería incluir:** producto, precio, stock, estado activo/inactivo y fecha de actualización del stock. También puede enlazar a la gestión de beneficios.

**Justificación:** las ofertas son los datos que permiten que los compradores encuentren y comparen proveedores. El backend contempla ofertas vinculadas a una empresa proveedora y a un producto.

### Cotizaciones recibidas — `/proveedor/cotizaciones`

**Responsabilidad:** revisar solicitudes y responder con cantidades, precios, descuentos y vigencia.

**Justificación:** es el canal de respuesta comercial del proveedor dentro del flujo de cotización.

### Pedidos y entregas — `/proveedor/pedidos`

**Responsabilidad:** preparar órdenes aceptadas y mantener informado al comprador sobre la entrega.

**Debería incluir:** estado de la orden, historial, transportista y fechas de despacho y entrega estimada o real.

**Justificación:** la trazabilidad logística está entre los objetivos declarados. El backend tiene entidades para órdenes, historial, transportistas y envíos.

### Beneficios — `/proveedor/beneficios`

**Responsabilidad:** administrar promociones que puedan aplicarse a una cotización.

**Debería incluir:** tipo de beneficio, descripción, valor, monto mínimo y estado activo.

**Justificación:** los beneficios se relacionan con la empresa proveedora y pueden influir en la comparación de ofertas.

### Perfil comercial — `/proveedor/perfil`

**Responsabilidad:** revisar los datos de la empresa y su estado de aprobación.

**Justificación:** los datos fiscales y comerciales identifican al proveedor, y la aprobación es necesaria antes de publicar ofertas.

## Panel y páginas del administrador

### Panel administrativo — `/admin`

**Responsabilidad:** resumir las tareas de control que requieren atención.

**Debería resumir:** empresas pendientes de aprobación, usuarios con estados que requieren revisión y operaciones con problemas.

**Justificación:** la aprobación de proveedores y el seguimiento del marketplace requieren una vista operativa.

### Aprobaciones — `/admin/aprobaciones`

**Responsabilidad:** revisar solicitudes de empresas proveedoras y aprobarlas o rechazarlas con un motivo.

**Justificación:** los modelos de usuario y empresa contemplan estados de aprobación y trazabilidad del administrador que tomó la decisión.

### Usuarios y empresas — `/admin/usuarios`

**Responsabilidad:** consultar cuentas, roles, empresas y estados de acceso.

**Justificación:** el sistema distingue compradores, proveedores y administradores y necesita mantener esos registros.

### Catálogo maestro — `/admin/catalogo`

**Responsabilidad:** mantener productos, categorías y unidades que sirven de base para las ofertas de proveedores.

**Justificación:** separar el catálogo maestro de las ofertas evita que cada proveedor cree versiones duplicadas del mismo material.

### Operaciones — `/admin/operaciones`

**Responsabilidad:** ayudar a supervisar pedidos, pagos, envíos y reseñas cuando haya que resolver incidencias.

**Justificación:** estas entidades forman parte del recorrido completo de compra y afectan la confianza en el marketplace.

**A tener en cuenta:** la entidad de pago registra estado, monto, método y comisión; eso no significa que ya exista integración con una pasarela de pago.

## Qué debería aparecer en el menú principal

No conviene mostrar todas las páginas a todos los usuarios. Una propuesta inicial sería:

- **Sin sesión:** Inicio, Catálogo, Ingresar y Crear cuenta.
- **Comprador:** Catálogo, Mis listas, Mis cotizaciones, Mis pedidos y Mi perfil.
- **Proveedor:** Panel, Mis ofertas, Cotizaciones recibidas, Pedidos y entregas, Beneficios y Perfil comercial.
- **Administrador:** Panel, Aprobaciones, Usuarios y empresas, Catálogo maestro y Operaciones.

Las rutas y permisos reales deben validarse en el backend. Ocultar un enlace en React mejora la navegación, pero no reemplaza la autorización del servidor.

## Orden sugerido para construirlo

1. **Base pública:** Inicio, catálogo y detalle del producto.
2. **Identidad y permisos:** registro, ingreso y navegación según rol.
3. **Flujo comprador:** listas, cotizaciones, comparación y aceptación.
4. **Flujo proveedor:** ofertas, respuesta a cotizaciones y gestión de órdenes.
5. **Operación completa:** envíos, pagos, historial y reseñas.
6. **Administración:** aprobaciones y mantenimiento del catálogo maestro.

Este orden sigue el recorrido del negocio y permite validar primero la búsqueda y cotización de materiales, que son el valor principal del sistema.

## Diferencia entre alcance esperado y backend actual

El backend ya contiene modelos y controladores para usuarios, empresas, catálogo, ofertas, listas, planos, cotizaciones, pedidos, órdenes, pagos, envíos y reseñas. Sin embargo, los controladores exponen principalmente operaciones sobre registros individuales. Las pantallas que muestran procesos completos necesitarán endpoints de consulta y acciones de negocio que agrupen esos datos.

Antes de conectar cada página, conviene definir y completar especialmente:

- Autenticación, permisos y protección de rutas.
- Comparación de ofertas por producto, incluyendo cómo obtener el plazo de entrega.
- Carga y procesamiento de planos.
- Solicitud de cotizaciones a varios proveedores y aceptación que genere las órdenes correspondientes.
- Actualización y consulta de la trazabilidad de pedidos y envíos.
- Integración de pagos, si la primera versión va a cobrar en línea.
- Resúmenes de actividad para los paneles.

## Fuentes consideradas

- **Corralón Digital — Informe Académico**: problema, objetivos, alcance regional, roles y funcionalidades esperadas.
- **corralon-digital-informe**: justificación del modelo SQL y de las relaciones entre las entidades del negocio.
- **Backend actual**: modelos y controladores Java del proyecto.
