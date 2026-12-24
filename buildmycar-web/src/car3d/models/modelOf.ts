import type { BodyType } from '../bodies';
import { plain } from '../bodyOf';

/** Coches con dibujo propio, además de las carrocerías genéricas. */
export type ModelId = 'AUDI_A4';
export type DesignId = BodyType | ModelId;

interface CarModel {
  brand: string;
  /** Principio del modelo, tal como lo deja `plain`. */
  model: string;
  /** Carrocería que representa el dibujo: con otra se ve la genérica. */
  body: BodyType;
  /** Palabras que indican otra variante del mismo modelo. */
  except: string[];
  /** Cómo se explica al usuario. */
  label: string;
}

export const MODELS: Record<ModelId, CarModel> = {
  AUDI_A4: {
    brand: 'audi',
    model: 'a4',
    body: 'SEDAN',
    except: ['avant', 'allroad', 'cabrio', 'cabriolet'],
    label: 'Audi A4 berlina de 2016 a 2024',
  },
};

/** Dibujo de un coche: el de su modelo si lo tiene; si no, el de su carrocería. */
export function designOf(car: { brand: string; model: string }, body: BodyType): DesignId {
  const words = plain(car.model).split(' ');
  const found = (Object.keys(MODELS) as ModelId[]).find((id) => {
    const { brand, model, body: drawn, except } = MODELS[id];
    return (
      drawn === body && plain(car.brand) === brand && words[0] === model && !words.some((word) => except.includes(word))
    );
  });
  return found ?? body;
}
