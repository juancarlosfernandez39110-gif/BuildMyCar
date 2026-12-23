import { screen } from '@testing-library/react';
import { expect, test } from 'vitest';
import type { Modification, Photo } from '../api/types';
import { car, fakeApi, modification, open, project, totals } from '../test/fakeApi';
import { buildStory, photosFor, processShots, type VideoData } from './story';
import { fileName } from './VideoPage';

const photo = (id: number, stage: string, takenOn: string, projectId: number | null = 2) =>
  ({ id, carId: 1, projectId, projectName: null, stage, takenOn, width: 1600, height: 1200 }) as Photo;

const before = photo(1, 'BEFORE', '2026-03-14');
const after = photo(2, 'AFTER', '2026-11-20');

const installed = Array.from(
  { length: 7 },
  (_, i) => ({ ...modification, id: i, name: `Pieza ${i + 1}`, status: 'INSTALLED' }) as Modification,
);

const data: VideoData = {
  project,
  car,
  photos: [before, photo(3, 'DURING', '2026-06-01'), after],
  modifications: [...installed, modification as Modification],
  budget: { total: totals, categories: [] },
};

test('el vídeo cuenta lo que ha elegido el usuario', () => {
  const all = buildStory(data, { before, after, process: true, modifications: true, costs: true });
  expect(all.stats.map(({ value, label }) => `${value} ${label}`)).toEqual([
    '7 modificaciones instaladas',
    '251 días del antes al después',
    '250,50\u00a0€ total gastado',
  ]);
  expect(all.names).toHaveLength(5);
  expect(all.more).toBe(2);
  expect(all.scenes.map(({ name }) => name)).toEqual(['intro', 'before', 'process', 'reveal', 'figures', 'final']);

  const few = buildStory(data, { before, after, process: false, modifications: false, costs: false });
  expect(few.stats).toEqual([{ value: '251', label: 'días del antes al después' }]);
  expect(few.scenes.some(({ name }) => name === 'process')).toBe(false);
});

test('ni la matrícula ni las notas llegan al vídeo', () => {
  const secret = { ...data, car: { ...car, licensePlate: '1234 BCD', notes: 'Secreto' } };
  const story = JSON.stringify(
    buildStory(secret, { before, after, process: true, modifications: true, costs: true }),
  );
  expect(story).not.toContain('1234 BCD');
  expect(story).not.toContain('Secreto');
});

test('reparte las fotos del proceso y deja fuera las de otros proyectos', () => {
  const fromApi = [9, 8, 7, 6, 5, 4, 3, 2, 1].map((id) => photo(id, 'DURING', `2026-05-0${id}`, id === 2 ? null : 2));
  const photos = photosFor(2, [...fromApi, photo(20, 'DURING', '2026-04-01', 8)]);
  expect(photos).toHaveLength(9);
  expect(processShots(photos).map(({ id }) => id)).toEqual([1, 4, 6, 9]);
});

test('el archivo tiene un nombre sencillo', () => {
  expect(fileName('Estética & sonido ')).toBe('estetica-sonido-antes-y-despues.mp4');
  expect(fileName('🚗')).toBe('proyecto-antes-y-despues.mp4');
});

const answers = {
  'GET /projects/2': project,
  'GET /projects/2/modifications': data.modifications,
  'GET /projects/2/budget': data.budget,
  'GET /cars/1': car,
};

test('los costes no salen si el usuario no lo pide', async () => {
  fakeApi({ ...answers, 'GET /cars/1/photos': data.photos.toReversed() });
  open('/proyectos/2/video');
  expect(await screen.findByRole('checkbox', { name: /Total gastado/ })).toHaveProperty('checked', false);
});

test('avisa de la foto que falta', async () => {
  fakeApi({ ...answers, 'GET /cars/1/photos': [before] });
  open('/proyectos/2/video');
  await screen.findByText(/Te falta la de «Después»/);
});
