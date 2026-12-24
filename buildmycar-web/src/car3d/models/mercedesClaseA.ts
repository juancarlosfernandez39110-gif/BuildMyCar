import { between } from '../artwork';
import { glow, intake, type Mark, projector, redGlow, styledCar } from './style';

/** Puntos de la parrilla, en filas alternas. */
const PINS = between(0.47, 0.64, 6).flatMap((z, row) =>
  between(0.02, 0.32, 8)
    .map((y) => y + (row % 2) * 0.019)
    .filter((y) => y < 0.34 - (z - 0.45) * 0.42)
    .map((y): Mark => ({ points: [[y - 0.004, z], [y + 0.004, z]], color: '#b9bdc4', width: 0.007 })),
);

/** Mercedes-Benz Clase A de cinco puertas, de 2018 en adelante. */
export const MERCEDES_CLASE_A = styledCar(
  {
    length: 4.419,
    width: 1.796,
    axles: [0.914, 3.643],
    wheelRadius: 0.328,
    sill: 0.185,
    deck: [[0, 0.77], [0.12, 0.808], [0.5, 0.865], [1, 0.915], [1.35, 0.94], [2.3, 0.955], [3.2, 0.999], [3.95, 1.037], [4.3, 1.035], [4.419, 0.99]],
    roof: [[1.15, 0.91], [1.55, 1.15], [1.97, 1.355], [2.27, 1.425], [2.6, 1.44], [3.1, 1.427], [3.6, 1.375], [3.94, 1.31], [4.04, 1.26], [4.2, 1.11], [4.32, 0.97]],
    glass: [2, 3.99],
    windows: { from: 1.5, to: 3.74, pillars: [2.48, 3.22] },
    doors: [1.36, 2.44, 3.3],
    lean: 0.4,
  },
  {
    crease: { at: 0.84, depth: 0.012 },
    windowEnd: { top: 3.5, rise: 0.09 },
    headlight: {
      front: {
        high: [[0.4, 0.625], [0.55, 0.662], [0.95, 0.688]],
        low: [[0.4, 0.605], [0.5, 0.578], [0.95, 0.575]],
      },
      side: {
        high: [[0, 0.667], [0.13, 0.675], [0.3, 0.722], [0.5, 0.768]],
        low: [[0, 0.572], [0.13, 0.577], [0.32, 0.655], [0.5, 0.763]],
      },
      strips: [{ along: 'high', inset: 0.014, width: 0.014 }],
    },
    taillight: {
      front: {
        high: [[0.36, 0.865], [0.95, 0.9]],
        low: [[0.36, 0.84], [0.48, 0.79], [0.95, 0.782]],
      },
      side: {
        high: [[0, 0.885], [0.1, 0.888], [0.34, 0.9]],
        low: [[0, 0.782], [0.1, 0.786], [0.24, 0.83], [0.34, 0.895]],
      },
      strips: [{ along: 'low', inset: 0.017, width: 0.015 }],
    },
    grille: [
      {
        outline: [[0.25, 0.672], [0.29, 0.655], [0.37, 0.47], [0.33, 0.44]],
        frame: 'grey',
      },
    ],
    frontPlate: 0.375,
    rearPlate: 0.455,
    front: [
      ...PINS,
      { points: [[0, 0.56], [0.32, 0.56]], color: '#c4c8ce', width: 0.026 },
      glow(0.014, [0.55, 0.647], [0.6, 0.594], [0.69, 0.592]),
      projector(0.65, 0.63, 0.022),
      intake([0, 0.31], [0.42, 0.31], [0.46, 0.245], [0, 0.245]),
      intake([0.46, 0.27], [0.56, 0.42], [0.665, 0.46], [0.665, 0.27]),
    ],
    rear: [redGlow(0.012, [0.5, 0.855], [0.7, 0.862])],
    lid: [[0.62, 0.84], [0.62, 0.62], [0.56, 0.58]],
    antenna: 3.85,
    spokes: { count: 5, width: 0.7 },
  },
);
