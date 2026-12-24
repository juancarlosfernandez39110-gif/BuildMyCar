import { BODIES, type BodySpec } from '../bodies';
import { AUDI_A3 } from './audiA3';
import { AUDI_A4 } from './audiA4';
import { AUDI_A5 } from './audiA5';
import { AUDI_TT } from './audiTt';
import { BMW_SERIE_3 } from './bmwSerie3';
import { BMW_SERIE_4 } from './bmwSerie4';
import { DACIA_DUSTER } from './daciaDuster';
import { FORD_FOCUS } from './fordFocus';
import { FORD_MUSTANG } from './fordMustang';
import { HYUNDAI_TUCSON } from './hyundaiTucson';
import { KIA_SPORTAGE } from './kiaSportage';
import { MAZDA_MX_5 } from './mazdaMx5';
import { MERCEDES_CLASE_A } from './mercedesClaseA';
import { MERCEDES_CLASE_C } from './mercedesClaseC';
import type { DesignId } from './modelOf';
import { NISSAN_350Z } from './nissan350z';
import { NISSAN_GT_R } from './nissanGtR';
import { NISSAN_QASHQAI } from './nissanQashqai';
import { PEUGEOT_3008 } from './peugeot3008';
import { PORSCHE_911 } from './porsche911';
import { RENAULT_CAPTUR } from './renaultCaptur';
import { RENAULT_MEGANE } from './renaultMegane';
import { SEAT_ARONA } from './seatArona';
import { SEAT_ATECA } from './seatAteca';
import { SEAT_IBIZA } from './seatIbiza';
import { SEAT_LEON } from './seatLeon';
import { TOYOTA_GT86 } from './toyotaGt86';
import { TOYOTA_SUPRA } from './toyotaSupra';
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
  AUDI_A5,
  AUDI_TT,
  BMW_SERIE_3,
  BMW_SERIE_4,
  DACIA_DUSTER,
  FORD_FOCUS,
  FORD_MUSTANG,
  HYUNDAI_TUCSON,
  KIA_SPORTAGE,
  MAZDA_MX_5,
  MERCEDES_CLASE_A,
  MERCEDES_CLASE_C,
  NISSAN_350Z,
  NISSAN_GT_R,
  NISSAN_QASHQAI,
  PEUGEOT_3008,
  PORSCHE_911,
  RENAULT_CAPTUR,
  RENAULT_MEGANE,
  SEAT_ARONA,
  SEAT_ATECA,
  SEAT_IBIZA,
  SEAT_LEON,
  TOYOTA_GT86,
  TOYOTA_SUPRA,
  VOLKSWAGEN_GOLF,
  VOLKSWAGEN_POLO,
  VOLKSWAGEN_TIGUAN,
  VOLKSWAGEN_T_ROC,
};
