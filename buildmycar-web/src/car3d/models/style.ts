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
import type { Design } from '../design';
import { edgeOf, lowerBend, sideWidth } from '../geometry';
import { GLOSS } from '../materials';
import type { CarShape } from '../shape';

const CHROME = '#c4c8ce';
const DAYLIGHT = '#fff6e6';
const REAR_LIGHT = '#ff1c1c';
const LENS = '#14181e';
const RED = '#3c0307';

const METAL = new MeshStandardMaterial({ color: CHROME, roughness: 0.22, metalness: 0.85 });
const SLAT = new MeshStandardMaterial({ color: '#8b9098', roughness: 0.35, metalness: 0.8 });
const DARK = new MeshStandardMaterial({ color: '#1d1e21', roughness: 0.4, metalness: 0.3 });
const PLATE = new MeshStandardMaterial({ color: '#d9d9dc', roughness: 0.5 });
const FINISH = { chrome: METAL, grey: SLAT, black: DARK };
type Finish = keyof typeof FINISH;

/** Trazo o forma rellena. En el frontal y la zaga se da medio lado, desde el centro; en el lateral, desde la punta. */
export interface Mark {
  points: Point[];
  color?: string;
  /** Color de la luz que emite. */
  light?: string;
  /** Ancho del trazo; sin él, es una forma rellena. */
  width?: number;
}

/**
 * Faro o piloto que dobla la esquina. `front` va según la distancia al centro, y `side`, según la distancia a la
 * punta del coche. Se encuentran en la esquina (unos 0,70 y 0,13 m), así que ahí deben tener la misma altura.
 */
export interface Lamp {
  front: { high: Point[]; low: Point[] };
  /** Sin él, el faro cabe entero en el frontal. */
  side?: { high: Point[]; low: Point[] };
  /** Tiras de luz a lo largo de un borde, separadas de él. */
  strips?: { along: 'high' | 'low'; inset: number; width: number }[];
  /** Color del cristal, si no es el oscuro normal. */
  lens?: string;
}

export interface Grille {
  /** Contorno de medio lado, de arriba abajo. Con `split` son dos parrillas separadas y el contorno es completo. */
  outline: Point[];
  split?: boolean;
  frame?: Finish;
  bars?: { kind: 'horizontal' | 'vertical'; count: number; finish: Finish; radius?: number };
}

/** Rasgos con los que se dibuja un modelo. */
export interface Style {
  crease: { at: number; depth: number };
  /** Marco de las ventanillas. */
  chromeWindows?: boolean;
  /** Final de las ventanillas: dónde termina el borde alto y cuánto sube la punta sobre la cintura. */
  windowEnd: { top: number; rise: number };
  /** El capó cierra en el lateral, sobre la arista, y no por arriba. */
  clamshell?: boolean;
  /** Tapa de maletero de tres volúmenes. */
  boot?: boolean;
  /** Techo de otro color. */
  roof?: string;
  headlight: Lamp;
  taillight: Lamp;
  grille: Grille[];
  frontPlate: number;
  rearPlate: number;
  front: Mark[];
  rear: Mark[];
  side?: Mark[];
  /** Junta del portón o del maletero, de medio lado y de arriba abajo. */
  lid: Point[];
  antenna?: number;
  spokes?: { count: number; width: number };
}

type Paint = (points: Point[]) => void;

/** Coche con sus medidas y sus rasgos. */
export function styledCar(measures: Omit<BodySpec, 'design'>, style: Style): BodySpec {
  return { ...measures, design: designOf(style, measures) };
}

/** Lente de un proyector, casi cuadrada. */
export function projector(y: number, z: number, size = 0.028): Mark {
  const [w, h] = [size, size * 0.65];
  return { points: [[y - w, z - h], [y + w, z - h * 0.8], [y + w, z + h], [y - w, z + h * 0.8]], color: '#aeb8c4', light: '#6d6a62' };
}

/** Aro de luz. */
export function ring(y: number, z: number, radius: number, light = DAYLIGHT): Mark {
  const points = between(0, 2 * Math.PI, 24).map((t): Point => [y + radius * Math.cos(t), z + radius * Math.sin(t)]);
  return { points, light, width: 0.011 };
}

