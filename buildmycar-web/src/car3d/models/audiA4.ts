import {
  CatmullRomCurve3,
  Mesh,
  MeshStandardMaterial,
  type Object3D,
  SphereGeometry,
  TubeGeometry,
  Vector3,
} from 'three';
import { RoundedBoxGeometry } from 'three/examples/jsm/geometries/RoundedBoxGeometry.js';
import { between, type Board, GLASS, mirrored, plate, SEAM, TRIM, windowAcross } from '../artwork';
import type { BodySpec, Point } from '../bodies';
import { smoothCurve } from '../curve';
import { edgeOf, lowerBend, sideWidth } from '../geometry';
import { GLOSS } from '../materials';
import type { CarShape } from '../shape';

const CHROME = '#c4c8ce';
const LENS = '#14181e';
const RED = '#3c0307';
const DAYLIGHT = '#fff6e6';
const REAR_LIGHT = '#ff1c1c';

const METAL = new MeshStandardMaterial({ color: CHROME, roughness: 0.22, metalness: 0.85 });
const SLAT = new MeshStandardMaterial({ color: '#8b9098', roughness: 0.35, metalness: 0.8 });
const PLATE = new MeshStandardMaterial({ color: '#d9d9dc', roughness: 0.5 });

/** Altura de la arista que une los faros con los pilotos. */
const CREASE = 0.93;

/** Contorno de la parrilla, de medio lado: distancia al centro y altura. */
const GRILLE: Point[] = [[0.39, 0.682], [0.48, 0.6], [0.49, 0.55], [0.39, 0.29], [0.35, 0.265]];

/*
 * Faros y pilotos: la parte delantera (o trasera) se dibuja según la distancia al centro, y la lateral, según la
 * distancia a la punta. Las dos se encuentran en la esquina, así que comparten la altura en ese punto.
 */
const HEADLIGHT = {
  front: {
    high: smoothCurve([[0.45, 0.65], [0.53, 0.672], [0.8, 0.692]]),
    low: smoothCurve([[0.45, 0.625], [0.49, 0.578], [0.58, 0.572], [0.62, 0.592], [0.8, 0.6]]),
    from: 0.45,
  },
  side: {
    high: smoothCurve([[0, 0.682], [0.13, 0.69], [0.3, 0.732], [0.5, 0.775]]),
    low: smoothCurve([[0, 0.598], [0.13, 0.602], [0.3, 0.64], [0.42, 0.705], [0.5, 0.77]]),
    to: 0.5,
  },
};
const TAILLIGHT = {
  front: {
    high: smoothCurve([[0.4, 0.895], [0.5, 0.905], [0.85, 0.918]]),
    low: smoothCurve([[0.4, 0.862], [0.45, 0.815], [0.6, 0.8], [0.85, 0.79]]),
    from: 0.4,
  },
  side: {
    high: smoothCurve([[0, 0.916], [0.1, 0.918], [0.42, 0.912]]),
    low: smoothCurve([[0, 0.79], [0.1, 0.79], [0.25, 0.815], [0.36, 0.86], [0.42, 0.908]]),
    to: 0.42,
  },
};

/** Audi A4 berlina de 2016 a 2024. Medidas públicas; dibujo propio, a mano y sin logotipos. */
export const AUDI_A4: BodySpec = {
  length: 4.726,
  width: 1.842,
  axles: [0.88, 3.7],
  wheelRadius: 0.335,
  sill: 0.19,
  deck: [[0, 0.77], [0.12, 0.806], [0.5, 0.876], [1, 0.94], [1.4, 0.965], [2.4, 0.968], [3.3, 0.99], [4, 1.03], [4.5, 1.055], [4.64, 1.058], [4.726, 1.045]],
  roof: [[1.28, 0.9], [1.72, 1.165], [2.12, 1.348], [2.4, 1.41], [2.75, 1.427], [3.15, 1.41], [3.5, 1.345], [3.85, 1.215], [4.13, 1.09], [4.24, 1.0]],
  glass: [2.14, 3.42],
  windows: { from: 1.6, to: 3.78, pillars: [2.56, 3.38] },
  doors: [1.42, 2.52, 3.5],
  lean: 0.42,
  design: {
    crease: CREASE,
    edge: smoothCurve([[0, 0.03], [0.15, 0.036], [0.7, 0.075], [4.726, 0.075]]),
    sideProfile,
    artwork: { side, top, front, rear },
    pixelsPerMetre: { side: 640, front: 900, rear: 900 },
    details,
  },
};

