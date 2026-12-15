# Master Martini · Aplicación móvil de contenidos técnicos

![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?logo=jetpackcompose&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)

Prototipo (MVP) para **Master Martini Chile SPA** que entrega recetas, videos técnicos y cursos de pastelería a clientes y prospectos, y recoge su perfil e intereses para recomendar contenido. La aplicación funciona sin conexión mediante almacenamiento local y se sincroniza con un backend de cinco microservicios Spring Boot.

Proyecto semestral de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles**, Duoc UC sede Antonio Varas.

> Todos los datos utilizados en el proyecto son ficticios.
README hecho con ClaudeAI 
---

## Tabla de contenidos

1. [Equipo](#equipo)
2. [Funcionalidades](#funcionalidades)
3. [Cumplimiento de requisitos](#cumplimiento-de-requisitos)
4. [Stack tecnológico](#stack-tecnológico)
5. [Arquitectura](#arquitectura)
6. [Backend](#backend)
7. [Instalación y ejecución](#instalación-y-ejecución)
8. [Configuración](#configuración)
9. [Pruebas](#pruebas)
10. [Distribución (APK)](#distribución-apk)
11. [Gestión del proyecto](#gestión-del-proyecto)

---

## Equipo

| Integrante | Responsabilidad |
|---|---|
| Angel Cubillos | Desarrollo de la aplicación móvil y del backend |
| Francisca Rojas | Desarrollo de la aplicación móvil y del backend |

**Docente:** Diego Patricio Cares González

---

## Funcionalidades

| Módulo | Descripción |
|---|---|
| Autenticación | Registro e inicio de sesión con correo y contraseña (hash SHA-256 con sal), cierre de sesión y protección de rutas: sin sesión solo se accede a login y registro. |
| Inicio | Saludo personalizado, accesos a Recetas, Videos y Cursos, estado de conexión con el servidor y tres sugerencias según los intereses del usuario. |
| Explorar | Búsqueda por texto y filtros por tipo de contenido. |
| Detalle | Receta (ingredientes marcables, pasos, compartir), curso (lecciones desplegables e inscripción) y video (reproductor integrado). |
| Postres del mundo | Consumo de la API pública TheMealDB. |
| Favoritos | Persistentes y asociados a cada usuario. |
| Contacto | Formulario validado con historial de consultas almacenado localmente. |
| Perfil | Foto desde cámara o galería, ubicación del negocio, datos comerciales, intereses y opciones de accesibilidad. |
| Administración | Alta, edición y baja de recetas, videos y cursos. Recetas y cursos se sincronizan con los microservicios; sin conexión quedan pendientes en el dispositivo y se envían en la siguiente sincronización. |

---

## Cumplimiento de requisitos

| Requisito | Implementación |
|---|---|
| Diseño visual con Material 3 | Jetpack Compose y Material 3 con tema propio (paleta, tipografía y formas). |
| Formularios validados | Login, registro, contacto, perfil y administración, con mensajes de error por campo. |
| Navegación funcional | Navigation Compose con barra inferior y guardias de sesión y de rol administrador. |
| Gestión de estado | ViewModels con `StateFlow` y modelos de estado de UI. |
| Almacenamiento local | Room para contenido, favoritos y consultas; SharedPreferences para la sesión. |
| Recursos nativos | Cámara, galería, geolocalización y compartir. |
| Animaciones | `AnimatedContent`, `AnimatedVisibility` y `animate*AsState`. |

---

## Stack tecnológico

| Capa | Tecnologías |
|---|---|
| Aplicación móvil | Kotlin 2.0.21, Jetpack Compose, Material 3, Navigation Compose, ViewModel, Room 2.6, Retrofit 2.11 + Gson, Coroutines |
| Backend | Java 17, Spring Boot 3.3.5 (Web, Data JPA, Validation), H2, JWT (jjwt 0.12), springdoc-openapi (Swagger) |
| Pruebas | JUnit 5, Kotest, MockK, Coroutines Test, Spring Boot Test, MockMvc |
| Herramientas | Android Studio, Gradle 8, Maven, Git, Trello |

---

## Arquitectura

La aplicación sigue el patrón **MVVM** con una capa de repositorios que abstrae el origen de los datos.

```mermaid
flowchart LR
    UI["UI (Compose)"] --> VM["ViewModel"]
    VM --> REPO["Repository"]
    REPO --> LOCAL[("Room / SharedPreferences")]
    REPO -->|Retrofit| MS["Microservicios Spring Boot"]
    REPO -->|Retrofit| MEAL["TheMealDB"]
```

```text
app/src/main/java/com/example/proyectomastermartini/
├── data/            Room (entidades, DAOs, base de datos), sesión, DTOs y clientes Retrofit
├── model/           Modelos y estados de UI (admin, auth, contact, content, profile, servidor)
├── repository/      Repositorios de TheMealDB y de los microservicios
├── viewmodel/       Lógica de presentación y estado
├── ui/
│   ├── components/  Componentes reutilizables
│   ├── navigation/  Rutas y grafo de navegación con guardias
│   ├── screens/     Pantallas por módulo
│   └── theme/       Tema Material 3
├── util/            Validadores, hash de contraseñas, almacenamiento de fotos, ubicación
├── MasterMartiniApp.kt
└── MainActivity.kt
```

---

## Backend

Cinco microservicios independientes, cada uno con su propia base de datos H2 en archivo. Todas las respuestas de error comparten el mismo formato:

```json
{ "status": 400, "mensaje": "Revisa los datos enviados.", "errores": { "titulo": "El título es obligatorio." } }
```

| Servicio | Puerto | Responsabilidad |
|---|:---:|---|
| `recetas-service` | 8081 | Gestión de recetas |
| `cursos-service` | 8082 | Gestión de cursos e inscripciones con control de cupos |
| `auth-service` | 8083 | Registro, inicio de sesión y emisión de tokens JWT (roles `USER` y `ADMIN`) |
| `categorias-service` | 8084 | Categorías de contenido; las escrituras requieren rol `ADMIN` |
| `productos-service` | 8085 | Catálogo de productos; valida la categoría consultando a `categorias-service` |

### Documentación de la API (Swagger)

Cada servicio expone su documentación interactiva con springdoc-openapi. Con el servicio en ejecución:

| Servicio | Swagger UI | Especificación OpenAPI |
|---|---|---|
| recetas | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| cursos | http://localhost:8082/swagger-ui.html | http://localhost:8082/v3/api-docs |
| auth | http://localhost:8083/swagger-ui.html | http://localhost:8083/v3/api-docs |
| categorías | http://localhost:8084/swagger-ui.html | http://localhost:8084/v3/api-docs |
| productos | http://localhost:8085/swagger-ui.html | http://localhost:8085/v3/api-docs |

Para probar operaciones protegidas, obtener un token con `POST /api/auth/login` y registrarlo con el botón **Authorize**.

### Endpoints

| Servicio | Método | Ruta |
|---|---|---|
| recetas | `GET` `POST` | `/api/recetas` |
| recetas | `GET` `PUT` `DELETE` | `/api/recetas/{id}` |
| cursos | `GET` `POST` | `/api/cursos` |
| cursos | `GET` `PUT` `DELETE` | `/api/cursos/{id}` |
| cursos | `POST` | `/api/cursos/{id}/inscripciones` |
| auth | `POST` | `/api/auth/registro`, `/api/auth/login` |
| auth | `GET` | `/api/auth/me` |
| categorías | `GET` `POST` | `/api/categorias` (filtro opcional `?tipo=`) |
| categorías | `GET` `PUT` `DELETE` | `/api/categorias/{id}` |
| productos | `GET` `POST` | `/api/productos` (filtros opcionales `?categoriaId=` y `?q=`) |
| productos | `GET` `PUT` `DELETE` | `/api/productos/{id}` |

### Códigos de respuesta

| Código | Significado |
|---|---|
| `200` / `201` / `204` | Operación exitosa |
| `400` | Error de validación |
| `401` | Sesión ausente o token inválido |
| `403` | El usuario no tiene rol administrador |
| `404` | Recurso inexistente |
| `409` | Conflicto de negocio (correo duplicado, curso sin cupos) |
| `503` | Servicio dependiente no disponible |

---

## Instalación y ejecución

### Requisitos previos

- Android Studio (versión estable) con Android SDK 36
- JDK 17 o superior
- Maven 3.9+ o IntelliJ IDEA
- Emulador o dispositivo con Android 7.0 (API 24) o superior

### 1. Clonar el repositorio

```bash
git clone https://github.com/AngelCubillos-dev/Proyecto-Semestral-Moviles.git
cd Proyecto-Semestral-Moviles
```

### 2. Iniciar los microservicios

Ejecutar cada servicio en una terminal independiente. `categorias-service` debe iniciarse antes que `productos-service`.

```bash
cd backend/recetas-service && mvn spring-boot:run
cd backend/cursos-service && mvn spring-boot:run
cd backend/auth-service && mvn spring-boot:run
cd backend/categorias-service && mvn spring-boot:run
cd backend/productos-service && mvn spring-boot:run
```

Verificación: `http://localhost:8081/api/recetas` debe responder con un arreglo JSON.

### 3. Ejecutar la aplicación

1. Abrir el proyecto en Android Studio y esperar la sincronización de Gradle.
2. Seleccionar un emulador y ejecutar el módulo `app`.
3. En la pantalla de inicio se mostrará el estado de conexión con el servidor.

---

## Configuración

| Parámetro | Ubicación | Valor por defecto | Descripción |
|---|---|---|---|
| `BACKEND_HOST` | `gradle.properties` | `10.0.2.2` | Host de los microservicios. `10.0.2.2` corresponde al equipo anfitrión visto desde el emulador. |
| Dominios HTTP permitidos | `app/src/main/res/xml/network_security_config.xml` | `10.0.2.2`, `localhost` | Hosts autorizados para tráfico sin cifrar. |
| `jwt.secret` | `application.properties` de auth, categorías y productos | Clave de desarrollo | Debe ser la misma en los tres servicios. En producción se define mediante la variable de entorno `JWT_SECRET`. |
| `auth.admin-emails` | `auth-service/application.properties` | Correos del equipo | Correos que reciben el rol `ADMIN` al registrarse. |

**Dispositivo físico:** reemplazar `BACKEND_HOST` por la IP local del equipo que ejecuta los servicios (misma red Wi-Fi) y agregarla a `network_security_config.xml`.

**Emulador:** la cámara se configura en *Extended controls → Camera* y la ubicación en *Extended controls → Location*.

---

## Pruebas

| Proyecto | Alcance | Comando |
|---|---|---|
| Aplicación móvil | Validadores, ViewModels, repositorios (con mocks) y roles | `./gradlew testDebugUnitTest` |
| Microservicios | Controladores con MockMvc: rutas, códigos HTTP y validaciones | `mvn test` en cada servicio |

---

## Distribución (APK)

La APK firmada de cada versión se publica en la sección [Releases](https://github.com/AngelCubillos-dev/Proyecto-Semestral-Moviles/releases).

Para generarla localmente: *Build → Generate Signed App Bundle / APK → APK*. El archivo resultante queda en `app/release/`.

---

## Gestión del proyecto

- [Tablero Trello · Proyecto semestral](https://trello.com/b/vCyRHQsc/proyecto-semestral-moviles-master-martini)
- [Tablero Trello · Evaluación Final Transversal](https://trello.com/b/duvCOPmA/master-martini-eft-desarrollo-de-aplicaciones-m%C3%B3viles)
- https://drive.google.com/drive/u/0/folders/1g7QfInDIjm01OUHiraiST3c17li9D2ZE
