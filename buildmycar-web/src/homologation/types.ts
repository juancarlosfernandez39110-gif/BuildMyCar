import type { Category } from '../api/types';

export const LEVELS = {
  REFORM: 'Suele ser reforma',
  DEPENDS: 'Depende',
  NOT_REFORM: 'No suele ser reforma',
} as const;
export type Level = keyof typeof LEVELS;

export interface Topic {
  id: string;
  title: string;
  category: Category;
  level: Level;
  /** Códigos de reforma del Manual. */
  codes: string[];
  summary: string;
  notes: string[];
  papers: { id: string; name: string; help: string }[];
}

export interface Guide {
  /** Día en que se consultaron las fuentes. */
  checkedOn: string;
  sources: { title: string; url: string }[];
  topics: Topic[];
}

/** Topic es null si la guía no reconoce la pieza. */
export interface PartHomologation {
  topic: Topic | null;
}

export interface ProjectHomologation {
  modifications: { modificationId: number; name: string; category: Category; topic: Topic | null }[];
}
