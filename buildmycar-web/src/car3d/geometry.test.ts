import { type BufferGeometry, Vector3 } from 'three';
import { expect, test } from 'vitest';
import { cabin, lowerBody } from './geometry';
import { type DesignId, DESIGNS } from './models/designs';
import { shapeOf } from './shape';

const TYPES = Object.keys(DESIGNS) as DesignId[];

/** Caras de la chapa, con su centro, la dirección hacia la que miran y la que dan sus normales. */
function facesOf(geometry: BufferGeometry) {
  const index = [...geometry.getIndex()!.array];
  const read = (name: string, i: number) => new Vector3().fromBufferAttribute(geometry.getAttribute(name), i);
  return Array.from({ length: index.length / 3 }, (_, f) => {
    const corners = index.slice(f * 3, f * 3 + 3);
    const [a, b, c] = corners.map((i) => read('position', i)) as [Vector3, Vector3, Vector3];
    const facing = b.clone().sub(a).cross(c.clone().sub(a));
    const normal = corners.reduce((sum, i) => sum.add(read('normal', i)), new Vector3());
    return { centre: a.clone().add(b).add(c).divideScalar(3), facing, normal };
  });
}

test.each(TYPES)('la carrocería %s cabe en sus medidas y mira hacia fuera', (type) => {
  const shape = shapeOf(DESIGNS[type]);
  const { length, width } = shape.spec;
  const surfaces = [...lowerBody(shape).surfaces, ...cabin(shape)];
  for (const { view, geometry } of surfaces) {
    const faces = facesOf(geometry);
    // Las caras degeneradas no se ven y no tienen dirección.
    const visible = faces.filter(({ facing }) => facing.length() > 1e-7);
    const outward = visible.filter(({ facing, centre }) => {
      if (view === 'side') return facing.z * centre.z > 0;
      if (view === 'top') return facing.y > 0;
      return view === 'front' ? facing.x > 0 : facing.x < 0;
    });
    expect(outward.length, view).toBeGreaterThanOrEqual(visible.length * 0.97);
    for (const { centre, normal } of visible) {
      expect(normal.length()).toBeGreaterThan(1);
      expect(Math.abs(centre.x)).toBeLessThan(length / 2 + 0.2);
      expect(Math.abs(centre.z)).toBeLessThan(width / 2 + 0.05);
      expect(centre.y).toBeGreaterThan(0.1);
      expect(centre.y).toBeLessThan(shape.height + 0.05);
    }
  }
});
