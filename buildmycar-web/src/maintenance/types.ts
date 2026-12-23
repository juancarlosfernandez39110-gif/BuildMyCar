/** Datos de mantenimiento, tal como los envía la API. */

export const MAINTENANCE_TYPES = {
  OIL: 'Cambio de aceite',
  SERVICE: 'Revisión',
  ITV: 'ITV',
  INSURANCE: 'Seguro',
  ROAD_TAX: 'Impuesto de circulación',
  TYRES: 'Neumáticos',
  BRAKES: 'Frenos',
  TIMING_BELT: 'Correa de distribución',
  BATTERY: 'Batería',
  REPAIR: 'Reparación',
  OTHER: 'Otro',
} as const;
export type MaintenanceType = keyof typeof MAINTENANCE_TYPES;

export interface Reminder {
  id: number;
  carId: number;
  type: MaintenanceType;
  /** Solo en el tipo OTHER. */
  name: string | null;
  dueOn: string | null;
  dueKm: number | null;
  everyMonths: number | null;
  everyKm: number | null;
  status: 'OVERDUE' | 'SOON' | 'OK';
  /** Negativo si ya se han pasado; null si no hay kilómetros con los que compararlo. */
  kmLeft: number | null;
}

export interface CarReminder {
  brand: string;
  model: string;
  reminder: Reminder;
}

export interface MaintenanceRecord {
  id: number;
  carId: number;
  type: MaintenanceType;
  name: string | null;
  doneOn: string;
  km: number | null;
  cost: number;
}

export interface Mileage {
  km: number | null;
  updatedOn: string | null;
}

export interface Maintenance {
  mileage: Mileage;
  reminders: Reminder[];
  records: MaintenanceRecord[];
  spending: { maintenance: number; modifications: number; total: number };
}
