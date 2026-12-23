import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, open, reply } from '../test/fakeApi';

const remap = { id: 3, name: 'Reprogramación', projectName: 'Stage 1', category: 'ENGINE', status: 'INSTALLED', actualTotal: 300 };
const turbo = { id: 4, name: 'Turbo', projectName: 'Stage 2', category: 'ENGINE', status: 'PLANNED', actualTotal: null };
const result = { powerBefore: 150.5, powerAfter: 180.5, gain: 30, cost: 300, costPerHp: 10, hpPer100Euros: 10 };
const gain = { id: 9, carId: 1, source: 'DYNO', measuredOn: '2026-03-14', result, parts: [remap] };
const pending = {
  ...gain,
  id: 10,
  parts: [turbo],
  result: { powerBefore: 180.5, powerAfter: null, gain: null, cost: null, costPerHp: null, hpPer100Euros: null },
};
const total = { powerBefore: 150.5, powerAfter: 230.5, gain: 80, cost: 1200, costPerHp: 15, hpPer100Euros: 6.7 };

const plain = (text: string | null | undefined) => text?.replace(/\u00a0/g, ' ');

test('muestra los CV por euro de cada mejora, el total y la más barata', async () => {
  fakeApi({
    'GET /cars/1': car,
    'GET /cars/1/power-gains': { total, bestId: 9, gains: [pending, gain] },
  });
  open('/coches/1/potencia');

  const card = await screen.findByRole('link', { name: /Reprogramación/ });
  const text = plain(card.textContent);
  expect(text).toContain('150,5 CV → 180,5 CV+30 CV');
  expect(text).toContain('Por cada 100 €10 CV');
  expect(text).toContain('Cada CV te costó10,00 €');
  expect(text).toContain('Tus CV más baratos');
  expect(screen.getByRole('link', { name: /Turbo/ }).textContent).toContain('Falta la potencia de después.');
  const summary = screen.getByRole('heading', { name: 'En total' }).parentElement;
  expect(plain(summary?.textContent)).toContain('Cada CV te costó15,00 €');
});

test('si falta el coste de una pieza lo explica en lugar de dar una cifra', async () => {
  const unpaid = { ...result, cost: null, costPerHp: null, hpPer100Euros: null };
  fakeApi({
    'GET /cars/1': car,
    'GET /cars/1/power-gains': { total: unpaid, bestId: null, gains: [{ ...gain, result: unpaid, parts: [turbo] }] },
  });
  open('/coches/1/potencia');

  await screen.findByText(/Falta el coste real de alguna pieza/);
  expect(screen.queryByText('Cada CV te costó')).toBeNull();
});

test('se apunta una mejora con sus piezas y sin la potencia de después', async () => {
  const calls = fakeApi({
    'GET /cars/1': car,
    'GET /cars/1/power-gains/parts': [remap, turbo],
    'GET /cars/1/power-gains': { total: null, bestId: null, gains: [] },
    'POST /cars/1/power-gains': reply(201, gain),
  });
  open('/coches/1/potencia/nueva');
  await userEvent.type(await screen.findByLabelText('Potencia antes (CV)'), '150,55');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));
  await screen.findByText('Escribe una potencia como 150 o 150,5');
  expect(calls.some((call) => call.method === 'POST')).toBe(false);

  await userEvent.type(screen.getByLabelText('Potencia antes (CV)'), '{backspace}');
  await userEvent.click(screen.getByRole('checkbox', { name: /Reprogramación/ }));
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await screen.findByText(/Apunta los CV de tu coche/);
  expect(calls.find((call) => call.method === 'POST')?.body).toMatchObject({
    powerBefore: 150.5,
    source: 'DYNO',
    modificationIds: [3],
  });
});

test('al editar conserva los datos, y borrar pide confirmación', async () => {
  const calls = fakeApi({
    'GET /cars/1': car,
    'GET /power-gains/9': gain,
    'GET /cars/1/power-gains/parts': [remap, turbo],
    'GET /cars/1/power-gains': { total: null, bestId: null, gains: [] },
    'DELETE /power-gains/9': reply(204),
  });
  open('/potencia/9');

  expect(((await screen.findByLabelText('Potencia después (CV)')) as HTMLInputElement).value).toBe('180,5');
  expect((screen.getByRole('checkbox', { name: /Reprogramación/ }) as HTMLInputElement).checked).toBe(true);
  expect((screen.getByRole('checkbox', { name: /Turbo/ }) as HTMLInputElement).checked).toBe(false);

  await userEvent.click(screen.getByRole('button', { name: 'Borrar' }));
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false);
  await userEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Borrar' }));
  await screen.findByText(/Apunta los CV de tu coche/);
  expect(calls.some((call) => call.method === 'DELETE')).toBe(true);
});
