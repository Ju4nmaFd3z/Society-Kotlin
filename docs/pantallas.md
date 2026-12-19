# Pantallas

Implementación de cada pantalla en la app Android. El diseño, el contenido y los estados de cada una están en la [documentación general](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/README.md).

## Fondo y barras del sistema

La app se dibuja de borde a borde (`enableEdgeToEdge`) y `MainActivity` no aparta la navegación de las barras del sistema: lo hace cada pantalla, una sola vez. Las provisionales usan `systemBarsPadding()`.

Las pantallas del alta llevan el fondo de grafiti de borde a borde, también debajo de las barras, con los componentes de `ui/component`:

| Componente | Qué hace | Lo usan |
| --- | --- | --- |
| `FondoGrafiti` | Pinta `fondo_grafiti` en toda la pantalla, recortando por igual lo que sobra si el móvil tiene otra proporción que el diseño. Lo de encima se aparta de las barras él mismo. | 01, 01A, 02M y, a través de `PantallaAlta`, 02 |
| `PantallaAlta` | Esquema de 02, 03 y 04 en el Figma: fondo, cabecera con «Atrás», el título en dos líneas (la segunda en azul) y la mascota, y debajo la `HojaCristal`. | 02 y 03 |
| `HojaCristal` | Hoja de cristal con su asa. Llega al borde de abajo y aparta su contenido de la barra de navegación o del teclado, lo que sea más alto. | `PantallaAlta` |

Las imágenes grandes (el fondo y las mascotas) van en `res/drawable-nodpi/`: en `drawable/` Android las trata como mdpi y las agranda según la densidad del móvil al cargarlas, y en un móvil xxhdpi ocuparían decenas de MB de memoria cada una.

## Navegación

Todas las rutas están en `navigation/Rutas.kt`, una por pantalla, con los datos que recibe cada una según el diagrama de flujo de la app. El grafo está en `navigation/SocietyNavHost.kt` y se monta desde `MainActivity`. La pantalla de inicio la elige `ArranqueViewModel` (`feature/arranque`): 01 Bienvenida sin sesión y, con sesión, la que toca según el estado del alta.

| Ruta | Pantalla | Carpeta | Recibe | Botones que llevan a otra pantalla |
| --- | --- | --- | --- | --- |
| `BienvenidaRoute` | 01 Bienvenida | `bienvenida` | Nada | Descubre cómo funciona → 01A |
| `AccesoRoute` | 01A Acceso | `acceso` | Nada | Continuar → 02, 03, 04 o 05, según el alta |
| `EmpezamosRoute` | 02 Busca tu local | `empezamos` | Nada | Es mi local → M02 → 03 · Añádelo a mano → 02M · Sesión caducada → 01A |
| `AltaManualRoute` | 02M Alta manual | `altamanual` | Nada | Guardar y analizar → 03 · Atrás → 02 · Sesión caducada → 01A |
| `AnalisisRoute` | 03 Análisis | `analisis` | `analisisId` | Termina → 04 · Seguir a mano → 04 · Atrás → M03 → 02 · Sesión caducada → 01A |
| `AsiTeVeInternetRoute` | 04 Así te ve internet | `asiteveinternet` | `restauranteId`, `modoEdicion` | Todo correcto, seguir → 05, o atrás en modo edición · Lápiz → M04 · Sesión caducada → 01A |
| `HomeRoute` | 05 Home | `home` | Nada | Oportunidad → 11 · Pieza → 09 · + y Crear contenido → 06 · Campaña a tu medida → 12 · Calendario → 15 · Perfil → 13 · Sesión caducada → 01A |
| `CrearContenidoGraph` | Grafo de 06 a 08 | `crearcontenidograph` | `campanaId`, opcional | Empieza en 06 |
| `CrearContenidoRoute` | 06 Crear contenido | `crearcontenidograph` | Nada, usa el borrador del grafo | Siguiente: estética → 07 (si el borrador es válido) · Atrás → sale del grafo |
| `EleccionEstiloRoute` | 07 Elección de estilo | `crearcontenidograph` | Nada, usa el borrador del grafo | Siguiente: local → 08 (con una referencia elegida) · Atrás → 06 · Sesión caducada → 01A |
| `FotosLocalRoute` | 08 Fotos del local | `crearcontenidograph` | Nada, usa el borrador del grafo | Generar contenido → 09 con el `piezaId` de la API, quitando el grafo de la pila · Atrás → 07 · Sesión caducada → 01A |
| `ContenidoCreadoRoute` | 09 Contenido creado | `contenidocreado` | `piezaId` | Descripción y hashtags → 09P (con todas las diapositivas generadas) · Seguir luego y Atrás → pantalla anterior · Sesión caducada → 01A |
| `PublicarContenidoRoute` | 09P Publicar contenido | `publicarcontenido` | `piezaId` | Publicar en Instagram → 05 |
| `CampanaPropuestaRoute` | 11 Campaña propuesta | `campanapropuesta` | `oportunidadId` | Crear campaña → 06 |
| `CampanaMedidaRoute` | 12 Campaña a medida (P1) | `campanamedida` | Nada | Crear plan de campaña → 11 |
| `PerfilRoute` | 13 Perfil | `perfil` | Nada | Datos del local → 04 en modo edición · Mis favoritas → Favoritas · Cerrar sesión → 01 |
| `FavoritosRoute` | Favoritas (fuera de S01–S15) | `favoritos` | Nada, las piezas salen de Room | Pieza → 09 · Atrás → 13 |
| `CalendarioRoute` | 15 Calendario (P1) | `calendario` | Nada | Ver pieza → 09 |

