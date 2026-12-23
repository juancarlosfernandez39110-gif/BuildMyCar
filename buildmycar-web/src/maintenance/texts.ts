import { formatDate, today } from '../ui/format';
import { MAINTENANCE_TYPES, type MaintenanceRecord, type Reminder } from './types';

const KM = new Intl.NumberFormat('es-ES', { useGrouping: 'always' });

export const INVALID_KM = 'Escribe los kilómetros solo con cifras, como 95000';

export const formatKm = (km: number) => `${KM.format(km)}\u00a0km`;

/** Admite el punto de los miles, como 95.000. Undefined si no son kilómetros. */
export function parseKm(text: string): number | undefined {
  return /^(\d{1,7}|\d{1,3}(\.\d{3}){1,2})$/.test(text) ? Number(text.replaceAll('.', '')) : undefined;
}

export const titleOf = ({ type, name }: Pick<Reminder | MaintenanceRecord, 'type' | 'name'>) =>
  name ?? MAINTENANCE_TYPES[type];

/** Por ejemplo: «Toca el 3 de marzo de 2027 · A los 95.000 km (faltan 800 km)». */
export function dueText({ dueOn, dueKm, kmLeft }: Reminder): string {
  const texts = [];
  if (dueOn) {
    const now = today();
    texts.push(dueOn === now ? 'Toca hoy' : `${dueOn < now ? 'Venció' : 'Toca'} el ${formatDate(dueOn)}`);
  }
  if (dueKm !== null) {
    const left =
      kmLeft === null ? '' : kmLeft > 0 ? ` (faltan ${formatKm(kmLeft)})` : ` (pasados ${formatKm(-kmLeft)})`;
    texts.push(`A los ${formatKm(dueKm)}${left}`);
  }
  return texts.join(' · ');
}

/** Por ejemplo: «Se repite cada 12 meses o 15.000 km». Null si no se repite. */
export function repeatText({ everyMonths, everyKm }: Reminder): string | null {
  const every = [];
  if (everyMonths !== null) {
    every.push(everyMonths === 1 ? '1 mes' : `${everyMonths} meses`);
  }
  if (everyKm !== null) {
    every.push(formatKm(everyKm));
  }
  return every.length > 0 ? `Se repite cada ${every.join(' o ')}` : null;
}
