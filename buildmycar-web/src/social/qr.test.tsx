import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test, vi } from 'vitest';
import { car, fakeApi, open, reply, totals } from '../test/fakeApi';

const code = 'AbC_123-xyz';
const build = {
  id: 2,
  name: 'Estética',
  brand: 'BMW',
  model: '325i E30',
  year: 1989,
  username: 'ana_e30',
  coverPhotoId: null,
  engine: '2.5 M20',
  description: 'Vuelta a los 80',
  own: true,
  budget: null,
  modifications: [],
  photos: [],
};
const shared = { shared: true, description: null, showCosts: false, removed: false };
const noQr = { active: false, url: null, local: true, modules: null };
const qr = { active: true, url: `http://localhost:5173/qr/${code}`, local: true, modules: ['10', '01'] };

test('quien escanea el QR ve el build sin cuenta y no se le pide entrar', async () => {
  const calls = fakeApi({ [`GET /public/builds/${code}`]: { ...build, own: false } });
  open(`/qr/${code}`, null);

  await screen.findByText('Vuelta a los 80');
  screen.getByText('@ana_e30');
  expect(screen.queryByLabelText('Contraseña')).toBeNull();
  // Sin cuenta no se puede abrir el perfil ni denunciar.
  expect(screen.queryByRole('link', { name: '@ana_e30' })).toBeNull();
  expect(screen.queryByRole('button', { name: 'Denunciar' })).toBeNull();
  expect(calls.map((call) => call.path)).toEqual([`/public/builds/${code}`]);
});

test('un QR anulado lo explica', async () => {
  fakeApi({ 'GET /public/builds/viejo': reply(404, { detail: 'Este build no existe o ya no se comparte' }) });
  open('/qr/viejo', null);

  await screen.findByText('Este build no existe o ya no se comparte');
});

test('el dueño crea el QR, lo imprime y lo anula con confirmación', async () => {
  let active = false;
  const print = vi.fn();
  vi.stubGlobal('print', print);
  const calls = fakeApi({
    'GET /projects/2/sharing': shared,
    'GET /builds/2': build,
    'GET /projects/2/qr': () => (active ? qr : noQr),
    'PUT /projects/2/qr': () => {
      active = true;
      return qr;
    },
    'DELETE /projects/2/qr': () => {
      active = false;
      return reply(204);
    },
  });
  open('/builds/2/qr');
  await screen.findByText(/todavía no funciona en el móvil de otra persona/);
  expect(screen.queryByRole('img', { name: 'Código QR' })).toBeNull();

  await userEvent.click(screen.getByRole('button', { name: 'Crear QR' }));
  await screen.findByRole('img', { name: 'Código QR' });
  await userEvent.click(screen.getByRole('button', { name: 'Imprimir cartel' }));
  expect(print).toHaveBeenCalledOnce();

  await userEvent.click(screen.getByRole('button', { name: 'Anular QR' }));
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false);
  await userEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Anular QR' }));
  await screen.findByRole('button', { name: 'Crear QR' });
});

test('con la web publicada no sale el aviso, y se avisa si se ven los costes', async () => {
  fakeApi({
    'GET /projects/2/sharing': { ...shared, showCosts: true },
    'GET /builds/2': { ...build, budget: totals },
    'GET /projects/2/qr': { ...qr, local: false },
  });
  open('/builds/2/qr');

  await screen.findByText(/y también los costes, porque los enseñas/);
  expect(screen.queryByText(/todavía no funciona/)).toBeNull();
});

test('sin compartir el proyecto no hay QR', async () => {
  fakeApi({ 'GET /projects/2/sharing': { ...shared, shared: false }, 'GET /projects/2/qr': noQr });
  open('/builds/2/qr');

  await screen.findByText('Para tener un QR, primero comparte el proyecto.');
  expect(screen.queryByRole('button', { name: 'Crear QR' })).toBeNull();
});

const carAnswers = {
  'GET /cars/1': car,
  'GET /cars/1/projects': [],
  'GET /cars/1/budget': { total: totals, categories: [] },
};

test('la ficha del coche enseña qué han hecho otros con el mismo modelo y cuánto les costó', async () => {
  const other = { ...build, own: undefined, modifications: ['Llantas', 'Frenos', 'Escape', 'Volante', 'Faros'] };
  fakeApi({
    ...carAnswers,
    'GET /cars/1/similar-builds': {
      builds: [{ ...other, budget: totals }, { ...other, id: 9, name: 'Drift', modifications: [], budget: null }],
      hasMore: false,
    },
  });
  open('/coches/1');

  const first = await screen.findByRole('link', { name: /Estética/ });
  expect(first.getAttribute('href')).toBe('/builds/2');
  expect(first.textContent).toContain('Llantas, Frenos, Escape y 2 más');
  expect(first.textContent).toMatch(/250,50\s€ gastados/);
  const second = screen.getByRole('link', { name: /Drift/ });
  expect(second.textContent).toContain('No enseña los costes');
  expect(second.textContent).not.toContain('€');
});

test('si fallan los builds de otros, la ficha del coche se ve igual', async () => {
  fakeApi({ ...carAnswers, 'GET /cars/1/similar-builds': reply(500, { detail: 'Fallo' }) });
  open('/coches/1');

  await screen.findByText(/No se han podido cargar los builds de otros usuarios/);
  await waitFor(() => screen.getByRole('heading', { name: 'BMW 325i E30' }));
});
