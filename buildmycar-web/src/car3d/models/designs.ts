import { BODIES, type BodySpec } from '../bodies';
import { AUDI_A4 } from './audiA4';
import type { DesignId } from './modelOf';

export type { DesignId };

/** Todos los coches que sabe dibujar el visor. */
export const DESIGNS: Record<DesignId, BodySpec> = { ...BODIES, AUDI_A4 };
