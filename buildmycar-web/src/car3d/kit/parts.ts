import { BoxGeometry, BufferGeometry, CylinderGeometry, Float32BufferAttribute, Group, type Material, Mesh, Vector3 } from 'three';
import { lowerBend, sideWidth } from '../geometry';
import { BLACK, SATIN, STEEL } from '../materials';
import type { CarShape } from '../shape';
import { createWheel } from '../wheel';
import type { Kit } from './kit';

const SIDES = [1, -1];

/** Ruedas y piezas de un kit. Son formas genéricas que se adaptan a las medidas de cada carrocería. */
export function fitKit(shape: CarShape, kit: Kit) {
  const parts = new Group();
  if (kit.splitter) parts.add(splitter(shape));
  if (kit.skirts) parts.add(...SIDES.map((side) => skirt(shape, side)));
  if (kit.diffuser) parts.add(diffuser(shape));
  if (kit.arches) parts.add(...SIDES.flatMap((side) => shape.spec.axles.map((axle) => arch(shape, axle, side))));
  if (kit.spoiler) parts.add(kit.spoiler === 'WING' ? wing(shape) : lip(shape));
  if (kit.exhaust) parts.add(exhaust(shape, kit.exhaust === 'DOUBLE'));
  return { wheels: wheels(shape, kit), parts };
}

function wheels({ spec }: CarShape, kit: Kit) {
  const group = new Group();
  const outwards = (kit.spacers ? 0.02 : 0) + (kit.arches ? 0.035 : 0);
  for (const axle of spec.axles) {
    for (const side of SIDES) {
      const wheel = createWheel(spec.wheelRadius, { ...kit.wheels, brakes: kit.brakes, stock: spec.design?.spokes });
      wheel.position.set(spec.length / 2 - axle, spec.wheelRadius, side * (spec.width / 2 - 0.135 + outwards));
      if (side < 0) wheel.rotation.y = Math.PI;
      group.add(wheel);
    }
  }
  return group;
}

function steps(from: number, to: number, count: number) {
  return Array.from({ length: count + 1 }, (_, i) => from + ((to - from) * i) / count);
}

/** Pieza alargada que une perfiles cerrados con el mismo número de puntos, con sus dos extremos tapados. */
function sweep(sections: Vector3[][], material: Material) {
  const positions: number[] = [];
  const face = (...corners: Vector3[]) => corners.forEach((corner) => positions.push(...corner.toArray()));
  const cap = (section: Vector3[]) => section.slice(2).forEach((point, i) => face(section[0]!, section[i + 1]!, point));
  sections.slice(1).forEach((next, i) => {
    const previous = sections[i]!;
    previous.forEach((a, j) => {
      const k = (j + 1) % previous.length;
      face(a, next[j]!, next[k]!);
      face(a, next[k]!, previous[k]!);
    });
  });
  cap([...sections[0]!].reverse());
  cap(sections[sections.length - 1]!);
  const geometry = new BufferGeometry();
  geometry.setAttribute('position', new Float32BufferAttribute(positions, 3));
  geometry.computeVertexNormals();
  return new Mesh(geometry, material);
}

/** Lámina horizontal que sigue un borde visto desde arriba. `outset` es cuánto sobresale en cada punto (0 a 1). */
function blade(edge: Vector3[], y: number, thickness: number, inset: number, outset: (t: number) => number) {
  return sweep(
    edge.map((point, i) => {
      const along = edge[Math.min(i + 1, edge.length - 1)]!.clone().sub(edge[Math.max(i - 1, 0)]!);
      const outwards = new Vector3(-along.z, 0, along.x).normalize();
      const at = (distance: number, height: number) => point.clone().addScaledVector(outwards, distance).setY(height);
      const out = outset(i / (edge.length - 1));
      return [at(-inset, y), at(out, y), at(out, y + thickness), at(-inset, y + thickness)];
    }),
    SATIN,
  );
}

