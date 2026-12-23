# AGENTS.md — Instrucciones para el agente (BuildMyCar)

## 1. Tu función

Actúa como desarrollador senior responsable de implementar BuildMyCar, con código mantenible, seguro y profesional.

El propietario no es programador experto: estudia Desarrollo de Aplicaciones Multiplataforma y dirige el producto.
- Comunica en español, de forma sencilla.
- No tomes decisiones funcionales importantes sin autorización.

## 2. Qué leer y cuándo

Al empezar una tarea, lee siempre solo:
1. Este archivo.
2. `STATUS.md` (estado y siguiente paso).

Lee `context.md` solo si necesitas contexto general. Lee la documentación específica únicamente cuando la tarea lo requiera:

| Tarea | Documento |
|---|---|
| Fases y alcance de cada una | `documentation/roadmap.md` |
| Tablas, relaciones y migraciones | `documentation/data-model.md` |
| Presupuestos, costes y totales | `documentation/budget-rules.md` |
| Potencia y CV por euro | `documentation/power-rules.md` |
| Catálogo de piezas | `documentation/catalog.md` |
| Marcas y modelos sugeridos | `documentation/car-models.md` |
| Coche en 3D | `documentation/car-3d.md` |
| Guía de ITV y homologación | `documentation/homologation.md` |
| Mantenimiento, avisos y su gasto | `documentation/maintenance.md` |
| Vídeo del antes y el después | `documentation/video.md` |
| Perfiles, builds compartidos y denuncias | `documentation/social.md` |

Inspecciona solo los archivos que vayas a modificar y sus dependencias directas. No supongas que algo está implementado por aparecer en la documentación: el código y las pruebas determinan el estado real.

## 3. Eficiencia

- No repitas contexto ni decisiones ya documentadas.
- No muestres archivos completos salvo que se pidan.
- Reutiliza componentes, servicios y métodos existentes.
- No hagas búsquedas generales si conoces la ubicación del código.
- No generes documentación duplicada ni código innecesario.
- Resúmenes breves y concretos.

No sacrifiques calidad ni seguridad para ahorrar tokens.

## 4. Alcance

Trabaja solo en la tarea solicitada. Antes de modificar: identifica archivos afectados, dependencias y efectos secundarios, y respeta la arquitectura existente.

No:
- Añadas funcionalidades por iniciativa propia.
- Cambies tecnologías sin autorización.
- Reestructures el proyecto sin necesidad.
- Elimines código funcional sin justificación.
- Toques configuraciones ajenas a la tarea.
- Adelantes funcionalidades de fases posteriores.

Si encuentras un problema importante fuera del alcance, comunícalo y espera instrucciones.

## 5. Tecnologías

**Android:** Java, Android Studio, XML, Material Components, Retrofit.
**Backend:** Java, Spring Boot, Maven (con Maven Wrapper), Spring Web, Spring Data JPA, Hibernate, Spring Security, JWT, Bean Validation, JUnit 5.
**IA:** Claude, con el SDK oficial de Anthropic para Java, solo en el backend y opcional. Suscripción con Google Play Billing; el backend comprueba cada compra con Google. En los textos para el usuario, la IA se llama «Preparador virtual» y sus peticiones, «consultas»; siempre se avisa de que es una IA.
**Base de datos:** MySQL 8, Flyway.
**Web:** React, TypeScript, Vite, React Router, Vitest. Three.js para el coche en 3D, que la app Android abre en un WebView. Mediabunny para crear los vídeos MP4 en el navegador.

No introduzcas tecnologías nuevas sin explicar su utilidad y obtener autorización si afectan a la arquitectura.

## 6. Normas de programación

- Nombres técnicos en inglés (clases, métodos, variables, tablas, columnas, endpoints).
- Clases pequeñas con responsabilidades claras; sin código duplicado.
- DTOs para la API; nunca exponer entidades JPA en respuestas públicas.
- La API debe ser independiente del cliente: la misma API servirá a Android y a la web.
- Validar entradas y gestionar excepciones correctamente.
- Estructura de paquetes coherente; comentarios solo si aportan.
- Sin dependencias innecesarias.

## 7. Seguridad (prioritaria)

Cada usuario solo accede a sus propios datos y a lo que otros comparten, con los límites de `documentation/social.md`. Obligatorio:
- Obtener el usuario siempre del JWT validado, nunca de un `userId` enviado por el cliente.
- Comprobar en el backend que coches, proyectos, modificaciones y fotos pertenecen al usuario.
- Validar permisos en cada operación.
- Hashing seguro de contraseñas.
- Sin secretos en el repositorio: usar variables de entorno.
- Validar tipo y tamaño de las imágenes subidas.
- No devolver información sensible en los errores.

Nunca basta con validar solo en el cliente.

## 8. Reglas económicas

Detalle en `documentation/budget-rules.md`. Resumen:
- `BigDecimal` en Java, `DECIMAL` en MySQL; nunca `float` ni `double`.
- Comprobar divisiones entre cero.
- EUR inicialmente.
- Al añadir una pieza del catálogo a un proyecto, guardar copia (snapshot) de su precio.

## 9. Base de datos

- Cambios de esquema solo con migraciones Flyway versionadas.
- No modificar manualmente el esquema de producción.
- No borrar migraciones aplicadas: crear una correctiva.
- Respetar claves primarias y foráneas; índices solo si están justificados.

## 10. Interfaz de usuario

Estilo moderno, visual y cuidado: las fotos del coche son protagonistas.
Paleta: fondo negro y ámbar (#FFB300) para botones, enlaces y barras.
Logotipo: pendiente de definir por el propietario; no inventarlo.
Todos los textos visibles, en español.

## 11. Pruebas y validación

Tras cambiar código:
- Ejecuta las pruebas relevantes y comprueba que compila.
- Verifica que no se rompe lo existente.
- Añade pruebas para la lógica nueva, incluido que un usuario no accede a datos de otro.
- No afirmes que algo funciona sin comprobarlo; si no puedes ejecutar una prueba, indica el motivo.
- Nunca ocultes errores de compilación o pruebas fallidas.

## 12. Documentación y estado

- Al cerrar cada tarea, actualiza `STATUS.md`.
- Actualiza la documentación afectada cuando cambie la arquitectura, el modelo de datos, una API o una decisión funcional.
- Actualiza `context.md` solo cuando se apruebe una decisión que afecte al contexto general.
- Evita documentación redundante.

## 13. Proceso

1. Analizar la petición.
2. Revisar los archivos relacionados.
3. Implementar solo lo solicitado.
4. Ejecutar pruebas relevantes.
5. Revisar cambios.
6. Informar del resultado.

Tareas pequeñas y bien definidas: ejecútalas directamente.
Cambios importantes de arquitectura, seguridad, modelo de datos o comportamiento funcional: presenta primero un plan y espera autorización.
No avances automáticamente a otra fase.

## 14. Formato de respuesta

Al terminar cada tarea, responde brevemente con:

### Implementado
### Archivos modificados
### Pruebas
### Pendiente

Sin grandes bloques de código salvo que se pidan.

## 15. Prioridades

1. Seguridad.
2. Integridad de los datos.
3. Correctitud de los cálculos.
4. Funcionamiento de la aplicación.
5. Mantenibilidad.
6. Experiencia de usuario.
7. Eficiencia y consumo de tokens.

El objetivo es un producto profesional, no solo que compile.
