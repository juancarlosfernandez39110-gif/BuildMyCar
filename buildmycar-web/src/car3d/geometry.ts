import { BufferAttribute, BufferGeometry, Vector3 } from 'three';
import type { BodySpec } from './bodies';
import type { CarShape } from './shape';

/** Desde dónde se proyecta el dibujo (ventanas, faros, juntas) sobre cada cara. */
export type View = 'side' | 'top' | 'front' | 'rear';
export const VIEWS: View[] = ['side', 'top', 'front', 'rear'];

/** Punto del coche: distancia al morro, lado (0 es el centro) y altura. */
type P = [s: number, y: number, z: number];

/** Margen del lienzo sobre la altura del coche. */
export const CANVAS_HEIGHT = 1.05;

function range(count: number) {
  return Array.from({ length: count + 1 }, (_, i) => i / count);
}

/** Malla por secciones: cada fila es media sección, de abajo (lateral) a arriba (centro). */
class Loft {
  private readonly positions: number[] = [];
  private readonly faces = new Map<View, number[]>(VIEWS.map((view) => [view, []]));
  constructor(private readonly shape: CarShape) {}

  private add([s, y, z]: P) {
    this.positions.push(this.shape.spec.length / 2 - s, z, y);
    return this.positions.length / 3 - 1;
  }

  /** `bend` mueve cada punto a lo largo del coche para curvar morro, zaga y lunas. */
  build(rows: P[][], viewOf: (row: number, column: number) => View, bend: (p: P, end?: 'front' | 'rear') => P, caps: boolean) {
    const columns = rows[0]!.length;
    const sides = [1, -1].map((sign) =>
      rows.map((row) => row.map(([s, y, z]) => this.add(bend([s, y * sign, z])))),
    );
    // El centro es común a los dos lados.
    rows.forEach((_, i) => (sides[1]![i]![columns - 1] = sides[0]![i]![columns - 1]!));
    sides.forEach((grid, side) => {
      for (let i = 0; i + 1 < rows.length; i++) {
        for (let j = 0; j + 1 < columns; j++) {
          this.quad(viewOf(i, j), grid[i]![j]!, grid[i + 1]![j]!, grid[i + 1]![j + 1]!, grid[i]![j + 1]!, side === 1);
        }
      }
    });
    if (!caps) return;
    for (const end of ['front', 'rear'] as const) {
      const i = end === 'front' ? 0 : rows.length - 1;
      const across = 28;
      const grid = rows[i]!.map(([s, y, z], j) =>
        range(across).map((t, k) => {
          if (k === 0) return sides[1]![i]![j]!;
          if (k === across) return sides[0]![i]![j]!;
          return this.add(bend([s, y * (2 * t - 1), z], end));
        }),
      );
      for (let j = 0; j + 1 < columns; j++) {
        for (let k = 0; k < across; k++) {
          this.quad(end, grid[j]![k]!, grid[j]![k + 1]!, grid[j + 1]![k + 1]!, grid[j + 1]![k]!, end === 'rear');
        }
      }
    }
  }

  private quad(view: View, a: number, b: number, c: number, d: number, flip: boolean) {
    this.faces.get(view)!.push(...(flip ? [a, b, c, a, c, d] : [a, c, b, a, d, c]));
  }

  /** Una geometría por vista, con las normales calculadas sobre la malla entera para que no se vean cortes. */
  geometries() {
    const whole = new BufferGeometry();
    whole.setAttribute('position', new BufferAttribute(new Float32Array(this.positions), 3));
    whole.setIndex([...this.faces.values()].flat());
    whole.computeVertexNormals();
    const { spec, height } = this.shape;
    const p = new Vector3();
    return VIEWS.map((view) => {
      const uv = new Float32Array((this.positions.length / 3) * 2);
      for (let i = 0; i < uv.length / 2; i++) {
        p.fromArray(this.positions, i * 3);
        uv[i * 2] = view === 'side' || view === 'top' ? 0.5 - p.x / spec.length : 0.5 + p.z / spec.width;
        uv[i * 2 + 1] = view === 'top' ? 0.5 + p.z / spec.width : p.y / (height * CANVAS_HEIGHT);
      }
      const geometry = new BufferGeometry();
      geometry.setAttribute('position', whole.getAttribute('position'));
      geometry.setAttribute('normal', whole.getAttribute('normal'));
      geometry.setAttribute('uv', new BufferAttribute(uv, 2));
      geometry.setIndex(this.faces.get(view)!);
      return { view, geometry };
    });
  }
}

const SIDE_ROWS = 22;
const EDGE_ROWS = 9;
const TOP_ROWS = 12;

