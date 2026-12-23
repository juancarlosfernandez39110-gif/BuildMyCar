import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { car, fakeApi, open, reply } from '../test/fakeApi';

const brands = [
  { brand: 'Audi', models: [{ name: 'A3', body: 'HATCHBACK' }, { name: 'A4', body: 'SEDAN' }] },
  { brand: 'Citroën', models: [{ name: 'C4', body: 'HATCHBACK' }] },
  { brand: 'Mazda', models: [{ name: 'CX-5', body: 'SUV' }, { name: 'MX-5', body: 'CONVERTIBLE' }] },
];

const options = () => screen.queryAllByRole('option').map((option) => option.textContent);

test('sugiere marcas al escribir y, después, los modelos de la elegida', async () => {
  fakeApi({ 'GET /car-models': brands });
  open('/coches/nuevo');
  await userEvent.click(await screen.findByLabelText('Marca'));
  await waitFor(() => expect(options()).toEqual(['Audi', 'Citroën', 'Mazda']));

  await userEvent.keyboard('citroe');
  expect(options()).toEqual(['Citroën']);
  await userEvent.click(screen.getByRole('option', { name: 'Citroën' }));
  expect(screen.getByLabelText<HTMLInputElement>('Marca').value).toBe('Citroën');
  expect(options()).toEqual([]);

  await userEvent.click(screen.getByLabelText('Modelo'));
  expect(options()).toEqual(['C4']);
});

test('se elige con el teclado sin enviar el formulario', async () => {
  const calls = fakeApi({ 'GET /car-models': brands });
  open('/coches/nuevo');
  await userEvent.type(await screen.findByLabelText('Marca'), 'mazda');
  await userEvent.type(screen.getByLabelText('Modelo'), 'mx5');
  await waitFor(() => expect(options()).toEqual(['MX-5']));
  await userEvent.keyboard('{ArrowDown}{Enter}');

  expect(screen.getByLabelText<HTMLInputElement>('Modelo').value).toBe('MX-5');
  expect(calls.some((call) => call.method === 'POST')).toBe(false);
});

test('admite una marca y un modelo que no están, aunque falle la lista', async () => {
  const calls = fakeApi({ 'GET /car-models': reply(500), 'POST /cars': reply(201, car) });
  open('/coches/nuevo');
  await userEvent.type(await screen.findByLabelText('Marca'), 'Hispano-Suiza');
  await userEvent.type(screen.getByLabelText('Modelo'), 'H6B');
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }));

  await waitFor(() =>
    expect(calls.find((call) => call.method === 'POST')?.body).toMatchObject({ brand: 'Hispano-Suiza', model: 'H6B' }),
  );
});
