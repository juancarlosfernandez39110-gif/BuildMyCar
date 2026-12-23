import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, open, reply } from '../test/fakeApi';
import { session } from './session';

async function fillIn(button: string) {
  await userEvent.type(screen.getByLabelText('Correo'), ' ana@example.com ');
  await userEvent.type(screen.getByLabelText('Contraseña'), ' clave larga ');
  await userEvent.click(screen.getByRole('button', { name: button }));
}

test('sin sesión no pide datos, y al entrar abre la página pedida', async () => {
  const calls = fakeApi({
    'POST /auth/login': { accessToken: 'token-1' },
    'GET /cars/1': car,
    'GET /cars/1/projects': [],
    'GET /cars/1/budget': { total: {}, categories: [] },
  });
  open('/coches/1', null);
  expect(calls).toHaveLength(0);

  await fillIn('Iniciar sesión');

  await screen.findByRole('heading', { name: 'BMW 325i E30' });
  expect(calls[0]?.body).toEqual({ email: 'ana@example.com', password: ' clave larga ' });
  expect(calls[1]?.token).toBe('Bearer token-1');
});

test('crear una cuenta inicia la sesión', async () => {
  const calls = fakeApi({
    'POST /auth/register': reply(201, { id: 1 }),
    'POST /auth/login': { accessToken: 'token-1' },
    'GET /cars': [],
  });
  open('/', null);
  await userEvent.click(screen.getByRole('button', { name: '¿No tienes cuenta? Crea una' }));
  await fillIn('Crear cuenta');

  await screen.findByText('Todavía no tienes coches. Añade el primero.');
  expect(calls.map((call) => call.path)).toEqual(['/auth/register', '/auth/login', '/cars']);
});

test('muestra los errores de la API junto a cada campo', async () => {
  fakeApi({
    'POST /auth/login': reply(400, { detail: 'Revisa los datos', errors: { email: 'El correo es obligatorio' } }),
  });
  open('/', null);
  await userEvent.click(screen.getByRole('button', { name: 'Iniciar sesión' }));

  const email = await screen.findByLabelText('Correo');
  await waitFor(() => expect(email.getAttribute('aria-invalid')).toBe('true'));
  expect(document.getElementById(email.getAttribute('aria-describedby')!)?.textContent).toBe(
    'El correo es obligatorio',
  );
});

test('si el servidor rechaza el token, vuelve al inicio de sesión y lo explica', async () => {
  fakeApi({ 'GET /cars': reply(401, { detail: 'No autorizado' }) });
  open('/');

  await screen.findByText('Tu sesión ha terminado. Vuelve a iniciar sesión.');
  expect(session.token()).toBeNull();
});

test('un rechazo atrasado no cierra la sesión que se ha abierto después', () => {
  session.open('token-2');
  session.expire('token-1');
  expect(session.token()).toBe('token-2');
});

test('cerrar sesión avisa al servidor y borra el token', async () => {
  const calls = fakeApi({ 'GET /cars': [], 'POST /auth/logout': reply(204) });
  open('/');
  await userEvent.click(screen.getByRole('button', { name: 'Cerrar sesión' }));

  await screen.findByLabelText('Correo');
  expect(calls.at(-1)).toMatchObject({ path: '/auth/logout', token: 'Bearer token-1' });
  expect(session.token()).toBeNull();
});

test('si no se puede avisar al servidor, la sesión sigue abierta y se dice', async () => {
  fakeApi({
    'GET /cars': [],
    'POST /auth/logout': () => {
      throw new TypeError('sin conexión');
    },
  });
  open('/');
  await userEvent.click(screen.getByRole('button', { name: 'Cerrar sesión' }));

  await screen.findByText('No se puede conectar con el servidor. Comprueba tu conexión.');
  expect(session.token()).toBe('token-1');
});