10 Notificaciones y 14 Estadísticas quedan fuera del MVP y no tienen ruta.

Cada pantalla sigue el mismo patrón, dentro de su carpeta de `feature/`:

- `XNavigation.kt`: `navigateToX()`, que navega a la ruta con sus datos, y `xDestination()`, que saca los datos de la ruta con `toRoute()` y muestra la pantalla. La pantalla no conoce el `navController`: solo avisa de que se ha pulsado un botón y es `SocietyNavHost` quien decide a dónde va.
- `ui/XScreen.kt`: la pantalla. Salvo 02, de momento es provisional: el título, los datos que recibe y los botones que llevan a la siguiente.

Los pasos de 06 a 08 van dentro del grafo anidado `CrearContenidoGraph` (`crearcontenidograph/CrearContenidoNavigation.kt`) y comparten `CrearContenidoViewModel`, que se pide a la entrada del grafo con `hiltViewModel(navController.getBackStackEntry<CrearContenidoGraph>())`. Guarda el borrador de la pieza (formato, idea, tipo, condiciones y la referencia de 07) hasta 08 y se pierde al salir del grafo. 06 no llama a la API. 07 pide el catálogo con `GET /referencias-esteticas` y sube referencias con la URL firmada. 08 pasa cada foto a JPEG en el móvil (con su `sha256`), la sube con `POST /recursos/subida`, un `PUT` a Storage y `POST /recursos`, y al final llama a `POST /piezas` y `POST /piezas/{id}/generar` (SOCIETY-88). `RecursoFakeDataSource` sigue en el repo para probar sin red, pero sus ids no son UUID y `POST /piezas` los rechaza.

09 tiene su propio `ContenidoCreadoViewModel`. Pide la pieza con `GET /piezas/{id}` cada 3 s mientras ella o alguna diapositiva está `GENERANDO` (sin WebSocket, D-19) y deja pedir hasta 3 cambios por diapositiva con `POST /piezas/{id}/diapositivas/{n}/regenerar` (D-17). Las dos rutas están pendientes en la API, así que `AppModule` enlaza `ContenidoFakeDataSource`, que genera una diapositiva cada 4 s como la simulación del panel web (SOCIETY-89).

Lo simulado está marcado con un TODO en el código. Los IDs que todavía no devuelve la API se pasan inventados (`restaurante_demo`, `pieza_demo`, `oportunidad_demo` y `campana_demo`). También falta vaciar la pila al cerrar sesión.

## 02. Empezamos

Especificación: [02. Empezamos](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/02-empezamos.md).

Carpeta: `feature/empezamos/`, dentro de `app/src/main/java/com/alanturing/society/`.

