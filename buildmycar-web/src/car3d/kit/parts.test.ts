import { Box3, BufferGeometry, Mesh, Vector3 } from 'three';
import { expect, test } from 'vitest';
import { type DesignId, DESIGNS } from '../models/designs';
import { shapeOf } from '../shape';
import type { Kit } from './kit';
import { fitKit } from './parts';

const TYPES = Object.keys(DESIGNS) as DesignId[];
const PIECES: Kit[] = [
  { splitter: true }, { skirts: true }, { diffuser: true }, { arches: true }, { spoiler: 'LIP' }, { spoiler: 'WING' },
];

/** Positivo si las caras miran hacia fuera; si no, la pieza se vería hueca. */
function volume(geometry: BufferGeometry) {
  const points = geometry.toNonIndexed().getAttribute('position');
  const at = (i: number) => new Vector3().fromBufferAttribute(points, i);
  let sum = 0;
  for (let i = 0; i < points.count; i += 3) sum += at(i).dot(at(i + 1).cross(at(i + 2))) / 6;
  return sum;
}

test.each(TYPES)('las piezas encajan en la carrocería %s', (type) => {
  const shape = shapeOf(DESIGNS[type]);
  const { length, width } = shape.spec;
  for (const kit of PIECES) {
    const name = JSON.stringify(kit);
    const { parts } = fitKit(shape, kit);
    parts.traverse((part) => part instanceof Mesh && expect(volume(part.geometry), name).toBeGreaterThan(0));
    const { min, max } = new Box3().setFromObject(parts);
    expect(max.x, name).toBeLessThan(length / 2 + 0.15);
    expect(min.x, name).toBeGreaterThan(-length / 2 - 0.15);
    expect(max.z, name).toBeLessThan(width / 2 + 0.1);
    expect(min.z, name).toBeCloseTo(-max.z, 2);
    // Con el coche rebajado del todo, nada toca el suelo.
    expect(min.y, name).toBeGreaterThan(0.06);
    expect(max.y, name).toBeLessThan(shape.height + 0.3);
  }
});

test('sin piezas solo hay cuatro ruedas de serie', () => {
  const { wheels, parts } = fitKit(shapeOf(DESIGNS.SEDAN), {});
  expect(wheels.children).toHaveLength(4);
  expect(parts.children).toHaveLength(0);
});
