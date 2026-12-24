import { Mesh, type Object3D, Texture } from 'three';

/** Libera la memoria de vídeo de un objeto y de todo lo que contiene. */
export function release(root: Object3D) {
  root.traverse((object) => {
    if (!(object instanceof Mesh)) return;
    object.geometry.dispose();
    for (const value of Object.values(object.material)) {
      if (value instanceof Texture) value.dispose();
    }
    object.material.dispose();
  });
}
