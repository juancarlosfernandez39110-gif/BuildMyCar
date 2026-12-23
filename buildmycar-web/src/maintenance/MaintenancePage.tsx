import { useState } from 'react';
import { Link } from 'react-router';
import { api } from '../api/client';
import { Form, TextField } from '../ui/Form';
import { formatCost, formatDate } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { StatusBadge } from './StatusBadge';
import { dueText, formatKm, INVALID_KM, parseKm, repeatText, titleOf } from './texts';
import type { Maintenance, MaintenanceRecord, Mileage, Reminder } from './types';
import './maintenance.css';

/** Avisos, historial, kilómetros y gasto de mantenimiento de un coche. */
export function MaintenancePage() {
  const id = useRouteId();
  const loaded = useLoad(`maintenance ${id}`, () => api.get<Maintenance>(`/cars/${id}/maintenance`));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { mileage, reminders, records, spending } = loaded.data;

  return (
    <Page title="Mantenimiento" back={{ to: `/coches/${id}`, label: 'Volver al coche' }}>
      <div className="columns">
        <div className="due-sections">
          <section>
            <div className="section-head">
              <h2>Avisos</h2>
              <Link className="button" to={`/coches/${id}/avisos/nuevo`}>
                Añadir aviso
              </Link>
            </div>
            {reminders.length === 0 ? (
              <p className="empty">
                Todavía no hay avisos. Añade la ITV, el seguro o el aceite y te avisaremos un mes o 1.000 km antes.
              </p>
            ) : (
              <ul className="list">
                {reminders.map((reminder) => (
                  <ReminderRow key={reminder.id} reminder={reminder} />
                ))}
              </ul>
            )}
          </section>
          <section>
            <div className="section-head">
              <h2>Historial</h2>
              <Link className="button button-quiet" to={`/coches/${id}/mantenimiento/nuevo`}>
                Apuntar gasto
              </Link>
            </div>
            {records.length === 0 ? (
              <p className="empty">Aquí verás lo que ya has hecho y lo que costó.</p>
            ) : (
              <ul className="list">
                {records.map((record) => (
                  <RecordRow key={record.id} record={record} />
                ))}
              </ul>
            )}
          </section>
        </div>
        <aside className="due-sections">
          <MileageCard key={mileage.km} carId={id} mileage={mileage} onSaved={loaded.reload} />
          <section className="card card-body budget">
            <h2>Gasto del coche</h2>
            <dl>
              <div>
                <dt>Mantenimiento</dt>
                <dd>{formatCost(spending.maintenance)}</dd>
              </div>
              <div>
                <dt>Modificaciones</dt>
                <dd>{formatCost(spending.modifications)}</dd>
              </div>
              <div className="due-total">
                <dt>Total</dt>
                <dd>{formatCost(spending.total)}</dd>
              </div>
            </dl>
            <p className="soft">El mantenimiento no cambia el presupuesto de tus proyectos.</p>
          </section>
        </aside>
      </div>
    </Page>
  );
}

function ReminderRow({ reminder }: { reminder: Reminder }) {
  const repeat = repeatText(reminder);
  return (
    <li className="card card-body due-row">
      <div>
        <h3>
          {titleOf(reminder)} <StatusBadge status={reminder.status} />
        </h3>
        <p className="soft">{dueText(reminder)}</p>
        {repeat && <p className="soft">{repeat}</p>}
      </div>
      <div className="actions">
        <Link className="button button-quiet" to={`/avisos/${reminder.id}/hecho`}>
          Ya está hecho
        </Link>
        <Link className="link" to={`/avisos/${reminder.id}`} aria-label={`Editar el aviso: ${titleOf(reminder)}`}>
          Editar
        </Link>
      </div>
    </li>
  );
}

function RecordRow({ record }: { record: MaintenanceRecord }) {
  return (
    <li>
      <Link className="card card-body due-row" to={`/mantenimiento/${record.id}`}>
        <div>
          <h3>{titleOf(record)}</h3>
          <p className="soft">
            {formatDate(record.doneOn)}
            {record.km !== null && ` · ${formatKm(record.km)}`}
          </p>
        </div>
        <p className="costs">{formatCost(record.cost)}</p>
      </Link>
    </li>
  );
}

function MileageCard({ carId, mileage, onSaved }: { carId: number; mileage: Mileage; onSaved: () => void }) {
  const form = useSubmit();
  const [km, setKm] = useState(mileage.km === null ? '' : String(mileage.km));

  function save() {
    const value = parseKm(km.trim());
    if (km.trim() && value === undefined) {
      form.reject({ km: INVALID_KM });
      return;
    }
    form.run(async () => {
      await api.put(`/cars/${carId}/mileage`, { km: value });
      onSaved();
    });
  }

  return (
    <section className="card card-body">
      <Form form={form} onSubmit={save} submitLabel="Actualizar">
        <TextField
          label="Kilómetros del coche"
          name="km"
          inputMode="numeric"
          maxLength={9}
          errors={form.fieldErrors}
          help={
            mileage.updatedOn
              ? `Actualizados el ${formatDate(mileage.updatedOn)}. Ponlos al día para que los avisos por kilómetros acierten.`
              : 'Ponlos para recibir los avisos por kilómetros.'
          }
          value={km}
          onChange={setKm}
        />
      </Form>
    </section>
  );
}
