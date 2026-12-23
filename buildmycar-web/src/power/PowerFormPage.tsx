import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import { STATUSES } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, Select, TextField } from '../ui/Form';
import { formatCost, today } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit, type FieldErrors } from '../ui/useSubmit';
import { parsePower, powerToEdit, SOURCES, type PowerGain, type PowerPart, type Source } from './power';
import './power.css';

const INVALID_POWER = 'Escribe una potencia como 150 o 150,5';

/** El id de la dirección es el del coche al crear, y el de la mejora al editar. */
export function PowerFormPage({ editing }: { editing?: boolean }) {
  const id = useRouteId();
  const loaded = useLoad(`power form ${editing} ${id}`, async () => {
    const gain = editing ? await api.get<PowerGain>(`/power-gains/${id}`) : undefined;
    const carId = gain?.carId ?? id;
    return { gain, carId, parts: await api.get<PowerPart[]>(`/cars/${carId}/power-gains/parts`) };
  });
  return loaded.data ? <PowerForm {...loaded.data} /> : <Pending of={loaded} />;
}

function PowerForm({ gain, carId, parts }: { gain?: PowerGain; carId: number; parts: PowerPart[] }) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [before, setBefore] = useState(gain ? powerToEdit(gain.result.powerBefore) : '');
  const [after, setAfter] = useState(
    gain && gain.result.powerAfter !== null ? powerToEdit(gain.result.powerAfter) : '',
  );
  const [source, setSource] = useState<Source>(gain?.source ?? 'DYNO');
  const [measuredOn, setMeasuredOn] = useState(gain?.measuredOn ?? today());
  const [chosen, setChosen] = useState(() => new Set(gain?.parts.map((part) => part.id)));
  const list = `/coches/${carId}/potencia`;
  const leave = () => navigate(list, { replace: true });

  function toggle(id: number) {
    const next = new Set(chosen);
    if (!next.delete(id)) {
      next.add(id);
    }
    setChosen(next);
  }

  function save() {
    const powerBefore = parsePower(before.trim());
    const powerAfter = parsePower(after.trim());
    const invalid: FieldErrors = {};
    if (before.trim() && powerBefore === undefined) {
      invalid.powerBefore = INVALID_POWER;
    }
    if (after.trim() && powerAfter === undefined) {
      invalid.powerAfter = INVALID_POWER;
    }
    if (Object.keys(invalid).length > 0) {
      form.reject(invalid);
      return;
    }
    const data = { powerBefore, powerAfter, source, measuredOn: measuredOn || null, modificationIds: [...chosen] };
    form.run(async () => {
      if (gain) {
        await api.put(`/power-gains/${gain.id}`, data);
      } else {
        await api.post(`/cars/${carId}/power-gains`, data);
      }
      leave();
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={gain ? 'Editar mejora' : 'Añadir mejora'}
      back={{ to: list, label: 'Potencia por euro' }}
      actions={
        gain && (
          <DeleteButton
            title="¿Borrar esta mejora?"
            message="Se borran sus cifras de potencia. Las piezas se quedan en sus proyectos."
            onDelete={async () => {
              await api.delete(`/power-gains/${gain.id}`);
              leave();
            }}
          />
        )
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        <TextField
          label="Potencia antes (CV)"
          name="powerBefore"
          inputMode="decimal"
          maxLength={6}
          errors={errors}
          value={before}
          onChange={setBefore}
        />
        <TextField
          label="Potencia después (CV)"
          name="powerAfter"
          inputMode="decimal"
          maxLength={6}
          help="Puedes dejarla vacía y ponerla cuando la midas."
          errors={errors}
          value={after}
          onChange={setAfter}
        />
        <Select
          label="¿De dónde salen los CV?"
          name="source"
          options={SOURCES}
          help="Si es un banco, usa el mismo antes y después, y compara siempre a la rueda o siempre al motor."
          errors={errors}
          value={source}
          onChange={(value) => value && setSource(value)}
        />
        <TextField
          label="Fecha"
          name="measuredOn"
          type="date"
          max={today()}
          errors={errors}
          value={measuredOn}
          onChange={setMeasuredOn}
        />
        <fieldset className="power-parts">
          <legend>¿Qué piezas dieron esos CV?</legend>
          {parts.length === 0 ? (
            <p className="soft">
              Este coche todavía no tiene modificaciones. Añádelas a un proyecto y elígelas aquí después.
            </p>
          ) : (
            parts.map((part) => (
              <label key={part.id} className="check">
                <input type="checkbox" checked={chosen.has(part.id)} onChange={() => toggle(part.id)} />
                <span>
                  {part.name}
                  <span className="soft">
                    {part.projectName} · {STATUSES[part.status]} ·{' '}
                    {part.actualTotal === null ? 'sin coste real' : formatCost(part.actualTotal)}
                  </span>
                </span>
              </label>
            ))
          )}
        </fieldset>
      </Form>
    </Page>
  );
}
