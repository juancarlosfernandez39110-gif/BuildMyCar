# Vídeo del antes y el después

- Se crea desde las fotos de un proyecto: MP4 vertical de 1080 × 1920, sin sonido. El usuario lo descarga (web) o lo guarda en la galería (app) y lo publica él mismo.
- Se crea **en el ordenador o el móvil del usuario**. El servidor no interviene, no se guarda ninguna copia y no cuesta nada.
- Usa las fotos del proyecto y las del coche en general, nunca las de otros proyectos. Hace falta una «Antes» y una «Después».
- Los costes no salen si el usuario no marca la casilla. **La matrícula de la ficha y las notas no pueden salir**: el guion solo recibe marca, modelo y año.
- La música la pone el usuario en Instagram o TikTok, que ya tienen los derechos.

## Dónde está

| | Web (`buildmycar-web/src/video/`) | App (paquete `video`) |
|---|---|---|
| Qué se cuenta y cuándo | `story.ts` | `VideoStory` |
| Cómo se dibuja cada instante | `scene.ts` | `VideoPainter` |
| Creación del MP4 | `encode.ts` (WebCodecs y Mediabunny) | `VideoEncoder` (MediaCodec) |

La web y la app dibujan lo mismo: un cambio de diseño o de tiempos va en los dos sitios.

En la web hace falta un navegador reciente y abrirla en `localhost` o con HTTPS. En la app, los móviles que no crean vídeos verticales lo graban tumbado y con el aviso de girarlo.
