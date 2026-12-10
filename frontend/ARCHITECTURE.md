# Arquitectura del frontend

Esta organización separa navegación, funcionalidades del negocio, infraestructura común e interfaz compartida. La prioridad es que cada archivo tenga un motivo claro para cambiar y que las pantallas de una funcionalidad se encuentren dentro de su módulo.

## Estructura actual

```text
src/
├── app/
│   ├── guards/                 # Reglas de navegación del lado del cliente
│   ├── providers/              # Proveedores globales de estado
│   ├── router/                 # Mapa de rutas
│   └── App.jsx                 # Ensambla proveedores y router
├── assets/                     # Imágenes y recursos estáticos
├── features/
│   └── <funcionalidad>/
│       ├── components/         # Piezas reutilizables dentro de la feature
│       ├── context/            # Estado propio de la feature, cuando aplica
│       ├── hooks/              # Coordinación de estado reutilizable
│       ├── pages/              # Pantallas completas del flujo
│       ├── services/           # Operaciones HTTP del dominio
│       ├── styles/             # CSS Modules de la feature
│       ├── utils/              # Transformaciones puras
│       └── validations/        # Validaciones de entrada, cuando aplican
├── pages/                      # Pantallas de aplicación y rutas generales
│   └── styles/                 # Estilos de las páginas generales
├── services/
│   └── apiClient.js            # Transporte HTTP, cookies, CSRF y errores
├── shared/
│   ├── components/             # Componentes usados por más de una feature
│   ├── layout/                  # Estructura común autenticada
│   └── styles/                  # Estilos de componentes compartidos
└── styles/
    ├── tokens.css              # Valores visuales globales
    └── global.css              # Estilos base
```

Las features existentes incluyen `autenticacion`, `aprobaciones-empresa`, `catalogo`, `cotizaciones`, `listas-materiales`, `panel`, `pedidos`, `perfil`, `promociones`, `soporte` y `usuarios-empresas`.

## Responsabilidades

- **`app/`** conecta el sistema. El router decide la pantalla; los guards ordenan la navegación según sesión, rol y estado; los providers comparten estado global. Estas comprobaciones del cliente no sustituyen la autorización del backend.
- **`features/`** contiene el comportamiento de cada área del negocio. Una página compone una pantalla; `components/` guarda piezas reutilizables más pequeñas; `services/` conoce los endpoints del dominio; `styles/` guarda CSS Modules de la feature.
- **`hooks/`** coordina estado e interacciones cuando una pantalla tiene suficiente lógica para separarla de su presentación. **`utils/`** transforma datos sin efectos secundarios; las reglas de entrada van en `validations/`.
- **`services/apiClient.js`** es la única capa común de transporte. Maneja `VITE_API_URL`, cookies, CSRF y conversión de errores. Los servicios de feature lo usan; las pantallas no deberían llamar `fetch` directamente.
- **`shared/`** contiene interfaz reutilizada entre funcionalidades. Por ejemplo, `AlertaCampo` se comparte entre registro y perfil, y `BrandLockup` presenta la marca en el ingreso, el registro y la navegación.
- **`pages/`** conserva pantallas generales como página no encontrada y el fallback de navegación. Las pantallas de negocio viven con su feature.
- **`styles/`** en la raíz contiene solo reglas globales y tokens; los estilos de pantalla se mantienen en el módulo dueño del componente.

## Dependencias permitidas

```text
app ───────► features
 │              │
 └──────────► shared
features ───► shared / services/apiClient.js
shared ─────► no importa features
```

Una pantalla contenedora puede coordinar más de una feature cuando la experiencia lo necesita, como el panel administrativo que reúne el resumen y las aprobaciones. Evitá que componentes pequeños de una feature dependan directamente de otra; si ambos necesitan una pieza visual, evaluá si corresponde a `shared/`.

## Convenciones para agregar una funcionalidad

1. Creá `features/<nombre>/` solo cuando exista una responsabilidad de negocio identificable.
2. Poné pantallas completas en `pages/` y piezas reutilizables en `components/`.
3. Poné las llamadas de la funcionalidad en `services/` y reutilizá el cliente HTTP común.
4. Guardá reglas de validación en `validations/` si no pertenecen únicamente a una presentación.
5. Guardá CSS Modules propios en `styles/`; dejá en `src/styles/` solo los valores y reglas compartidos globalmente.
6. Registrá la ruta y el permiso de navegación en `app/router/`. El backend sigue siendo responsable de autorizar cada operación.
7. Conservá estados de carga, vacío, error y éxito de la pantalla al reorganizar su presentación.

En autenticación, por ejemplo, `FormularioRegistro` presenta la vista, `useRegistroForm` coordina el flujo, los componentes de `components/registro/` muestran sus grupos de campos, `validations/` valida y mapea conflictos del servidor, y `utils/crearDatosRegistro.js` convierte el formulario al objeto que espera la API.

## Evolución segura

Reorganizá un módulo por vez: mover archivos, corregir imports, compilar y revisar el flujo antes de avanzar al siguiente. Evitá mezclar una mudanza de carpetas con cambios de API o de reglas de negocio en el mismo paso. Los componentes grandes pueden dividirse después en subcomponentes y hooks, preservando primero su comportamiento observable.

## Limpieza de páginas antiguas

Se eliminaron porque no estaban conectadas al router ni tenían referencias activas:

- `src/pages/legacy/CatalogoPage.jsx`
- `src/pages/legacy/PedidosPage.jsx`
- `src/pages/legacy/InicioPage.jsx`
- `src/pages/legacy/CotizacionesPage.jsx`

La pantalla activa de pedidos sigue en `src/features/pedidos/pages/PedidosPage.jsx`.
