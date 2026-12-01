# MasterMartini — Aplicación móvil

Proyecto académico de Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC. Aplicación Android de contenido educativo de Master Martini, con categorías, videos, recetas y consultas de usuarios. La versión de la Evaluación Parcial 3 integra una aplicación Kotlin con cinco microservicios Spring Boot y una base de datos MySQL ejecutados mediante Docker Compose.

## Integrantes — Grupo 9

- Agustín Pérez
- Eduardo Caro
- Andrés Sagredo

## Funcionalidades

- Interfaz adaptable con Jetpack Compose y Material 3, con diseños Compact, Medium y Expanded.
- Inicio de sesión y registro mediante el servicio de autenticación. La aplicación distingue los roles Usuario, Chef y Administrador.
- Navegación entre inicio, categorías, videos, inspiración, perfil y pantallas disponibles según el rol.
- Consulta de categorías y videos desde los microservicios; apertura de videos y recetas PDF cuando están disponibles.
- Formularios de acceso, perfil, contacto y videos con validaciones y mensajes de error. El formulario de contacto conserva un borrador local y envía la consulta al backend; no envía correos electrónicos.
- Creación y edición de videos para Chef y Administrador; la interfaz reserva la eliminación al Administrador.
- Favoritos, foto de perfil, sesión y recetas de chef con persistencia local. El nombre y teléfono del perfil también pueden sincronizarse con el servicio de usuarios.
- Sección Inspiración: listado y detalle de postres obtenidos desde la API externa TheMealDB.

## Tecnologías y arquitectura

| Componente | Tecnología |
| --- | --- |
| Android | Kotlin, Jetpack Compose, Material 3 |
| Navegación y estado | Navigation Compose, ViewModel, StateFlow, corrutinas |
| Comunicación HTTP | Retrofit, Gson, OkHttp |
| Almacenamiento local | DataStore Preferences, SharedPreferences y archivos internos |
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA, Maven |
| Autenticación | JWT y contraseñas codificadas en el backend |
| Base de datos | MySQL 8.4, cinco bases lógicas y volumen persistente |
| Contenedores | Docker y Docker Compose |
| Pruebas | JUnit, kotlinx-coroutines-test, Spring Boot Test, MockMvc, H2 |

La interfaz Compose observa estados publicados por los ViewModels. Los repositorios coordinan los datos locales o remotos, y Retrofit realiza las solicitudes HTTP. Los microservicios separan responsabilidades y utilizan sus propias bases de datos dentro de una instancia MySQL. El interceptor de autorización incorpora el token JWT en las solicitudes al backend propio. La API externa dispone de un cliente Retrofit independiente.

```mermaid
flowchart LR
    UI[Compose / Material 3] --> VM[ViewModels / StateFlow]
    VM --> R[Repositorios]
    R --> L[DataStore / SharedPreferences]
    R --> HTTP[Retrofit / JWT]
    R --> EXT[TheMealDB HTTPS]
    HTTP --> C[Catálogo 8081]
    HTTP --> V[Videos 8082]
    HTTP --> A[Auth 8083]
    HTTP --> U[Usuarios 8084]
    HTTP --> F[Formulario 8085]
    C --> DB[(MySQL)]
    V --> DB
    A --> DB
    U --> DB
    F --> DB
    A --> U
```

## Estructura del proyecto

```text
app/src/main/java/cl/duoc/mastermartiniapp/
  data/local/     Persistencia y sesión remota
  model/          Modelos de datos y roles
  navigation/     Rutas y navegación
  network/        Clientes Retrofit, endpoints, DTO e interceptor JWT
  repository/     Acceso a datos locales y remotos
  ui/             Pantallas, componentes y tema visual
  viewmodel/      Estados, lógica y validaciones
app/src/test/     Pruebas unitarias Android
backend/
  auth/           Autenticación y credenciales
  catalogo/       Categorías
  videos/         Videos y documentos PDF
  usuarios/       Perfiles de usuarios
  formulario/     Consultas de contacto
  docker/init.sql Inicialización de bases de datos
  docker-compose.yml
```

## Microservicios

Todos los servicios escuchan en el puerto 8080 dentro de sus contenedores. Docker Compose publica los siguientes puertos en el computador anfitrión:

| Servicio | Puerto | Operaciones principales |
| --- | --- | --- |
| Catálogo | 8081 | `GET /api/categorias` |
| Videos | 8082 | `GET /api/videos`, `POST /api/videos`, `PUT /api/videos/{id}`, `DELETE /api/videos/{id}` |
| Auth | 8083 | `POST /api/auth/login`, `POST /api/auth/registro`, `GET /api/auth/verificar` |
| Usuarios | 8084 | `GET /api/usuarios/me`, `PUT /api/usuarios/me` |
| Formulario | 8085 | `POST /api/formulario`, consulta y gestión de solicitudes por administrador en el backend |
| MySQL | 3306 | Persistencia de los cinco servicios |

Cada microservicio tiene un endpoint `GET /salud`. Las operaciones protegidas requieren un token válido y los permisos definidos por Spring Security.

## Requisitos para ejecutar

