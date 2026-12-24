import { CanvasTexture, SRGBColorSpace } from 'three';
import type { Point } from './bodies';
import { CANVAS_HEIGHT, type View } from './geometry';
import type { CarShape } from './shape';

export const GLASS = '#07090c';
export const TRIM = '#0c0c0e';
export const SEAM = 'rgba(0, 0, 0, 0.9)';
const MATTE = '#00c000';
const GLOSSY = '#003000';
const PIXELS_PER_METRE = 440;

/** Dibujos de una vista: lo que va sobre la pintura y, aparte, lo que da luz. */
export interface Artwork {
  color: CanvasTexture;
  light: CanvasTexture;
  /** Los cristales brillan; los plásticos y las juntas, no. */
  roughness: CanvasTexture;
}

/** Lienzo en metros: x a lo largo o a lo ancho, y hacia arriba. */
export class Board {
  readonly canvas = document.createElement('canvas');
  readonly context: CanvasRenderingContext2D;
  /** Lienzo que repite cada trazo con su brillo. */
  roughness?: Board;
  constructor(width: number, height: number, scale: number, background?: string) {
    this.canvas.width = Math.round(width * scale);
    this.canvas.height = Math.round(height * scale);
    const context = this.canvas.getContext('2d');
    if (!context) throw new Error('El navegador no permite dibujar');
    if (background) {
      context.fillStyle = background;
      context.fillRect(0, 0, this.canvas.width, this.canvas.height);
    }
    context.setTransform(scale, 0, 0, -scale, 0, this.canvas.height);
    context.lineJoin = 'round';
    context.lineCap = 'round';
    this.context = context;
  }

  /** Forma rellena con las esquinas redondeadas. */
  shape(points: Point[], color: string, round = 0.02) {
    this.roughness?.shape(points, color === GLASS ? GLOSSY : MATTE, round);
    this.trace(points, true);
    this.context.fillStyle = color;
    this.context.fill();
    this.context.strokeStyle = color;
    this.context.lineWidth = round;
    this.context.stroke();
  }

  line(points: Point[], color: string, width = 0.011) {
    this.roughness?.line(points, MATTE, width);
    this.trace(points, false);
    this.context.strokeStyle = color;
    this.context.lineWidth = width;
    this.context.stroke();
  }

  private trace(points: Point[], close: boolean) {
    this.context.beginPath();
    points.forEach(([x, y]) => this.context.lineTo(x, y));
    if (close) this.context.closePath();
  }

  texture(isColor = true) {
    const texture = new CanvasTexture(this.canvas);
    if (isColor) texture.colorSpace = SRGBColorSpace;
    texture.anisotropy = 8;
    return texture;
  }
}

/** Altura de los faros y pilotos: la misma de frente y de lado, para que rodeen la esquina. */
function lamps({ spec, deck }: CarShape) {
  const front = deck(0.05) - 0.07;
  const rear = deck(spec.length - 0.05) - 0.16;
  return { front, rear };
}

export function between(from: number, to: number, count = 40) {
  return Array.from({ length: count + 1 }, (_, i) => from + ((to - from) * i) / count);
}

export function drawArtwork(shape: CarShape, view: View): Artwork {
  const { spec, height } = shape;
  const across = view === 'side' || view === 'top' ? spec.length : spec.width;
  const tall = view === 'top' ? spec.width : height * CANVAS_HEIGHT;
  const { design } = spec;
  const scale = design?.pixelsPerMetre[view] ?? PIXELS_PER_METRE;
  const color = new Board(across, tall, scale);
  const light = new Board(across, tall, scale, '#000');
  const roughness = new Board(across, tall, scale, MATTE);
  color.roughness = roughness;
  (design?.artwork ?? { side, top, front, rear })[view](shape, color, light);
  return { color: color.texture(), light: light.texture(), roughness: roughness.texture(false) };
}

