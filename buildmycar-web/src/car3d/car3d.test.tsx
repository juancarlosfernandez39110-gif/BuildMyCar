import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, expect, test, vi } from 'vitest';
import { car, fakeApi, open, totals } from '../test/fakeApi';
import { bodyOf } from './bodyOf';

const scene = vi.hoisted(() => ({ showCar: vi.fn() }));
vi.mock('./scene', () => scene);

const brands = [
  { brand: 'BMW', models: [{ name: '325i E30', body: 'COUPE' }] },
  { brand: 'Citroën', models: [{ name: 'C4', body: 'HATCHBACK' }, { name: 'C4 Cactus', body: 'SUV' }] },
];
const view = { setPaint: vi.fn(), turn: vi.fn(), dispose: vi.fn() };

beforeEach(() => {
  localStorage.clear();
  vi.clearAllMocks();
  scene.showCar.mockReturnValue(view);
});

function openCar(answers = {}) {
  fakeApi({
    'GET /cars/1': car,
    'GET /cars/1/projects': [],
    'GET /cars/1/budget': { total: totals, categories: [] },
    'GET /car-models': brands,
    ...answers,
  });
  open('/coches/1');
}

const shown = () => scene.showCar.mock.calls.map(([, body]) => body);

test('reconoce el modelo aunque se escriba de otra forma', () => {
  expect(bodyOf({ brand: 'citroen', model: 'C4-CACTUS 1.2' }, brands)).toBe('SUV');
  expect(bodyOf({ brand: 'Citroën', model: 'c4 HDi' }, brands)).toBe('HATCHBACK');
  expect(bodyOf({ brand: 'Citroën', model: 'C45' }, brands)).toBe('SEDAN');
  expect(bodyOf({ brand: 'BMW', model: '325iE30' }, brands)).toBe('COUPE');
  expect(bodyOf({ brand: 'Otra', model: 'C4' }, brands)).toBe('SEDAN');
});

test('un coche sin foto se ve en 3D, y recuerda el color y la carrocería', async () => {
  openCar();
  await waitFor(() => expect(shown()).toEqual(['COUPE']));
  await userEvent.click(screen.getByRole('button', { name: 'Rojo' }));
  expect(view.setPaint).toHaveBeenCalledWith('#9c1c18');
  await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Carrocería' }), 'Familiar');
  await waitFor(() => expect(shown()).toEqual(['COUPE', 'ESTATE']));
  expect(view.dispose).toHaveBeenCalledTimes(1);

  await userEvent.click(screen.getByRole('button', { name: 'Foto' }));
  screen.getByRole('link', { name: 'Añadir la primera foto' });
  await userEvent.click(screen.getByRole('button', { name: '3D' }));
  await waitFor(() => expect(shown()).toHaveLength(3));
  expect(scene.showCar.mock.lastCall).toMatchObject([expect.anything(), 'ESTATE', { color: '#9c1c18' }]);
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