/** Piloto redondo. */
export function redRing(y: number, z: number, radius: number): Mark {
  return { ...ring(y, z, radius, REAR_LIGHT), width: 0.018 };
}

/** Hueco negro del paragolpes. */
export function intake(...points: Point[]): Mark {
  return { points, color: TRIM };
}

export function glow(width: number, ...points: Point[]): Mark {
  return { points, color: DAYLIGHT, light: DAYLIGHT, width };
}

export function redGlow(width: number, ...points: Point[]): Mark {
  return { points, light: REAR_LIGHT, width };
}

export function chrome(width: number, ...points: Point[]): Mark {
  return { points, color: CHROME, width };
}

function designOf(style: Style, { length, deck }: Omit<BodySpec, 'design'>): Design {
  // El canto se afina en el morro y, si no hay maletero, también en la zaga, para que los faros quepan en la chapa.
  const tail: Point[] = style.boot ? [[length, 0.075]] : [[length - 0.7, 0.075], [length - 0.12, 0.04], [length, 0.035]];
  return {
    crease: style.crease.at,
    edge: smoothCurve([[0, 0.03], [0.15, 0.036], [0.7, 0.075], ...tail]),
    hatchLean: style.boot ? 0 : 0.085,
    hatchFrom: Math.max(0.76, deck[deck.length - 1]![1] - 0.26),
    sideProfile: sideProfile(style.crease),
    artwork: { side: side(style), top: top(style), front: front(style), rear: rear(style) },
    pixelsPerMetre: { side: 640, front: 900, rear: 900 },
    details: (shape, paint) => [
      ...style.grille.flatMap((grille) => grilleParts(shape, grille)),
      numberPlate(shape, style.frontPlate),
      ...[1, -1].flatMap((sign) => mirror(shape, sign, paint)),
      ...(style.antenna ? [antenna(shape, style.antenna, paint)] : []),
    ],
    spokes: style.spokes,
  };
}

/** Arista viva bajo las ventanillas, puerta algo cóncava y otra línea más suave cerca de los bajos. */
function sideProfile({ at, depth }: Style['crease']) {
  return (h: number) => {
    const tuck = 0.2 * Math.max(0, 0.36 - h) ** 1.5;
    const above = 0.55 * Math.max(0, h - at);
    const under = depth * (h > at ? 1 : Math.exp((h - at) / 0.07));
    const sillLine = 0.008 * Math.exp(-(((h - 0.24) / 0.07) ** 2));
    return 1.004 - depth - tuck - above + under + sillLine;
  };
}

function creaseHeight({ spec, deck }: CarShape, s: number, at: number) {
  return spec.sill + (deck(s) - edgeOf(spec, s) - spec.sill) * at;
}

function region(low: (x: number) => number, high: (x: number) => number, from: number, to: number): Point[] {
  const steps = between(from, to, 60);
  return [...steps.map((x): Point => [x, high(x)]), ...steps.reverse().map((x): Point => [x, low(x)])];
}

/** Dibuja una cara de un faro o piloto. `place` lleva los puntos a su sitio, o a los dos lados. */
function drawLamp(
  { high, low }: Lamp['front'],
  strips: Lamp['strips'],
  lens: string,
  glow: string,
  color: Board,
  light: Board,
  place: (points: Point[], paint: Paint) => void,
) {
  const edges = { high: smoothCurve(high), low: smoothCurve(low) };
  const from = high[0]![0];
  const to = high[high.length - 1]![0];
  place(region(edges.low, edges.high, from, to), (points) => color.shape(points, lens, 0.008));
  for (const { along, inset, width } of strips ?? []) {
    const line = between(from, to)
      .filter((x) => edges.high(x) - edges.low(x) > inset + width)
      .map((x): Point => [x, along === 'low' ? edges.low(x) + inset : edges.high(x) - inset]);
    place(line, (points) => light.line(points, glow, width));
  }
}

