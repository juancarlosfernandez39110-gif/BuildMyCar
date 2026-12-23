import { Link } from 'react-router';
import { api } from '../api/client';
import { formatCost } from '../ui/format';
import { useLoad } from '../ui/useLoad';
import { StatusBadge } from './StatusBadge';
import { dueText, titleOf } from './texts';
import type { Maintenance } from './types';
import './maintenance.css';

/** Resumen para la ficha del coche: lo próximo que toca y el gasto junto al de las modificaciones. */
export function MaintenanceSummary({ carId }: { carId: number }) {
  const loaded = useLoad(`maintenance ${carId}`, () => api.get<Maintenance>(`/cars/${carId}/maintenance`));
  const next = loaded.data?.reminders[0];
  const spending = loaded.data?.spending;

  return (
    <section className="card card-body budget due-summary">
      <h2>Mantenimiento</h2>
      {loaded.error && <p className="error">{loaded.error}</p>}
      {loaded.data && !next && <p className="soft">Apunta la ITV, el seguro o el aceite y te avisaremos.</p>}
      {next && (
        <>
          <h3>
            {titleOf(next)} <StatusBadge status={next.status} />
          </h3>
          <p className="soft">{dueText(next)}</p>
        </>
      )}
      {spending && spending.maintenance > 0 && (
        <dl>
          <div>
            <dt>Gastado en mantenimiento</dt>
            <dd>{formatCost(spending.maintenance)}</dd>
          </div>
          <div>
            <dt>Total con modificaciones</dt>
            <dd>{formatCost(spending.total)}</dd>
          </div>
        </dl>
      )}
      <Link className="link" to={`/coches/${carId}/mantenimiento`}>
        Ver mantenimiento
      </Link>
    </section>
  );
}
