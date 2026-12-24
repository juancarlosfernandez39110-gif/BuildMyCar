import type { CarBrand } from '../api/types';
import { same } from '../ui/suggestions';
import { BODIES, type BodyType } from './bodies';

/** Carrocería de los coches que no están en la lista. */
const DEFAULT_BODY: BodyType = 'SEDAN';

/** Sin mayúsculas, tildes ni signos: «Citroën C4-Cactus» y «citroen c4 cactus» son lo mismo. */
export function plain(text: string) {
  return text
    .normalize('NFD')
    .replace(/\p{Mark}/gu, '')
    .toLowerCase()
    .replace(/[^\p{Letter}\p{Number}]+/gu, ' ')
    .trim();
}

/** Busca el modelo en la lista. Si se escribió con más detalle («A4 2.0 TDI»), vale el nombre más largo por el que empieza. */
export function bodyOf(car: { brand: string; model: string }, brands: CarBrand[]): BodyType {
  const model = `${plain(car.model)} `;
  const models = brands.find(({ brand }) => same(brand, car.brand))?.models ?? [];
  const found =
    models.find(({ name }) => same(name, car.model)) ??
    models
      .filter(({ name }) => model.startsWith(`${plain(name)} `))
      .sort((a, b) => b.name.length - a.name.length)[0];
  return found && found.body in BODIES ? (found.body as BodyType) : DEFAULT_BODY;
}
