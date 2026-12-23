import { screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { fakeApi, open, project, reply, totals } from '../test/fakeApi';

const summary = {
  id: 2,
  name: 'Estética',
  brand: 'BMW',
  model: '325i E30',
  year: 1989,
  username: 'ana_e30',
  coverPhotoId: null,
};
const part = {
  name: 'Llantas BBS',
  category: 'WHEELS',
  status: 'INSTALLED',
  quantity: 4,
  plannedCost: null,
  actualCost: null,
  plannedTotal: null,
  actualTotal: null,
};
const build = {
  ...summary,
  engine: '2.5 M20',
  description: 'Vuelta a los 80',
  own: false,
  budget: null,
  modifications: [part],
  photos: [],
};
const notShared = { shared: false, description: null, showCosts: false, removed: false };
const profile = { username: 'ana_e30', bio: null, removed: false };

test('explorar enseña los builds y busca mientras se escribe', async () => {
  const calls = fakeApi({
    'GET /builds': { builds: [summary], hasMore: false },
    'GET /builds?search=golf': { builds: [], hasMore: false },
  });
  open('/explorar');
  expect((await screen.findByRole('link', { name: /Estética/ })).textContent).toContain('@ana_e30');

  await userEvent.type(screen.getByLabelText('Buscar por coche, proyecto o usuario'), 'golf');

  await screen.findByText('Ningún build coincide con tu búsqueda.');
  expect(calls.filter((call) => call.path.startsWith('/builds'))).toHaveLength(2);
});

test('un build sin costes no enseña ningún importe', async () => {
  fakeApi({ 'GET /builds/2': build });
  open('/builds/2');

  await screen.findByText('Vuelta a los 80');
  screen.getByText('Instalada · Llantas y neumáticos · 4 unidades');
  expect(screen.queryByText(/€/)).toBeNull();
  expect(screen.queryByText('Presupuesto')).toBeNull();
});

test('un build con costes enseña los importes y el presupuesto', async () => {
  const priced = { ...part, plannedCost: 295, plannedTotal: 1180, actualCost: 280, actualTotal: 1120 };
  fakeApi({ 'GET /builds/2': { ...build, budget: totals, modifications: [priced] } });
  open('/builds/2');

  await screen.findByText('Presupuesto');
  screen.getByText(/^Real:/);
});

test('denunciar envía el motivo y da las gracias', async () => {
  const calls = fakeApi({ 'GET /builds/2': build, 'POST /builds/2/reports': reply(204) });
  open('/builds/2');
  await userEvent.click(await screen.findByRole('button', { name: 'Denunciar' }));

  const dialog = within(screen.getByRole('dialog'));
  await userEvent.selectOptions(dialog.getByLabelText('¿Qué ocurre?'), 'Usa fotos de otra persona');
  await userEvent.click(dialog.getByRole('button', { name: 'Enviar denuncia' }));

  await screen.findByText('Denuncia enviada. Gracias por avisar.');
  expect(calls.find((call) => call.method === 'POST')?.body).toEqual({ reason: 'STOLEN_PHOTOS', details: null });
});

test('compartir sin perfil pide crearlo primero, y los costes empiezan ocultos', async () => {
  let created = false;
  const calls = fakeApi({
    'GET /projects/2': project,
    'GET /projects/2/sharing': notShared,
    'GET /profile': () => ({ profile: created ? profile : null, moderator: false }),
    'PUT /profile': () => {
      created = true;
      return profile;
    },
    'PUT /projects/2/sharing': { ...notShared, shared: true },
    'GET /builds/2': { ...build, own: true },
  });
  open('/proyectos/2/compartir');
  await userEvent.type(await screen.findByLabelText('Nombre de usuario'), 'ana_e30');
  await userEvent.click(screen.getByRole('button', { name: 'Crear perfil público' }));

  await userEvent.click(await screen.findByRole('button', { name: 'Compartir' }));

  await screen.findByText('Cambiar lo que compartes');
  expect(calls.find((call) => call.path === '/projects/2/sharing' && call.method === 'PUT')?.body).toEqual({
    description: null,
    showCosts: false,
  });
});

test('dejar de compartir pide confirmación', async () => {
  const calls = fakeApi({
    'GET /projects/2': project,
    'GET /projects/2/sharing': { ...notShared, shared: true },
    'GET /profile': { profile, moderator: false },
    'DELETE /projects/2/sharing': reply(204),
  });
  open('/proyectos/2/compartir');
  await userEvent.click(await screen.findByRole('button', { name: 'Dejar de compartir' }));
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false);

  await userEvent.click(within(screen.getByRole('dialog')).getByRole('button', { name: 'Dejar de compartir' }));

  await waitFor(() => expect(calls.some((call) => call.method === 'DELETE')).toBe(true));
});

test('un proyecto retirado lo explica y no se puede volver a compartir', async () => {
  fakeApi({
    'GET /projects/2': project,
    'GET /projects/2/sharing': { ...notShared, shared: true, removed: true },
    'GET /profile': { profile, moderator: false },
  });
  open('/proyectos/2/compartir');

  await screen.findByText(/se ha retirado por incumplir las normas/);
  expect(screen.queryByRole('button', { name: /Compartir|Guardar|Dejar de compartir/ })).toBeNull();
});

test('solo un moderador ve el acceso a las denuncias, y puede retirar', async () => {
  const report = { reason: 'SPAM', details: 'Vende relojes', createdAt: '2026-12-23T10:00:00Z' };
  const item = { buildId: 2, buildName: 'Estética', username: 'ana_e30', text: null, removed: false, reports: [report] };
  let removed = false;
  const calls = fakeApi({
    'GET /profile': { profile: null, moderator: true },
    'GET /moderation/reports': () => [{ ...item, removed }],
    'PUT /moderation/builds/2': () => {
      removed = true;
      return reply(204);
    },
  });
  open('/perfil');
  await userEvent.click(await screen.findByRole('link', { name: 'Denuncias' }));
  await screen.findByText('Vende relojes');

  await userEvent.click(screen.getByRole('button', { name: 'Retirar' }));

  await screen.findByRole('button', { name: 'Volver a mostrar' });
  expect(calls.find((call) => call.method === 'PUT')?.body).toEqual({ decision: 'REMOVE' });
});

test('quien no es moderador no ve el acceso a las denuncias', async () => {
  fakeApi({ 'GET /profile': { profile, moderator: false } });
  open('/perfil');

  await screen.findByLabelText('Nombre de usuario');
  expect(screen.queryByRole('link', { name: 'Denuncias' })).toBeNull();
});
