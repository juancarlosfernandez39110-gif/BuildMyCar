import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import { CATEGORIES, STATUSES, type Category, type Modification, type Status } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, INVALID_COST, Select, TextField, textOrNull } from '../ui/Form';
import { costToEdit, parseCost, parseInteger } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit, type FieldErrors } from '../ui/useSubmit';

/** El id de la dirección es el del proyecto al crear, y el de la modificación al editar. */
export function ModificationFormPage({ editing }: { editing?: boolean }) {
  const id = useRouteId();
  return editing ? <EditModification id={id} /> : <ModificationForm projectId={id} />;
}

function EditModification({ id }: { id: number }) {
  const loaded = useLoad(`modification ${id}`, () => api.get<Modification>(`/modifications/${id}`));
  return loaded.data ? (
    <ModificationForm projectId={loaded.data.projectId} modification={loaded.data} />
  ) : (
    <Pending of={loaded} />
  );
}

function ModificationForm({ projectId, modification }: { projectId: number; modification?: Modification }) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [name, setName] = useState(modification?.name ?? '');
  const [category, setCategory] = useState<Category | ''>(modification?.category ?? '');
  const [status, setStatus] = useState<Status>(modification?.status ?? 'PLANNED');
  const [quantity, setQuantity] = useState(String(modification?.quantity ?? 1));
  const [plannedCost, setPlannedCost] = useState(modification ? costToEdit(modification.plannedCost) : '');
  const [actualCost, setActualCost] = useState(
    modification && modification.actualCost !== null ? costToEdit(modification.actualCost) : '',
  );
  const project = `/proyectos/${projectId}`;
  const leave = () => navigate(project, { replace: true });

  function save() {
    // En una pieza planificada el coste real no se ve ni se envía: todavía no se ha pagado nada.
    const texts = {
      quantity: quantity.trim(),
      plannedCost: plannedCost.trim(),
      actualCost: status === 'PLANNED' ? '' : actualCost.trim(),
    };
    const numbers = {
      quantity: parseInteger(texts.quantity),
      plannedCost: parseCost(texts.plannedCost),
      actualCost: parseCost(texts.actualCost),
    };
    const invalid: FieldErrors = {};
    if (texts.quantity && numbers.quantity === undefined) {
      invalid.quantity = 'Escribe un número entero';
    }
    if (texts.plannedCost && numbers.plannedCost === undefined) {
      invalid.plannedCost = INVALID_COST;
    }
    if (texts.actualCost && numbers.actualCost === undefined) {
      invalid.actualCost = INVALID_COST;
    }
    if (Object.keys(invalid).length > 0) {
      form.reject(invalid);
      return;
    }
    const data = { name: textOrNull(name), category: category || null, status, ...numbers };
    form.run(async () => {
      if (modification) {
        await api.put(`/modifications/${modification.id}`, data);
      } else {
        await api.post(`/projects/${projectId}/modifications`, data);
      }
      leave();
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={modification ? 'Editar modificación' : 'Añadir modificación'}
      back={{ to: project, label: 'Volver al proyecto' }}
      actions={
        modification && (
          <DeleteButton
            title="¿Borrar esta modificación?"
            message="No se puede recuperar. Si solo has cambiado de idea, puedes marcarla como descartada."
            onDelete={async () => {
              await api.delete(`/modifications/${modification.id}`);
              leave();
            }}
          />
        )
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        <TextField label="Nombre" name="name" maxLength={100} errors={errors} value={name} onChange={setName} />
        <Select
          label="Categoría"
          name="category"
          options={CATEGORIES}
          empty="Elige una categoría"
          errors={errors}
          value={category}
          onChange={setCategory}
        />
        <Select
          label="Estado"
          name="status"
          options={STATUSES}
          errors={errors}
          value={status}
          onChange={(value) => value && setStatus(value)}
        />
        <TextField
          label="Cantidad"
          name="quantity"
          inputMode="numeric"
          maxLength={4}
          errors={errors}
          value={quantity}
          onChange={setQuantity}
        />
        <TextField
          label="Coste previsto por unidad (€)"
          name="plannedCost"
          inputMode="decimal"
          errors={errors}
          value={plannedCost}
          onChange={setPlannedCost}
        />
        {status !== 'PLANNED' && (
          <TextField
            label="Coste real por unidad (€)"
            name="actualCost"
            inputMode="decimal"
            errors={errors}
            value={actualCost}
            onChange={setActualCost}
          />
        )}
      </Form>
    </Page>
  );
}