function side(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof, bottom } = shape;
  const { from, to, pillars } = spec.windows;
  const lamp = lamps(shape);

  // Bajos y, en los todocaminos, protecciones de plástico.
  const guard = spec.cladding ? 0.13 : 0.045;
  color.shape(
    [...between(0, spec.length, 300).map((s): Point => [s, bottom(s) + guard]), [spec.length, 0], [0, 0]],
    TRIM,
    0.001,
  );

  // Ventanillas: siguen la línea del techo y la de la cintura.
  const all = between(from, to, 120);
  const high = (s: number) => roof(s) - 0.085;
  const low = (s: number) => deck(s) + 0.015;
  const open = all.filter((s) => high(s) > low(s) + 0.01);
  const outline: Point[] = [...open.map((s): Point => [s, high(s)]), ...open.reverse().map((s): Point => [s, low(s)])];
  color.shape(outline, '#1a1b1e', 0.045);
  color.shape(outline, GLASS, 0.02);
  for (const pillar of pillars) {
    color.line([[pillar, low(pillar)], [pillar + 0.05, high(pillar)]], '#141518', 0.06);
  }

  // Juntas de puertas, tapa de combustible y manetas.
  spec.doors.forEach((s, i) => {
    const [, axle] = spec.axles;
    const lowEnd = Math.max(bottom(s), spec.sill) + 0.06;
    const last = i === spec.doors.length - 1 && spec.doors.length > 2;
    const path: Point[] = last
      ? [[s, deck(s)], [s, spec.wheelRadius + shape.archRadius * 1.3], [axle - shape.archRadius * 0.85, spec.wheelRadius + shape.archRadius * 0.75]]
      : [[s, deck(s)], [s, 0.7], [s - 0.02, lowEnd]];
    color.line(path, SEAM);
  });
  color.line([[spec.doors[0]! - 0.02, spec.sill + 0.07], [spec.axles[1] - shape.archRadius - 0.05, spec.sill + 0.07]], SEAM);

  // Faros y pilotos que doblan la esquina.
  const wrap = spec.axles[0] - shape.archRadius - 0.02;
  color.shape([[-0.05, lamp.front - 0.045], [-0.05, lamp.front + 0.045], [wrap, lamp.front + 0.075], [wrap - 0.1, lamp.front + 0.01]], GLASS);
  light.line([[-0.05, lamp.front + 0.038], [wrap - 0.03, lamp.front + 0.066]], '#fff4dc', 0.014);
  const end = spec.length;
  color.shape([[end + 0.05, lamp.rear - 0.05], [end + 0.05, lamp.rear + 0.05], [end - 0.42, lamp.rear + 0.055], [end - 0.32, lamp.rear - 0.02]], '#3a0508');
  light.line([[end + 0.05, lamp.rear + 0.03], [end - 0.38, lamp.rear + 0.04]], '#ff1a1a', 0.02);
}

function top(shape: CarShape, color: Board) {
  const { spec } = shape;
  const middle = spec.width / 2;
  const cowl = shape.roofFrom;
  for (const sign of [1, -1]) {
    // Junta y nervio del capó.
    color.line([[0.2, middle + sign * 0.62], [0.6, middle + sign * 0.72], [cowl + 0.3, middle + sign * 0.76]], SEAM);
  }
  if (spec.bed) {
    const [from, to] = spec.bed;
    color.shape([[from, middle - 0.7], [to, middle - 0.7], [to, middle + 0.7], [from, middle + 0.7]], TRIM, 0.05);
  } else if (spec.length - shape.roofTo > 0.25) {
    // Tapa del maletero.
    for (const sign of [1, -1]) {
      color.line([[shape.roofTo - 0.2, middle + sign * 0.68], [spec.length, middle + sign * 0.62]], SEAM);
    }
  }
}

/** Refleja una forma respecto al centro del coche. */
export function mirrored(points: Point[], middle: number): Point[][] {
  return [1, -1].map((sign) => points.map(([y, z]): Point => [middle + sign * y, z]));
}

