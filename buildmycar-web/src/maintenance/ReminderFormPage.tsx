import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, Select, TextField, textOrNull } from '../ui/Form';
import { parseInteger } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit, type FieldErrors } from '../ui/useSubmit';
import { INVALID_KM, parseKm } from './texts';
import { MAINTENANCE_TYPES, type MaintenanceType, type Reminder } from './types';

const HELP: Partial<Record<MaintenanceType, string>> = {
  OIL: 'Cada coche tiene su intervalo: míralo en el manual o en la etiqueta del último cambio.',
  ITV: 'La fecha está en la pegatina o en la ficha técnica. En un turismo se pasa cada 2 años entre los 4 y los 10, y cada año después.',
  TIMING_BELT: 'Si se rompe puede dañar el motor. El manual dice cada cuánto se cambia.',
};

/** El id de la dirección es el del coche al crear, y el del aviso al editar. */
export function ReminderFormPage({ editing }: { editing?: boolean }) {
  const id = useRouteId();
  return editing ? <EditReminder id={id} /> : <ReminderForm carId={id} />;
}

function EditReminder({ id }: { id: number }) {
  const loaded = useLoad(`reminder ${id}`, () => api.get<Reminder>(`/maintenance/reminders/${id}`));
  return loaded.data ? <ReminderForm carId={loaded.data.carId} reminder={loaded.data} /> : <Pending of={loaded} />;
}

const textOf = (value: number | null | undefined) => (value == null ? '' : String(value));

function ReminderForm({ carId, reminder }: { carId: number; reminder?: Reminder }) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [type, setType] = useState<MaintenanceType | ''>(reminder?.type ?? '');
  const [name, setName] = useState(reminder?.name ?? '');
  const [dueOn, setDueOn] = useState(reminder?.dueOn ?? '');
  const [dueKm, setDueKm] = useState(textOf(reminder?.dueKm));
  const [everyMonths, setEveryMonths] = useState(textOf(reminder?.everyMonths));
  const [everyKm, setEveryKm] = useState(textOf(reminder?.everyKm));
  const list = `/coches/${carId}/mantenimiento`;
  const leave = () => navigate(list, { replace: true });

  function save() {
    const numbers = {
      dueKm: parseKm(dueKm.trim()),
      everyMonths: parseInteger(everyMonths.trim()),
      everyKm: parseKm(everyKm.trim()),
    };
    const invalid: FieldErrors = {};
    if (dueKm.trim() && numbers.dueKm === undefined) {
      invalid.dueKm = INVALID_KM;
    }
    if (everyMonths.trim() && numbers.everyMonths === undefined) {
      invalid.everyMonths = 'Escribe un número entero';
    }
    if (everyKm.trim() && numbers.everyKm === undefined) {
      invalid.everyKm = INVALID_KM;
    }
    if (Object.keys(invalid).length > 0) {
      form.reject(invalid);
      return;
    }
    const data = {
      type: type || null,
      name: type === 'OTHER' ? textOrNull(name) : null,
      dueOn: dueOn || null,
      ...numbers,
    };
    form.run(async () => {
      if (reminder) {
        await api.put(`/maintenance/reminders/${reminder.id}`, data);
      } else {
        await api.post(`/cars/${carId}/maintenance/reminders`, data);
      }
      leave();
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={reminder ? 'Editar aviso' : 'Añadir aviso'}
      back={{ to: list, label: 'Volver al mantenimiento' }}
      actions={
        reminder && (
          <DeleteButton
            title="¿Borrar este aviso?"
            message="Dejaremos de avisarte. Lo que ya está en el historial no se borra."
            onDelete={async () => {
              await api.delete(`/maintenance/reminders/${reminder.id}`);
              leave();
            }}
          />
        )
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        <Select
          label="Qué toca"
          name="type"
          options={MAINTENANCE_TYPES}
          empty="Elige una opción"
          help={type ? HELP[type] : undefined}
          errors={errors}
          value={type}
          onChange={setType}
        />
        {type === 'OTHER' && (
          <TextField label="Nombre" name="name" maxLength={100} errors={errors} value={name} onChange={setName} />
        )}
        <TextField
          label="Fecha"
          name="dueOn"
          type="date"
          help="Pon una fecha, unos kilómetros o las dos cosas. Te avisaremos con lo que llegue antes."
          errors={errors}
          value={dueOn}
          onChange={setDueOn}
        />
        <TextField
          label="Kilómetros (opcional)"
          name="dueKm"
          inputMode="numeric"
          maxLength={9}
          errors={errors}
          value={dueKm}
          onChange={setDueKm}
        />
        <TextField
          label="Se repite cada (meses, opcional)"
          name="everyMonths"
          inputMode="numeric"
          maxLength={3}
          errors={errors}
          value={everyMonths}
          onChange={setEveryMonths}
        />
        <TextField
          label="Se repite cada (km, opcional)"
          name="everyKm"
          inputMode="numeric"
          maxLength={7}
          errors={errors}
          value={everyKm}
          onChange={setEveryKm}
        />
      </Form>
    </Page>
  );
}
