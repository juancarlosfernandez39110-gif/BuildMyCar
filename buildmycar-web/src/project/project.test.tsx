import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, modification, open, project, reply, totals } from '../test/fakeApi';

const projectPage = {
  'GET /cars/1': car,
  'GET /projects/2': project,
  'GET /projects/2/modifications': [modification],
  'GET /projects/2/budget': { total: totals, categories: [{ category: 'WHEELS', total: totals }] },
};

/** Intl separa el importe del símbolo con un espacio que no se parte. */
const plain = (text: string | null | undefined) => text?.replace(/\u00a0/g, ' ');

test('un proyecto muestra sus modificaciones y las dos cifras del presupuesto', async () => {
  fakeApi(projectPage);
  open('/proyectos/2');

  const row = await screen.findByRole('link', { name: /Llantas BBS/ });
  expect(plain(row.textContent)).toContain('Previsto: 4 × 295,00 € = 1.180,00 €');
  const amount = (label: string) => plain(screen.getByText(label).nextElementSibling?.textContent);
  expect(amount('Margen del presupuesto')).toBe('-50,50 €');
  expect(amount('Falta por comprar')).toBe('0,00 €');
  expect(plain(screen.getByText(/usado/).textContent)).toBe('125,3 % usado');
});

test('borrar un proyecto pide confirmación y vuelve a su coche', async () => {
  const calls = fakeApi({
    ...projectPage,
    'DELETE /projects/2': reply(204),
    'GET /cars/1/projects': [],
    'GET /cars/1/budget': { total: totals, categories: [] },
  });
  open('/proyectos/2');
  await userEvent.click(await screen.findByRole('button', { name: 'Borrar' }));
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false);

  await userEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Borrar' }));

  await screen.findByRole('heading', { name: 'BMW 325i E30' });
  expect(calls.some((call) => call.method === 'DELETE')).toBe(true);
});

test('al marcar una pieza como comprada se pide el coste real y se envía con su valor exacto', async () => {
  const calls = fakeApi({ ...projectPage, 'GET /modifications/3': modification, 'PUT /modifications/3': modification });
  open('/modificaciones/3');
  await screen.findByLabelText('Estado');
  expect(screen.queryByLabelText('Coste real por unidad (€)')).toBeNull();

  await userEvent.selectOptions(screen.getByLabelText('Estado'), 'Comprada');
  await userEvent.type(screen.getByLabelText('Coste real por unidad (€)'), '280,95');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await screen.findByRole('heading', { name: 'Estética' });
  expect(calls.find((call) => call.method === 'PUT')?.body).toEqual({
    name: 'Llantas BBS',
    category: 'WHEELS',
    status: 'PURCHASED',
    quantity: 4,
    plannedCost: 295,
    actualCost: 280.95,
  });
});

test('un importe mal escrito no se envía', async () => {
  const calls = fakeApi({ 'GET /modifications/3': modification });
  open('/modificaciones/3');
  const cost = await screen.findByLabelText('Coste previsto por unidad (€)');
  await userEvent.clear(cost);
  await userEvent.type(cost, '1.200,50');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await screen.findByText('Escribe un importe como 120 o 120,50');
  expect(calls.some((call) => call.method === 'PUT')).toBe(false);
});
