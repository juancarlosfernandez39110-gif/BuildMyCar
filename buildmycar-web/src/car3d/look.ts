import { BODIES, type BodyType } from './bodies';

/** Mismos nombres que en la API (CarColor). */
export const COLORS = {
  BLUE: { name: 'Azul', paint: '#1f5fae' },
  RED: { name: 'Rojo', paint: '#9c1c18' },
  WHITE: { name: 'Blanco', paint: '#e4e4e6' },
  SILVER: { name: 'Plata', paint: '#8f9399' },
  BLACK: { name: 'Negro', paint: '#0e0f12' },
  GREEN: { name: 'Verde', paint: '#1d4a34' },
  AMBER: { name: 'Ámbar', paint: '#ffb300' },
};

export type CarColor = keyof typeof COLORS;

/** Color y carrocería elegidos para un coche. Sin carrocería, la de su modelo. */
export interface Look {
  color: CarColor;
  body: BodyType | null;
}

/** Aspecto guardado con el coche. Lo que esta versión no conozca se queda en su valor inicial. */
export function lookOf(car: { color?: string | null; body?: string | null }): Look {
  return {
    color: car.color && car.color in COLORS ? (car.color as CarColor) : 'BLUE',
    body: car.body && car.body in BODIES ? (car.body as BodyType) : null,
  };
}