| Archivo | Función |
| --- | --- |
| `EmpezamosNavigation.kt` | El destino de la ruta `EmpezamosRoute` en el grafo de navegación. |
| `ui/EmpezamosScreen.kt` | La pantalla en Compose: `BuscadorLocales` y enlace «Añádelo a mano» arriba y, debajo, según el estado, el mensaje, la carga, el error con Reintentar o la lista de locales, con el resumen de resultados, una `LocalCard` por local y «Ver más resultados» al final. Encima, el modal M02 cuando hay un local elegido. |
| `ui/EmpezamosViewModel.kt` | Busca en `PlaceRepository`, pide las páginas siguientes con `nextPageToken` (60 resultados como máximo) y la primera foto de cada local. Desde el modal M02 da de alta el local con `RestauranteRepository`, lanza el análisis y avisa de a dónde navegar. |
| `ui/EmpezamosUiState.kt` | Los estados de la pantalla (inicial, cargando, vacío, error y con datos) y el del modal M02 (`ConfirmPlaceState`). |
| `ui/component/BuscadorLocales.kt` | El campo de búsqueda con su botón Buscar. Busca con 3 caracteres o más, hasta 100. |
| `ui/component/LocalCard.kt` | La tarjeta de un local: foto, nombre, dirección, reseñas, autor de la foto y «Google Maps», que exigen las políticas de Places, y el botón «Es mi local». |
| `ui/component/ConfirmPlaceDialog.kt` | El modal M02 «¿Es tu local?», con la casilla obligatoria «Soy propietario o gestor» y los errores del alta. |
| `data/remote/PlacesApiModels.kt` | Las respuestas de `/places/search` y `/places/photo` con la forma del contrato, y su paso al modelo. |
| `data/remote/PlaceDataSource.kt` y `PlaceRemoteDataSource.kt` | Llaman a la API y traducen la respuesta: página de locales, sesión caducada o error. |
| `data/repository/PlaceRepository.kt` y `PlaceRepositoryImpl.kt` | Lo que usa el ViewModel. Guarda en memoria las URL de las fotos ya pedidas. |
| `model/Local.kt` | El local tal como lo usa la interfaz, su foto (`PlacePhoto`) y una página de resultados (`PlacePage`). |

El alta usa `RestauranteRepository`, de `feature/arranque`, con `POST /restaurantes` y `POST /restaurantes/{id}/analisis`.

Estado: funciona contra la API de Society, la búsqueda y el alta. Como un usuario solo puede tener un local (D-13), un segundo alta con la misma cuenta devuelve el error 409.

## 02M. Alta manual

Especificación: [02M. Alta manual](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/02m-alta-manual.md).

Carpeta: `feature/altamanual/`, dentro de `app/src/main/java/com/alanturing/society/`.

| Archivo | Función |
| --- | --- |
| `AltaManualNavigation.kt` | El destino de la ruta `AltaManualRoute` en el grafo de navegación. Navega a 03 cuando el ViewModel lo pide. |
| `ui/AltaManualScreen.kt` | La pantalla en Compose: cabecera con el botón atrás, los campos con su error debajo, los chips del tipo de local, la casilla de gestor y «Guardar y analizar». |
| `ui/AltaManualViewModel.kt` | Guarda lo que se escribe, valida al pulsar «Guardar y analizar» y desde entonces con cada cambio, da de alta el local con `RestauranteRepository` y lanza el análisis. |
| `ui/AltaManualUiState.kt` | El estado de la pantalla: formulario, errores, guardando y error del alta (local ya dado de alta, dato rechazado o fallo del servidor). |
| `ui/ManualForm.kt` | El formulario y su validación, con las mismas reglas que la API (`AltaManualPeticion`), y su paso a `ManualRestaurant`, que limpia los espacios, deja la web e Instagram en null si están vacíos y quita la @ de Instagram. Es Kotlin puro, con tests en `ManualFormTest`. |

El alta usa `RestauranteRepository`, de `feature/arranque`, con `POST /restaurantes` (`origen: MANUAL`) y `POST /restaurantes/{id}/analisis`. El modelo `ManualRestaurant` y el enum `PlaceType` están en `feature/arranque/model`.

Estado: funciona contra la API de Society. Todavía sin el estilo de cristal del diseño.

## 03. Análisis

