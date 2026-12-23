import type { Point } from './bodies';

/** Curva suave que pasa por los puntos sin oscilar entre ellos (interpolación cúbica monótona). */
export function smoothCurve(points: Point[]): (x: number) => number {
  const slopes = points.slice(1).map(([x, y], i) => (y - points[i]![1]) / (x - points[i]![0]));
  const tangents = points.map((_, i): number => {
    const before = slopes[i - 1];
    const after = slopes[i];
    if (before === undefined) return after ?? 0;
    if (after === undefined) return before;
    return before * after <= 0 ? 0 : (2 * before * after) / (before + after);
  });
  return (x) => {
    const first = points[0]!;
    const last = points[points.length - 1]!;
    if (x <= first[0]) return first[1];
    if (x >= last[0]) return last[1];
    const i = points.findIndex(([end]) => x < end) - 1;
    const [x0, y0] = points[i]!;
    const [x1, y1] = points[i + 1]!;
    const step = x1 - x0;
    const t = (x - x0) / step;
    const u = 1 - t;
    return (
      y0 * (1 + 2 * t) * u * u + tangents[i]! * step * t * u * u + y1 * t * t * (3 - 2 * t) - tangents[i + 1]! * step * t * t * u
    );
  };
}
