# Publicar el proyecto en GitHub

> **Estado: publicado.** El proyecto ya está en
> <https://github.com/brayanTorre/examen201820030041> (público, rama `main`).
> Las instrucciones siguientes sirven para republicarlo en otra cuenta o actualizarlo.

Repositorio:

```text
Nombre: examen201820030041
Visibilidad: público
```

---

## Opción A: desde la web de GitHub (la más sencilla)

1. Entra a <https://github.com> e inicia sesión. Si no tienes cuenta, créala en
   <https://github.com/signup>.
2. Pulsa **+ → New repository**.
3. Configura:
   - **Repository name:** `examen201820030041`
   - **Visibility:** Public
   - **No** marques *Add a README file*, *.gitignore* ni *license* (el proyecto ya los
     incluye).
4. Pulsa **Create repository**.
5. Copia la URL que aparece, por ejemplo:

   ```text
   https://github.com/TU_USUARIO/examen201820030041.git
   ```

6. En PowerShell, desde la carpeta del proyecto:

   ```powershell
   cd "C:\Users\User\Documents\Proyecto predeterminado\ExamenNumeroCuenta3rp"
   git remote add origin https://github.com/TU_USUARIO/examen201820030041.git
   git push -u origin main
   ```

   La primera vez puede abrirse **Git Credential Manager** para que inicies sesión y
   autorices el acceso. Si no aparece, ejecuta `git push -u origin main` de nuevo.

> Si ya existe un remoto llamado `origin`, usa
> `git remote set-url origin https://github.com/TU_USUARIO/examen201820030041.git`.

---

## Opción B: GitHub Desktop

1. Instala **GitHub Desktop** desde <https://desktop.github.com/> e inicia sesión.
2. **File → Add local repository** y selecciona:

   ```text
   C:\Users\User\Documents\Proyecto predeterminado\ExamenNumeroCuenta3rp
   ```

3. Pulsa **Publish repository**.
4. Desmarca **Keep this code private** (el repo debe ser público) y usa el nombre
   `examen201820030041`.

---

## Opción C: desde el bundle incluido

En la carpeta `C:\Users\User\Documents\Proyecto predeterminado\` se generó el archivo
`examen201820030041.bundle`, que contiene todo el historial del proyecto. Sirve para
restaurarlo en otra computadora:

```powershell
cd "C:\Users\User\Documents\Proyecto predeterminado"
git clone examen201820030041.bundle ExamenNumeroCuenta3rp
cd ExamenNumeroCuenta3rp
git remote set-url origin https://github.com/TU_USUARIO/examen201820030041.git
git push -u origin main
```

---

## Si no puedes entrar a GitHub

El examen se entrega en **Canvas** como un ZIP. No necesitas GitHub para completar la
entrega: usa el archivo `Examen201820030041.zip` que está en
`C:\Users\User\Documents\Proyecto predeterminado\`.

Para recuperar el acceso a GitHub:

- Restablece la contraseña en <https://github.com/password_reset>.
- Si olvidaste el usuario, búscalo con tu correo en
  <https://github.com/password_reset>.
- Si el problema es la red o el navegador, prueba desde otro dispositivo o red.
- Si tu cuenta usa autenticación en dos pasos, ten a mano la app autenticadora o los
  códigos de recuperación.

Cuando puedas entrar, sigue la Opción A con el ZIP o con la carpeta del proyecto.

---

## Verificación después de publicar

En GitHub deberías ver, como mínimo:

- `README.md` con las instrucciones de Firebase y Google Maps.
- `app/src/main/java/...` con las clases Java.
- `firebase/database.rules.json` y `firebase/empleados_demo.json`.
- `evidencias/LEEME.md`.
- `gradlew`, `gradlew.bat` y `gradle/wrapper/`.

No deben aparecer:

- `app/google-services.json`
- `local.properties`
- carpetas `build/` o `.gradle/`
- archivos `.jks`, `.keystore` o claves reales
