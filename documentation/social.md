# Perfiles y builds compartidos

## Decisiones del propietario

- Solo ven perfiles y builds los usuarios con cuenta. La única excepción es el QR: quien lo escanea ve ese build sin cuenta (2026-12-23).
- Los costes vienen ocultos y el dueño decide en cada build si los enseña.
- Cualquiera puede denunciar; retirar algo lo decide siempre un moderador, nunca el sistema.

## Qué se enseña

- Todo es privado hasta que el usuario crea su perfil y comparte un proyecto concreto.
- Se ve: usuario y presentación; marca, modelo, año y motor del coche; nombre y descripción del proyecto; sus modificaciones y sus fotos. Los cambios posteriores del proyecto se ven al momento.
- No se ve nunca: correo, matrícula, notas, otras fotos del coche, otros proyectos ni piezas descartadas.
- El presupuesto que ven los demás no cuenta las piezas descartadas, para que cuadre con la lista. Puede ser distinto del que ve el dueño.
- La API no envía los importes si el dueño no los enseña: no basta con ocultarlos en la app o la web.

## Builds del mismo modelo

- La ficha de un coche enseña los builds compartidos por otros con la misma marca y el mismo modelo, del último al primero, con sus piezas y, si el dueño los enseña, sus costes.
- No distingue mayúsculas ni tildes. Vale también un modelo que amplía al otro con más palabras: «A4» y «A4 Avant», pero no «A4» y «A45».

## QR para quedadas

- Solo el dueño lo crea, en un build ya compartido, y puede anularlo. Un QR anulado no vuelve a funcionar; después puede crear otro distinto.
- Enseña lo mismo que «Qué se enseña», también los costes si el dueño los enseña. No da acceso a perfiles, a «Explorar» ni a denunciar.
- Lleva un código al azar, no el número del proyecto, para que nadie pueda adivinar otros.
- Si el build se deja de compartir o se retira, el QR no enseña nada. Si se vuelve a compartir, el mismo cartel sirve de nuevo.
- Lleva dentro la dirección de la web (`WEB_URL`): mientras no esté publicada en internet no sirve en otros móviles, y al cambiarla hay que imprimir los carteles otra vez.

## Moderación

- Los moderadores son las cuentas con su correo en `MODERATOR_EMAILS`. Esa cuenta debe estar registrada antes de ponerlo.
- Un usuario tiene como máximo una denuncia por build o perfil. El moderador no ve quién denuncia.
- Lo retirado solo lo ve un moderador. El dueño lo conserva en su garaje, pero no puede volver a compartirlo ni borrar o cambiar un perfil retirado.
- Dejarlo visible, o volver a mostrarlo, borra sus denuncias.