- Android Studio con el SDK 37 requerido por la configuración del proyecto; la aplicación declara Android API 24 como mínimo.
- Emulador Android compatible (por ejemplo, Pixel 6 con API 36).
- Docker Desktop en ejecución, con Docker Compose disponible.
- Internet para descargar dependencias, imágenes Docker y consultar TheMealDB, YouTube y otros recursos remotos.
- JDK 21 si se ejecutan las pruebas Maven fuera de Docker. Los Dockerfile ya incluyen Java 21.

## Ejecución en Windows

### 1. Obtener el proyecto

```powershell
git clone --branch Andres https://github.com/AndresSagredo777/ProyectoSemestralAPPMoviles.git
cd ProyectoSemestralAPPMoviles
```

Si ya existe una copia en la rama `Andres`, actualizarla con `git pull origin Andres` después de comprobar que no haya cambios de código pendientes.

### 2. Iniciar el backend

Desde la raíz del proyecto, con Docker Desktop abierto:

```powershell
docker compose -f backend/docker-compose.yml up -d --build
docker compose -f backend/docker-compose.yml ps
```

Esperar a que los servicios terminen de iniciar. Comprobar su estado desde PowerShell:

```powershell
8081..8085 | ForEach-Object { Invoke-RestMethod "http://localhost:$_/salud" }
```

También se puede consultar `http://localhost:8081/api/categorias` y `http://localhost:8082/api/videos` desde el navegador.

Para detener el backend sin borrar la base de datos:

```powershell
docker compose -f backend/docker-compose.yml stop
```

El volumen `datos-mysql` conserva los datos. No utilizar `down -v` si se quiere conservar la información.

### 3. Ejecutar Android

Abrir la raíz del repositorio en Android Studio, sincronizar Gradle, seleccionar el emulador y ejecutar el módulo `app` para desarrollo. La configuración de servicios se encuentra en `network/ConfiguracionApi.kt` y utiliza `10.0.2.2` para comunicarse con el computador anfitrión.

La APK de esta entrega está configurada para un emulador con el backend ejecutándose en el mismo computador. Para usar un dispositivo físico se requiere adaptar el host a una dirección accesible y volver a compilar y firmar la aplicación.

### 4. API externa

La pantalla Inspiración utiliza TheMealDB mediante HTTPS:

- `https://www.themealdb.com/api/json/v1/1/filter.php?c=Dessert`: listado de postres.
- `https://www.themealdb.com/api/json/v1/1/lookup.php?i={id}`: detalle, ingredientes e instrucciones.

La integración se encuentra en `ApiExternaService.kt`, `PostresExternosRepository.kt` e `InspiracionViewModel.kt`.

## Pruebas

Android incluye 44 métodos de prueba anotados con `@Test` (43 específicos del proyecto y uno de ejemplo): validación de acceso, roles, perfil, videos, conversión del detalle de postres y lógica de VideosViewModel con repositorio de prueba.

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Informe HTML: `app/build/reports/tests/testDebugUnitTest/index.html`.

El backend incluye 37 pruebas declaradas entre sus cinco servicios. Cubren autenticación, autorización, perfiles, categorías, publicación de videos y consultas. Las pruebas utilizan H2 en memoria para aislarlas de MySQL de desarrollo. Ejecutar en cada carpeta del microservicio:

```powershell
.\mvnw.cmd test
```

Los resultados Maven se encuentran en `target/surefire-reports` dentro de cada servicio. La compilación de los contenedores omite las pruebas, por lo que deben ejecutarse por separado para verificar los resultados.

## APK firmada — Evaluación Parcial 3

Versión de Android: `1.0` (versionCode 1). Identificador: `cl.duoc.mastermartiniapp`.

El archivo `app-release.apk` corresponde a la variante `release` generada desde Android Studio con una clave privada propia.

1. Seleccionar **Build > Generate Signed App Bundle or APK**.
2. Elegir **APK**, seleccionar o crear un KeyStore privado y completar sus credenciales.
3. Seleccionar la variante **release** y generar el archivo.
4. Localizar la APK en `app/release/` y conservar una copia.

La distribución de la APK se realiza mediante [GitHub Releases](https://github.com/AndresSagredo777/ProyectoSemestralAPPMoviles/releases). Para probarla, iniciar el backend en el computador, abrir el emulador y arrastrar la APK sobre él. Si existe una instalación debug con otra firma, se requiere otro emulador o desinstalar esa versión (lo que elimina sus datos locales).

La clave `.jks` y sus contraseñas no forman parte del repositorio ni de la entrega pública.

## Alcance y consideraciones

- Proyecto académico para ejecución local; los puertos, credenciales de demostración y configuración HTTP de Docker no están destinados a un entorno de producción.
- Los favoritos, la imagen del perfil y las recetas publicadas desde la sección Chef permanecen en el dispositivo. El perfil de nombre y teléfono dispone de sincronización con el backend.
- La pantalla de administración de cuentas conserva operaciones locales sobre DataStore. El backend posee operaciones de gestión de credenciales, pero esa pantalla todavía no está conectada a ellas.
- La interfaz reserva la eliminación de videos al Administrador; actualmente la configuración de seguridad del servicio de videos también permite esa operación al Chef.
- Los datos externos de Inspiración dependen de la disponibilidad de TheMealDB. La APK no incluye el backend ni la base de datos.
