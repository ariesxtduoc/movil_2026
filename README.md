# ACIS Operaciones

App Android hecha en **Kotlin** y **Jetpack Compose** bajo **MVVM** para gestionar órdenes de trabajo en terreno. Conecta con **Supabase** para manejar cuentas, perfiles en base de datos y almacenamiento.

---

## ¿Qué hace la app?

* **Login, registro y recuperación de clave:** permite crear cuenta, iniciar sesión, restablecer contraseña y cerrar sesión limpiando los datos locales (`SessionManager`).
* **Vistas según rol:** según el rol que tenga el usuario en base de datos, la app lo manda a la pantalla que le corresponde (`ClienteScreen` o `TecnicoScreen`).
* **Órdenes de trabajo:** permite ver órdenes, filtrar (por ejemplo, pendientes de firma en cliente), crear nuevas OTs (`NuevaOTScreen`) y revisar el detalle (`DetalleOTScreen`).
* **Conexión remota y extras:** usa **Retrofit + OkHttp** para hablar con Supabase y sumar funciones extra como consulta de clima y apoyo de ubicación/dispositivo.

---

## Cómo está organizado el código

La idea fue separar bien la interfaz, la lógica y los datos usando **MVVM**:

* `data/local`: manejo de sesión (`SessionManager`) y datos guardados en el teléfono.
* `data/remote`: configuración de Supabase, cliente Retrofit, endpoints e interceptores.
* `data/repository`: repositorios como `AuthRepository` que coordinan la lógica con la API.
* `model`: clases como `Perfil`, `RolUsuario`, `UsuarioSistema` y modelos de órdenes/auth.
* `navigation`: `AppNavigation` y las rutas entre pantallas.
* `ui/screens`: pantallas principales (`LoginScreen`, `ClienteScreen`, `TecnicoScreen`, `NuevaOTScreen`, `DetalleOTScreen`).
* `viewmodel`: viewModels (`AuthViewModel`, `OrdenTrabajoViewModel`) con el estado de la UI.

---

## Tecnologías usadas

* **Kotlin** + **Jetpack Compose** (Material 3)
* **MVVM** con `StateFlow` y Navigation Compose
* **Retrofit 2**, **OkHttp** y **Gson**
* **Supabase** (Auth, tabla `perfiles` y Storage)

---

## Cómo abrirlo y probarlo

1. Abre el proyecto en **Android Studio** y deja que Gradle termine de sincronizar.
2. Revisa en `SupabaseConfig.kt` y `RetrofitClient.kt` que estén bien configurados la URL, la API key y el bucket de almacenamiento.
3. Asegúrate de tener creada la tabla `public.perfiles` en Supabase con sus políticas RLS activas.
4. Ejecuta en un emulador o teléfono Android con el botón **Run** (o genera el APK desde **Build → Generate Signed App Bundle / APK**).

---

Proyecto hecho para evaluación en la universidad.