Especificación: [03. Análisis](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/03-analisis.md).

Carpeta: `feature/analisis/`, dentro de `app/src/main/java/com/alanturing/society/`.

| Archivo | Función |
| --- | --- |
| `AnalisisNavigation.kt` | El destino de la ruta `AnalisisRoute(analisisId)` en el grafo de navegación. Navega a 04, 02 o 01A cuando el ViewModel lo pide, y hace que el «atrás» del sistema abra M03. |
| `ui/AnalisisScreen.kt` | La pantalla en Compose, como en el Figma: `PantallaAlta` con la mascota del portátil y, en la hoja, el texto con el nombre del local, la tarjeta «3 de 5» con el tiempo restante, la lista de los cinco pasos con su estado a la derecha («Hecho», «Omitido», «Ahora», «Pendiente») y el aviso «No salgas de la aplicación». Si falla, «Reintentar» y «Seguir a mano». |
| `ui/AnalisisViewModel.kt` | Consulta `GET /analisis/{id}` cada 3 s en `viewModelScope` hasta que el análisis termina. Si no hay novedades, la espera crece hasta 10 s, y a los 5 minutos se rinde. Cancela con `POST /analisis/{id}/cancelar` y reintenta con `POST /restaurantes/{id}/analisis`. |
| `ui/AnalisisUiState.kt` | El estado de la pantalla: cargando, en curso (pasos, terminados y minutos restantes) o error (análisis fallido, tiempo agotado o no encontrado), y cómo van el modal y los botones. |
| `ui/component/CancelarAnalisisDialog.kt` | El modal M03 «¿Cancelar el análisis?». |
| `data/remote/AnalisisApiModels.kt` | La respuesta `Analisis` del contrato y su paso al modelo, que descarta lo que no entiende. Con tests en `AnalisisApiModelsTest`. |
| `data/remote/AnalisisDataSource.kt` y `AnalisisRemoteDataSource.kt` | Llaman a la API y traducen la respuesta: análisis, no encontrado, sesión caducada o error. |
| `data/repository/AnalisisRepository.kt` y `AnalisisRepositoryImpl.kt` | Lo que usa el ViewModel para seguir y cancelar el análisis. |
| `model/Analisis.kt` | El análisis y sus pasos tal como los usa la interfaz, con los estados del contrato. |

La pantalla solo recibe el `analisisId`. El id y el nombre del local los saca de `GET /restaurantes/mio`, con `RestauranteRepository`: el id hace falta para reintentar y para ir a 04.

Estado: funcional con la API de Society (`GET /analisis/{id}` y `POST /analisis/{id}/cancelar`). Con el alta real de 02 y 02M, el análisis se sigue desde el alta hasta 04.

## 04. Así te ve internet

Especificación: [04. Así te ve internet](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/04-asi-te-ve-internet.md).

Carpeta: `feature/asiteveinternet/`, dentro de `app/src/main/java/com/alanturing/society/`.

| Archivo | Función |
| --- | --- |
| `AsiTeVeInternetNavigation.kt` | El destino de la ruta `AsiTeVeInternetRoute(restauranteId, modoEdicion)`. Navega a 05, atrás o 01A cuando el ViewModel lo pide. |
| `ui/AsiTeVeInternetScreen.kt` | La pantalla en Compose, como en el Figma: `PantallaAlta` sin mascota y, en la hoja, cinco tarjetas blancas (Tu local, Valoración, Cómo hablas, Tus colores y letras, Dónde te encuentran) con la etiqueta de origen de cada bloque (Google, Tu web, IA o Tú) y el lápiz en las que se pueden cambiar. Abajo, fijo, «Todo correcto, seguir». |
| `ui/AsiTeVeInternetViewModel.kt` | Pide la ficha y la valoración a la vez con `async`, guarda los cambios de M04 con `PATCH /restaurantes/{id}/ficha` mandando solo lo que cambia y la `version`, y confirma con `confirmada: true`. Ante un 409 vuelve a cargar la ficha y avisa. |
| `ui/AsiTeVeInternetUiState.kt` | El estado de la pantalla: cargando, con datos o error; la valoración; el bloque abierto en M04; y cómo van el guardado y la confirmación. |
| `ui/EdicionFicha.kt` | Las reglas de M04, las mismas que comprueba la API: nombre de 2 a 80 caracteres, textos de hasta 200 y de 1 a 5 tonos sin repetir, de hasta 30 caracteres. Con tests en `EdicionFichaTest`. |
| `ui/component/EditarFichaDialog.kt` | El modal M04: los dos campos del bloque, sus errores mientras se escribe y el error de la API si no acepta el cambio. |
| `data/remote/FichaApiModels.kt` | Las respuestas `Ficha` y `ResumenGoogle` del contrato, el cuerpo `CambioFichaPeticion` y su paso al modelo, que descarta lo que no entiende. Con tests en `FichaApiModelsTest`. |
| `data/remote/FichaDataSource.kt` y `FichaRemoteDataSource.kt` | Llaman a la API y traducen la respuesta: ficha, no encontrada, conflicto, cambio no válido, sesión caducada o error. |
| `data/repository/FichaRepository.kt` y `FichaRepositoryImpl.kt` | Lo que usa el ViewModel para leer, cambiar y confirmar la ficha. |
| `model/Ficha.kt` | La ficha, sus colores, tipografías y canales, y la valoración de Google, tal como los usa la interfaz. |