function drawMarks(marks: Mark[], color: Board, light: Board, place: (points: Point[], paint: Paint) => void) {
  for (const { points, color: ink, light: glow, width } of marks) {
    place(points, (placed) => {
      if (ink) width ? color.line(placed, ink, width) : color.shape(placed, ink, 0.012);
      if (glow) width ? light.line(placed, glow, width) : light.shape(placed, glow, 0.004);
    });
  }
}

function side(style: Style) {
  return (shape: CarShape, color: Board, light: Board) => {
    const { spec, deck, roof, bottom } = shape;
    const { length } = spec;
    // Bajos y, en los todocaminos, protecciones de plástico que rodean también las ruedas.
    const guard = spec.cladding ? 0.11 : 0.035;
    color.shape([...between(0, length, 300).map((s): Point => [s, bottom(s) + guard]), [length, 0], [0, 0]], TRIM, 0.001);
    if (spec.cladding) {
      const radius = shape.archRadius + 0.05;
      for (const axle of spec.axles) {
        color.shape(between(0, 2 * Math.PI, 60).map((t): Point => [axle + radius * Math.cos(t), spec.wheelRadius + radius * Math.sin(t)]), TRIM, 0.002);
      }
    }

    const { from, to, pillars } = spec.windows;
    const { top, rise } = style.windowEnd;
    const low = (s: number) => deck(s) + 0.022 + Math.max(0, rise - 0.035) * Math.max(0, (s - top + 0.25) / (to - top + 0.25)) ** 2;
    const roofLine = (s: number) => roof(s) - 0.075;
    const high = (s: number) =>
      s < top ? roofLine(s) : roofLine(top) + ((deck(to) + 0.022 + rise - roofLine(top)) * (s - top)) / (to - top);
    if (style.roof) {
      // Llega hasta el portón y deja del color del coche solo los montantes delanteros.
      const edge = (s: number) => (s < to ? Math.max(high(s), low(s)) : deck(s) + 0.022 + rise);
      color.shape(region(edge, (s) => roof(s) + 0.05, spec.glass[0], shape.roofTo), style.roof, 0.004);
    }
    const glass = region(low, (s) => Math.max(high(s), low(s)), from, to);
    if (style.chromeWindows) color.shape(glass, CHROME, 0.05);
    color.shape(glass, TRIM, style.chromeWindows ? 0.026 : 0.045);
    color.shape(glass, GLASS, 0.004);
    const [middle, last] = pillars;
    if (middle) color.line([[middle, low(middle)], [middle + 0.05, high(middle + 0.05)]], '#101114', 0.075);
    if (last) color.line([[last, low(last)], [last - 0.015, high(last - 0.015)]], '#101114', 0.03);

    const sill = spec.sill + guard + 0.04;
    // Las juntas suben o bajan con la carrocería.
    const [first, second, third] = spec.doors as [number, number, number?];
    const raised = deck(length / 2) - 0.97;
    const lift = third ? Math.max(0, raised) : raised;
    const crease = (s: number) => creaseHeight(shape, s, style.crease.at);
    const arch = spec.wheelRadius + shape.archRadius * 0.72;
    const seam = (points: Point[], width = 0.008) => color.line(points, SEAM, width);
    seam([[first + 0.05, deck(first)], [first, crease(first)], [first, 0.6 + lift], [first - 0.015, sill]]);
    seam([[second, deck(second)], [second, 0.6 + lift], [second - 0.01, sill]]);
    if (third) {
      const doorEnd = Math.min(to - 0.02, third + 0.32);
      seam([[doorEnd, deck(doorEnd)], [third + 0.17, 0.88 + lift], [third + 0.07, 0.76 + lift], [third - 0.08, arch]]);
    }
    seam([[first, sill], [spec.axles[1] - shape.archRadius - 0.03, sill]]);
    const lampEnd = style.headlight.side?.high.at(-1)![0] ?? 0.2;
    if (style.clamshell) seam(between(lampEnd - 0.05, first, 30).map((s): Point => [s, crease(s) + 0.004]));
    // Uniones de los paragolpes.
    seam([[0.42, 0.72 + lift], [0.47, 0.6 + lift], [spec.axles[0] - shape.archRadius - 0.01, 0.5 + lift]], 0.006);
    seam([[length - 0.3, 0.83 + lift], [length - 0.36, 0.66 + lift], [spec.axles[1] + shape.archRadius + 0.01, 0.56 + lift]], 0.006);

    const { headlight, taillight } = style;
    const flip = (points: Point[], paint: Paint) => paint(points.map(([s, z]): Point => [length - s, z]));
    if (headlight.side) drawLamp(headlight.side, headlight.strips, headlight.lens ?? LENS, DAYLIGHT, color, light, (points, paint) => paint(points));
    if (taillight.side) drawLamp(taillight.side, taillight.strips, taillight.lens ?? RED, REAR_LIGHT, color, light, flip);
    drawMarks(style.side ?? [], color, light, (points, paint) => paint(points));
  };
}