/** Perfil del lateral según la altura (0 abajo, 1 en el hombro): bajos remetidos y una línea suave en la puerta. */
function sideProfile(h: number) {
  const tuck = 0.2 * Math.max(0, 0.42 - h) ** 1.5;
  const crease = 0.007 * Math.exp(-(((h - 0.8) / 0.06) ** 2));
  const hollow = 0.007 * Math.exp(-(((h - 0.58) / 0.16) ** 2));
  return 1 - tuck + crease - hollow - 0.06 * Math.max(0, h - 0.8);
}

function bodyStations({ spec, archRadius }: CarShape) {
  const stations = [
    // Sobre las ruedas ya hay otras secciones: mezclarlas deja ondas en los reflejos.
    ...range(150)
      .map((t) => t * spec.length)
      .filter((s) => spec.axles.every((axle) => Math.abs(s - axle) > archRadius)),
    ...range(12).flatMap((t) => {
      const near = 0.09 * (1 - Math.cos((t * Math.PI) / 2));
      return [near, spec.length - near];
    }),
    ...spec.axles.flatMap((axle) => range(48).map((t) => axle - archRadius * Math.cos(t * Math.PI))),
  ].sort((a, b) => a - b);
  return stations.filter((s, i) => i === 0 || s - stations[i - 1]! > 0.004);
}

/** Alto del canto redondeado entre el lateral y el capó. */
const SHOULDER = 0.075;

/** Alto del canto a lo largo del coche: algunos diseños lo afinan en el morro. */
export function edgeOf({ design }: BodySpec, s: number) {
  return design?.edge(s) ?? SHOULDER;
}

/** Media anchura del lateral a una altura, con los pasos de rueda algo marcados. */
export function sideWidth({ spec, deck, halfWidth, archRadius }: CarShape, s: number, z: number, shoulder = deck(s) - edgeOf(spec, s)) {
  const profile = spec.design?.sideProfile ?? sideProfile;
  let y = halfWidth(s) * profile((z - spec.sill) / (shoulder - spec.sill));
  for (const axle of spec.axles) {
    const d = Math.hypot(s - axle, z - spec.wheelRadius) - archRadius;
    y += 0.018 * Math.exp(-((Math.max(0, d) / 0.07) ** 2));
  }
  return y;
}

/** Alturas de las filas del lateral. Si el diseño tiene una arista, hay una fila justo en ella para que quede nítida. */
function sideHeights({ spec }: CarShape, low: number, shoulder: number) {
  const { design } = spec;
  if (!design) return range(SIDE_ROWS).map((t) => low + (shoulder - low) * t);
  // En los coches bajos, el paso de rueda puede llegar hasta la arista: ahí la fila sube con él.
  const crease = Math.max(spec.sill + (shoulder - spec.sill) * design.crease, low + 0.02);
  const above = 5;
  const below = SIDE_ROWS - above - 1;
  return [
    ...range(below).map((t) => low + (crease - 0.007 - low) * t),
    ...range(above).map((t) => crease + (shoulder - crease) * t),
  ];
}

/** Curva el morro y la zaga de la parte baja. */
export function lowerBend({ spec, deck }: CarShape) {
  const faceTop = deck(0);
  return ([s, y, z]: P): P => {
    const front = Math.max(0, 1 - s / 0.9) ** 2;
    const rear = Math.max(0, 1 - (spec.length - s) / 0.7) ** 2;
    const across = (y / (spec.width / 2)) ** 2;
    // El morro sobresale a media altura y se retrasa hacia el capó y hacia los bajos.
    const nose = 0.2 * across + 0.22 * ((z - faceTop * 0.62) / faceTop) ** 2;
    const tail = 0.13 * across + 0.2 * ((z - deck(spec.length) * 0.72) / faceTop) ** 2;
    // El portón se inclina hacia la luna.
    const { hatchLean = 0, hatchFrom = 0 } = spec.design ?? {};
    const hatch = hatchLean * Math.max(0, (z - hatchFrom) / 0.25) ** 1.4;
    return [s + front * nose - rear * (tail + hatch), y, z];
  };
}

