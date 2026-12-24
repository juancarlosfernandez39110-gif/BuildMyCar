import { chrome, intake, projector, ring, styledCar } from './style';

/** Volkswagen T-Roc, de 2017 a 2025. */
export const VOLKSWAGEN_T_ROC = styledCar(
  {
    length: 4.234,
    width: 1.819,
    axles: [0.835, 3.425],
    wheelRadius: 0.334,
    sill: 0.2,
    deck: [[0, 0.89], [0.12, 0.945], [0.5, 0.995], [0.962, 1], [1.299, 1.015], [2.213, 1.02], [3.079, 1.055], [3.834, 1.09], [4.124, 1.085], [4.234, 1.045]],
    roof: [[1.135, 0.97], [1.501, 1.245], [1.867, 1.464], [2.155, 1.529], [2.55, 1.555], [3.079, 1.536], [3.734, 1.47], [3.864, 1.405], [4.014, 1.26], [4.144, 1.025]],
    glass: [1.905, 3.804],
    windows: { from: 1.443, to: 3.634, pillars: [2.253, 3.055] },
    doors: [1.251, 2.213, 3.135],
    lean: 0.36,
    cladding: true,
    rails: true,
  },
  {
    crease: { at: 0.89, depth: 0.018 },
    chromeWindows: true,
    windowEnd: { top: 3.354, rise: 0.06 },
    clamshell: true,
    headlight: {
      front: {
        high: [[0.46, 0.795], [0.6, 0.8], [0.95, 0.805]],
        low: [[0.46, 0.68], [0.6, 0.675], [0.95, 0.685]],
      },
      side: {
        high: [[0, 0.8], [0.13, 0.802], [0.26, 0.815], [0.4, 0.835]],
        low: [[0, 0.677], [0.13, 0.68], [0.26, 0.71], [0.4, 0.825]],
      },
      strips: [{ along: 'high', inset: 0.016, width: 0.012 }],
    },
    taillight: {
      front: {
        high: [[0.4, 0.98], [0.6, 0.985], [0.95, 0.985]],
        low: [[0.4, 0.875], [0.45, 0.85], [0.6, 0.845], [0.95, 0.845]],
      },
      side: {
        high: [[0, 0.983], [0.1, 0.985], [0.3, 0.995]],
        low: [[0, 0.844], [0.1, 0.845], [0.24, 0.87], [0.3, 0.985]],
      },
      strips: [{ along: 'low', inset: 0.02, width: 0.018 }, { along: 'high', inset: 0.03, width: 0.014 }],
    },
    grille: [
      {
        outline: [[0.46, 0.8], [0.46, 0.672], [0.4, 0.66]],
        frame: 'black',
        bars: { kind: 'horizontal', count: 3, finish: 'chrome', radius: 0.006 },
      },
    ],
    frontPlate: 0.54,
    rearPlate: 0.77,
    front: [
      projector(0.55, 0.735),
      projector(0.64, 0.735),
      intake([0, 0.61], [0.5, 0.61], [0.55, 0.32], [0, 0.32]),
      intake([0.58, 0.42], [0.58, 0.6], [0.73, 0.6], [0.73, 0.42]),
      ring(0.655, 0.51, 0.055),
      chrome(0.02, [0, 0.35], [0.45, 0.35]),
    ],
    rear: [chrome(0.018, [0.3, 0.4], [0.6, 0.4])],
    lid: [[0.65, 0.84], [0.65, 0.66], [0.56, 0.61]],
    antenna: 3.6,
    spokes: { count: 5, width: 1.2 },
  },
);
