import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import { api } from '../api/client';
import { CATEGORIES, type Category, type Part } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, INVALID_COST, Select, TextField, textOrNull } from '../ui/Form';
import { costToEdit, parseCost } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { SaveWish } from '../wishlist/SaveWish';

/** Alta y edición de una pieza personal. */
export function PartFormPage({ editing }: { editing?: boolean }) {
  return editing ? <EditPart /> : <PartForm />;
}

function EditPart() {
  const id = useRouteId();
  const part = useLoad(`part ${id}`, () => api.get<Part>(`/parts/${id}`));
  return part.data ? <PartForm part={part.data} /> : <Pending of={part} />;
}

function PartForm({ part }: { part?: Part }) {
  const navigate = useNavigate();
  const [search] = useSearchParams();
  const form = useSubmit();
  const [brand, setBrand] = useState(part?.brand ?? '');
  const [name, setName] = useState(part?.name ?? '');
  const [category, setCategory] = useState<Category | ''>(part?.category ?? '');
  const [price, setPrice] = useState(part ? costToEdit(part.price) : '');
  const [url, setUrl] = useState(part?.url ?? '');

  // Si se creó mientras se elegía una pieza para un proyecto, se vuelve a esa elección.
  const project = search.get('proyecto') ?? '';
  const list = /^\d+$/.test(project) ? `/proyectos/${project}/piezas` : '/catalogo';
  const leave = () => navigate(list, { replace: true });

  function save() {
    const priceText = price.trim();
    const parsedPrice = parseCost(priceText);
    if (priceText && parsedPrice === undefined) {
      form.reject({ price: INVALID_COST });
      return;
    }
    const data = {
      brand: textOrNull(brand),
      name: textOrNull(name),
      category: category || null,
      price: parsedPrice ?? null,
      url: textOrNull(url),
    };
    form.run(async () => {
      if (part) {
        await api.put(`/parts/${part.id}`, data);
      } else {
        await api.post('/parts', data);
      }
      leave();
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={part ? 'Editar pieza' : 'Crear pieza'}
      back={{ to: list, label: 'Volver a las piezas' }}
      actions={
        part && (
          <>
            <SaveWish partId={part.id} />
            <DeleteButton
              title="¿Borrar esta pieza?"
              message="También saldrá de tu lista de deseos. Los proyectos donde ya la has añadido no cambian."
              onDelete={async () => {
                await api.delete(`/parts/${part.id}`);
                leave();
              }}
            />
          </>
        )
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        <TextField label="Marca (opcional)" name="brand" maxLength={30} errors={errors} value={brand} onChange={setBrand} />
        <TextField label="Nombre" name="name" maxLength={60} errors={errors} value={name} onChange={setName} />
        <Select
          label="Categoría"
          name="category"
          options={CATEGORIES}
          empty="Elige una categoría"
          errors={errors}
          value={category}
          onChange={setCategory}
        />
        <TextField
          label="Precio por unidad (€)"
          name="price"
          inputMode="decimal"
          errors={errors}
          value={price}
          onChange={setPrice}
        />
        <TextField
          label="Enlace (opcional)"
          name="url"
          type="url"
          maxLength={500}
          errors={errors}
          value={url}
          onChange={setUrl}
        />
      </Form>
    </Page>
  );
}
