import type { Design } from './design';

/** Tipos de carrocería que sabe dibujar el visor. Son diseños propios: no copian ningún coche real. */
export type BodyType =
  | 'HATCHBACK'
  | 'SEDAN'
  | 'ESTATE'
  | 'SUV'
  | 'COUPE'
  | 'CONVERTIBLE'
  | 'MPV'
  | 'VAN'
  | 'PICKUP';

/** Punto de una curva vista de lado: metros desde el morro y altura desde el suelo. */
export type Point = [distance: number, height: number];

export interface BodySpec {
  length: number;
  width: number;
  /** Distancia del morro a cada eje. */
  axles: [front: number, rear: number];
  wheelRadius: number;
  /** Altura de los bajos. */
  sill: number;
  /** Capó, cintura y maletero, del morro a la zaga. */
  deck: Point[];
  /** Luna delantera, techo y luna trasera. */
  roof: Point[];
  /** Dónde acaba la luna delantera y dónde empieza la trasera. */
  glass: [windscreenEnd: number, rearStart: number];
  /** Ventanillas laterales, de principio a fin, y los montantes que las separan. */
  windows: { from: number; to: number; pillars: number[] };
  /** Juntas de las puertas. */
  doors: number[];
  /** Cuánto se estrecha el techo respecto a la cintura, por metro de altura. */
  lean: number;
  cladding?: boolean;
  rails?: boolean;
  softTop?: boolean;
  /** Caja de carga: principio y fin. */
  bed?: [from: number, to: number];
  /** Rasgos de un modelo concreto. Sin él, los genéricos. */
  design?: Design;
}

const SEDAN: BodySpec = {
  length: 4.72,
  width: 1.85,
  axles: [0.86, 3.68],
  wheelRadius: 0.335,
  sill: 0.2,
  deck: [[0, 0.68], [0.25, 0.78], [0.7, 0.86], [1.35, 0.94], [2.4, 0.95], [3.6, 0.99], [4.3, 1.02], [4.66, 1.03], [4.72, 1.0]],
  roof: [[1.22, 0.88], [1.6, 1.12], [2.05, 1.345], [2.35, 1.42], [2.75, 1.44], [3.2, 1.4], [3.65, 1.26], [4.05, 1.09], [4.3, 0.97]],
  glass: [2.1, 3.3],
  windows: { from: 1.55, to: 3.86, pillars: [2.62, 3.46] },
  doors: [1.5, 2.6, 3.52],
  lean: 0.42,
};

