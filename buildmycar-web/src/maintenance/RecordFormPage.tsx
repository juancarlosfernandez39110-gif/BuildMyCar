import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, INVALID_COST, Select, TextField, textOrNull } from '../ui/Form';
import { costToEdit, parseCost, today } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit, type FieldErrors } from '../ui/useSubmit';
import { INVALID_KM, parseKm, titleOf } from './texts';
import { MAINTENANCE_TYPES, type MaintenanceRecord, type MaintenanceType, type Reminder } from './types';

/** Según «of», el id de la dirección es el del coche, el del aviso que ya está hecho o el de lo apuntado. */
export function RecordFormPage({ of }: { of: 'car' | 'reminder' | 'record' }) {
  const id = useRouteId();
  switch (of) {
    case 'car':
      return <RecordForm carId={id} />;
    case 'reminder':
      return <MarkDone id={id} />;
    case 'record':
      return <EditRecord id={id} />;
  }
}

function MarkDone({ id }: { id: number }) {
  const loaded = useLoad(`reminder ${id}`, () => api.get<Reminder>(`/maintenance/reminders/${id}`));
  return loaded.data ? <RecordForm carId={loaded.data.carId} reminder={loaded.data} /> : <Pending of={loaded} />;
}

function EditRecord({ id }: { id: number }) {
  const loaded = useLoad(`record ${id}`, () => api.get<MaintenanceRecord>(`/maintenance/records/${id}`));
  return loaded.data ? <RecordForm carId={loaded.data.carId} record={loaded.data} /> : <Pending of={loaded} />;
}

interface RecordFormProps {
  carId: number;
  reminder?: Reminder;
  record?: MaintenanceRecord;
}

function RecordForm({ carId, reminder, record }: RecordFormProps) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [type, setType] = useState<MaintenanceType | ''>(record?.type ?? '');
  const [name, setName] = useState(record?.name ?? '');
  const [doneOn, setDoneOn] = useState(record?.doneOn ?? today());
  const [km, setKm] = useState(record && record.km !== null ? String(record.km) : '');
  const [cost, setCost] = useState(record ? costToEdit(record.cost) : '');
  const list = `/coches/${carId}/mantenimiento`;
  const leave = () => navigate(list, { replace: true });
  const repeats = reminder && (reminder.everyMonths !== null || reminder.everyKm !== null);

  function save() {
    const numbers = { km: parseKm(km.trim()), cost: parseCost(cost.trim()) };
    const invalid: FieldErrors = {};
    if (km.trim() && numbers.km === undefined) {
      invalid.km = INVALID_KM;
    }
    if (cost.trim() && numbers.cost === undefined) {
      invalid.cost = INVALID_COST;
    }
    if (Object.keys(invalid).length > 0) {
      form.reject(invalid);
      return;
    }
    const done = { doneOn: doneOn || null, ...numbers };
    const data = { type: type || null, name: type === 'OTHER' ? textOrNull(name) : null, ...done };
    form.run(async () => {
      if (reminder) {
        await api.post(`/maintenance/reminders/${reminder.id}/done`, done);
      } else if (record) {
        await api.put(`/maintenance/records/${record.id}`, data);
      } else {
        await api.post(`/cars/${carId}/maintenance/records`, data);
      }
      leave();
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={reminder ? `Hecho: ${titleOf(reminder)}` : record ? 'Editar gasto' : 'Apuntar gasto'}
      back={{ to: list, label: 'Volver al mantenimiento' }}
      actions={
        record && (
          <DeleteButton
            title="¿Borrar este gasto?"
            message="Dejará de sumar en el gasto del coche. No se puede recuperar."
            onDelete={async () => {
              await api.delete(`/maintenance/records/${record.id}`);
              leave();
            }}
          />
        )
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        {reminder ? (
          <p className="soft">
            {repeats
              ? 'Lo guardaremos en el historial y prepararemos el próximo aviso.'
              : 'Lo guardaremos en el historial y quitaremos el aviso, porque no se repite.'}
          </p>
        ) : (
          <Select
            label="Qué se ha hecho"
            name="type"
            options={MAINTENANCE_TYPES}
            empty="Elige una opción"
            errors={errors}
            value={type}
            onChange={setType}
          />
        )}
        {type === 'OTHER' && (
          <TextField label="Nombre" name="name" maxLength={100} errors={errors} value={name} onChange={setName} />
        )}
        <TextField
          label="Fecha"
          name="doneOn"
          type="date"
          max={today()}
          errors={errors}
          value={doneOn}
          onChange={setDoneOn}
        />
        <TextField
          label="Kilómetros del coche ese día (opcional)"
          name="km"
          inputMode="numeric"
          maxLength={9}
          errors={errors}
          value={km}
          onChange={setKm}
        />
        <TextField
          label="Coste (€)"
          name="cost"
          inputMode="decimal"
          help="Si no te ha costado nada, pon 0."
          errors={errors}
          value={cost}
          onChange={setCost}
        />
      </Form>
    </Page>
  );
}
