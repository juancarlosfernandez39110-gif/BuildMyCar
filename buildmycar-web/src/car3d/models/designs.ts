import { BODIES, type BodySpec } from '../bodies';
import { AUDI_A3 } from './audiA3';
import { AUDI_A4 } from './audiA4';
import { BMW_SERIE_3 } from './bmwSerie3';
import { FORD_FOCUS } from './fordFocus';
import { MERCEDES_CLASE_A } from './mercedesClaseA';
import { MERCEDES_CLASE_C } from './mercedesClaseC';
import type { DesignId } from './modelOf';
import { RENAULT_MEGANE } from './renaultMegane';
import { SEAT_IBIZA } from './seatIbiza';
import { SEAT_LEON } from './seatLeon';
import { VOLKSWAGEN_GOLF } from './volkswagenGolf';
import { VOLKSWAGEN_POLO } from './volkswagenPolo';

export type { DesignId };

/** Todos los coches que sabe dibujar el visor. */
export const DESIGNS: Record<DesignId, BodySpec> = {
  ...BODIES,
  AUDI_A3,
  AUDI_A4,
  BMW_SERIE_3,
  FORD_FOCUS,
  MERCEDES_CLASE_A,
  MERCEDES_CLASE_C,
  RENAULT_MEGANE,
  SEAT_IBIZA,
  SEAT_LEON,
  VOLKSWAGEN_GOLF,
  VOLKSWAGEN_POLO,
};