/** Parte baja: laterales, capó, maletero, morro y zaga. */
export function lowerBody(shape: CarShape) {
  const { spec, deck, bottom } = shape;
  const rows = bodyStations(shape).map((s) => {
    const toEnd = Math.min(s, spec.length - s);
    const radius = 0.05;
    const drop = toEnd < radius ? radius - Math.sqrt(radius ** 2 - (radius - toEnd) ** 2) : 0;
    const top = deck(s) - drop;
    const low = bottom(s);
    const edge = edgeOf(spec, s);
    const inset = edge * 1.73;
    const shoulder = top - edge;
    const row: P[] = [];
    const widthAt = (z: number) => sideWidth(shape, s, z, shoulder);
    for (const z of sideHeights(shape, low, shoulder)) {
      row.push([s, widthAt(z), z]);
    }
    const start = widthAt(shoulder);
    for (const t of range(EDGE_ROWS).slice(1)) {
      const angle = (t * Math.PI) / 2;
      row.push([s, start - inset * (1 - Math.cos(angle)), shoulder + edge * Math.sin(angle) * 0.82]);
    }
    const inner = start - inset;
    for (const t of range(TOP_ROWS).slice(1)) {
      row.push([s, inner * (1 - t), shoulder + edge * (0.82 + 0.18 * Math.sin((t * Math.PI) / 2)) + 0.012 * (1 - (1 - t) ** 2)]);
    }
    return row;
  });

  const bend = lowerBend(shape);
  const loft = new Loft(shape);
  loft.build(rows, (_, j) => (j < SIDE_ROWS + 3 ? 'side' : 'top'), bend, true);
  return { surfaces: loft.geometries(), underside: underside(rows, bend, spec.length) };
}

/** Bajos y pasos de rueda: una lámina oscura que une los dos bordes inferiores. */
function underside(rows: P[][], bend: (p: P) => P, length: number) {
  const positions: number[] = [];
  const index: number[] = [];
  rows.forEach((row, i) => {
    for (const sign of [1, -1]) {
      const [s, y, z] = bend([row[0]![0], (row[0]![1] - 0.004) * sign, row[0]![2]]);
      positions.push(length / 2 - s, z, y);
    }
    if (i > 0) {
      const a = (i - 1) * 2;
      index.push(a, a + 1, a + 2, a + 1, a + 3, a + 2);
    }
  });
  const geometry = new BufferGeometry();
  geometry.setAttribute('position', new BufferAttribute(new Float32Array(positions), 3));
  geometry.setIndex(index);
  geometry.computeVertexNormals();
  return geometry;
}

/** Parte alta: lunas, montantes y techo. */
export function cabin(shape: CarShape) {
  const { spec, deck, roof, halfWidth, roofFrom, roofTo, height } = shape;
  const [windscreenEnd, rearStart] = spec.glass;
  const stations = arcStations(roof, roofFrom, roofTo, 110);
  const rows = stations.map((s) => {
    const base = deck(s) - 0.09;
    const top = Math.max(roof(s), base + 0.004);
    const rise = top - base;
    const edge = Math.min(0.09, rise * 0.45);
    const belt = halfWidth(s) - 0.075;
    const widthAt = (z: number) => belt - (z - base) * spec.lean * (0.75 + 0.35 * ((z - base) / (height - base)));
    const row: P[] = [];
    for (const t of range(SIDE_ROWS)) {
      const z = base + (rise - edge) * t;
      row.push([s, widthAt(z), z]);
    }
    const start = widthAt(top - edge);
    for (const t of range(EDGE_ROWS).slice(1)) {
      const angle = (t * Math.PI) / 2;
      row.push([s, start - edge * 1.15 * (1 - Math.cos(angle)), top - edge + edge * Math.sin(angle) * 0.8]);
    }
    const inner = start - edge * 1.15;
    for (const t of range(TOP_ROWS).slice(1)) {
      row.push([s, inner * (1 - t), top - edge * 0.2 * Math.cos((t * Math.PI) / 2)]);
    }
    return row;
  });
  const bend = ([s, y, z]: P): P => {
    const front = Math.max(0, (windscreenEnd - s) / (windscreenEnd - roofFrom));
    const rear = Math.max(0, (s - rearStart) / (roofTo - rearStart));
    const middle = 1 - (y / (spec.width / 2)) ** 2;
    // En un portón, la luna sigue la curva de la chapa que tiene debajo.
    const back = spec.design?.hatchLean ? 0.165 * (middle - 1) : 0.1 * middle;
    return [s - 0.17 * front * middle + back * rear, y, z];
  };
  const loft = new Loft(shape);
  loft.build(
    rows,
    (i, j) => {
      if (j < SIDE_ROWS + 4) return 'side';
      if (stations[i]! < windscreenEnd) return 'front';
      return stations[i]! >= rearStart ? 'rear' : 'top';
    },
    bend,
    false,
  );
  return loft.geometries();
}

/** Reparte las secciones por longitud de curva, para que las lunas casi verticales también queden suaves. */
function arcStations(curve: (s: number) => number, from: number, to: number, count: number) {
  const samples = range(2000).map((t) => from + (to - from) * t);
  const lengths = [0];
  samples.slice(1).forEach((s, i) => {
    lengths.push(lengths[i]! + Math.hypot(s - samples[i]!, curve(s) - curve(samples[i]!)));
  });
  const total = lengths[lengths.length - 1]!;
  let k = 0;
  return range(count).map((t) => {
    while (k < samples.length - 1 && lengths[k]! < t * total) k++;
    return samples[k]!;
  });
}
