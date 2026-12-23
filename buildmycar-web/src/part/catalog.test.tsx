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

test('busca con todos los filtros y los guarda en la dirección', async () => {
  const calls = fakeApi({
    'GET /parts': { parts: [part], hasMore: true },
    'GET /parts?category=SUSPENSION': { parts: [part], hasMore: false },
    'GET /parts?category=SUSPENSION&search=b14': { parts: [], hasMore: false },
  });
  open('/catalogo');
  await screen.findByText('Hay más piezas. Escribe algo más en el buscador para encontrarlas.');

  await userEvent.selectOptions(screen.getByLabelText('Categoría'), 'Suspensión');
  await userEvent.type(screen.getByLabelText('Buscar por marca o pieza'), 'b14');

  await screen.findByText(/No hay piezas que coincidan/);
  expect(window.location.search).toBe('?category=SUSPENSION&search=b14');
  expect(calls.length).toBeLessThanOrEqual(3);
});

test('desde un proyecto, añade la pieza elegida y avisa de que el precio es estimado', async () => {
  const calls = fakeApi({
    'GET /parts': { parts: [part], hasMore: false },
    'POST /projects/2/parts': reply(201, {}),
    'GET /cars/1': car,
    'GET /projects/2': project,
    'GET /projects/2/modifications': [],
    'GET /projects/2/budget': { total: totals, categories: [] },
  });
  open('/proyectos/2/piezas');
  await userEvent.click(await screen.findByRole('button', { name: /Bilstein B14/ }));
  const dialog = within(screen.getByRole('dialog'));
  dialog.getByText('El precio es una estimación. Compruébalo antes de comprar.');
  await userEvent.click(dialog.getByRole('button', { name: 'Añadir al proyecto' }));

  await waitFor(() => expect(window.location.pathname).toBe('/proyectos/2'));
  expect(calls.find((call) => call.method === 'POST')?.body).toEqual({ partId: 7 });
});
