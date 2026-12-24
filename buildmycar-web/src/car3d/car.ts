import {
  CatmullRomCurve3,
  CylinderGeometry,
  Group,
  Mesh,
  MeshPhysicalMaterial,
  MeshStandardMaterial,
  type Object3D,
  SphereGeometry,
  TubeGeometry,
  Vector3,
} from 'three';
import { RoundedBoxGeometry } from 'three/examples/jsm/geometries/RoundedBoxGeometry.js';
import { drawArtwork } from './artwork';
import { fitKit } from './kit/parts';
import type { Kit } from './kit/kit';
import { BLACK, GLOSS, STEEL } from './materials';
import { release } from './release';
import { cabin, lowerBody, type View, VIEWS } from './geometry';
import { type DesignId, DESIGNS } from './models/designs';
import { type CarShape, shapeOf } from './shape';


/** Coche sin ruedas ni piezas, que pone `fit`: centrado y apoyado en el suelo, con el morro hacia +x. */
export function createCar(type: DesignId) {
  const shape = shapeOf(DESIGNS[type]);
  const { spec } = shape;
  const car = new Group();
  const body = new Group();
  car.add(body);
  const paint = new MeshPhysicalMaterial({ metalness: 0.45, roughness: 0.38, clearcoat: 1, clearcoatRoughness: 0.04 });
  const fabric = new MeshStandardMaterial({ color: '#111113', roughness: 0.95 });
  const artwork = new Map(VIEWS.map((view) => [view, artworkMaterial(shape, view)]));

  const lower = lowerBody(shape);
  const add = (surfaces: typeof lower.surfaces, base: MeshStandardMaterial) => {
    for (const { view, geometry } of surfaces) {
      body.add(new Mesh(geometry, base));
      const overlay = new Mesh(geometry, artwork.get(view));
      overlay.renderOrder = 1;
      body.add(overlay);
    }
  };
  add(lower.surfaces, paint);
  add(cabin(shape), spec.softTop ? fabric : paint);
  body.add(new Mesh(lower.underside, BLACK));

  const pipes = [1, -1].map((side) => addDetails(body, shape, side, paint));

  if (spec.design) body.add(...spec.design.details(shape, paint));

  let fitted: Object3D[] = [];
  /** Pone las piezas indicadas y quita las anteriores. */
  function fit(kit: Kit) {
    fitted.forEach((part) => {
      part.removeFromParent();
      release(part);
    });
    const { wheels, parts } = fitKit(shape, kit);
    car.add(wheels);
    body.add(parts);
    fitted = [wheels, parts];
    body.position.y = kit.height ?? 0;
    pipes.forEach((pipe) => (pipe.visible = !kit.exhaust));
  }
  return { car, paint, fit, height: shape.height, length: spec.length };
}

function artworkMaterial(shape: CarShape, view: View) {
  const { color, light, roughness } = drawArtwork(shape, view);
  return new MeshStandardMaterial({
    map: color,
    transparent: true,
    emissive: '#fff',
    emissiveMap: light,
    emissiveIntensity: 1.6,
    roughness: 1,
    roughnessMap: roughness,
    depthWrite: false,
    polygonOffset: true,
    polygonOffsetFactor: -1,
    polygonOffsetUnits: -2,
  });
}

/** Espejo, manetas, barras y escape de un lado. Devuelve el escape, que se puede cambiar. */
function addDetails(car: Object3D, { spec, deck, roof, halfWidth }: CarShape, side: number, paint: MeshStandardMaterial) {
  const place = (mesh: Mesh, s: number, y: number, z: number) => {
    mesh.position.set(spec.length / 2 - s, z, side * y);
    car.add(mesh);
    return mesh;
  };
  if (!spec.design) {
    const at = spec.windows.from + 0.16;
    const mirror = place(new Mesh(new SphereGeometry(1, 32, 20), paint), at, halfWidth(at) + 0.09, deck(at) + 0.09);
    mirror.scale.set(0.075, 0.065, 0.115);
    const arm = place(new Mesh(new RoundedBoxGeometry(0.06, 0.03, 0.16, 2, 0.012), GLOSS), at, halfWidth(at) - 0.01, deck(at) + 0.035);
    arm.rotation.x = side * 0.25;
  }

  for (const door of spec.doors.slice(1)) {
    const at = door - 0.16;
    place(new Mesh(new RoundedBoxGeometry(0.2, 0.026, 0.03, 3, 0.012), paint), at, halfWidth(at) - 0.002, deck(at) - 0.17);
  }
  const pipe = place(new Mesh(new CylinderGeometry(0.042, 0.042, 0.1, 32, 1, true), STEEL), spec.length - 0.17, 0.56, spec.sill + 0.09);
  pipe.rotation.z = Math.PI / 2;
  if (spec.rails) {
    const [from, to] = [spec.glass[0] + 0.15, spec.glass[1]];
    const path = Array.from({ length: 9 }, (_, i) => {
      const s = from + ((to - from) * i) / 8;
      const ends = i === 0 || i === 8 ? 0.04 : 0;
      const y = halfWidth(s) - 0.075 - (roof(s) - deck(s)) * spec.lean - 0.12;
      return new Vector3(spec.length / 2 - s, roof(s) + 0.005 - ends, side * y);
    });
    car.add(new Mesh(new TubeGeometry(new CatmullRomCurve3(path), 60, 0.016, 10), GLOSS));
  }
  return pipe;
}
