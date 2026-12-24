import { BODIES, type BodySpec } from '../bodies';
import { AUDI_A3 } from './audiA3';
import { AUDI_A4 } from './audiA4';
import { BMW_SERIE_3 } from './bmwSerie3';
import { DACIA_DUSTER } from './daciaDuster';
import { FORD_FOCUS } from './fordFocus';
import { HYUNDAI_TUCSON } from './hyundaiTucson';
import { KIA_SPORTAGE } from './kiaSportage';
import { MERCEDES_CLASE_A } from './mercedesClaseA';
import { MERCEDES_CLASE_C } from './mercedesClaseC';
import type { DesignId } from './modelOf';
import { NISSAN_QASHQAI } from './nissanQashqai';
import { PEUGEOT_3008 } from './peugeot3008';
import { RENAULT_CAPTUR } from './renaultCaptur';
import { RENAULT_MEGANE } from './renaultMegane';
import { SEAT_ARONA } from './seatArona';
import { SEAT_ATECA } from './seatAteca';
import { SEAT_IBIZA } from './seatIbiza';
import { SEAT_LEON } from './seatLeon';
import { VOLKSWAGEN_GOLF } from './volkswagenGolf';
import { VOLKSWAGEN_POLO } from './volkswagenPolo';
import { VOLKSWAGEN_TIGUAN } from './volkswagenTiguan';
import { VOLKSWAGEN_T_ROC } from './volkswagenTRoc';

export type { DesignId };

/** Todos los coches que sabe dibujar el visor. */
export const DESIGNS: Record<DesignId, BodySpec> = {
  ...BODIES,
  AUDI_A3,
  AUDI_A4,
  BMW_SERIE_3,
  DACIA_DUSTER,
  FORD_FOCUS,
  HYUNDAI_TUCSON,
  KIA_SPORTAGE,
  MERCEDES_CLASE_A,
  MERCEDES_CLASE_C,
  NISSAN_QASHQAI,
  PEUGEOT_3008,
  RENAULT_CAPTUR,
  RENAULT_MEGANE,
  SEAT_ARONA,
  SEAT_ATECA,
  SEAT_IBIZA,
  SEAT_LEON,
  VOLKSWAGEN_GOLF,
  VOLKSWAGEN_POLO,
  VOLKSWAGEN_TIGUAN,
  VOLKSWAGEN_T_ROC,
};
