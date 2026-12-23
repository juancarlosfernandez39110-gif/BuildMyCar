import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, expect, test, vi } from 'vitest';
import { car, fakeApi, modification, open, reply, totals } from '../test/fakeApi';
import { bodyOf } from './bodyOf';

const scene = vi.hoisted(() => ({ showCar: vi.fn() }));
vi.mock('./scene', () => scene);

const brands = [
  { brand: 'BMW', models: [{ name: '325i E30', body: 'COUPE' }] },
  { brand: 'Citroën', models: [{ name: 'C4', body: 'HATCHBACK' }, { name: 'C4 Cactus', body: 'SUV' }] },
];
const view = { setPaint: vi.fn(), setKit: vi.fn(), turn: vi.fn(), dispose: vi.fn() };

beforeEach(() => {
  vi.clearAllMocks();
  scene.showCar.mockReturnValue(view);
});

function openCar(answers = {}) {
  const calls = fakeApi({
    'GET /cars/1': car,
    'GET /cars/1/projects': [],
    'GET /cars/1/budget': { total: totals, categories: [] },
    'GET /car-models': brands,
    'GET /cars/1/modifications': [],
    ...answers,
  });
  open('/coches/1');
  return calls;
}

const shown = () => scene.showCar.mock.calls.map(([, body]) => body);

test('reconoce el modelo aunque se escriba de otra forma', () => {
  expect(bodyOf({ brand: 'citroen', model: 'C4-CACTUS 1.2' }, brands)).toBe('SUV');
  expect(bodyOf({ brand: 'Citroën', model: 'c4 HDi' }, brands)).toBe('HATCHBACK');
  expect(bodyOf({ brand: 'Citroën', model: 'C45' }, brands)).toBe('SEDAN');
  expect(bodyOf({ brand: 'BMW', model: '325iE30' }, brands)).toBe('COUPE');
  expect(bodyOf({ brand: 'Otra', model: 'C4' }, brands)).toBe('SEDAN');
});

test('un coche sin foto se ve en 3D, y el color y la carrocería se guardan en la cuenta', async () => {
  const calls = openCar({ 'PUT /cars/1/look': car });
  await waitFor(() => expect(shown()).toEqual(['COUPE']));
  await userEvent.click(screen.getByRole('button', { name: 'Rojo' }));
  expect(view.setPaint).toHaveBeenCalledWith('#9c1c18');
  await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Carrocería' }), 'Familiar');
  await waitFor(() => expect(shown()).toEqual(['COUPE', 'ESTATE']));
  expect(view.dispose).toHaveBeenCalledTimes(1);
  await waitFor(() =>
    expect(calls.filter(({ method }) => method === 'PUT').map(({ body }) => body)).toEqual([
      { color: 'RED', body: null },
      { color: 'RED', body: 'ESTATE' },
    ]),
  );

  await userEvent.click(screen.getByRole('button', { name: 'Foto' }));
  screen.getByRole('link', { name: 'Añadir la primera foto' });
  await userEvent.click(screen.getByRole('button', { name: '3D' }));
  await waitFor(() => expect(shown()).toHaveLength(3));
  expect(scene.showCar.mock.lastCall).toMatchObject([expect.anything(), 'ESTATE', { color: '#9c1c18' }]);
});

test('usa el aspecto guardado, y avisa si un cambio no se guarda', async () => {
  openCar({
    'GET /cars/1': { ...car, color: 'GREEN', body: 'SUV' },
    'PUT /cars/1/look': () => reply(500, {}),
  });
  await waitFor(() => expect(shown()).toEqual(['SUV']));
  expect(scene.showCar.mock.lastCall?.[2]).toMatchObject({ color: '#1d4a34' });
  await userEvent.click(screen.getByRole('button', { name: 'Negro' }));
  expect((await screen.findByRole('alert')).textContent).toContain('No se ha guardado el cambio.');
});

test('un coche con foto empieza por la foto', async () => {
  openCar({ 'GET /cars/1': { ...car, coverPhotoId: 7 } });
  await screen.findByRole('link', { name: 'Fotos y progreso' });
  expect(shown()).toEqual([]);
});

test('sin la lista de modelos usa la berlina, y avisa si no hay 3D', async () => {
  scene.showCar.mockImplementation(() => {
    throw new Error('Sin WebGL');
  });
  openCar({ 'GET /car-models': undefined });
  await screen.findByText('Este dispositivo no puede mostrar el coche en 3D.');
  expect(shown()).toEqual(['SEDAN']);
});

test('enseña las modificaciones del coche y deja compararlas con el coche de serie', async () => {
  openCar({
    'GET /cars/1/modifications': [
      modification,
      { ...modification, id: 4, name: 'Muelles', category: 'SUSPENSION', status: 'INSTALLED' },
      { ...modification, id: 5, name: 'Filtro de aire', category: 'ENGINE' },
    ],
  });
  await waitFor(() => expect(shown()).toEqual(['COUPE']));
  expect(scene.showCar.mock.lastCall?.[2].kit).toMatchObject({ height: -0.03, wheels: {} });
  screen.getByText('Puesto: Muelles · Llantas BBS.');
  screen.getByText('No se ve en el 3D: Filtro de aire.');

  await userEvent.click(screen.getByRole('button', { name: 'Instalado' }));
  expect(view.setKit).toHaveBeenLastCalledWith({ height: -0.03 });
  await userEvent.click(screen.getByRole('button', { name: 'De serie' }));
  expect(view.setKit).toHaveBeenLastCalledWith({});
  // Cambiar de etapa no vuelve a crear el coche: se conserva el ángulo.
  expect(shown()).toHaveLength(1);
});

test('si las modificaciones no se cargan, el coche se ve de serie', async () => {
  openCar({ 'GET /cars/1/modifications': undefined });
  await waitFor(() => expect(shown()).toEqual(['COUPE']));
  expect(scene.showCar.mock.lastCall?.[2].kit).toEqual({});
  expect(screen.queryByRole('button', { name: 'Instalado' })).toBeNull();
});