function top(style: Style) {
  return ({ spec, roofFrom, roofTo }: CarShape, color: Board) => {
    const middle = spec.width / 2;
    if (style.roof) {
      const [from, to] = spec.glass;
      color.shape([[from, middle - 0.72], [to + 0.1, middle - 0.72], [to + 0.1, middle + 0.72], [from, middle + 0.72]], style.roof, 0.002);
    }
    for (const sign of [1, -1]) {
      if (!style.clamshell) {
        color.line([[0.16, middle + sign * 0.6], [0.6, middle + sign * 0.7], [roofFrom + 0.25, middle + sign * 0.74]], SEAM, 0.008);
      }
      if (style.boot) color.line([[roofTo - 0.1, middle + sign * 0.7], [spec.length, middle + sign * 0.68]], SEAM, 0.008);
    }
  };
}

function front(style: Style) {
  return (shape: CarShape, color: Board, light: Board) => {
    const { spec, deck, roof } = shape;
    const middle = spec.width / 2;
    const both = (points: Point[], paint: Paint) => mirrored(points, middle).forEach(paint);
    const low = spec.sill + (spec.cladding ? 0.13 : 0.06);
    windowAcross(shape, color, deck(shape.roofFrom + 0.2) - 0.05, roof(spec.glass[0]) - 0.02);
    color.shape([[0, 0], [spec.width, 0], [spec.width, low], [0, low]], TRIM, 0.004);
    drawLamp(style.headlight.front, style.headlight.strips, style.headlight.lens ?? LENS, DAYLIGHT, color, light, both);
    for (const { outline, split } of style.grille) {
      const [right, left] = mirrored(outline, middle) as [Point[], Point[]];
      if (split) [right, left].forEach((points) => color.shape(points, '#060607', 0.01));
      else color.shape([...right, ...left.reverse()], '#060607', 0.01);
    }
    drawMarks(style.front, color, light, both);
  };
}

function rear(style: Style) {
  return (shape: CarShape, color: Board, light: Board) => {
    const { spec, deck, roof } = shape;
    const middle = spec.width / 2;
    const both = (points: Point[], paint: Paint) => mirrored(points, middle).forEach(paint);
    if (style.roof) {
      const belt = deck(shape.roofTo) + 0.022 + style.windowEnd.rise;
      color.shape([[0, belt], [0, shape.height], [spec.width, shape.height], [spec.width, belt]], style.roof, 0.004);
    }
    windowAcross(shape, color, deck(shape.roofTo) + 0.04, roof(spec.glass[1]) - 0.03);

    both(style.lid, (points) => color.line(points, SEAM, 0.008));
    const [end, z] = style.lid[style.lid.length - 1]!;
    color.line([[middle - end, z], [middle + end, z]], SEAM, 0.008);
    drawLamp(style.taillight.front, style.taillight.strips, style.taillight.lens ?? RED, REAR_LIGHT, color, light, both);

    const number = style.rearPlate;
    color.shape(
      [[middle - 0.33, number + 0.07], [middle - 0.3, number - 0.065], [middle + 0.3, number - 0.065], [middle + 0.33, number + 0.07]],
      'rgba(0, 0, 0, 0.45)',
      0.02,
    );
    const low = spec.sill + (spec.cladding ? 0.14 : 0.07);
    color.shape(
      [[0, 0], [spec.width, 0], [spec.width, low], [middle + 0.72, low + 0.01], [middle + 0.64, low + 0.1], [middle - 0.64, low + 0.1], [middle - 0.72, low + 0.01], [0, low]],
      TRIM,
      0.01,
    );
    drawMarks(style.rear, color, light, both);
    plate(color, middle, number);
  };
}

