/** Números, importes y fechas tal como se escriben en España. */

// «always»: sin él, en español 1200 se escribe sin el punto de los miles.
const COST = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR', useGrouping: 'always' });
const PERCENT = new Intl.NumberFormat('es-ES', { style: 'percent', maximumFractionDigits: 1 });
const LONG_DATE = new Intl.DateTimeFormat('es-ES', { dateStyle: 'long', timeZone: 'UTC' });
const DAY = new Intl.DateTimeFormat('es-ES', { dateStyle: 'long' });

export const formatCost = (cost: number) => COST.format(cost);

/** Recibe 59.7, no 0.597. */
export const formatPercent = (percent: number) => PERCENT.format(percent / 100);

/** Recibe un día como 2026-03-14. */
export const formatDate = (day: string) => LONG_DATE.format(new Date(`${day}T00:00:00Z`));

/** Día de un momento, en la zona horaria del usuario. */
export const formatDay = (moment: string) => DAY.format(new Date(moment));

/** Importe para editarlo, por ejemplo 120,50. */
export const costToEdit = (cost: number) => cost.toFixed(2).replace('.', ',');

/** Admite coma o punto decimal. Undefined si no es un importe válido. */
export function parseCost(text: string): number | undefined {
  return /^\d{1,8}([.,]\d{1,2})?$/.test(text) ? Number(text.replace(',', '.')) : undefined;
}

export function parseInteger(text: string): number | undefined {
  return /^\d{1,9}$/.test(text) ? Number(text) : undefined;
}

/** Hoy en la zona horaria del usuario, como 2026-03-14. */
export function today(): string {
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`;
}
