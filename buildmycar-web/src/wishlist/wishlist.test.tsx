import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, open, project, reply, totals } from '../test/fakeApi';

const part = {
  id: 7,
  brand: 'Bilstein',
  name: 'B14',
  category: 'SUSPENSION',
  price: 1200,
  priceCheckedOn: null,
  url: null,
  own: false,
};
const own = { ...part, id: 8, brand: null, name: 'Soporte casero', own: true };
const option = { id: 2, name: 'Estética', carBrand: 'BMW', carModel: '325i E30' };

async function openWish() {
  await userEvent.click(await screen.findByRole('button', { name: /Bilstein B14/ }));
  return within(screen.getByRole('dialog'));
}

test('guarda una pieza del catálogo y enlaza con la lista', async () => {
  const calls = fakeApi({
    'GET /parts': { parts: [part], hasMore: false },
    'PUT /wishlist/7': reply(204),
  });
  open('/catalogo');
  const dialog = await openWish();
  await userEvent.click(dialog.getByRole('button', { name: 'Guardar en la lista de deseos' }));

  expect((await dialog.findByRole('link', { name: /Ver lista de deseos/ })).getAttribute('href')).toBe('/deseos');
  expect(calls.filter((call) => call.method === 'PUT')).toHaveLength(1);
});

test('guarda una pieza personal desde su ficha', async () => {
  fakeApi({ 'GET /parts/8': own, 'PUT /wishlist/8': reply(204) });
  open('/catalogo/8');
  await userEvent.click(await screen.findByRole('button', { name: 'Guardar en la lista de deseos' }));

  await screen.findByRole('link', { name: /Ver lista de deseos/ });
});

test('pasa una pieza al proyecto elegido y lo abre', async () => {
  const calls = fakeApi({
    'GET /wishlist': [part],
    'GET /projects': [option],
    'POST /wishlist/7/move': reply(201, {}),
    'GET /cars/1': car,
    'GET /projects/2': project,
    'GET /projects/2/modifications': [],
    'GET /projects/2/budget': { total: totals, categories: [] },
  });
  open('/deseos');
  const dialog = await openWish();
  await dialog.findByLabelText('Proyecto');
  await userEvent.click(dialog.getByRole('button', { name: 'Pasar al proyecto' }));
  expect(calls.some((call) => call.method === 'POST')).toBe(false);

  await userEvent.selectOptions(dialog.getByLabelText('Proyecto'), 'BMW 325i E30 · Estética');
  await userEvent.click(dialog.getByRole('button', { name: 'Pasar al proyecto' }));

  await waitFor(() => expect(window.location.pathname).toBe('/proyectos/2'));
  expect(calls.find((call) => call.method === 'POST')?.body).toEqual({ projectId: 2 });
});

test('quita una pieza y, sin proyectos, explica cómo crear uno', async () => {
  let wishes = [part];
  fakeApi({
    'GET /wishlist': () => wishes,
    'GET /projects': [],
    'DELETE /wishlist/7': () => {
      wishes = [];
      return reply(204);
    },
  });
  open('/deseos');
  const dialog = await openWish();
  await dialog.findByText(/crea antes uno en la ficha de tu coche/);
  expect(dialog.queryByRole('button', { name: 'Pasar al proyecto' })).toBeNull();
  await userEvent.click(dialog.getByRole('button', { name: 'Quitar de la lista' }));

  await screen.findByText(/Tu lista está vacía/);
});