/** Borde inferior del morro o de la zaga, de un paso de rueda al otro. */
function bumperEdge(shape: CarShape, end: 'front' | 'rear') {
  const { spec, bottom, archRadius } = shape;
  const bend = lowerBend(shape);
  const tip = end === 'front' ? 0 : spec.length;
  const wheel = end === 'front' ? spec.axles[0] - archRadius - 0.02 : spec.axles[1] + archRadius + 0.02;
  const at = (s: number, y: number) => {
    const [x, z] = bend([s, y, bottom(s)]);
    return new Vector3(spec.length / 2 - x, 0, z);
  };
  const width = (s: number) => sideWidth(shape, s, bottom(s));
  const corner = width(tip);
  const side = steps(wheel, tip, 24).slice(0, -1);
  const left = side.map((s) => at(s, -width(s)));
  const right = side.map((s) => at(s, width(s))).reverse();
  const edge = [...left, ...steps(-corner, corner, 24).map((y) => at(tip, y)), ...right];
  // Las láminas crecen hacia la izquierda del recorrido: en la zaga se recorre al revés.
  return end === 'front' ? edge.reverse() : edge;
}

/** Sobresale por igual y se afina al llegar a los pasos de rueda. */
const tapered = (outset: number) => (t: number) => outset * Math.min(1, 6 * Math.min(t, 1 - t)) + 0.004;

function splitter(shape: CarShape) {
  return blade(bumperEdge(shape, 'front'), shape.bottom(0) - 0.018, 0.02, 0.12, tapered(0.065));
}

function diffuser(shape: CarShape) {
  const { spec, bottom } = shape;
  const group = new Group();
  const low = bottom(spec.length) - 0.02;
  group.add(blade(bumperEdge(shape, 'rear'), low, 0.018, 0.12, tapered(0.03)));
  for (const y of [-0.42, -0.21, 0, 0.21, 0.42]) {
    const [s] = lowerBend(shape)([spec.length, y, low + 0.05]);
    const fin = new Mesh(new BoxGeometry(0.3, 0.13, 0.014), SATIN);
    fin.position.set(spec.length / 2 - s + 0.09, low + 0.045, y);
    group.add(fin);
  }
  return group;
}

function skirt(shape: CarShape, side: number) {
  const { spec, archRadius } = shape;
  const edge = steps(spec.axles[0] + archRadius + 0.02, spec.axles[1] - archRadius - 0.02, 40).map(
    (s) => new Vector3(spec.length / 2 - s, 0, side * sideWidth(shape, s, spec.sill)),
  );
  return blade(side > 0 ? edge.reverse() : edge, spec.sill - 0.012, 0.024, 0.06, tapered(0.075));
}

/** Aletín: rodea el paso de rueda y baja recto hasta los bajos. */
function arch(shape: CarShape, axle: number, side: number) {
  const { spec, archRadius } = shape;
  const drop = spec.wheelRadius - spec.sill;
  // Cada punto del recorrido: dirección desde el centro de la rueda y cuánto baja de él.
  const path = [
    ...steps(drop, 0, 4).map((down) => ({ angle: 0, down })),
    ...steps(0, Math.PI, 40).slice(1).map((angle) => ({ angle, down: 0 })),
    ...steps(0, drop, 4).slice(1).map((down) => ({ angle: Math.PI, down })),
  ];
  const sections = path.map(({ angle, down }) => {
    const at = (radius: number, out: number) => {
      const s = axle - radius * Math.cos(angle);
      const z = spec.wheelRadius + radius * Math.sin(angle) - down;
      return new Vector3(spec.length / 2 - s, z, side * (sideWidth(shape, s, z) + out));
    };
    return [at(archRadius - 0.008, -0.05), at(archRadius - 0.008, 0.045), at(archRadius + 0.03, 0.04), at(archRadius + 0.075, -0.004)];
  });
  return sweep(side > 0 ? sections.reverse() : sections, BLACK);
}

