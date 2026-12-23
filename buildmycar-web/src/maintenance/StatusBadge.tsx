import type { Reminder } from './types';
import './maintenance.css';

/** Nada si todavía queda tiempo. */
export function StatusBadge({ status }: Pick<Reminder, 'status'>) {
  if (status === 'OK') {
    return null;
  }
  return status === 'OVERDUE' ? (
    <span className="due-badge due-badge-over">Ya toca</span>
  ) : (
    <span className="due-badge">Pronto</span>
  );
}
