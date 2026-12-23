import type { BodySpec } from './bodies';
import { smoothCurve } from './curve';

/** Medidas derivadas de una carrocería; las comparten la geometría y el dibujo de ventanas y faros. */
export type CarShape = ReturnType<typeof shapeOf>;

export function shapeOf(spec: BodySpec) {
  const deck = smoothCurve(spec.deck);
  const roof = smoothCurve(spec.roof);
  const archRadius = spec.wheelRadius + 0.04;
  const height = Math.max(...spec.roof.map(([, z]) => z));
  const roofFrom = spec.roof[0]![0];
  const roofTo = spec.roof[spec.roof.length - 1]![0];

  /** Borde inferior del lateral: los bajos, o el paso de rueda donde lo hay. */
  function bottom(s: number) {
    const lift = Math.max(0, 0.32 - s, 0.32 - (spec.length - s));
    let z = spec.sill + lift * 0.18;
    for (const axle of spec.axles) {
      const d = Math.abs(s - axle);
      if (d < archRadius) {
        z = Math.max(z, spec.wheelRadius + Math.sqrt(archRadius ** 2 - d ** 2));
      }
    }
    return z;
  }

  /** Media anchura máxima: se estrecha hacia las puntas y redondea las esquinas. */
  function halfWidth(s: number) {
    const toEnd = Math.min(s, spec.length - s);
    const front = s < spec.length / 2;
    const reach = front ? 0.95 : 0.8;
    const taper = (front ? 0.13 : 0.09) * Math.max(0, 1 - toEnd / reach) ** 2.2;
    const radius = 0.09;
    const corner = toEnd < radius ? radius - Math.sqrt(radius ** 2 - (radius - toEnd) ** 2) : 0;
    return (spec.width / 2) * (1 - taper) - corner;
  }

  return { spec, deck, roof, bottom, halfWidth, archRadius, height, roofFrom, roofTo };
}