/** Final del techo o, si lo hay, del maletero: ahí va el alerón. */
function trailingEdge(shape: CarShape) {
  const { spec, deck, roof, halfWidth, roofTo, height } = shape;
  if (spec.length - roofTo > 0.25 && !spec.bed) {
    const s = spec.length - 0.075;
    const bend = lowerBend(shape);
    const half = halfWidth(s) - 0.17;
    return {
      half,
      onRoof: false,
      at(y: number) {
        const [x, , z] = bend([s, y, deck(s)]);
        return new Vector3(spec.length / 2 - x, z - 0.012 * (y / half) ** 2, y);
      },
    };
  }
  const s = spec.glass[1] - 0.02;
  const base = deck(s) - 0.09;
  const half = halfWidth(s) - 0.18 - (roof(s) - base) * spec.lean * (0.75 + (0.35 * (roof(s) - base)) / (height - base));
  return {
    half,
    onRoof: true,
    at: (y: number, ahead = 0) => new Vector3(spec.length / 2 - s + ahead, roof(s - ahead) - 0.016 * (y / half) ** 2, y),
  };
}

function lip(shape: CarShape) {
  const { half, at, onRoof } = trailingEdge(shape);
  return sweep(
    steps(half, -half, 40).map((y) => {
      const point = at(y);
      const size = Math.min(1, 0.25 + 5 * (1 - Math.abs(y) / half));
      const p = (back: number, up: number) => new Vector3(point.x - back, point.y + up, y);
      if (onRoof) {
        // Prolonga la línea del techo por encima de la luna.
        const start = at(y, 0.16);
        const end = 0.09 + 0.12 * size;
        return [p(0, -0.05), start.clone().setY(start.y - 0.02), start.clone().setY(start.y + 0.004), p(0, 0.03), p(end, 0.022), p(end, -0.004)];
      }
      return [p(-0.09, -0.02), p(-0.09, 0.002), p(0.045 * size, 0.062 * size), p(0.05 * size, 0.045 * size), p(0.02, -0.02)];
    }),
    SATIN,
  );
}

function wing(shape: CarShape) {
  const { half, at, onRoof } = trailingEdge(shape);
  const raised = onRoof ? 0.12 : 0.2;
  const group = new Group();
  const centre = at(0);
  const span = Math.min(half + 0.1, shape.spec.width / 2 - 0.08);
  const y = centre.y + raised;
  const box = (length: number, height: number, width: number, up: number, z: number, x = centre.x + 0.04) => {
    const mesh = new Mesh(new BoxGeometry(length, height, width), SATIN);
    mesh.position.set(x, up, z);
    group.add(mesh);
  };
  // Ala con el borde de salida levantado.
  const profile = [[0.15, -0.02], [0.13, 0.006], [0, 0.012], [-0.14, 0.05], [-0.145, 0.04], [0, -0.012]];
  group.add(
    sweep(
      steps(span, -span, 2).map((z) => profile.map(([x, up]) => new Vector3(centre.x + 0.04 + x!, y + up!, z))),
      SATIN,
    ),
  );
  for (const side of SIDES) {
    box(0.32, 0.12, 0.012, y + 0.01, side * span);
    box(0.09, raised + 0.05, 0.016, y - raised / 2 - 0.02, side * span * 0.55);
  }
  return group;
}

function exhaust({ spec }: CarShape, double: boolean) {
  const group = new Group();
  const radius = double ? 0.046 : 0.056;
  for (const side of SIDES) {
    for (const y of double ? [0.48, 0.6] : [0.55]) {
      const at = (mesh: Mesh, s: number) => {
        mesh.rotation.z = Math.PI / 2;
        mesh.position.set(spec.length / 2 - s, spec.sill + 0.09, side * y);
        group.add(mesh);
      };
      at(new Mesh(new CylinderGeometry(radius, radius, 0.2, 40, 1, true), STEEL), spec.length - 0.16);
      at(new Mesh(new CylinderGeometry(radius * 0.86, radius * 0.86, 0.2, 40, 1, true), STEEL), spec.length - 0.162);
      at(new Mesh(new CylinderGeometry(radius * 0.86, radius * 0.86, 0.01, 40), BLACK), spec.length - 0.14);
    }
  }
  return group;
}
