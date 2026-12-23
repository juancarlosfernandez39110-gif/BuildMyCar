import { screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, test } from 'vitest';
import { fakeApi, open, reply } from '../test/fakeApi';

const suspension = {
  id: 'suspension',
  title: 'Muelles y amortiguadores',
  category: 'SUSPENSION',
  level: 'REFORM',
  codes: ['5.1'],
  summary: 'Rebajar el coche es una reforma.',
  notes: ['Un recambio equivalente no lo es.'],
  papers: [{ id: 'PROJECT', name: 'Proyecto técnico', help: 'Lo redacta un técnico.' }],
};
const guide = {
  checkedOn: '2026-12-23',
  sources: [{ title: 'Manual de Reformas', url: 'https://example.com/manual.pdf' }],
  topics: [suspension],
};
const part = {
  id: 7,
  brand: 'Bilstein',
  name: 'Amortiguador B8',
  category: 'SUSPENSION',
  price: 170,
  priceCheckedOn: null,
  url: null,
  own: false,
};

test('la guía avisa de que es orientativa y enlaza sus fuentes con la fecha', async () => {
  fakeApi({ 'GET /homologation': guide });
  open('/homologacion');

  await screen.findByText('Es una orientación, no un consejo legal.');
  screen.getByText(/Fuentes consultadas el 23 de diciembre de 2026/);
  expect(screen.getByRole('link', { name: 'Manual de Reformas' }).getAttribute('href')).toBe(
    'https://example.com/manual.pdf',
  );
  screen.getByText('Suele ser reforma');
  screen.getByText('Proyecto técnico.');
});

test('un proyecto muestra cada modificación, también las que la guía no reconoce', async () => {
  fakeApi({
    'GET /homologation': guide,
    'GET /projects/2/homologation': {
      modifications: [
        { modificationId: 3, name: 'Muelles Eibach', category: 'SUSPENSION', topic: suspension },
        { modificationId: 4, name: 'Cosa rara', category: 'OTHER', topic: null },
      ],
    },
  });
  open('/proyectos/2/homologacion');

  await screen.findByRole('heading', { name: 'Muelles Eibach' });
  screen.getByRole('heading', { name: 'Cosa rara' });
  screen.getByText('Consulta con tu ITV');
  screen.getByText('La guía no reconoce esta pieza. Pregunta en tu ITV antes de montarla.');
});

test('la ficha de una pieza del catálogo dice si suele ser reforma y qué papeles piden', async () => {
  fakeApi({
    'GET /parts': { parts: [part], hasMore: false },
    'GET /homologation/part?name=Bilstein+Amortiguador+B8': { topic: suspension },
  });
  open('/catalogo');
  await userEvent.click(await screen.findByRole('button', { name: /Bilstein/ }));

  const notice = within(await screen.findByRole('region', { name: 'ITV y homologación' }));
  notice.getByText('Suele ser reforma');
  notice.getByText('Papeles habituales: proyecto técnico.');
});

test('si el aviso no se puede cargar, la ficha de la pieza funciona igual', async () => {
  const calls = fakeApi({
    'GET /parts': { parts: [part], hasMore: false },
    'GET /homologation/part?name=Bilstein+Amortiguador+B8': reply(500, {}),
  });
  open('/catalogo');
  await userEvent.click(await screen.findByRole('button', { name: /Bilstein/ }));
  within(screen.getByRole('dialog')).getByRole('button', { name: 'Cerrar' });

  expect(calls.some((call) => call.path.startsWith('/homologation/part'))).toBe(true);
  expect(screen.queryByRole('region', { name: 'ITV y homologación' })).toBeNull();
});
