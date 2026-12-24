import type { MeshStandardMaterial, Object3D } from 'three';
import type { Board } from './artwork';
import type { View } from './geometry';
import type { CarShape } from './shape';

export type Painter = (shape: CarShape, color: Board, light: Board) => void;

/** Lo que distingue a un modelo concreto de la carrocería genérica. */
export interface Design {
  /** Altura de la arista del lateral: 0 en los bajos y 1 en el hombro. */
  crease: number;
  /** Alto del canto redondeado entre el lateral y el capó, según la distancia al morro. */
  edge: (s: number) => number;
  /** Cuánto se adelanta la zaga por arriba, en metros. */
  hatchLean: number;
  /** Altura desde la que empieza a adelantarse. */
  hatchFrom: number;
  /** Media anchura relativa del lateral según la altura (0 a 1). */
  sideProfile: (h: number) => number;
  artwork: Record<View, Painter>;
  /** Detalle de los dibujos que lo necesitan mayor que el normal. */
  pixelsPerMetre: Partial<Record<View, number>>;
  /** Piezas con volumen: parrilla, retrovisores… */
  details: (shape: CarShape, paint: MeshStandardMaterial) => Object3D[];
  /** Radios de las llantas de serie, dobles, y su anchura respecto a la normal. */
  spokes?: { count: number; width: number };
}
