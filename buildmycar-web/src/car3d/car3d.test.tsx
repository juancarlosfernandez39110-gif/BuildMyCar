import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, expect, test, vi } from 'vitest';
import { car, fakeApi, modification, open, reply, totals } from '../test/fakeApi';
import { bodyOf } from './bodyOf';
import { designOf } from './models/modelOf';

const scene = vi.hoisted(() => ({ showCar: vi.fn() }));
vi.mock('./scene', () => scene);

const brands = [
  { brand: 'Audi', models: [{ name: 'A4', body: 'SEDAN' }, { name: 'A4 Allroad', body: 'ESTATE' }] },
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

test.each([
  ['audi', 'A4 2.0 TDI', 'SEDAN', 'AUDI_A4'],
  ['Audi', 'A4', 'ESTATE', 'ESTATE'],
  ['Audi', 'A4 Avant', 'SEDAN', 'SEDAN'],
  ['Audi', 'A45', 'SEDAN', 'SEDAN'],
  ['Otra', 'A4', 'SEDAN', 'SEDAN'],
  ['BMW', 'Serie 3', 'SEDAN', 'BMW_SERIE_3'],
  ['BMW', '320d', 'SEDAN', 'BMW_SERIE_3'],
  ['BMW', '325i E30', 'SEDAN', 'SEDAN'],
  ['Mercedes-Benz', 'Clase C', 'SEDAN', 'MERCEDES_CLASE_C'],
  ['Mercedes', 'A200', 'HATCHBACK', 'MERCEDES_CLASE_A'],
  ['Renault', 'Mégane', 'HATCHBACK', 'RENAULT_MEGANE'],
  ['Renault', 'Mégane E-Tech', 'HATCHBACK', 'HATCHBACK'],
  ['Volkswagen', 'Golf 1.6 TDI', 'HATCHBACK', 'VOLKSWAGEN_GOLF'],
  ['Volkswagen', 'Golf 7 GTI', 'HATCHBACK', 'VOLKSWAGEN_GOLF'],
  ['Volkswagen', 'Golf VII', 'HATCHBACK', 'VOLKSWAGEN_GOLF'],
  ['Volkswagen', 'Golf Mk4', 'HATCHBACK', 'HATCHBACK'],
  ['Volkswagen', 'Golf IV', 'HATCHBACK', 'HATCHBACK'],
  ['Volkswagen', 'Golf VIII', 'HATCHBACK', 'HATCHBACK'],
  ['Volkswagen', 'Golf Plus', 'HATCHBACK', 'HATCHBACK'],
  ['SEAT', 'León FR', 'HATCHBACK', 'SEAT_LEON'],
  ['SEAT', 'León ST', 'HATCHBACK', 'HATCHBACK'],
  ['Ford', 'Focus ST', 'HATCHBACK', 'FORD_FOCUS'],
  ['Dacia', 'Duster 1.5 dCi', 'SUV', 'DACIA_DUSTER'],
  ['Hyundai', 'Tucson', 'SUV', 'HYUNDAI_TUCSON'],
  ['Hyundai', 'Tucson TL', 'SUV', 'SUV'],
  ['Kia', 'Sportage', 'SUV', 'KIA_SPORTAGE'],
  ['Kia', 'Sportage 4', 'SUV', 'SUV'],
  ['Nissan', 'Qashqai', 'SUV', 'NISSAN_QASHQAI'],
  ['Nissan', 'Qashqai+2', 'SUV', 'SUV'],
  ['Nissan', 'Qashqai J12', 'SUV', 'SUV'],
  ['Peugeot', '3008', 'SUV', 'PEUGEOT_3008'],
  ['Peugeot', '3008 1.6 BlueHDi', 'SUV', 'PEUGEOT_3008'],
  ['Peugeot', '3008 I', 'SUV', 'SUV'],
  ['Peugeot', '2008', 'SUV', 'SUV'],
  ['Renault', 'Captur', 'SUV', 'RENAULT_CAPTUR'],
  ['SEAT', 'Arona', 'SUV', 'SEAT_ARONA'],
  ['SEAT', 'Ateca FR', 'SUV', 'SEAT_ATECA'],
  ['Volkswagen', 'T-Roc', 'SUV', 'VOLKSWAGEN_T_ROC'],
  ['Volkswagen', 'T-Roc Cabrio', 'SUV', 'SUV'],
  ['Volkswagen', 'Tiguan 2.0 TDI', 'SUV', 'VOLKSWAGEN_TIGUAN'],
  ['Volkswagen', 'Tiguan Allspace', 'SUV', 'SUV'],
  ['Audi', 'TT', 'COUPE', 'AUDI_TT'],
  ['Audi', 'TT 8N', 'COUPE', 'COUPE'],
  ['Audi', 'A5 2.0 TFSI', 'COUPE', 'AUDI_A5'],
  ['Audi', 'A5 Sportback', 'COUPE', 'COUPE'],
  ['BMW', '435i', 'COUPE', 'BMW_SERIE_4'],
  ['BMW', 'Serie 4 Gran Coupé', 'COUPE', 'COUPE'],
  ['Ford', 'Mustang GT', 'COUPE', 'FORD_MUSTANG'],
  ['Ford', 'Mustang Mach-E', 'SUV', 'SUV'],
  ['Mazda', 'MX-5', 'CONVERTIBLE', 'MAZDA_MX_5'],
  ['Mazda', 'MX-5 1.6', 'CONVERTIBLE', 'MAZDA_MX_5'],
  ['Mazda', 'MX-5 NA', 'CONVERTIBLE', 'CONVERTIBLE'],
  ['Nissan', '350Z', 'COUPE', 'NISSAN_350Z'],
  ['Nissan', 'GT-R', 'COUPE', 'NISSAN_GT_R'],
  ['Porsche', '911 Carrera S', 'COUPE', 'PORSCHE_911'],
  ['Porsche', '911 GT3', 'COUPE', 'COUPE'],
  ['Porsche', '911 (964)', 'COUPE', 'COUPE'],
  ['Toyota', 'GT86', 'COUPE', 'TOYOTA_GT86'],
  ['Toyota', 'GR Supra', 'COUPE', 'TOYOTA_SUPRA'],
  ['Toyota', 'Supra Mk4', 'COUPE', 'COUPE'],
] as const)('%s %s (%s) se dibuja como %s', (brand, model, body, design) => {
  expect(designOf({ brand, model }, body)).toBe(design);
});

test('un Audi A4 se ve con su dibujo, y al elegir otra carrocería, con la genérica', async () => {
  openCar({ 'GET /cars/1': { ...car, brand: 'Audi', model: 'A4' }, 'PUT /cars/1/look': car });
  await waitFor(() => expect(shown()).toEqual(['AUDI_A4']));
  screen.getByText(/sin logotipos del Audi A4 berlina de 2016 a 2024/);
  await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Carrocería' }), 'Familiar');
  await waitFor(() => expect(shown()).toEqual(['AUDI_A4', 'ESTATE']));
  screen.getByText(/modelo orientativo según la carrocería/);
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