/** Arista viva bajo las ventanillas, puerta algo cóncava y otra línea más suave cerca de los bajos. */
function sideProfile(h: number) {
  const tuck = 0.2 * Math.max(0, 0.36 - h) ** 1.5;
  const above = 0.55 * Math.max(0, h - CREASE);
  const under = 0.014 * Math.exp(-Math.max(0, CREASE - h) / 0.07) * (h <= CREASE ? 1 : 0) + (h > CREASE ? 0.014 : 0);
  const sillLine = 0.008 * Math.exp(-(((h - 0.24) / 0.07) ** 2));
  return 0.99 - tuck - above + under + sillLine;
}

function creaseHeight({ spec, deck }: CarShape, s: number) {
  return spec.sill + (deck(s) - edgeOf(spec, s) - spec.sill) * CREASE;
}

function region(low: (x: number) => number, high: (x: number) => number, from: number, to: number): Point[] {
  const steps = between(from, to, 60);
  return [...steps.map((x): Point => [x, high(x)]), ...steps.reverse().map((x): Point => [x, low(x)])];
}

function side(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof, bottom } = shape;
  const { length } = spec;
  color.shape(
    [...between(0, length, 300).map((s): Point => [s, bottom(s) + 0.035]), [length, 0], [0, 0]],
    TRIM,
    0.001,
  );

  // Ventanillas con marco cromado, acabadas en punta hacia el montante trasero.
  const { from, to, pillars } = spec.windows;
  const top = 3.42;
  const low = (s: number) => deck(s) + 0.022;
  const high = (s: number) =>
    s < top ? roof(s) - 0.075 : roof(top) - 0.075 + ((low(to) + 0.035 - roof(top) + 0.075) * (s - top)) / (to - top);
  const glass = region(low, high, from, to);
  color.shape(glass, CHROME, 0.05);
  color.shape(glass, TRIM, 0.026);
  color.shape(glass, GLASS, 0.004);
  const [middle, last] = pillars as [number, number];
  color.line([[middle, low(middle)], [middle + 0.05, high(middle + 0.05)]], '#101114', 0.075);
  color.line([[last, low(last)], [last - 0.015, high(last - 0.015)]], '#101114', 0.03);

  // Puertas. La junta del capó va por la arista, del faro a la puerta.
  const sill = spec.sill + 0.075;
  const arch = spec.wheelRadius + shape.archRadius * 0.72;
  const [first, second, third] = spec.doors as [number, number, number];
  color.line([[first + 0.05, deck(first)], [first, creaseHeight(shape, first)], [first, 0.6], [first - 0.015, sill]], SEAM, 0.008);
  color.line([[second, deck(second)], [second, 0.6], [second - 0.01, sill]], SEAM, 0.008);
  color.line([[to - 0.02, deck(to)], [third + 0.17, 0.88], [third + 0.07, 0.76], [third - 0.08, arch]], SEAM, 0.008);
  color.line([[first, sill], [spec.axles[1] - shape.archRadius - 0.03, sill]], SEAM, 0.008);
  color.line(between(HEADLIGHT.side.to - 0.05, first, 30).map((s): Point => [s, creaseHeight(shape, s) + 0.004]), SEAM, 0.008);
  // Uniones de los paragolpes y tapa del depósito.
  color.line([[0.42, 0.72], [0.47, 0.6], [spec.axles[0] - shape.archRadius - 0.01, 0.5]], SEAM, 0.006);
  color.line([[length - 0.3, 0.83], [length - 0.36, 0.66], [spec.axles[1] + shape.archRadius + 0.01, 0.56]], SEAM, 0.006);

  const { side: head } = HEADLIGHT;
  color.shape(region(head.low, head.high, 0, head.to), LENS, 0.008);
  light.line(between(0, 0.4).map((s): Point => [s, head.low(s) + 0.014]), DAYLIGHT, 0.013);
  const { side: tail } = TAILLIGHT;
  const flip = (points: Point[]) => points.map(([s, z]): Point => [length - s, z]);
  color.shape(flip(region(tail.low, tail.high, 0, tail.to)), RED, 0.008);
  light.line(flip(between(0, 0.34).map((s): Point => [s, tail.high(s) - 0.018])), REAR_LIGHT, 0.014);
  light.line(flip(between(0, 0.2).map((s): Point => [s, tail.low(s) + 0.018])), REAR_LIGHT, 0.01);
}

