import { DoubleSide, MeshStandardMaterial } from 'three';

export const BLACK = new MeshStandardMaterial({ color: '#0a0a0b', roughness: 0.75, side: DoubleSide });
export const GLOSS = new MeshStandardMaterial({ color: '#0b0b0d', roughness: 0.2 });
export const STEEL = new MeshStandardMaterial({ color: '#8d9096', roughness: 0.25, metalness: 1, side: DoubleSide });
/** Plástico satinado de las piezas añadidas: con más brillo, las láminas horizontales reflejan el techo y parecen blancas. */
export const SATIN = new MeshStandardMaterial({ color: '#111114', roughness: 0.55 });
