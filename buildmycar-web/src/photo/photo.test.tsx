import { screen, within } from '@testing-library/react';
import { expect, test } from 'vitest';
import { fakeApi, open } from '../test/fakeApi';
import { photoDate } from './photoDate';

const photo = (id: number, stage: string, takenOn: string) => ({
  id,
  carId: 1,
  projectId: null,
  projectName: null,
  stage,
  takenOn,
  width: 1600,
  height: 1200,
});

test('compara el primer «antes» con el último «después»', async () => {
  fakeApi({
    'GET /cars/1/photos': [
      photo(5, 'AFTER', '2026-11-20'),
      photo(4, 'AFTER', '2026-10-01'),
      photo(3, 'DURING', '2026-08-02'),
      photo(2, 'BEFORE', '2026-04-01'),
      photo(1, 'BEFORE', '2026-03-14'),
    ],
  });
  open('/coches/1/fotos');

  const comparison = within(await screen.findByRole('region', { name: 'Antes y después' }));
  comparison.getByText('14 de marzo de 2026');
  comparison.getByText('20 de noviembre de 2026');
});

/** JPEG mínimo con la fecha de la cámara, en el orden de bytes indicado. */
function jpegWithDate(date: string, little: boolean) {
  const view = new DataView(new ArrayBuffer(100));
  const write = (at: number, value: string) => [...value].forEach((c, i) => view.setUint8(at + i, c.charCodeAt(0)));
  view.setUint32(0, 0xffd8ffe1);
  view.setUint16(4, 90);
  write(6, 'Exif');
  write(12, little ? 'II' : 'MM');
  view.setUint32(16, 8, little);
  view.setUint16(20, 1, little);
  view.setUint16(22, 0x8769, little);
  view.setUint32(30, 26, little);
  view.setUint16(38, 1, little);
  view.setUint16(40, 0x9003, little);
  view.setUint32(48, 44, little);
  write(56, date);
  return new Blob([view.buffer]);
}

test('propone la fecha que guardó la cámara', async () => {
  expect(await photoDate(jpegWithDate('2026:03:14 10:20:30', true))).toBe('2026-03-14');
  expect(await photoDate(jpegWithDate('2026:03:14 10:20:30', false))).toBe('2026-03-14');
  expect(await photoDate(jpegWithDate('0000:00:00 00:00:00', true))).toBeUndefined();
  expect(await photoDate(new Blob(['no es una foto']))).toBeUndefined();
});