function top(shape: CarShape, color: Board) {
  const middle = shape.spec.width / 2;
  for (const sign of [1, -1]) {
    // Tapa del maletero.
    color.line([[shape.roofTo - 0.1, middle + sign * 0.7], [shape.spec.length, middle + sign * 0.68]], SEAM, 0.008);
  }
}

function front(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof } = shape;
  const middle = spec.width / 2;
  const half = (points: Point[], paint: (points: Point[]) => void) => mirrored(points, middle).forEach(paint);
  windowAcross(shape, color, deck(shape.roofFrom + 0.2) - 0.05, roof(spec.glass[0]) - 0.02);

  color.shape([...mirrored(GRILLE, middle)[0]!, ...mirrored(GRILLE, middle)[1]!.reverse()], '#060607', 0.01);

  const { front: head } = HEADLIGHT;
  half(region(head.low, head.high, head.from, 0.95), (points) => color.shape(points, LENS, 0.008));
  half([[0.468, 0.638], ...between(0.49, 0.95).map((y): Point => [y, head.low(y) + 0.014])], (points) =>
    light.line(points, DAYLIGHT, 0.013),
  );
  // Proyectores.
  for (const at of [0.55, 0.645]) {
    const z = (head.low(at) + head.high(at)) / 2 + 0.01;
    half([[at - 0.028, z - 0.018], [at + 0.028, z - 0.014], [at + 0.028, z + 0.022], [at - 0.028, z + 0.018]], (points) => {
      color.shape(points, '#aeb8c4', 0.01);
      light.shape(points, '#6d6a62', 0.004);
    });
  }

  // Tomas de aire laterales con su lama, y labio inferior.
  half([[0.52, 0.31], [0.57, 0.46], [0.6, 0.485], [0.76, 0.5], [0.76, 0.3]], (points) => color.shape(points, TRIM, 0.015));
  half([[0.545, 0.39], [0.78, 0.4]], (points) => color.line(points, CHROME, 0.01));
  half([[0.54, 0.35], [0.78, 0.355]], (points) => color.line(points, '#2a2b30', 0.008));
  color.shape([[0, 0], [spec.width, 0], [spec.width, spec.sill + 0.06], [0, spec.sill + 0.06]], TRIM, 0.004);
}

function rear(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof } = shape;
  const middle = spec.width / 2;
  const half = (points: Point[], paint: (points: Point[]) => void) => mirrored(points, middle).forEach(paint);
  windowAcross(shape, color, deck(shape.roofTo) + 0.04, roof(spec.glass[1]) - 0.03);

  const { front: tail } = TAILLIGHT;
  half(region(tail.low, tail.high, tail.from, 0.95), (points) => color.shape(points, RED, 0.008));
  half(between(0.43, 0.95).map((y): Point => [y, tail.high(y) - 0.018]), (points) => light.line(points, REAR_LIGHT, 0.014));
  half(between(0.5, 0.95).map((y): Point => [y, tail.low(y) + 0.018]), (points) => light.line(points, REAR_LIGHT, 0.01));
  half([[0.52, 0.858], [0.66, 0.858]], (points) => color.line(points, '#c9b9b9', 0.022));

  // Maletero: junta entre los pilotos y hueco de la matrícula.
  half([[0.6, 0.95], [0.6, 0.64], [0.56, 0.6]], (points) => color.line(points, SEAM, 0.008));
  color.line([[middle - 0.56, 0.6], [middle + 0.56, 0.6]], SEAM, 0.008);
  color.shape([[middle - 0.33, 0.79], [middle - 0.3, 0.655], [middle + 0.3, 0.655], [middle + 0.33, 0.79]], 'rgba(0, 0, 0, 0.45)', 0.02);
  color.line([[middle - 0.33, 0.8], [middle + 0.33, 0.8]], CHROME, 0.01);
  plate(color, middle, 0.72);

  // Paragolpes con reflectantes y difusor.
  half([[0.5, 0.42], [0.95, 0.44]], (points) => color.line(points, '#7a0d10', 0.022));
  color.shape(
    [[0, 0], [spec.width, 0], [spec.width, spec.sill + 0.07], [middle + 0.74, spec.sill + 0.08], [middle + 0.66, spec.sill + 0.17], [middle - 0.66, spec.sill + 0.17], [middle - 0.74, spec.sill + 0.08], [0, spec.sill + 0.07]],
    TRIM,
    0.01,
  );
  color.line([[middle - 0.68, spec.sill + 0.175], [middle + 0.68, spec.sill + 0.175]], CHROME, 0.007);
}

