# Society-Kotlin

App móvil Android de Society, escrita en Kotlin con Jetpack Compose.

Forma parte del proyecto Society. La documentación de producto, diseño y marca está en el repositorio general: [Society](https://github.com/Ju4nmaFd3z/Society).

La app no llama directamente a servicios externos: consume la API única de Society, que vive en [Society-TypeScript](https://github.com/Ju4nmaFd3z/Society-TypeScript). Ver la [arquitectura](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/arquitectura/README.md).

## Requisitos

- Android Studio compatible con la versión del plugin de Android indicada en `gradle/libs.versions.toml`.
- Dispositivo o emulador con Android 12 (API 31) o superior.

## Cómo ejecutarla

1. Abre la carpeta del repositorio en Android Studio.
2. Espera a que Gradle sincronice el proyecto.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

## Estructura

El código se organiza por pantalla o funcionalidad, no por tipo de archivo. La documentación está en [`docs/`](docs/README.md):

- [Estructura del proyecto](docs/estructura-del-proyecto.md): qué va en cada carpeta.
- [Pantallas](docs/pantallas.md): cómo se implementa cada pantalla.

## Estado

**Hecho**

- Proyecto Android base con Compose y Material 3.
- Estructura de carpetas por funcionalidad.
- Tema de la identidad de marca con la estética de cristal: colores de marca y de interfaz, modo claro sin color dinámico, y los componentes `TarjetaCristal`, `BotonCristal` (en `BotonAmarillo.kt`) y `BotonVolver` en `ui/component/`.
- Fondos y mascota como en el Figma: la app se dibuja de borde a borde y cada pantalla se aparta de las barras del sistema una sola vez, así que el fondo no deja huecos en ningún móvil. `FondoGrafiti` pinta el fondo, y `PantallaAlta` monta el esquema del alta (fondo, cabecera con la mascota y `HojaCristal`). El fondo y las 18 mascotas, ya sin el fondo verde, están en `res/drawable-nodpi/`.
- Tipografía de la marca: DynaPuff para los títulos y Nunito para el resto, aplicadas en `ui/theme/Type.kt`.
- Permiso de Internet en el manifiesto. Dependencias añadidas: Coil, Navigation Compose, kotlinx.serialization, Hilt y Retrofit con Gson.
- Pantalla 02M · Alta manual (`feature/altamanual`): formulario con las validaciones del contrato y sus errores por campo, que da de alta el local y lleva a 03 · Análisis.
- Pantalla 03 · Análisis (`feature/analisis`): sigue el análisis cada pocos segundos con sus cinco pasos, la barra de progreso y el tiempo restante, lo cancela con el modal M03 y, si falla, ofrece reintentar o seguir a mano. Al terminar lleva a 04. Usa `GET /analisis/{id}` y `POST /analisis/{id}/cancelar`.
- Pantalla 04 · Así te ve internet (`feature/asiteveinternet`): la ficha del local con el origen de cada bloque y la valoración de Google en vivo, la edición con el modal M04 y «Todo correcto, seguir», que termina el alta y lleva a 05 vaciando la pila. Usa `GET` y `PATCH /restaurantes/{id}/ficha` y `GET /restaurantes/{id}/resumen-google`.
- Pantalla 05 · Home (`feature/home`): el local con su valoración de Google, las oportunidades con su etiqueta de confianza (Observado, Estimado o Hipótesis), «Crea algo nuevo», los estilos que funcionan y hasta cinco piezas recientes, con esqueletos mientras carga y la barra inferior. Usa `GET /restaurantes/mio` y `GET /restaurantes/{id}/resumen-google`; las oportunidades, las piezas y los estilos son simulados hasta que existan sus rutas (SOCIETY-77).
- Pantalla 02 · Empezamos (`feature/empezamos`) con la API de Society: busca con `/places/search`, carga más páginas con «Ver más resultados», muestra la foto de cada local con su autor y, con el modal M02, da de alta el local y lleva a 03 · Análisis.
- Capa de red con Retrofit, Gson y Hilt: `SocietyApi`, con un DataSource y un repositorio que llaman a `GET /salud` al arrancar y escriben el resultado en el log. La URL de la API sale de `API_BASE`.
- `AuthInterceptor` (`core/network/`): añade el token a cada petición, salvo las de `/auth/`, y ante un 401 renueva la sesión una vez con `/auth/refresco`.
- Pantallas 01 · Bienvenida (`feature/bienvenida`) y 01A · Acceso (`feature/acceso`) según el diseño. Acceso crea la cuenta o inicia sesión con `SocietyAuthApi`, guarda la sesión en DataStore y muestra los errores de la API.
- Arranque (`feature/arranque`): `ArranqueViewModel` elige la primera pantalla. Sin sesión, 01; con sesión, pregunta a `GET /restaurantes/mio` y va a 02, 03, 04 o 05 según el estado del alta; si la sesión ha caducado, a 01A. El splash sigue en pantalla mientras decide.
- Navegación de todas las pantallas del MVP montada desde `MainActivity`: las rutas, con los datos que recibe cada pantalla, están en `navigation/Rutas.kt`, y los enlaces siguen el diagrama de flujo de la app.
- El resto de pantallas, provisionales: cada una muestra su título y los botones que llevan a la siguiente.

**Pendiente**

- Cambiar los IDs inventados de la navegación por los que devuelva la API, y vaciar la pila al cerrar sesión.
- Cambiar `HomeFakeDataSource` por las rutas reales de oportunidades, piezas y estilos cuando existan (SOCIETY-77).
- Implementar las pantallas provisionales según el diseño de Figma.
- Usar `BotonCristal` en las pantallas, que todavía no lo usan. `TarjetaCristal` ya se usa en 01 · Bienvenida.

## Claves de API

La app no guarda claves de servicios externos. La de Google Maps vive solo en el backend, que es quien consulta Google Places (decisión D-05 de la arquitectura).

La configuración local, como la URL de la API (`API_BASE`), va en `local.properties`, que está excluido por `.gitignore` y no se sube al repositorio. Los detalles están en [Estructura del proyecto](docs/estructura-del-proyecto.md).

## Convenciones

Commits, ramas y estilo de documentación siguen la [guía de estilo](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/guia-de-estilo.md) del proyecto.

## Licencia

Copyright (C) 2026 Juanma Fernández, Víctor Pagola y Pablo Jiménez.

Todos los derechos reservados. La app se publica solo para consulta; no se puede copiar, modificar ni reutilizar sin autorización por escrito de los tres autores. Ver [LICENSE](LICENSE) y la decisión [0009](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/decisiones/0009-licencia-de-los-repositorios.md).

Las fuentes que lleva la app tienen su propia licencia: ver [Licencias de terceros](docs/licencias-de-terceros.md).