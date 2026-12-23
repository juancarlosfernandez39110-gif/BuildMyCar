import {
  CylinderGeometry,
  DoubleSide,
  ExtrudeGeometry,
  Group,
  LatheGeometry,
  Mesh,
  MeshStandardMaterial,
  Shape,
  Vector2,
} from 'three';

const TYRE = new MeshStandardMaterial({ color: '#101012', roughness: 0.85 });
const METAL = new MeshStandardMaterial({ color: '#c9ccd2', roughness: 0.32, metalness: 0.55 });
const DARK = new MeshStandardMaterial({ color: '#1b1b1e', roughness: 0.5, metalness: 0.7, side: DoubleSide });
const DISC = new MeshStandardMaterial({ color: '#77797e', roughness: 0.35, metalness: 0.9 });
const CALIPER = new MeshStandardMaterial({ color: '#ffb300', roughness: 0.4 });

const SPOKES = 5;
const WIDTH = 0.23;

/** Rueda con la cara exterior hacia +z y el eje en el origen. */
export function createWheel(radius: number) {
  const rim = radius * 0.74;
  const half = WIDTH / 2;
  const wheel = new Group();
  const around = (points: [number, number][], material: MeshStandardMaterial) => {
    const mesh = new Mesh(new LatheGeometry(points.map(([r, z]) => new Vector2(r, z)), 72), material);
    mesh.rotation.x = Math.PI / 2;
    wheel.add(mesh);
  };
  around(
    [
      [rim * 0.98, -half], [radius * 0.93, -half - 0.006], [radius * 0.985, -half + 0.022], [radius, -half + 0.05],
      [radius, half - 0.05], [radius * 0.985, half - 0.022], [radius * 0.93, half + 0.006], [rim * 0.98, half],
    ],
    TYRE,
  );
  around([[rim * 0.9, -half], [rim * 0.9, half - 0.02]], DARK);
  around([[rim * 0.9, half - 0.03], [rim * 0.93, half + 0.004], [rim, half + 0.006], [rim, half - 0.03]], METAL);

  for (let i = 0; i < SPOKES; i++) {
    for (const side of [1, -1]) {
      const spoke = new Mesh(spokeGeometry(rim, side), METAL);
      spoke.rotation.z = (i * 2 * Math.PI) / SPOKES + Math.PI / 2;
      spoke.position.z = half - 0.045;
      wheel.add(spoke);
    }
  }
  cylinder(rim * 0.2, 0.05, METAL, half - 0.03);
  cylinder(rim * 0.12, 0.012, DARK, half - 0.003);
  cylinder(rim * 0.76, 0.02, DISC, half - 0.11);
  const caliper = new Mesh(new CylinderGeometry(rim * 0.82, rim * 0.82, 0.06, 24, 1, false, 0, 0.9), CALIPER);
  caliper.rotation.x = Math.PI / 2;
  caliper.position.z = half - 0.1;
  wheel.add(caliper);
  return wheel;

  function cylinder(r: number, depth: number, material: MeshStandardMaterial, z: number) {
    const mesh = new Mesh(new CylinderGeometry(r, r, depth, 48), material);
    mesh.rotation.x = Math.PI / 2;
    mesh.position.z = z;
    wheel.add(mesh);
  }
}

/** Mitad de un radio doble: nace junto al buje y se abre hacia la llanta. */
function spokeGeometry(rim: number, side: number) {
  const shape = new Shape();
  shape.moveTo(rim * 0.12, side * rim * 0.02);
  shape.lineTo(rim * 0.92, side * rim * 0.15);
  shape.lineTo(rim * 0.92, side * rim * 0.27);
  shape.lineTo(rim * 0.12, side * rim * 0.13);
  shape.closePath();
  return new ExtrudeGeometry(shape, { depth: 0.022, bevelSize: 0.006, bevelThickness: 0.008, bevelSegments: 2 });
}