function details(shape: CarShape, paint: MeshStandardMaterial): Object3D[] {
  return [...grille(shape), ...[1, -1].flatMap((sign) => mirror(shape, sign, paint)), antenna(shape, paint)];
}

/** Parrilla de seis lados con marco cromado y lamas horizontales. */
function grille(shape: CarShape) {
  const bend = lowerBend(shape);
  const { length } = shape.spec;
  const at = (y: number, z: number, out: number) => new Vector3(length / 2 - bend([0, y, z])[0] + out, z, y);
  const tube = (points: Vector3[], radius: number, material: MeshStandardMaterial, closed = false) =>
    new Mesh(new TubeGeometry(new CatmullRomCurve3(points, closed, 'centripetal'), points.length * 3, radius, 8, closed), material);

  const outline = [...GRILLE, ...GRILLE.map(([y, z]): Point => [-y, z]).reverse()];
  const frame = outline.flatMap(([y, z], i) => {
    const [nextY, nextZ] = outline[(i + 1) % outline.length]!;
    return between(0.04, 0.96, 12).map((t) => at(y + (nextY - y) * t, z + (nextZ - z) * t, 0.004));
  });
  const slats = between(0.31, 0.64, 8).map((z) => {
    const i = GRILLE.findIndex(([, height]) => height <= z);
    const [[y0, z0], [y1, z1]] = [GRILLE[i - 1]!, GRILLE[i]!];
    const end = y0 + ((y1 - y0) * (z - z0)) / (z1 - z0) - 0.012;
    return tube(between(-end, end, 16).map((y) => at(y, z, 0)), 0.0075, SLAT);
  });
  const number = new Mesh(new RoundedBoxGeometry(0.014, 0.11, 0.52, 3, 0.005), PLATE);
  number.position.copy(at(0, 0.39, 0.006));
  return [tube(frame, 0.011, METAL, true), ...slats, number];
}

/** Retrovisor apoyado en la puerta. */
function mirror(shape: CarShape, sign: number, paint: MeshStandardMaterial) {
  const { spec, deck } = shape;
  const s = 1.74;
  const z = deck(s) - 0.03;
  const y = sideWidth(shape, s, z);
  const x = spec.length / 2 - s;
  const geometry = new SphereGeometry(1, 40, 24);
  const position = geometry.getAttribute('position');
  const p = new Vector3();
  const square = (value: number, power: number) => Math.sign(value) * Math.abs(value) ** power;
  for (let i = 0; i < position.count; i++) {
    p.fromBufferAttribute(position, i);
    // Casi rectangular visto de frente, y plano por detrás, donde va el espejo.
    const forward = p.x > 0 ? p.x * 0.085 : square(p.x, 0.35) * 0.05;
    position.setXYZ(i, forward, square(p.y, 0.72) * 0.066, square(p.z, 0.72) * 0.105);
  }
  geometry.computeVertexNormals();
  const cap = new Mesh(geometry, paint);
  cap.position.set(x, z + 0.105, sign * (y + 0.085));
  cap.rotation.y = sign * 0.12;
  const glass = new Mesh(new RoundedBoxGeometry(0.008, 0.096, 0.165, 3, 0.004), GLOSS);
  glass.position.set(x - 0.056, z + 0.105, sign * (y + 0.088));
  const foot = new Mesh(new RoundedBoxGeometry(0.08, 0.028, 0.15, 3, 0.012), GLOSS);
  foot.position.set(x, z + 0.028, sign * (y + 0.01));
  foot.rotation.x = -sign * 0.3;
  return [cap, glass, foot];
}

function antenna({ spec, roof }: CarShape, paint: MeshStandardMaterial) {
  const s = 3.3;
  const fin = new Mesh(new SphereGeometry(1, 24, 16), paint);
  fin.scale.set(0.09, 0.03, 0.018);
  fin.position.set(spec.length / 2 - s, roof(s) + 0.008, 0);
  fin.rotation.z = -0.12;
  return fin;
}