/** Punto del frontal, algo separado de la chapa. */
function faceOf(shape: CarShape) {
  const bend = lowerBend(shape);
  return ([y, z]: Point, out: number) => new Vector3(shape.spec.length / 2 - bend([0, y, z])[0] + out, z, y);
}

function tube(points: Vector3[], radius: number, material: MeshStandardMaterial, closed = false) {
  const path = new CatmullRomCurve3(points, closed, 'centripetal');
  return new Mesh(new TubeGeometry(path, points.length * 3, radius, 8, closed), material);
}

/** Tramos de un contorno cerrado que atraviesa la recta `axis = value`, del menor al mayor. */
function crossings(outline: Point[], axis: 0 | 1, value: number) {
  const other = axis === 0 ? 1 : 0;
  return outline
    .flatMap((a, i) => {
      const b = outline[(i + 1) % outline.length]!;
      if (a[axis] > value === b[axis] > value) return [];
      return [a[other] + ((b[other] - a[other]) * (value - a[axis])) / (b[axis] - a[axis])];
    })
    .sort((a, b) => a - b);
}

/** Marco y lamas de una parrilla, con volumen. */
function grilleParts(shape: CarShape, { outline: half, split, frame, bars }: Grille): Object3D[] {
  const at = faceOf(shape);
  const flipped = half.map(([y, z]): Point => [-y, z]).reverse();
  const outlines = split ? [half, flipped] : [[...half, ...flipped]];
  return outlines.flatMap((outline) => {
    const parts: Object3D[] = [];
    if (frame) {
      const path = outline.flatMap((a, i) => {
        const b = outline[(i + 1) % outline.length]!;
        const steps = Math.max(2, Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1]) / 0.06));
        return between(0.04, 0.96, steps).map((t) => at([a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t], 0.004));
      });
      parts.push(tube(path, 0.011, FINISH[frame], true));
    }
    if (bars) {
      const across = bars.kind === 'horizontal' ? 1 : 0;
      const values = outline.map((point) => point[across]);
      const [min, max] = [Math.min(...values), Math.max(...values)];
      for (let i = 1; i <= bars.count; i++) {
        const value = min + ((max - min) * i) / (bars.count + 1);
        const ends = crossings(outline, across, value);
        const [from, to] = [ends[0]! + 0.01, ends[ends.length - 1]! - 0.01];
        if (to - from < 0.03) continue;
        const line = between(from, to, 12).map((t) => at(across === 1 ? [t, value] : [value, t], 0));
        parts.push(tube(line, bars.radius ?? 0.0075, FINISH[bars.finish]));
      }
    }
    return parts;
  });
}

function numberPlate(shape: CarShape, z: number) {
  const number = new Mesh(new RoundedBoxGeometry(0.014, 0.11, 0.52, 3, 0.005), PLATE);
  number.position.copy(faceOf(shape)([0, z], 0.006));
  return number;
}

/** Retrovisor apoyado en la puerta. */
function mirror(shape: CarShape, sign: number, paint: MeshStandardMaterial) {
  const { spec, deck } = shape;
  const s = spec.windows.from + 0.14;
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

function antenna({ spec, roof }: CarShape, s: number, paint: MeshStandardMaterial) {
  const fin = new Mesh(new SphereGeometry(1, 24, 16), paint);
  fin.scale.set(0.09, 0.03, 0.018);
  fin.position.set(spec.length / 2 - s, roof(s) + 0.008, 0);
  fin.rotation.z = -0.12;
  return fin;
}