Se editan dos bloques: «Tu local» (nombre y descripción) y «Cómo hablas» (tonos y frase de ejemplo). «Tus colores y letras» no lleva lápiz porque la API todavía no admite cambiarlos. «Conectar Instagram» se ve, pero desactivado hasta el sprint 7. Si el local se dio de alta a mano, la tarjeta de valoración avisa de que sin ficha de Google no hay reseñas.

Al confirmar durante el alta se va a 05 y se vacía la pila. Desde 13 · Perfil, en modo edición, se vuelve atrás. Perfil todavía pasa un `restauranteId` inventado (SOCIETY-96), así que de momento ese camino muestra el error de ficha no encontrada.

Estado: funcional con la API de Society (`GET` y `PATCH /restaurantes/{id}/ficha` y `GET /restaurantes/{id}/resumen-google`). Con el alta real, la ficha se revisa, se edita y se confirma hasta 05.

## 05. Home

Especificación: [05. Home](https://github.com/Ju4nmaFd3z/Society/blob/main/docs/diseno/pantallas/05-home.md).

Carpeta: `feature/home/`, dentro de `app/src/main/java/com/alanturing/society/`.

| Archivo | Función |
| --- | --- |
| `HomeNavigation.kt` | El destino de la ruta `HomeRoute`. Pasa el id de la oportunidad o la pieza tocada y navega a 01A cuando el ViewModel lo pide. |
| `ui/HomeScreen.kt` | La pantalla en Compose: un `Scaffold` con la barra inferior y, encima, la cabecera con el nombre, las estrellas y las reseñas, y la campana desactivada; una tarjeta por oportunidad o «Crea tu primera pieza» si no hay; «Crea algo nuevo»; «Estilos que funcionan» en una fila con las imágenes de Coil; y hasta cinco piezas recientes. Mientras carga, esqueletos; si falla, «Reintentar». |
| `ui/HomeViewModel.kt` | Pide `GET /restaurantes/mio` para saber qué local es y, con su id, lanza a la vez con `async` el resumen de Google, las oportunidades, las piezas y los estilos. Sin local u oportunidades, error; sin resumen, la cabecera va sin estrellas; sin piezas o estilos, listas vacías. Ante un 401 cierra la sesión y avisa de ir a 01A. Aparte de ese estado expone `favoritas`, los ids marcados que lee de Room, y `alternarFavorita` para el corazón de cada pieza. |
| `ui/HomeUiState.kt` | El estado de la pantalla (cargando, error o con datos) y `SalidaHome`, la salida a 01A. |
| `ui/component/TarjetaOportunidad.kt` | La tarjeta de cristal de una oportunidad: categoría, etiqueta de confianza, título, motivo y piezas sugeridas. |
| `ui/component/EtiquetaConfianza.kt` | Tres barras y la palabra (Observado, Estimado o Hipótesis), como la etiqueta del panel web (D-23). |
| `ui/component/BarraInferiorHome.kt` | Inicio, Calendario, +, Estadísticas desactivada con «Próximamente» y Perfil. |
| `ui/component/EsqueletoHome.kt` | La forma de la Home mientras carga, con bloques que laten. |
| `ui/component/IconosHome.kt` | Los iconos de la barra, la campana y el corazón de favoritas (vacío y relleno), dibujados en código porque la app no incluye `material-icons`. |
| `data/remote/HomeDataSource.kt` | Lo que la Home pide al servidor: oportunidades (con la respuesta sellada `RespuestaOportunidades`), piezas recientes y estilos. |
| `data/remote/HomeFakeDataSource.kt` | Los datos del local ficticio mientras no existan las rutas (SOCIETY-77): tres oportunidades, una por nivel de confianza y sin cifras (D-11), dos piezas y cuatro estilos con imágenes de relleno. |
| `data/repository/HomeRepository.kt` y `HomeRepositoryImpl.kt` | Lo que usa el ViewModel. Ordena las piezas de la más nueva a la más vieja y se queda con cinco. El resumen de Google lo pide con `FichaDataSource`, el mismo de 04. |
| `model/Home.kt` | Oportunidad, con su categoría y su confianza, pieza reciente y estilo, tal como los usa la interfaz. |

`Estrellas` pasó de 04 a `ui/component/Estrellas.kt`, porque la usan las dos pantallas.

Para pasar a datos reales hay que crear `HomeRemoteDataSource` con las rutas de SOCIETY-77 y cambiar el `@Binds` de `AppModule`, que tiene un TODO.

Estado: el local y la valoración salen de la API de Society; las oportunidades, las piezas y los estilos son simulados.

## Favoritas (SOCIETY-167)

No es una pantalla del diseño: la pidió el profesor de Kotlin para usar Room. Se marca una pieza con el corazón de «Tus piezas recientes» en 05 y la lista se abre desde 13 · Perfil, botón «Mis favoritas». Como solo lee Room, funciona con el móvil sin conexión.

Carpeta: `feature/favoritos/`, dentro de `app/src/main/java/com/alanturing/society/`. La base de datos y su módulo de Hilt están en `core/`.

| Archivo | Función |
| --- | --- |
| `core/AppDatabase.kt` | La base de datos de Room de toda la app, versión 1, con la tabla `pieza_favorita`. Si cambia una tabla hay que subir la versión y escribir una `Migration`. |
| `core/di/DatabaseModule.kt` | Crea la base de datos una sola vez (fichero `society.db`) y da el DAO. |
| `data/local/PiezaFavoritaEntity.kt` | La fila de la tabla: id, formato y estado como texto, miniatura, fecha en días (`toEpochDay`) y cuándo se marcó. |
| `data/local/FavoritoDao.kt` | Las consultas: todas las favoritas como `Flow`, de la última marcada a la primera; guardar con `@Upsert`; quitar por id. |
| `data/local/FavoritoLocalDataSource.kt` y `FavoritoRoom.kt` | La interfaz y su versión con Room. `FavoritoRoom` traduce entre la fila y `PiezaReciente`, y descarta las filas con un formato o un estado que la app ya no conoce. |
| `data/repository/FavoritoRepository.kt` y `FavoritoRepositoryImpl.kt` | Lo que usan la Home y la lista. Solo tiene la fuente local, porque el contrato no tiene ruta de favoritos. |
| `FavoritosNavigation.kt` | El destino de la ruta `FavoritosRoute`. |
| `ui/FavoritosScreen.kt` | La lista: miniatura, formato, estado y fecha, y el corazón para quitarla. Sin favoritas, un aviso. |
| `ui/FavoritosViewModel.kt` y `FavoritosUiState.kt` | Convierte el `Flow` de Room en el estado de la pantalla: cargando, vacía o con favoritas. No hay estado de error. |

Pruebas: `FavoritoRoomTest` (traducción entre fila y pieza, en `app/src/test`) y `FavoritoDaoTest` (consultas contra un SQLite en memoria, en `app/src/androidTest`, necesita emulador).

Estado: funciona con las piezas simuladas de la Home. Las miniaturas son URL firmadas que caducan en una hora, así que sin red solo se ven si Coil las tiene en caché. La tabla no se vacía al cerrar sesión.
