---
name: nueva-pantalla
description: Cómo crear o rediseñar una pantalla de la app Android de BuildMyCar, con textos en español, diseño negro y ámbar y pruebas. Úsala al añadir una Activity, un formulario, una lista o un layout nuevo en BuildMyCar/app.
---

# Nueva pantalla

Rutas desde `BuildMyCar/app/src/`. El código está en `main/java/com/buildmycar/app/`, con un paquete por tema (`garage`, `project`, `part`...).

## 1. Elige la base

Todas las pantallas con sesión heredan de una de estas clases y usan `createScreen()` en lugar de `onCreate`:

| Pantalla | Clase base | Ejemplo |
|---|---|---|
| Lista con botón de añadir | `ui/ListActivity` | `garage/GarageActivity` |
| Datos de la API sin esa lista | `ui/LoadingActivity` | `budget/BudgetActivity` |
| Alta y edición | `ui/FormActivity` y `ui/FormViewModel` | `part/PartFormActivity` |

Lee el ejemplo antes de escribir. Las bases ya resuelven la carga, los errores, el reintento y la sesión caducada: no lo repitas.

## 2. Crea la pantalla

- Las peticiones van en un ViewModel que hereda de `ApiViewModel` y se obtiene con `ApiViewModel.of(...)`. Las rutas se declaran en `network/BuildMyCarApi`.
- Si la API no tiene la ruta que necesitas, dilo antes de crearla: puede ser un cambio funcional.
- Registra la Activity en `main/AndroidManifest.xml`, sin `android:exported`.
- Usa ViewBinding. Las listas reutilizan `activity_list.xml`; para un formulario, parte de `activity_project_form.xml`.
- Para importes y fechas usa `ui/Numbers` y `ui/Dates`. Los importes son `BigDecimal`, nunca `double`.
- Antes de borrar, pide confirmación con `Screens.confirmDelete` y explica qué más se borra.

## 3. Textos

- Todos en español y en `main/res/values/strings.xml`, en el apartado de su tema. Ninguno escrito en el código o en el layout.
- Reutiliza los comunes (`save`, `edit`, `delete`, `cancel`, `retry`).
- Frases cortas y de tú, como «Todavía no tienes coches. Añade el primero.».
- Las listas necesitan un texto para cuando están vacías.
- Los iconos e imágenes con significado llevan `contentDescription`.

## 4. Diseño

- Estilo «Garaje de noche», elegido por el propietario: un taller negro con luces ámbar `#FFB300`. Siempre oscuro, sin versión clara. No pongas un fondo propio a la pantalla: taparía la luz de `app_background`.
- Títulos con la letra Saira, que ya llevan los estilos de título del tema.
- Las piezas y modificaciones llevan el dibujo de su categoría (`ModificationCategory.icon`), y los porcentajes, la barra `SegmentedBar`.
- Usa los colores del tema (`?attr/colorPrimary`, `?attr/colorError`...) o de `values/colors.xml`. No escribas códigos de color en los layouts.
- Usa los componentes Material y los estilos de `values/themes.xml`.
- Las fotos del coche son las protagonistas: solo el nombre puede ir encima, abajo y sobre `photo_scrim`. No las tapes ni las reduzcas para meter más texto.
- El logotipo no está decidido: no lo inventes.

## 5. Pruebas

Añade las pruebas a `test/java/com/buildmycar/app/ScreensTest.java`, que usa un servidor simulado. Aprovecha sus métodos `respond`, `open`, `type` y `waitUntilListContains`. Cubre lo que corresponda:

- Muestra los datos y abre la pantalla siguiente.
- La lista vacía muestra su texto.
- El formulario envía los datos correctos y marca los campos con error.
- Borrar pide confirmación antes de enviar nada.

Ejecuta en `BuildMyCar/` (en Windows, `.\gradlew.bat`):

```
./gradlew testDebugUnitTest assembleDebug lintDebug
```

Al terminar, enseña una captura si puedes generarla. Si no has abierto la pantalla en un emulador o un móvil, dilo.
