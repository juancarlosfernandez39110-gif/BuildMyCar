import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, open, reply, totals } from '../test/fakeApi';
import { dueText, parseKm, repeatText } from './texts';
import type { Reminder } from './types';

const plain = (text: string | null | undefined) => text?.replace(/\u00a0/g, ' ');

const oil: Reminder = {
  id: 4,
  carId: 1,
  type: 'OIL',
  name: null,
  dueOn: '2020-03-03',
  dueKm: 95000,
  everyMonths: 12,
  everyKm: 15000,
  status: 'OVERDUE',
  kmLeft: 800,
};
const wash: Reminder = {
  id: 5,
  carId: 1,
  type: 'OTHER',
  name: 'Encerar',
  dueOn: '2199-01-01',
  dueKm: null,
  everyMonths: null,
  everyKm: null,
  status: 'OK',
  kmLeft: null,
};
const record = { id: 6, carId: 1, type: 'ITV', name: null, doneOn: '2026-01-15', km: 94200, cost: 45.5 };
const maintenance = {
  mileage: { km: 94200, updatedOn: '2026-01-15' },
  reminders: [oil, wash],
  records: [record],
  spending: { maintenance: 45.5, modifications: 1200, total: 1245.5 },
};
const page = { 'GET /cars/1/maintenance': maintenance };

test('los textos dicen cuándo toca y cada cuánto se repite', () => {
  expect(plain(dueText(oil))).toBe('Venció el 3 de marzo de 2020 · A los 95.000 km (faltan 800 km)');
  expect(plain(dueText({ ...oil, dueOn: null, kmLeft: -50 }))).toBe('A los 95.000 km (pasados 50 km)');
  expect(plain(repeatText(oil))).toBe('Se repite cada 12 meses o 15.000 km');
  expect(repeatText(wash)).toBeNull();
});

test('los kilómetros se pueden escribir con el punto de los miles', () => {
  expect(parseKm('95.000')).toBe(95000);
  expect(parseKm('95000')).toBe(95000);
  expect(parseKm('95.5')).toBeUndefined();
  expect(parseKm('95,000')).toBeUndefined();
});

test('el garaje avisa solo de lo pendiente y lleva al coche', async () => {
  fakeApi({
    ...page,
    'GET /cars': [car],
    'GET /maintenance/reminders': [oil, wash].map((reminder) => ({ brand: 'BMW', model: '325i E30', reminder })),
  });
  open('/');

  const alerts = await screen.findByRole('region', { name: 'Avisos de mantenimiento' });
  expect(within(alerts).getAllByRole('link')).toHaveLength(1);
  expect(alerts.textContent).toContain('Ya toca');
  await userEvent.click(within(alerts).getByRole('link', { name: /Cambio de aceite/ }));
  await screen.findByRole('heading', { name: 'Mantenimiento' });
});

test('la ficha del coche enseña lo próximo y el gasto conjunto', async () => {
  fakeApi({
    ...page,
    'GET /cars/1': car,
    'GET /cars/1/projects': [],
    'GET /cars/1/budget': { total: totals, categories: [] },
  });
  open('/coches/1');

  await screen.findByText(/Cambio de aceite/);
  expect(plain(screen.getByText('Total con modificaciones').nextElementSibling?.textContent)).toBe('1.245,50 €');
});

test('un aviso nuevo se envía con sus datos', async () => {
  const calls = fakeApi({ ...page, 'POST /cars/1/maintenance/reminders': reply(201, oil) });
  open('/coches/1/avisos/nuevo');

  await userEvent.selectOptions(await screen.findByLabelText('Qué toca'), 'Otro');
  await userEvent.type(screen.getByLabelText('Nombre'), 'Encerar');
  await userEvent.type(screen.getByLabelText('Kilómetros (opcional)'), 'muchos');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));
  await screen.findByText(/solo con cifras/);
  expect(calls).toHaveLength(0);

  await userEvent.clear(screen.getByLabelText('Kilómetros (opcional)'));
  await userEvent.type(screen.getByLabelText('Kilómetros (opcional)'), '95.000');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await screen.findByRole('heading', { name: 'Historial' });
  expect(calls.find((call) => call.method === 'POST')?.body).toEqual({
    type: 'OTHER',
    name: 'Encerar',
    dueOn: null,
    dueKm: 95000,
  });
});

test('marcar como hecho guarda el gasto y vuelve a la lista', async () => {
  const calls = fakeApi({
    ...page,
    'GET /maintenance/reminders/4': oil,
    'POST /maintenance/reminders/4/done': reply(201, record),
  });
  open('/coches/1/mantenimiento');
  await userEvent.click((await screen.findAllByRole('link', { name: 'Ya está hecho' }))[0]!);

  await screen.findByRole('heading', { name: 'Hecho: Cambio de aceite' });
  expect(screen.queryByLabelText('Qué se ha hecho')).toBeNull();
  await userEvent.type(screen.getByLabelText('Coste (€)'), '85,50');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await screen.findByRole('heading', { name: 'Historial' });
  expect(calls.find((call) => call.method === 'POST')?.body).toMatchObject({ cost: 85.5 });
});

test('actualizar los kilómetros vuelve a pedir los avisos', async () => {
  const calls = fakeApi({ ...page, 'PUT /cars/1/mileage': { km: 96000, updatedOn: '2026-02-01' } });
  open('/coches/1/mantenimiento');

  const km = await screen.findByLabelText('Kilómetros del coche');
  await userEvent.clear(km);
  await userEvent.type(km, '96000');
  await userEvent.click(screen.getByRole('button', { name: 'Actualizar' }));

  await expect.poll(() => calls.filter((call) => call.method === 'GET')).toHaveLength(2);
  expect(calls.find((call) => call.method === 'PUT')?.body).toEqual({ km: 96000 });
});
