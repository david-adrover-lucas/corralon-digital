# Arquitectura del front-end

> **Nota sobre el estado actual:** esta guía comenzó como una propuesta y conserva ejemplos de esa etapa. Se eliminaron las páginas antiguas `src/pages/legacy/CatalogoPage.jsx`, `src/pages/legacy/PedidosPage.jsx`, `src/pages/legacy/InicioPage.jsx` y `src/pages/legacy/CotizacionesPage.jsx` porque no tenían referencias activas. La pantalla vigente de pedidos está en `src/features/pedidos/pages/PedidosPage.jsx`.

Esta guía explica cómo organizar el front-end de **Corralón Digital**, creado con React y Vite. La idea es que cada archivo tenga un lugar fácil de encontrar y una responsabilidad clara.

El front-end vive en `frontend/` y el backend de Spring Boot vive en la raíz del proyecto, dentro de `src/`. React muestra las pantallas y se comunica con el backend para consultar o guardar información.

## La idea principal

Organizamos el código por **funcionalidad del negocio**. Por ejemplo, todo lo relacionado con el catálogo de productos vive dentro de `features/catalogo/`.

Las páginas reúnen esas funcionalidades para mostrar una pantalla completa. Los elementos que se usan en varias partes de la aplicación, como un botón general, viven en `shared/`.

## Estructura recomendada

```text
frontend/
├── public/                         # Archivos públicos, por ejemplo el favicon
├── src/
│   ├── app/
│   │   ├── App.jsx                 # Estructura principal de la aplicación
│   │   ├── router.jsx              # Rutas y páginas de la aplicación
│   │   └── providers/              # Servicios globales de React, si se necesitan
│   │
│   ├── pages/                      # Pantallas completas
│   │   ├── InicioPage.jsx
│   │   ├── CatalogoPage.jsx
│   │   ├── ProductoDetallePage.jsx
│   │   ├── PedidosPage.jsx
│   │   └── NoEncontradaPage.jsx
│   │
│   ├── features/                   # Funcionalidades del negocio
│   │   ├── catalogo/
│   │   │   ├── components/         # Tarjetas y filtros propios del catálogo
│   │   │   ├── services/           # Consultas del catálogo al backend
│   │   │   └── hooks/              # Lógica React reutilizable del catálogo
│   │   ├── pedidos/
│   │   │   ├── components/
│   │   │   ├── services/
│   │   │   └── hooks/
│   │   ├── cotizaciones/
│   │   ├── autenticacion/
│   │   └── empresas/
│   │
│   ├── shared/                     # Elementos compartidos entre funcionalidades
│   │   ├── components/             # Botón, campo, modal, indicador de carga
│   │   ├── layout/                 # Encabezado, navegación y pie de página
│   │   └── utils/                  # Formateo de precios, fechas y otras ayudas
│   │
│   ├── services/
│   │   └── apiClient.js            # Configuración común para llamar al backend
│   │
│   ├── styles/
│   │   ├── tokens.css              # Colores, tipografías y espacios del diseño
│   │   └── global.css              # Estilos generales de toda la aplicación
│   │
│   ├── assets/                     # Imágenes importadas desde los componentes
│   └── main.jsx                    # Punto de entrada de React
│
├── package.json
└── vite.config.js
```

Esta estructura es una guía para ir adoptando a medida que aparezcan funcionalidades. No es necesario crear desde el primer día todas las carpetas que todavía no se usan.

## Qué va en cada lugar

### `app/`: configuración general

Aquí va la estructura que conecta la aplicación: rutas, disposición principal y proveedores globales. No debería contener la lógica específica del catálogo o de los pedidos.

### `pages/`: pantallas completas

Una página corresponde a una pantalla que una persona puede visitar. Por ejemplo, `CatalogoPage.jsx` representa la pantalla del catálogo. Puede combinar componentes de `features/catalogo/` y elementos generales de `shared/`.

Las páginas organizan la pantalla; los componentes que tienen una responsabilidad concreta pueden vivir en la funcionalidad correspondiente.

### `features/`: funcionalidades del negocio

Cada carpeta agrupa el código de una parte del sistema:

- `catalogo/`: productos, categorías, búsqueda y filtros.
- `pedidos/`: creación y consulta de pedidos.
- `cotizaciones/`: solicitudes de cotización y sus respuestas.
- `autenticacion/`: inicio de sesión y registro, cuando se implementen.
- `empresas/`: información y gestión de empresas.

Dentro de una funcionalidad:

- `components/` contiene componentes propios de esa funcionalidad. Una tarjeta de producto pertenece al catálogo, no a los componentes compartidos.
- `services/` contiene funciones que consultan o modifican datos de esa funcionalidad en el backend.
- `hooks/` contiene lógica React reutilizable dentro de esa funcionalidad, cuando haga falta.

Si una funcionalidad es pequeña, puede empezar con menos carpetas. Se agregan cuando el código lo necesita.

### `shared/`: piezas que se reutilizan

Aquí van componentes, diseños y utilidades que tienen sentido en distintas funcionalidades. Algunos ejemplos son un botón genérico, el encabezado del sitio o una función común para mostrar un precio.

Antes de mover algo a `shared/`, conviene comprobar que realmente se usa o se va a usar en más de un lugar. Así se evita crear una carpeta compartida llena de elementos que pertenecen a una sola funcionalidad.

### `services/apiClient.js`: comunicación común con Spring Boot

Este archivo reúne la configuración que comparten las llamadas HTTP al backend, como la dirección base de la API y el tratamiento común de errores.

Las funciones concretas pueden quedar en cada funcionalidad. Por ejemplo, `features/catalogo/services/productosService.js` podría exponer funciones para listar o buscar productos usando el cliente común.

La URL del backend puede configurarse con una variable de entorno de Vite, por ejemplo `VITE_API_URL`. No se deben guardar contraseñas ni claves privadas en variables `VITE_*`, porque esas variables quedan visibles en el front-end publicado.

### `styles/`: estilos generales y estilos locales

- `tokens.css` define valores reutilizables, como los colores de marca, tamaños de texto y espacios.
- `global.css` contiene las reglas que afectan a toda la aplicación, como estilos base del documento.
- Los estilos propios de un componente conviene guardarlos junto a ese componente usando CSS Modules. Por ejemplo:

```text
features/catalogo/components/
├── TarjetaProducto.jsx
└── TarjetaProducto.module.css
```

CSS Modules ayuda a que las clases de una tarjeta de producto no afecten accidentalmente a otras pantallas.

## Cómo se conecta una pantalla con el backend

Por ejemplo, para mostrar productos:

1. `CatalogoPage.jsx` compone la pantalla del catálogo.
2. La página utiliza componentes de `features/catalogo/components/` para mostrar filtros y productos.
3. El servicio de catálogo consulta la API de Spring Boot a través de `services/apiClient.js`.
4. Los componentes muestran los datos y los estilos propios del catálogo.

La página no necesita conocer detalles de cómo se construye la petición HTTP. Esa responsabilidad queda en los servicios.

## Relación con el backend actual

El backend tiene modelos y controladores para conceptos como `Producto`, `CategoriaMaterial`, `Empresa`, `Pedido`, `ListaMateriales` y `SolicitudCotizacion`. Esos conceptos ayudan a identificar funcionalidades del front-end, pero no hace falta copiar exactamente sus carpetas Java en React.

Por ejemplo, el front-end puede agrupar productos, categorías, búsqueda y filtros dentro de `features/catalogo/`, aunque el backend tenga un controlador distinto para cada recurso.

## Convenciones simples

- Usar nombres claros y mantener un solo idioma en los nombres de carpetas y archivos. Como el dominio del proyecto está en español, esta guía usa nombres en español.
- Nombrar las páginas con el sufijo `Page`, por ejemplo `CatalogoPage.jsx`.
- Nombrar los componentes con nombres que describan lo que muestran o hacen, por ejemplo `TarjetaProducto.jsx`.
- Mantener cada componente enfocado en una responsabilidad concreta.
- Evitar archivos enormes que mezclen pantalla, llamadas al backend y estilos de toda la aplicación.
- No crear capas o carpetas vacías por anticipado; incorporarlas cuando exista código que justifique su uso.

## Primeros pasos sugeridos

1. Reemplazar la pantalla de ejemplo de Vite por la estructura inicial de la aplicación.
2. Crear el diseño general (encabezado, navegación y contenido principal) en `shared/layout/`.
3. Crear la primera página, probablemente `CatalogoPage.jsx`.
4. Implementar `features/catalogo/` para productos y categorías.
5. Agregar el cliente común de API cuando se empiece a conectar React con Spring Boot.
6. Incorporar otras funcionalidades cuando se implementen, como pedidos, cotizaciones y autenticación.

La meta es que una persona pueda encontrar el código siguiendo una pregunta sencilla: **¿qué parte del sistema estoy modificando?** Si es una función del negocio, buscala en `features/`; si es una pantalla completa, en `pages/`; si se comparte, en `shared/`.