function front(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof } = shape;
  const middle = spec.width / 2;
  const lamp = lamps(shape).front;
  const [windscreenEnd] = spec.glass;
  windowAcross(shape, color, deck(shape.roofFrom + 0.2) - 0.05, roof(windscreenEnd) - 0.02);

  for (const half of mirrored([[0.43, lamp - 0.035], [0.95, lamp - 0.045], [0.95, lamp + 0.045], [0.4, lamp + 0.02]], middle)) {
    color.shape(half, GLASS);
  }
  for (const half of mirrored([[0.42, lamp + 0.016], [0.95, lamp + 0.038]], middle)) {
    light.line(half, '#fff4dc', 0.014);
  }
  for (const at of [0.52, 0.62]) {
    for (const lens of mirrored([[at - 0.025, lamp - 0.025], [at + 0.025, lamp - 0.025], [at + 0.025, lamp - 0.003], [at - 0.025, lamp - 0.003]], middle)) {
      color.shape(lens, '#c9d2dc', 0.008);
      light.shape(lens, '#8a8578', 0.004);
    }
  }
  // Rejilla estrecha entre los faros y toma de aire grande debajo.
  const intake = spec.sill + 0.12;
  color.shape([[middle - 0.36, lamp - 0.03], [middle - 0.34, lamp + 0.012], [middle + 0.34, lamp + 0.012], [middle + 0.36, lamp - 0.03]], TRIM);
  color.shape([[middle - 0.5, intake], [middle - 0.42, lamp - 0.12], [middle + 0.42, lamp - 0.12], [middle + 0.5, intake]], TRIM, 0.05);
  for (let z = intake + 0.02; z < lamp - 0.12; z += 0.035) {
    color.line([[middle - 0.46, z], [middle + 0.46, z]], '#2b2b30', 0.008);
  }
  for (const half of mirrored([[0.6, intake + 0.01], [0.78, intake + 0.04], [0.8, lamp - 0.15], [0.66, lamp - 0.17]], middle)) {
    color.shape(half, TRIM, 0.03);
  }
  color.shape([[0, 0], [spec.width, 0], [spec.width, spec.sill + 0.075], [0, spec.sill + 0.075]], TRIM, 0.01);
  plate(color, middle, intake + 0.1);
}

function rear(shape: CarShape, color: Board, light: Board) {
  const { spec, deck, roof } = shape;
  const middle = spec.width / 2;
  const lamp = lamps(shape).rear;
  windowAcross(shape, color, deck(shape.roofTo) + 0.04, roof(spec.glass[1]) - 0.03);
  color.shape([[0, lamp - 0.05], [spec.width, lamp - 0.05], [spec.width, lamp + 0.05], [0, lamp + 0.05]], '#1c0406', 0.01);
  light.line([[0, lamp + 0.03], [spec.width, lamp + 0.03]], '#ff1a1a', 0.018);
  for (const half of mirrored([[0.5, lamp - 0.02], [0.95, lamp - 0.02]], middle)) {
    light.line(half, '#d01010', 0.03);
  }
  for (const half of mirrored([[0.66, lamp - 0.08], [0.62, spec.sill + 0.24]], middle)) {
    color.line(half, SEAM);
  }
  color.line([[middle - 0.62, spec.sill + 0.24], [middle + 0.62, spec.sill + 0.24]], SEAM);
  color.shape([[middle - 0.3, lamp - 0.13], [middle - 0.27, lamp - 0.29], [middle + 0.27, lamp - 0.29], [middle + 0.3, lamp - 0.13]], TRIM, 0.02);
  plate(color, middle, lamp - 0.21);
  color.shape([[0, 0], [spec.width, 0], [spec.width, spec.sill + 0.08], [middle + 0.6, spec.sill + 0.16], [middle - 0.6, spec.sill + 0.16], [0, spec.sill + 0.08]], TRIM);
}

/** Luna delantera o trasera, con el marco negro. */
export function windowAcross({ spec, height }: CarShape, color: Board, low: number, high: number) {
  const middle = spec.width / 2;
  const widthAt = (z: number) => middle - 0.21 - (z - low) * spec.lean * (height > 1.6 ? 0.8 : 0.95);
  const points: Point[] = [
    [middle - widthAt(low), low],
    [middle - widthAt(high), high],
    [middle + widthAt(high), high],
    [middle + widthAt(low), low],
  ];
  color.shape(points, GLASS, 0.05);
}

/** Matrícula en blanco. */
export function plate(color: Board, middle: number, z: number) {
  color.shape([[middle - 0.24, z - 0.045], [middle - 0.24, z + 0.045], [middle + 0.24, z + 0.045], [middle + 0.24, z - 0.045]], '#d9d9dc', 0.012);
}
