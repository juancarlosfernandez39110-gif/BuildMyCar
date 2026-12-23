# BuildMyCar — app Android

Java, XML, Material Components y Retrofit. Android 8.0 (API 26) o superior.

## Abrir y ejecutar

1. Arranca el servidor como explica [`buildmycar-api/README.md`](../buildmycar-api/README.md).
2. En Android Studio, **File > Open** y elige esta carpeta (`BuildMyCar/BuildMyCar`, no la raíz del repositorio). Si pide actualizar Android Studio o descargar el SDK 37, acepta.
3. Elige un emulador y pulsa **Run**.

## Conectar con el servidor

- **Emulador:** no hay que configurar nada. La app usa `http://10.0.2.2:8080/`, que es tu ordenador visto desde el emulador.
- **Móvil por USB:** con la depuración USB activada, ejecuta `adb reverse tcp:8080 tcp:8080` y añade esta línea al archivo `gradle.properties` de tu carpeta de usuario (en Windows, `C:\Users\<tu usuario>\.gradle\gradle.properties`):

  ```
  buildmycar.apiUrl=http://localhost:8080/
  ```

La dirección debe terminar en `/`. Solo la versión de desarrollo admite HTTP; la que se publique necesitará HTTPS.

## Pruebas

`.\gradlew.bat testDebugUnitTest` en Windows o `./gradlew testDebugUnitTest` en macOS y Linux. Recorren las pantallas contra un servidor simulado, sin emulador ni servidor real.