export const BODIES: Record<BodyType, BodySpec> = {
  SEDAN,
  ESTATE: {
    ...SEDAN,
    deck: [[0, 0.68], [0.25, 0.78], [0.7, 0.86], [1.35, 0.94], [2.4, 0.95], [3.6, 0.99], [4.3, 1.02], [4.66, 1.0], [4.72, 0.96]],
    roof: [[1.22, 0.88], [1.6, 1.12], [2.05, 1.345], [2.35, 1.425], [2.8, 1.455], [3.5, 1.44], [4.05, 1.38], [4.25, 1.31], [4.5, 1.1], [4.64, 0.94]],
    glass: [2.1, 4.12],
    windows: { from: 1.55, to: 4.26, pillars: [2.62, 3.5] },
    lean: 0.36,
    rails: true,
  },
  HATCHBACK: {
    length: 4.02,
    width: 1.78,
    axles: [0.8, 3.36],
    wheelRadius: 0.325,
    sill: 0.2,
    deck: [[0, 0.7], [0.22, 0.8], [0.6, 0.88], [1.1, 0.95], [2.1, 0.97], [3.1, 1.02], [3.8, 1.05], [3.97, 1.02], [4.02, 0.97]],
    roof: [[0.98, 0.89], [1.36, 1.15], [1.8, 1.38], [2.1, 1.455], [2.45, 1.475], [2.95, 1.44], [3.35, 1.375], [3.5, 1.31], [3.72, 1.14], [3.93, 0.95]],
    glass: [1.85, 3.38],
    windows: { from: 1.32, to: 3.42, pillars: [2.36, 3.08] },
    doors: [1.3, 2.34, 3.14],
    lean: 0.4,
  },
  SUV: {
    length: 4.5,
    width: 1.88,
    axles: [0.88, 3.56],
    wheelRadius: 0.37,
    sill: 0.27,
    deck: [[0, 0.86], [0.2, 0.96], [0.6, 1.03], [1.2, 1.09], [2.3, 1.1], [3.4, 1.13], [4.2, 1.16], [4.44, 1.13], [4.5, 1.08]],
    roof: [[1.1, 1.03], [1.45, 1.27], [1.88, 1.53], [2.2, 1.615], [2.65, 1.65], [3.4, 1.62], [3.92, 1.55], [4.1, 1.45], [4.28, 1.26], [4.4, 1.07]],
    glass: [1.95, 3.97],
    windows: { from: 1.42, to: 4.0, pillars: [2.5, 3.36] },
    doors: [1.4, 2.48, 3.4],
    lean: 0.32,
    cladding: true,
    rails: true,
  },
  COUPE: {
    length: 4.45,
    width: 1.88,
    axles: [0.86, 3.4],
    wheelRadius: 0.345,
    sill: 0.17,
    deck: [[0, 0.6], [0.25, 0.7], [0.7, 0.8], [1.45, 0.87], [2.4, 0.88], [3.3, 0.94], [4.0, 0.98], [4.38, 1.0], [4.45, 0.97]],
    roof: [[1.36, 0.8], [1.8, 1.03], [2.2, 1.2], [2.5, 1.27], [2.8, 1.285], [3.15, 1.25], [3.6, 1.12], [3.95, 1.0], [4.15, 0.91]],
    glass: [2.25, 3.05],
    windows: { from: 1.72, to: 3.45, pillars: [2.92] },
    doors: [1.62, 2.94],
    lean: 0.5,
  },
  CONVERTIBLE: {
    length: 4.05,
    width: 1.76,
    axles: [0.8, 3.12],
    wheelRadius: 0.325,
    sill: 0.18,
    deck: [[0, 0.6], [0.22, 0.7], [0.65, 0.8], [1.35, 0.87], [2.2, 0.87], [3.0, 0.92], [3.6, 0.95], [3.98, 0.94], [4.05, 0.9]],
    roof: [[1.3, 0.8], [1.65, 1.02], [2.0, 1.19], [2.2, 1.235], [2.45, 1.245], [2.7, 1.22], [3.0, 1.08], [3.2, 0.96], [3.32, 0.86]],
    glass: [2.02, 2.72],
    windows: { from: 1.6, to: 2.78, pillars: [] },
    doors: [1.52, 2.68],
    lean: 0.44,
    softTop: true,
  },
  MPV: {
    length: 4.55,
    width: 1.84,
    axles: [0.86, 3.64],
    wheelRadius: 0.335,
    sill: 0.21,
    deck: [[0, 0.76], [0.2, 0.86], [0.55, 0.95], [1.0, 1.03], [2.3, 1.03], [3.5, 1.05], [4.3, 1.07], [4.5, 1.04], [4.55, 1.0]],
    roof: [[0.78, 0.94], [1.25, 1.24], [1.75, 1.5], [2.1, 1.61], [2.6, 1.655], [3.5, 1.64], [4.1, 1.58], [4.25, 1.48], [4.4, 1.22], [4.49, 0.98]],
    glass: [1.85, 4.15],
    windows: { from: 1.15, to: 4.16, pillars: [1.62, 2.55, 3.5] },
    doors: [1.42, 2.52, 3.5],
    lean: 0.28,
  },
  VAN: {
    length: 4.9,
    width: 1.92,
    axles: [0.9, 3.9],
    wheelRadius: 0.34,
    sill: 0.22,
    deck: [[0, 0.82], [0.18, 0.93], [0.5, 1.03], [0.9, 1.1], [2.3, 1.1], [3.8, 1.1], [4.8, 1.1], [4.87, 1.08], [4.9, 1.05]],
    roof: [[0.72, 1.02], [1.15, 1.34], [1.6, 1.68], [1.95, 1.86], [2.4, 1.92], [3.6, 1.93], [4.48, 1.91], [4.62, 1.85], [4.7, 1.55], [4.76, 1.02]],
    glass: [1.72, 4.6],
    windows: { from: 1.1, to: 2.24, pillars: [1.5] },
    doors: [1.3, 2.3, 3.3],
    lean: 0.14,
  },
  PICKUP: {
    length: 5.3,
    width: 1.9,
    axles: [0.95, 4.15],
    wheelRadius: 0.39,
    sill: 0.33,
    deck: [[0, 0.92], [0.2, 1.02], [0.6, 1.08], [1.25, 1.13], [2.4, 1.13], [3.6, 1.15], [4.6, 1.17], [5.24, 1.18], [5.3, 1.15]],
    roof: [[1.15, 1.06], [1.5, 1.32], [1.92, 1.62], [2.2, 1.72], [2.6, 1.76], [3.1, 1.74], [3.38, 1.68], [3.5, 1.5], [3.58, 1.25], [3.62, 1.08]],
    glass: [2.0, 3.4],
    windows: { from: 1.46, to: 3.42, pillars: [2.5] },
    doors: [1.42, 2.48, 3.4],
    lean: 0.3,
    cladding: true,
    bed: [3.72, 5.2],
  },
};
