import {
  ACESFilmicToneMapping,
  BackSide,
  BoxGeometry,
  CanvasTexture,
  Color,
  DirectionalLight,
  Mesh,
  MeshBasicMaterial,
  PerspectiveCamera,
  PlaneGeometry,
  PMREMGenerator,
  Scene,
  Texture,
  WebGLRenderer,
} from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import type { BodyType } from './bodies';
import { createCar } from './car';

export interface CarView {
  setPaint(color: string): void;
  /** Gira la vista alrededor del coche, en radianes. */
  turn(angle: number): void;
  dispose(): void;
}

interface ViewOptions {
  color: string;
  /** Sin giro automático. */
  still?: boolean;
  /** La página se desplaza con la rueda y con gestos verticales, así que el visor no los usa. */
  scrolls?: boolean;
}

/** Dibuja el coche en el lienzo y deja girarlo. Lanza un error si el dispositivo no admite WebGL. */
export function showCar(canvas: HTMLCanvasElement, body: BodyType, { color, still, scrolls }: ViewOptions): CarView {
  const renderer = new WebGLRenderer({ canvas, antialias: true, alpha: true });
  renderer.toneMapping = ACESFilmicToneMapping;
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));

  const scene = new Scene();
  const environment = studioLight(renderer);
  scene.environment = environment;
  const sun = new DirectionalLight('#fff1d6', 1.2);
  sun.position.set(3, 6, 4);
  scene.add(sun);

  const { car, paint, height, length } = createCar(body);
  paint.color.set(color);
  scene.add(car, floorShadow());

  const camera = new PerspectiveCamera(28, 1, 0.1, 60);
  const controls = new OrbitControls(camera, canvas);
  controls.target.set(0, height * 0.42, 0);
  controls.enablePan = false;
  controls.enableDamping = true;
  controls.minPolarAngle = 0.5;
  controls.maxPolarAngle = Math.PI / 2 - 0.03;
  controls.autoRotate = !still;
  controls.autoRotateSpeed = 0.9;
  controls.addEventListener('start', () => (controls.autoRotate = false));
  if (scrolls) {
    controls.enableZoom = false;
    canvas.style.touchAction = 'pan-y';
  }

  let started = false;
  function resize() {
    const { clientWidth, clientHeight } = canvas;
    if (!clientWidth || !clientHeight) return;
    renderer.setSize(clientWidth, clientHeight, false);
    camera.aspect = clientWidth / clientHeight;
    if (scrolls) {
      // En la portada, el título ocupa la parte de abajo: el coche se dibuja algo más arriba.
      const lift = clientHeight * (camera.aspect < 1.6 ? 0.12 : 0.07);
      camera.setViewOffset(clientWidth, clientHeight, 0, lift, clientWidth, clientHeight);
    }
    camera.updateProjectionMatrix();
    // En pantallas estrechas la cámara se aleja para que quepa el coche entero.
    const distance = Math.max(7.2, (2.45 * length) / camera.aspect);
    controls.minDistance = distance * 0.55;
    controls.maxDistance = distance * 1.3;
    if (!started) {
      started = true;
      camera.position.set(0.72, 0.26, 0.66).multiplyScalar(distance);
    }
    controls.update();
  }
  const observer = new ResizeObserver(resize);
  observer.observe(canvas);
  resize();
  renderer.setAnimationLoop(() => {
    controls.update();
    renderer.render(scene, camera);
  });

  return {
    setPaint: (value) => paint.color.set(value),
    turn(angle) {
      controls.autoRotate = false;
      camera.position.applyAxisAngle(camera.up, angle);
    },
    dispose() {
      renderer.setAnimationLoop(null);
      observer.disconnect();
      controls.dispose();
      scene.traverse((object) => {
        if (!(object instanceof Mesh)) return;
        object.geometry.dispose();
        for (const value of Object.values(object.material)) {
          if (value instanceof Texture) value.dispose();
        }
        object.material.dispose();
      });
      environment.dispose();
      renderer.dispose();
    },
  };
}

/** Estudio fotográfico oscuro con paneles de luz, que son los reflejos que se ven en la pintura. */
function studioLight(renderer: WebGLRenderer) {
  const studio = new Scene();
  const room = new Mesh(new BoxGeometry(20, 10, 20), new MeshBasicMaterial({ color: '#15161a', side: BackSide }));
  studio.add(room);
  const panel = (color: string, power: number, size: [number, number, number], at: [number, number, number]) => {
    const material = new MeshBasicMaterial({ color: new Color(color).multiplyScalar(power) });
    const mesh = new Mesh(new BoxGeometry(...size), material);
    mesh.position.set(...at);
    studio.add(mesh);
  };
  panel('#ffffff', 9, [9, 0.1, 2.2], [0, 4.8, 0]);
  panel('#ffffff', 5, [12, 1.1, 0.1], [0, 2.6, 9.5]);
  panel('#ffe2ad', 5, [12, 1.1, 0.1], [0, 2.6, -9.5]);
  panel('#ffffff', 5, [0.1, 1.4, 8], [9.5, 2.4, 0]);
  panel('#ffb300', 2.5, [0.1, 1.2, 8], [-9.5, 2.4, 0]);
  panel('#26272c', 1, [20, 0.1, 20], [0, -1.5, 0]);
  const generator = new PMREMGenerator(renderer);
  const texture = generator.fromScene(studio, 0.015).texture;
  generator.dispose();
  studio.traverse((object) => {
    if (object instanceof Mesh) {
      object.geometry.dispose();
      object.material.dispose();
    }
  });
  return texture;
}

/** Suelo: resplandor suave alrededor y sombra bajo el coche. */
function floorShadow() {
  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = 512;
  const context = canvas.getContext('2d')!;
  const spot = (radiusX: number, radiusY: number, inner: string, solid: number) => {
    context.setTransform(radiusX, 0, 0, radiusY, 256, 256);
    const gradient = context.createRadialGradient(0, 0, solid, 0, 0, 1);
    gradient.addColorStop(0, inner);
    gradient.addColorStop(1, 'rgba(0, 0, 0, 0)');
    context.fillStyle = gradient;
    context.fillRect(-1, -1, 2, 2);
  };
  spot(250, 250, 'rgba(110, 84, 40, 0.3)', 0);
  spot(140, 66, 'rgba(0, 0, 0, 1)', 0.6);
  const floor = new Mesh(
    new PlaneGeometry(10, 10),
    new MeshBasicMaterial({ map: new CanvasTexture(canvas), transparent: true, depthWrite: false }),
  );
  floor.rotation.x = -Math.PI / 2;
  floor.renderOrder = -1;
  return floor;
}
