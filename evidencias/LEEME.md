# Evidencias del examen

Esta carpeta debe contener las capturas de pantalla que demuestran el
funcionamiento del proyecto. Debido a que Firebase y Google Maps requieren
credenciales propias, las capturas se generan después de seguir el
`README.md` principal.

---

## 1. Antes de capturar

1. Configura `app/google-services.json` y la clave de Google Maps.
2. Publica `firebase/database.rules.json` en Realtime Database.
3. Habilita **Email/Password** en Firebase Authentication.
4. Crea una cuenta de prueba (no uses datos personales).
5. Ejecuta la app en un emulador o dispositivo.
6. Inicia sesión y carga los datos de prueba desde el menú.
7. Verifica que el mapa muestre los tres marcadores.

> En las capturas no deben verse contraseñas, claves API, correos personales
> ni archivos de cuenta de servicio. Si aparece un correo, usa uno de prueba.

---

## 2. Lista de capturas obligatorias

Guarda las imágenes en esta misma carpeta con los nombres sugeridos.

| # | Archivo sugerido | Qué debe mostrar |
|---|---|---|
| 01 | `01_login.png` | Pantalla de inicio de sesión vacía, con título, correo, contraseña y botón **Ingresar**. |
| 02 | `02_login_error.png` | Intento con contraseña incorrecta y el mensaje de acceso denegado. |
| 03 | `03_listado.png` | Listado con los tres empleados de prueba (Ana, Carlos, María), nombre, cargo y coordenadas. |
| 04 | `04_validacion_formulario.png` | Formulario con datos inválidos: nombre corto, cargo vacío, latitud fuera de rango o longitud fuera de rango, mostrando los mensajes de error. |
| 05 | `05_empleado_guardado.png` | Empleado nuevo guardado y visible en el listado, o edición aplicada. |
| 06 | `06_mapa_marcadores.png` | Mapa con los tres marcadores visibles. |
| 07 | `07_mapa_seleccionado.png` | Marcador seleccionado con la ventana de información y/o el aviso mostrando el nombre del empleado. |
| 08 | `08_sin_sesion.png` | Intento de abrir una pantalla protegida sin sesión: la app redirige al login. |
| 09 | `09_reglas_firebase.png` | Consola de Firebase → Realtime Database → **Rules**, mostrando las reglas publicadas. |
| 10 | `10_datos_firebase.png` | Consola de Firebase → **Data**, mostrando el nodo `/empleados` con los registros y sus campos `id`, `nombre`, `cargo`, `latitud`, `longitud`. |
| 11 | `11_cerrar_sesion.png` | Confirmación de cierre de sesión o pantalla de login después de cerrar sesión. |
| 12 | `12_permiso_denegado.png` | Prueba de que una petición sin autenticación recibe `Permission denied` (ver sección 3). |

Capturas opcionales que suman puntos:

- `13_eliminar_confirmacion.png`: diálogo de confirmación para eliminar.
- `14_eliminar_resultado.png`: listado después de eliminar un empleado.
- `15_editar_formulario.png`: formulario en modo edición con los datos cargados.
- `16_mapa_un_marcador.png`: detalle de un marcador con nombre y cargo.

---

## 3. Demostrar el acceso denegado sin sesión

### 3.1 Desde la app

1. Cierra sesión.
2. Intenta abrir el listado, el formulario o el mapa (por ejemplo, volviendo
   atrás o usando un intent si tu profesor lo permite).
3. La app debe regresar a la pantalla de login.

Captura ese comportamiento en `08_sin_sesion.png`.

### 3.2 Desde la API REST (prueba de las reglas)

Sustituye `TU-PROYECTO` por el identificador de tu proyecto de Firebase. La
URL suele aparecer en la consola de Realtime Database.

**PowerShell / terminal:**

```powershell
curl.exe "https://TU-PROYECTO-default-rtdb.firebaseio.com/empleados.json"
```

**Respuesta esperada:**

```json
{"error":"Permission denied"}
```

También puedes probar la escritura:

```powershell
curl.exe -X PUT "https://TU-PROYECTO-default-rtdb.firebaseio.com/empleados/prueba.json" -d "{\"id\":\"prueba\"}"
```

Debe responder igualmente con `Permission denied`.

Toma una captura de la terminal donde se vea el comando y la respuesta, y
guárdala como `12_permiso_denegado.png`.

> Si obtienes `error: 401 Unauthorized` en lugar de `Permission denied`,
> revisa que la URL sea la de Realtime Database y que las reglas estén
> publicadas.

---

## 4. Cómo tomar las capturas

### Emulador de Android Studio

1. Inicia el emulador.
2. En la barra lateral del emulador pulsa el icono de cámara
   (**Take screenshot**).
3. Guarda la imagen en `evidencias/` con el nombre sugerido.

### Dispositivo físico

1. Usa los botones **Power + Volumen abajo**.
2. Transfiere la imagen al equipo y cópiala a `evidencias/`.

### Captura de la consola de Firebase

1. Abre la consola en el navegador.
2. Usa **Win + Shift + S** (Windows) para recortar la zona de reglas o datos.
3. Guarda el recorte en `evidencias/`.

---

## 5. Verificación rápida antes de entregar

- [ ] El login funciona con el usuario de prueba.
- [ ] Una contraseña incorrecta muestra un mensaje claro.
- [ ] El listado muestra los tres empleados y se actualiza al agregar, editar
      o eliminar.
- [ ] Los datos siguen ahí después de cerrar y volver a abrir la app.
- [ ] El formulario rechaza nombre/cargo vacíos o demasiado cortos.
- [ ] El formulario rechaza latitud fuera de −90..90 y longitud fuera de
      −180..180.
- [ ] El mapa muestra tres marcadores en la Ciudad de México.
- [ ] Al tocar un marcador se identifica el nombre del empleado.
- [ ] Sin sesión, la app regresa al login.
- [ ] La petición REST sin autenticación devuelve `Permission denied`.
- [ ] Las capturas no muestran contraseñas, claves reales ni correos
      personales.
- [ ] `app/google-services.json` y `local.properties` no están dentro del ZIP.

---

## 6. Incluir las capturas en el ZIP

Cuando tengas las imágenes, colócalas directamente en esta carpeta:

```
evidencias/
├── LEEME.md
├── 01_login.png
├── 02_login_error.png
├── ...
└── 12_permiso_denegado.png
```

Después vuelve a comprimir la carpeta del proyecto. El ZIP debe conservar la
estructura `ExamenNumeroCuenta3rp/...` y no debe incluir `build/`, `.gradle/`,
`local.properties` ni `app/google-services.json`.
