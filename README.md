# Directorio de Empleados con Firebase

Aplicación Android nativa desarrollada en **Java** con **Android Studio** para el examen
*Directorio de empleados con Firebase*. Permite iniciar sesión con correo y contraseña,
administrar un directorio de empleados (crear, listar, editar y eliminar) y consultar las
ubicaciones guardadas en **Google Maps**.

> **Alumno:** _(escribe tu nombre)_
> **Cuenta:** _(escribe tu número de cuenta)_
>
> **Repositorio:** <https://github.com/brayanTorre/examen201820030041>

---

## Contenido

1. [Funcionalidades](#funcionalidades)
2. [Requisitos](#requisitos)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Configurar Firebase](#configurar-firebase)
5. [Configurar Google Maps](#configurar-google-maps)
6. [Ejecutar la aplicación](#ejecutar-la-aplicación)
7. [Datos de prueba](#datos-de-prueba)
8. [Reglas de seguridad](#reglas-de-seguridad)
9. [Evidencias (capturas)](#evidencias-capturas)
10. [Empaquetado para Canvas](#empaquetado-para-canvas)
11. [Solución de problemas](#solución-de-problemas)
12. [Checklist de evaluación](#checklist-de-evaluación)

---

## Funcionalidades

| Requisito | Implementación |
|---|---|
| Inicio de sesión con correo y contraseña | `LoginActivity` + Firebase Authentication (`signInWithEmailAndPassword`). |
| Mensaje cuando el acceso falla | Mapeo de errores de Firebase a mensajes claros (`error_credenciales`, `error_usuario_no_existe`, etc.). |
| Cerrar sesión | Menú del listado → **Cerrar sesión** (`signOut`) y regreso al login. |
| CRUD de empleados | `MainActivity` (listar/eliminar) y `EmpleadoFormActivity` (crear/editar) sobre `empleados/` de Realtime Database. |
| Identificador único | Clave generada con `push().getKey()` y guardada también dentro del campo `id`. |
| Persistencia | Los datos viven en Firebase; se conservan al cerrar y abrir la app. |
| Validación | `Validador.java` valida nombre, cargo, latitud y longitud antes de guardar, con mensajes de error. |
| Reglas de seguridad | `firebase/database.rules.json`: lectura/escritura solo para usuarios autenticados. |
| Google Maps | `MapaActivity` muestra un marcador por empleado y, al tocarlo, el nombre y el cargo. |
| Datos ficticios | 3 empleados de prueba (`firebase/empleados_demo.json` y menú **Cargar datos de prueba**). |

---

## Requisitos

- **Android Studio** (versión reciente; el proyecto usa AGP 8.5.2 / Gradle 8.7).
- **JDK 17 o 21**. Si Android Studio usa Java 25, cambia el *Gradle JDK* a 17 o 21
  (ver solución de problemas).
- **Android SDK 34** instalado.
- Un **proyecto de Firebase** con Authentication y Realtime Database.
- Una **clave de Google Maps** con *Maps SDK for Android* habilitado.
- Emulador o dispositivo Android **API 24 o superior**.

Versiones principales del proyecto:

| Componente | Versión |
|---|---|
| `compileSdk` / `targetSdk` | 34 |
| `minSdk` | 24 |
| Firebase BOM | 33.7.0 |
| Google Play Services Maps | 19.0.0 |
| Material Components | 1.12.0 |

---

## Estructura del proyecto

```text
ExamenNumeroCuenta3rp/
├── app/
│   ├── google-services.json.example        # Ejemplo; el real NO se sube
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/directorioempleados/
│       │   ├── LoginActivity.java          # Autenticación
│       │   ├── MainActivity.java           # Listado, eliminar, datos de prueba
│       │   ├── EmpleadoFormActivity.java   # Crear/editar/eliminar
│       │   ├── MapaActivity.java           # Google Maps
│       │   ├── adapter/EmpleadoAdapter.java
│       │   ├── model/Empleado.java
│       │   └── util/Validador.java
│       └── res/
│           ├── layout/                     # Pantallas y tarjeta de empleado
│           ├── menu/menu_main.xml
│           ├── values/strings.xml
│           └── values/google_maps_api.xml  # Placeholder de la clave
├── firebase/
│   ├── database.rules.json                 # Reglas para Realtime Database
│   └── empleados_demo.json                 # 3 empleados de prueba
├── evidencias/                             # Evidencias (ver LEEME.md)
├── scripts/empaquetar.ps1                  # Genera el ZIP de entrega
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
└── README.md
```

---

## Configurar Firebase

### 1. Crear el proyecto

1. Entra a <https://console.firebase.google.com/> e inicia sesión con tu cuenta.
2. Pulsa **Agregar proyecto**, escribe un nombre (por ejemplo `directorio-empleados`) y crea el proyecto.

### 2. Registrar la app Android

1. En la página del proyecto pulsa el icono de **Android**.
2. Usa exactamente este nombre de paquete:

   ```text
   com.example.directorioempleados
   ```

3. (Opcional) Agrega el **SHA-1** de tu firma de depuración. No es obligatorio para
   correo/contraseña, pero sí para restringir la clave de Google Maps por aplicación.
4. Descarga **`google-services.json`** y colócalo en:

   ```text
   app/google-services.json
   ```

   > El archivo real está en `.gitignore` y **no debe subirse** al repositorio.
   > En el repo solo se incluye `app/google-services.json.example`.

### 3. Activar Authentication

1. En el menú lateral: **Build → Authentication → Comenzar**.
2. Pestaña **Sign-in method** → habilita **Correo electrónico/Email**.
3. Pestaña **Users** → **Agregar usuario** y crea una cuenta de prueba, por ejemplo:

   ```text
   Correo: demo@directorio.com
   Contraseña: Demo1234
   ```

   > Usa cuentas ficticias. No publiques contraseñas reales.

### 4. Crear Realtime Database

1. **Build → Realtime Database → Crear base de datos**.
2. Elige una ubicación y comienza en **modo bloqueado**. Las reglas de la app se
   publican en el paso siguiente (no dejes la base en modo de prueba).
3. Abre la pestaña **Reglas**, pega el contenido de
   [`firebase/database.rules.json`](firebase/database.rules.json) y pulsa **Publicar**.
4. La URL de la base de datos queda dentro de `google-services.json`. Si necesitas
   consultarla, tiene la forma:

   ```text
   https://<tu-proyecto>-default-rtdb.firebaseio.com/
   ```

### 5. Cargar los datos de prueba (opcional)

Puedes hacerlo de dos formas:

- **Desde la app:** inicia sesión → menú ⋮ → **Cargar datos de prueba**.
- **Desde la consola:** Realtime Database → menú ⋮ → **Importar JSON** → selecciona
  [`firebase/empleados_demo.json`](firebase/empleados_demo.json).

---

## Configurar Google Maps

1. Abre <https://console.cloud.google.com/> y selecciona el **mismo proyecto** de Firebase.
2. Ve a **APIs y servicios → Biblioteca**, busca **Maps SDK for Android** y pulsa **Habilitar**.
3. Ve a **APIs y servicios → Credenciales → Crear credenciales → Clave de API**.
4. Restringe la clave (recomendado):
   - **Restricciones de aplicación:** Aplicaciones Android → paquete
     `com.example.directorioempleados` + huella **SHA-1** de depuración.
   - **Restricciones de API:** selecciona solo **Maps SDK for Android**.
5. Copia la clave en [`app/src/main/res/values/google_maps_api.xml`](app/src/main/res/values/google_maps_api.xml):

   ```xml
   <string name="google_maps_api_key">TU_CLAVE_REAL_AQUI</string>
   ```

6. Para obtener el SHA-1 de depuración:

   **Windows (PowerShell):**

   ```powershell
   keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```

   **macOS / Linux:**

   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```

> Si el mapa aparece en gris o vacío, revisa que la clave sea correcta, que
> **Maps SDK for Android** esté habilitado y que la facturación esté activa en el proyecto
> de Google Cloud. Google Maps suele requerir una cuenta de facturación.

> **No subas tu clave real.** Antes de hacer commit, deja el placeholder
> `TU_CLAVE_DE_GOOGLE_MAPS_AQUI` en `google_maps_api.xml`.

---

## Ejecutar la aplicación

1. Abre la carpeta del proyecto en **Android Studio**.
2. Coloca `app/google-services.json` y configura tu clave de Maps.
3. Espera la sincronización de Gradle (**File → Sync Project with Gradle Files**).
4. Conecta un emulador o dispositivo con **API 24+** y pulsa **Run ▶**.
5. Inicia sesión con la cuenta de prueba creada en Firebase.
6. En el listado:
   - **+** agrega un empleado.
   - Toca una tarjeta o el lápiz para editar.
   - Usa el bote de basura para eliminar (con confirmación).
   - Menú ⋮ → **Cargar datos de prueba** / **Ver mapa** / **Cerrar sesión**.

También puedes compilar desde la terminal:

```bash
./gradlew assembleDebug
```

En Windows:

```powershell
.\gradlew.bat assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

---

## Datos de prueba

| id | Nombre | Cargo | Latitud | Longitud |
|---|---|---|---|---|
| `demo_ana` | Ana Lucía Gómez | Gerente de Operaciones | 19.432608 | -99.133209 |
| `demo_carlos` | Carlos Ramírez | Desarrollador Android | 19.411416 | -99.170450 |
| `demo_maria` | María Fernanda Torres | Analista de Datos | 19.450870 | -99.183620 |

Las tres coordenadas están en la Ciudad de México. Al abrir el mapa se muestran tres
marcadores; al tocar uno se despliega una ventana con el **nombre** y el **cargo**.

---

## Reglas de seguridad

Archivo: [`firebase/database.rules.json`](firebase/database.rules.json)

```json
{
  "rules": {
    ".read": false,
    ".write": false,
    "empleados": {
      ".read": "auth != null",
      ".indexOn": "nombre",
      "$empleadoId": {
        ".write": "auth != null",
        ".validate": "newData.val() == null || (...)"
      }
    }
  }
}
```

Resumen:

- **Sin sesión:** lectura y escritura denegadas (`auth != null`).
- **Con sesión:** se permite leer y escribir, pero cada registro se valida:
  - `id` debe coincidir con la clave del nodo.
  - `nombre` entre 2 y 60 caracteres.
  - `cargo` entre 2 y 80 caracteres.
  - `latitud` numérica entre -90 y 90.
  - `longitud` numérica entre -180 y 180.
  - No se permiten campos extra.
- La app repite estas validaciones en `Validador.java` para mostrar mensajes antes de
  enviar datos inválidos.

> Para desplegar las reglas con Firebase CLI:
>
> ```bash
> firebase deploy --only database
> ```

---

## Evidencias (capturas)

Guarda las capturas en la carpeta [`evidencias/`](evidencias/). La guía completa con las
12 capturas sugeridas (y algunas opcionales) está en
[`evidencias/LEEME.md`](evidencias/LEEME.md).

Mínimo solicitado por el examen:

| # | Evidencia | Archivo sugerido |
|---|---|---|
| 1 | Pantalla de inicio de sesión y/o mensaje de acceso fallido | `01_login.png` |
| 2 | Listado con los tres empleados de prueba | `03_listado.png` |
| 3 | Mapa con los tres marcadores y uno seleccionado mostrando el nombre | `07_mapa_seleccionado.png` |
| 4 | Prueba de acceso denegado sin sesión | `12_permiso_denegado.png` |

### Cómo demostrar el acceso denegado sin sesión

La app redirige al login cuando no hay sesión. Además, puedes comprobar las reglas con una
petición REST sin autenticación (detalle en [`evidencias/LEEME.md`](evidencias/LEEME.md)):

```powershell
curl.exe "https://TU-PROYECTO-default-rtdb.firebaseio.com/empleados.json"
```

La respuesta esperada es:

```json
{"error":"Permission denied"}
```

Captura la terminal con el comando y la respuesta. Como alternativa puedes usar el
**Rules Playground** de Firebase (Realtime Database → Reglas → simular `read` en
`/empleados` con `auth = null`), que debe mostrar **Simulation: denied**.

> Las capturas dependen de tu proyecto real de Firebase y de tu clave de Google Maps,
> por eso no se incluyen en el repositorio. Agrégalas antes de empaquetar la entrega.

---

## Empaquetado para Canvas

El examen pide un ZIP llamado `ExamenNumeroCuenta3rp.git` (reemplaza `NumeroCuenta` por tu
número de cuenta). Puedes generarlo de dos formas:

### Opción A: desde GitHub

En el repositorio: **Code → Download ZIP**. GitHub excluye automáticamente los archivos
ignorados, así que el ZIP no contiene `google-services.json`, `local.properties` ni `build/`.

### Opción B: script incluido

Desde la raíz del proyecto:

```powershell
.\scripts\empaquetar.ps1 -Destino "..\ExamenNumeroCuenta3rp.zip"
```

El script copia el proyecto a una carpeta temporal y excluye:

- `.git/`, `.gradle/`, `.idea/`, `build/`, `app/build/`
- `local.properties`
- `app/google-services.json`
- `*.jks`, `*.keystore`
- `serviceAccountKey.json`, `*-firebase-adminsdk-*.json`

Antes de empaquetar, verifica que:

1. Las capturas estén en `evidencias/`.
2. `google_maps_api.xml` tenga el placeholder (no tu clave real).
3. No exista `app/google-services.json` real en el ZIP.
4. El README tenga tu nombre y número de cuenta.
5. Renombra el archivo generado a `ExamenNumeroCuenta3rp.git` si tu profesor
   exige esa extensión exacta; el contenido es un ZIP normal.

---

## Publicar en GitHub

El proyecto ya tiene un commit local en la rama `main`. Cuando tengas acceso a tu cuenta,
sigue la guía paso a paso de [`PUBLICAR_EN_GITHUB.md`](PUBLICAR_EN_GITHUB.md). El
repositorio previsto es público y se llama `examen201820030041`.

Si no puedes entrar a GitHub, el ZIP de entrega para Canvas es suficiente; no necesitas
publicar el repositorio para completar el examen.

---

## Solución de problemas

| Problema | Causa / solución |
|---|---|
| `File google-services.json is missing` | Copia el archivo real a `app/google-services.json`. |
| `Default FirebaseApp is not initialized` | Falta `google-services.json` o no se aplicó el plugin; vuelve a sincronizar Gradle. |
| `This operation is not allowed` al iniciar sesión | Activa **Correo electrónico/contraseña** en Authentication. |
| `Permission denied` al listar o guardar | Publica las reglas de `firebase/database.rules.json` y confirma que hay sesión. |
| El mapa se ve gris o vacío | Clave inválida, Maps SDK no habilitado, facturación inactiva o SHA-1/paquete mal restringidos. |
| `No se pudo iniciar sesión: network error` | Revisa la conexión a internet del emulador/dispositivo. |
| El emulador no tiene Play Services | Usa una imagen de emulador **con Google Play** o un dispositivo físico. |
| Los datos no se conservan | Verifica que la Realtime Database esté creada y que la URL esté en `google-services.json`. |
| Gradle falla con Java 25 o error de versión | En Android Studio: **File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**, selecciona **JDK 17** o **JDK 21**. |

---

## Checklist de evaluación

- [x] **Autenticación (1.0):** login con correo/contraseña, mensaje de error y cierre de sesión.
- [x] **CRUD en Realtime Database (2.0):** crear, listar, editar y eliminar; `id` único,
      `nombre`, `cargo`, `latitud` y `longitud`; persistencia.
- [x] **Reglas y validación (1.0):** reglas con `auth != null` y validación de campos en
      cliente y servidor.
- [x] **Google Maps (1.5):** marcadores para los tres empleados y nombre al seleccionar.
- [ ] **Evidencia (0.5):** agregar las capturas en `evidencias/` después de ejecutar la app
      con tu proyecto de Firebase.

---

## Seguridad y privacidad

- No se incluyen contraseñas, claves privadas, cuentas de servicio ni keystores.
- `app/google-services.json` está en `.gitignore`; solo se versiona el `.example`.
- La clave de Google Maps debe restringirse por paquete y SHA-1.
- Usa únicamente cuentas y datos ficticios para la demostración.
