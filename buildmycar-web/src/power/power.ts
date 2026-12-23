import type { Category, Status } from '../api/types';

/** Datos de potencia tal como los envía la API. Las cuentas las hace el servidor; la web solo las muestra. */

export const SOURCES = {
  DYNO: 'Banco de potencia',
  MANUFACTURER: 'Datos del fabricante',
  ESTIMATE: 'Estimación mía',
} as const;
export type Source = keyof typeof SOURCES;

export interface PowerPerEuro {
  powerBefore: number;
  powerAfter: number | null;
  gain: number | null;
  /** Null si alguna pieza no tiene coste real. */
  cost: number | null;
  /** Los dos son null si no se pueden calcular. */
  costPerHp: number | null;
  hpPer100Euros: number | null;
}

export interface PowerPart {
  id: number;
  name: string;
  projectName: string;
  category: Category;
  status: Status;
  actualTotal: number | null;
}

export interface PowerGain {
  id: number;
  carId: number;
  source: Source;
  measuredOn: string;
  result: PowerPerEuro;
  parts: PowerPart[];
}

export interface CarPower {
  total: PowerPerEuro | null;
  bestId: number | null;
  gains: PowerGain[];
}

const POWER = new Intl.NumberFormat('es-ES', { maximumFractionDigits: 1, useGrouping: 'always' });

export const formatPower = (power: number) => `${POWER.format(power)} CV`;

export const powerToEdit = (power: number) => String(power).replace('.', ',');

/** Admite coma o punto decimal. Undefined si no es una potencia válida. */
export function parsePower(text: string): number | undefined {
  return /^\d{1,4}([.,]\d)?$/.test(text) ? Number(text.replace(',', '.')) : undefined;
}

/** Por qué no hay CV por euro, o null si los hay. */
export function missingReason(result: PowerPerEuro, parts: number): string | null {
  if (result.costPerHp !== null) {
    return null;
  }
  if (result.gain === null) {
    return 'Falta la potencia de después.';
  }
  if (result.gain <= 0) {
    return 'No has ganado potencia, así que no hay CV por euro.';
  }
  if (parts === 0) {
    return 'Elige las piezas de esta mejora para saber cuánto te costó cada CV.';
  }
  return result.cost === null
    ? 'Falta el coste real de alguna pieza. Ponlo en su proyecto, al marcarla como comprada o instalada.'
    : 'Las piezas no te han costado nada.';
}
