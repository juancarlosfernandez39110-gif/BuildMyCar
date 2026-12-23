import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import type { Car, CarBrand } from '../api/types';
import { Form, TextArea, TextField, textOrNull } from '../ui/Form';
import { parseInteger } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { SuggestField } from '../ui/SuggestField';
import { same } from '../ui/suggestions';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';

export function CarFormPage({ editing }: { editing?: boolean }) {
  return editing ? <EditCar /> : <CarForm />;
}

function EditCar() {
  const id = useRouteId();
  const car = useLoad(`car ${id}`, () => api.get<Car>(`/cars/${id}`));
  return car.data ? <CarForm car={car.data} /> : <Pending of={car} />;
}

function CarForm({ car }: { car?: Car }) {
  const navigate = useNavigate();
  const form = useSubmit();
  // Son una ayuda: si no llegan, se escribe la marca y el modelo sin sugerencias.
  const brands = useLoad('car-models', () => api.get<CarBrand[]>('/car-models')).data ?? [];
  const [brand, setBrand] = useState(car?.brand ?? '');
  const [model, setModel] = useState(car?.model ?? '');
  const [year, setYear] = useState(car ? String(car.year) : '');
  const [engine, setEngine] = useState(car?.engine ?? '');
  const [licensePlate, setLicensePlate] = useState(car?.licensePlate ?? '');
  const [notes, setNotes] = useState(car?.notes ?? '');

  function save() {
    const yearText = year.trim();
    const parsedYear = parseInteger(yearText);
    if (yearText && parsedYear === undefined) {
      form.reject({ year: 'Escribe el año con números' });
      return;
    }
    const data = {
      brand: textOrNull(brand),
      model: textOrNull(model),
      year: parsedYear ?? null,
      engine: textOrNull(engine),
      licensePlate: textOrNull(licensePlate),
      notes: textOrNull(notes),
    };
    form.run(async () => {
      const saved = car ? await api.put<Car>(`/cars/${car.id}`, data) : await api.post<Car>('/cars', data);
      navigate(`/coches/${saved.id}`, { replace: true });
    });
  }

  const errors = form.fieldErrors;
  return (
    <Page
      title={car ? 'Editar coche' : 'Añadir coche'}
      back={car ? { to: `/coches/${car.id}`, label: `${car.brand} ${car.model}` } : { to: '/', label: 'Mi garaje' }}
      narrow
    >
      <Form form={form} onSubmit={save}>
        <SuggestField
          label="Marca"
          name="brand"
          maxLength={50}
          errors={errors}
          value={brand}
          options={brands.map((item) => item.brand)}
          onChange={setBrand}
        />
        <SuggestField
          label="Modelo"
          name="model"
          maxLength={100}
          errors={errors}
          value={model}
          options={brands.find((item) => same(item.brand, brand))?.models.map((item) => item.name) ?? []}
          onChange={setModel}
        />
        <TextField
          label="Año"
          name="year"
          inputMode="numeric"
          maxLength={4}
          errors={errors}
          value={year}
          onChange={setYear}
        />
        <TextField label="Motor" name="engine" maxLength={100} errors={errors} value={engine} onChange={setEngine} />
        <TextField
          label="Matrícula (opcional)"
          name="licensePlate"
          maxLength={15}
          errors={errors}
          value={licensePlate}
          onChange={setLicensePlate}
        />
        <TextArea label="Notas (opcional)" name="notes" maxLength={2000} errors={errors} value={notes} onChange={setNotes} />
      </Form>
    </Page>
  );
}
