import { BODIES, type BodyType } from './bodies';

export const COLORS = [
  { name: 'Azul', value: '#1f5fae' },
  { name: 'Rojo', value: '#9c1c18' },
  { name: 'Blanco', value: '#e4e4e6' },
  { name: 'Plata', value: '#8f9399' },
  { name: 'Negro', value: '#0e0f12' },
  { name: 'Verde', value: '#1d4a34' },
  { name: 'Ámbar', value: '#ffb300' },
];

/** Color y carrocería elegidos para un coche. Sin carrocería, la de su modelo. */
export interface Look {
  color: string;
  body?: BodyType;
}

const key = (carId: number) => `buildmycar.car3d.${carId}`;

/** Se guarda solo en este dispositivo. */
export function readLook(carId: number): Look {
  const look: Look = { color: COLORS[0]!.value };
  try {
    const saved = JSON.parse(localStorage.getItem(key(carId)) ?? '{}');
    if (COLORS.some(({ value }) => value === saved.color)) look.color = saved.color;
    if (saved.body in BODIES) look.body = saved.body;
  } catch {
    // Sin almacenamiento o con datos estropeados, se usa el aspecto inicial.
  }
  return look;
}

export function saveLook(carId: number, look: Look) {
  try {
    localStorage.setItem(key(carId), JSON.stringify(look));
  } catch {
    // Sin almacenamiento, la elección dura hasta cerrar la página.
  }
}
