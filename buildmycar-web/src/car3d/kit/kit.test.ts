import { expect, test } from 'vitest';
import type { Category, Status } from '../../api/types';
import { fitted, type Kit, kitOf } from './kit';

const part = (name: string, category: Category, status: Status = 'PLANNED') => ({ name, category, status });

test.each<[string, Category, Kit]>([
  ['Japan Racing Llanta JR11 17 pulgadas', 'WHEELS', { wheels: { color: '#35373c', size: 17 } }],
  ['Llantas BBS 19" doradas', 'WHEELS', { wheels: { color: '#c8962e', size: 19 } }],
  ['OZ Racing Llanta Ultraleggera 8x18', 'WHEELS', { wheels: { color: '#35373c', size: 18 } }],
  ['Llantas 8.5x19 blancas', 'WHEELS', { wheels: { color: '#e8e8ea', size: 19 } }],
  ['Eibach Separador de rueda Pro-Spacer S90-2-20-021', 'WHEELS', { spacers: true }],
  ['H&R Muelles deportivos de rebaje', 'SUSPENSION', { height: -0.03 }],
  ['KW Suspensión roscada Variante 3', 'SUSPENSION', { height: -0.045 }],
  ['Kit de elevación con muelles', 'SUSPENSION', { height: 0.05 }],
  ['Maxton Design Extensión de alerón', 'EXTERIOR', { spoiler: 'LIP' }],
  ['Alerón GT de carbono', 'EXTERIOR', { spoiler: 'WING' }],
  ['Maxton Design Splitter delantero', 'EXTERIOR', { splitter: true }],
  ['Spoiler delantero', 'EXTERIOR', { splitter: true }],
  ['Maxton Design Extensiones de taloneras', 'EXTERIOR', { skirts: true }],
  ['Maxton Design Difusor trasero', 'EXTERIOR', { diffuser: true }],
  ['Kit de carrocería', 'EXTERIOR', { splitter: true, skirts: true, diffuser: true }],
  ['Aletines', 'EXTERIOR', { arches: true }],
  ['Milltek Escape cat-back para Golf 5 GTI 2.0 TFSI', 'EXHAUST', { exhaust: 'SINGLE' }],
  ['Escape de doble salida', 'EXHAUST', { exhaust: 'DOUBLE' }],
  ['Brembo Kit de frenos delanteros Gran Turismo', 'BRAKES', { brakes: { color: '#b3121a', big: true } }],
  ['Pintura para pinzas de freno amarilla', 'EXTERIOR', { brakes: { color: '#f2c40c', big: false } }],
])('reconoce «%s»', (name, category, kit) => {
  expect(kitOf({ name, category })).toEqual(kit);
});

test.each<[string, Category]>([
  ['Michelin Neumático Pilot Sport 5 225/40 R18', 'WHEELS'],
  ['McGard Juego de tornillos antirrobo', 'WHEELS'],
  ['Tornillos para llantas', 'WHEELS'],
  ['Bilstein Amortiguador B8', 'SUSPENSION'],
  ['H&R Barra estabilizadora 26 mm 33662-3', 'SUSPENSION'],
  ['HJS Downpipe con catalizador deportivo homologado', 'EXHAUST'],
  ['Colectores de escape', 'EXHAUST'],
  ['EBC Pastillas delanteras Yellowstuff', 'BRAKES'],
  ['Motul Líquido de frenos RBF 600 500 ml', 'BRAKES'],
  ['3M Vinilo para carrocería serie 2080 (metro lineal)', 'EXTERIOR'],
  ['Pioneer Radio con pantalla, CarPlay y Android Auto', 'ELECTRONICS'],
])('no enseña «%s»', (name, category) => {
  expect(kitOf({ name, category })).toBeUndefined();
});

test('cada etapa enseña lo suyo, y lo previsto sustituye a lo instalado', () => {
  const old = part('Llantas negras', 'WHEELS', 'INSTALLED');
  const next = part('Llantas rojas', 'WHEELS', 'PLANNED');
  const turbo = part('Turbo', 'ENGINE', 'INSTALLED');
  const discarded = part('Alerón', 'EXTERIOR', 'DISCARDED');
  const all = [next, old, turbo, discarded];
  expect(fitted(all, 'STOCK')).toEqual({ kit: {}, visible: [], hidden: [] });
  expect(fitted(all, 'INSTALLED')).toEqual({
    kit: { wheels: { color: '#0d0d0f', size: undefined } },
    visible: [old],
    hidden: [turbo],
  });
  expect(fitted(all, 'PLANNED')).toEqual({
    kit: { wheels: { color: '#b3121a', size: undefined } },
    visible: [next],
    hidden: [turbo],
  });
});
