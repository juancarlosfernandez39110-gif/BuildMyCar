import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { fakeApi, modification, open, reply } from '../test/fakeApi';

const part = {
  id: 11,
  brand: 'EBC',
  name: 'Pastillas',
  category: 'BRAKES',
  price: 130,
  priceCheckedOn: null,
  url: null,
  own: false,
};
const answer = {
  advice: 'Empieza por los frenos.',
  suggestions: [{ part, quantity: 2, total: 260, reason: 'Frenan más.' }],
  total: 260,
  overBudget: 60,
};
const plain = (text: string | null | undefined) => text?.replace(/\u00a0/g, ' ');
const posts = (calls: { method: string }[]) => calls.filter((call) => call.method === 'POST');

test('pide ideas y añade solo la pieza elegida, con sus unidades', async () => {
  const calls = fakeApi({
    'GET /ai': { available: true },
    'POST /projects/2/ai/suggestions': answer,
    'POST /projects/2/parts': reply(201, modification),
  });
  open('/proyectos/2/ideas');
  await userEvent.type(await screen.findByLabelText('¿Qué quieres conseguir?'), 'Que frene mejor');
  await userEvent.type(screen.getByLabelText(/Presupuesto/), '200,50');
  await userEvent.click(screen.getByRole('button', { name: 'Pedir ideas' }));

  const ideas = await screen.findByRole('region', { name: 'Ideas' });
  expect(plain(ideas.textContent)).toContain('2 × 130,00 € = 260,00 € (estimado)');
  expect(plain(ideas.textContent)).toContain('Supera tu presupuesto en 60,00 €.');
  expect(posts(calls)).toMatchObject([{ body: { goal: 'Que frene mejor', budget: 200.5 } }]);

  await userEvent.click(within(ideas).getByRole('button', { name: 'Añadir al proyecto' }));
  const added = await within(ideas).findByRole<HTMLButtonElement>('button', { name: 'Añadida al proyecto' });
  expect(added.disabled).toBe(true);
  expect(posts(calls)[1]).toMatchObject({ path: '/projects/2/parts', body: { partId: 11, quantity: 2 } });
});

test('un presupuesto mal escrito no gasta una petición', async () => {
  const calls = fakeApi({ 'GET /ai': { available: true } });
  open('/proyectos/2/ideas');
  await userEvent.type(await screen.findByLabelText(/Presupuesto/), 'mucho');
  await userEvent.click(screen.getByRole('button', { name: 'Pedir ideas' }));

  await screen.findByText('Escribe un importe como 120 o 120,50');
  expect(posts(calls)).toEqual([]);
});

test('el resumen se pide al pulsar, no al abrir la pantalla', async () => {
  const calls = fakeApi({
    'GET /ai': { available: true },
    'POST /projects/2/ai/summary': { summary: 'Vas por buen camino.' },
  });
  open('/proyectos/2/resumen');
  const button = await screen.findByRole('button', { name: 'Crear resumen' });
  expect(posts(calls)).toEqual([]);

  await userEvent.click(button);

  await screen.findByText('Vas por buen camino.');
});

test('el límite diario se explica', async () => {
  fakeApi({
    'GET /ai': { available: true },
    'POST /projects/2/ai/summary': () => reply(429, { detail: 'Has llegado al límite' }),
  });
  open('/proyectos/2/resumen');
  await userEvent.click(await screen.findByRole('button', { name: 'Crear resumen' }));

  expect((await screen.findByRole('alert')).textContent).toBe('Has llegado al límite');
});

test.each(['ideas', 'resumen'])('si la IA no está activada, %s lo dice y no ofrece nada', async (page) => {
  fakeApi({ 'GET /ai': { available: false } });
  open(`/proyectos/2/${page}`);

  await screen.findByText(/todavía no están disponibles/);
  expect(within(screen.getByRole('main')).queryByRole('button')).toBeNull();
});
