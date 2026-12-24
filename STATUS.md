# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Suscripción al Preparador virtual (terminada, pendiente de la revisión del propietario). Fases 1 a 9 fusionadas.

## Terminado
- [x] Fases 1 a 4: usuarios y sesiones, garaje, proyectos, modificaciones y presupuestos, con servidor y app Android.
- [x] Fases 5 a 7: catálogo, fotos, diseño negro y ámbar (#FFB300) y web en `buildmycar-web/`.
- [x] Fase 8: ideas de piezas y resumen de proyecto con IA, en servidor, app y web. Apagadas sin clave.
- [x] Fase 9: perfil público opcional, compartir proyectos, «Explorar» y denuncias, en servidor, app y web.
- [x] Vídeo del antes y el después de un proyecto, en la web y en la app. Ver `documentation/video.md`.
- [x] Suscripción a la IA: planes Básico (4,99 €) y Premium (9,99 €) con Google Play. Falta conectarla con una cuenta de Google Play Console.
- [x] Sugerencias de marca y modelo al añadir un coche, en servidor, app y web, con una lista propia.
- [x] Guía de ITV y homologación por tipo de pieza, en servidor, app y web, basada en el Manual de Reformas vigente. Ver `documentation/homologation.md`.
- [x] Potencia por euro: CV antes y después de cada mejora y lo que costó cada uno, en servidor, app y web. Ver `documentation/power-rules.md`.
- [x] Coche en 3D según la carrocería, con color y carrocería guardados en la cuenta, en la web y en la app. Ver `documentation/car-3d.md`.
- [x] Treinta y un coches con su propio dibujo en 3D, sin logotipos, en la web y en la app: Audi A3, A4, A5 y TT, BMW Serie 3 y 4, Dacia Duster, Ford Focus y Mustang, Hyundai Tucson, Kia Sportage, Mazda MX-5, Mercedes Clase A y C, Nissan 350Z, GT-R y Qashqai, Peugeot 3008, Porsche 911, Renault Captur y Mégane, SEAT Arona, Ateca, Ibiza y León, Toyota GT86 y Supra, y Volkswagen Golf, Polo, T-Roc y Tiguan.
- [x] Modificaciones del coche puestas en el 3D (llantas, rebaje, alerón y otras), con piezas genéricas, en la web y en la app.
- [x] Diseño «Garaje de noche» en la web y la app: taller con luces ámbar, fotos a todo el ancho y dibujos por categoría.
- [x] Mantenimiento y avisos: ITV, seguro, aceite y demás, por fecha o kilómetros, con historial y gasto, en servidor, app y web. Ver `documentation/maintenance.md`.
- [x] Builds del mismo modelo en la ficha del coche y cartel con QR, en servidor, app y web. Ver `documentation/social.md`.
- [x] Lista de deseos: guardar piezas y pasarlas a un proyecto, en servidor, app y web.
- [x] Skills para los agentes en `.claude/skills/`: cerrar fase, nueva pantalla y actualizar catálogo.

## Siguiente
1. Seguir dibujando coches en 3D por tandas.
2. Probar la app en un emulador o en un móvil.

## Decisiones pendientes del propietario
- Eslogan y logotipo.
- El diseño de un coche real, como los que tienen dibujo propio en 3D, puede estar protegido: consultarlo antes de publicar.
- Si se publica la web en internet, y dónde.
- Cuándo activar la IA: necesita una clave de Anthropic y cuesta dinero.
- Cuándo crear la cuenta de Google Play Console (25 $, una vez) para poder cobrar.

## Problemas conocidos
- La IA no se ha probado con respuestas reales, solo simuladas: revisar su calidad y su coste al activarla.
- La suscripción no se ha probado con Google Play real, solo simulado: hacer compras de prueba antes de publicar.
- La guía de homologación es orientativa y no la ha revisado un profesional: convendría que la viera un ingeniero o una ITV antes de publicar.
- 65 de las 85 piezas del catálogo tienen un precio estimado, sin comprobar en una tienda.
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- Los carteles con QR no sirven en otros móviles hasta publicar la web y poner su dirección en `WEB_URL`.
- La app y la web no tienen icono propio hasta definir el logotipo.
- El registro no comprueba que el correo sea de quien lo usa: resolver antes de publicar la API.
- Las fotos se guardan en MySQL y no hay límite por usuario: revisar antes de publicar la API.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
