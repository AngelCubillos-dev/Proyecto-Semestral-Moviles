# Master Martini · App móvil de contenidos técnicos

## Integrantes
- Angel Cubillos
- Francisca Rojas

Docente: DIEGO PATRICIO CARES GONZALEZ · Asignatura: DSY1105 Desarrollo de Aplicaciones Móviles · Duoc Antonio Varas

##TRELLO

https://trello.com/b/vCyRHQsc/proyecto-semestral-moviles-master-martini

https://trello.com/b/duvCOPmA/master-martini-eft-desarrollo-de-aplicaciones-m%C3%B3viles

## Descripción
Prototipo (MVP) para Master Martini Chile SPA que entrega recetas, videos técnicos y cursos a clientes y prospectos, y recoge su perfil e intereses. Usa solo datos ficticios.

## Funcionalidades

- Ingreso simple (correo + contraseña) y registro de 3 datos (contraseña con hash SHA-256 + sal) y cierre de sesión.
- Guardia de rutas: sin sesión solo se accede a login/registro.
- Inicio simplificado: saludo, tres accesos grandes (Recetas, Videos, Cursos) y 3 sugerencias según los intereses del usuario.
- Explorar con búsqueda y filtros (Recetas / Videos / Cursos).
- Detalle de receta (ingredientes marcables, pasos, compartir), de curso (lecciones desplegables) y de video (reproductor).
- Favoritos persistentes por usuario.
- Formulario de contacto con historial de consultas guardado localmente.
- Perfil: foto (cámara/galería), ubicación del negocio, datos del negocio, intereses y accesibilidad.
- **Modo administrador**: con una clave se pueden añadir recetas, videos y cursos al catálogo y eliminarlos. Lo añadido se guarda en Room y aparece en Inicio, Explorar, Favoritos y su detalle.

## Arquitectura

```text
app/src/main/java/com/example/proyectomastermartini/
├── data/             # Room (Entities, Daos, AppDatabase), repositorios y SessionManager
├── model/            # Solo data class / modelos, sin lógica de pantalla
│   ├── admin/        # AdminFormState (formulario admin) y UserRole (rol según correo)
│   ├── auth/         # LoginUiState y RegisterUiState
│   ├── contact/      # ContactUiState
│   ├── content/      # ContentItem, Ingredient y ContentCatalog (contenido ficticio)
│   └── profile/      # ProfileUiState
├── viewmodel/        # Lógica y estado: App, Auth, Profile, Content, Contact y Admin
├── ui/
│   ├── components/   # Campos, botones, tarjetas, reproductor, diálogos
│   ├── navigation/   # Routes y AppNavigation (guardia de sesión y de admin)
│   ├── screens/      # auth, home, explore, favorites, detail, contact, profile, admin
│   └── theme/        # Colores, tipografía y formas
├── util/             # Validators, AdminContentValidator, PasswordHasher (SHA-256),
│                     # AdminAccess, PhotoStorage, LocationHelper
├── MasterMartiniApp.kt   # Contenedor de dependencias
└── MainActivity.kt
```

Flujo: **UI (Compose) → ViewModel (estado + validación) → Repository → Room / SharedPreferences**.

## Requisitos y ejecución

- Android Studio (versión estable más reciente), JDK 17 o superior, Android SDK 36.
- Dispositivo o emulador con Android 8.0 (API 26) o superior.

1. Abre tu terminal (Git Bash, CMD, PowerShell o la terminal de Android Studio) y Clona el repositorio: `git clone <https://github.com/AngelCubillos-dev/Proyecto-Semestral-Moviles.git>`
2. Abre la carpeta en Android Studio y espera la sincronización de Gradle.
3. Selecciona un emulador o dispositivo y ejecuta el módulo `app`.

Para probar la **cámara** en el emulador: *Extended controls → Camera*. Para la **ubicación**: *Extended controls → Location → Set location*.
