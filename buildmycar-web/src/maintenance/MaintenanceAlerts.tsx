import { Link } from 'react-router';
import { api } from '../api/client';
import { useLoad } from '../ui/useLoad';
import { StatusBadge } from './StatusBadge';
import { dueText, titleOf } from './texts';
import type { CarReminder } from './types';
import './maintenance.css';

/** Lo que toca pronto o ya ha pasado, en todos los coches. Sin nada pendiente no ocupa sitio. */
export function MaintenanceAlerts() {
  const reminders = useLoad('reminders', () => api.get<CarReminder[]>('/maintenance/reminders'));
  if (reminders.error) {
    return <p className="soft due-alerts">No se han podido cargar los avisos de mantenimiento.</p>;
  }
  const pending = reminders.data?.filter(({ reminder }) => reminder.status !== 'OK') ?? [];
  if (pending.length === 0) {
    return null;
  }
  return (
    <section className="due-alerts" aria-label="Avisos de mantenimiento">
      <ul className="list">
        {pending.map(({ brand, model, reminder }) => (
          <li key={reminder.id}>
            <Link className="card card-body due-row" to={`/coches/${reminder.carId}/mantenimiento`}>
              <div>
                <h3>
                  {titleOf(reminder)} <StatusBadge status={reminder.status} />
                </h3>
                <p className="soft">
                  {brand} {model} · {dueText(reminder)}
                </p>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </section>
  );
}
