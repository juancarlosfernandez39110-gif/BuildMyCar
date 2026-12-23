# Perfiles y builds compartidos

## Decisiones del propietario

- Solo ven perfiles y builds los usuarios con cuenta. No hay enlaces abiertos.
- Los costes vienen ocultos y el dueño decide en cada build si los enseña.
- Cualquiera puede denunciar; retirar algo lo decide siempre un moderador, nunca el sistema.

## Qué se enseña

- Todo es privado hasta que el usuario crea su perfil y comparte un proyecto concreto.
- Se ve: usuario y presentación; marca, modelo, año y motor del coche; nombre y descripción del proyecto; sus modificaciones y sus fotos. Los cambios posteriores del proyecto se ven al momento.
- No se ve nunca: correo, matrícula, notas, otras fotos del coche, otros proyectos ni piezas descartadas.
- El presupuesto que ven los demás no cuenta las piezas descartadas, para que cuadre con la lista. Puede ser distinto del que ve el dueño.
- La API no envía los importes si el dueño no los enseña: no basta con ocultarlos en la app o la web.

## Moderación

- Los moderadores son las cuentas con su correo en `MODERATOR_EMAILS`. Esa cuenta debe estar registrada antes de ponerlo.
- Un usuario tiene como máximo una denuncia por build o perfil. El moderador no ve quién denuncia.
- Lo retirado solo lo ve un moderador. El dueño lo conserva en su garaje, pero no puede volver a compartirlo ni borrar o cambiar un perfil retirado.
- Dejarlo visible, o volver a mostrarlo, borra sus denuncias.
