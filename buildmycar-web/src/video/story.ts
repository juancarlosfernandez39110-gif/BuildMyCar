import { STAGES, type Budget, type Car, type Modification, type Photo, type Project, type Stage } from '../api/types';
import { formatCost, formatDate } from '../ui/format';

/** Lo que el usuario decide enseñar. */
export interface Choices {
  before: Photo;
  after: Photo;
  process: boolean;
  modifications: boolean;
  costs: boolean;
}

export interface Shot {
  photoId: number;
  label: string;
  date: string;
}

export interface Stat {
  value: string;
  label: string;
}

export type SceneName = 'intro' | 'before' | 'process' | 'reveal' | 'figures' | 'final';

export interface Scene {
  name: SceneName;
  start: number;
  length: number;
  /** En «process», la foto que se ve. */
  shot?: Shot;
}

/** Guion del vídeo: lo que se lee y cuándo sale, en segundos. */
export interface Story {
  title: string;
  car: string;
  before: Shot;
  after: Shot;
  /** Ancho entre alto del hueco de las fotos, igual para todas. */
  ratio: number;
  stats: Stat[];
  names: string[];
  /** Modificaciones que no caben en la lista. */
  more: number;
  scenes: Scene[];
  length: number;
}

export interface VideoData {
  project: Project;
  // La matrícula y las notas no llegan ni al guion: así no pueden salir en el vídeo.
  car: Pick<Car, 'brand' | 'model' | 'year'>;
  photos: Photo[];
  modifications: Modification[];
  budget: Budget;
}

const MAX_PROCESS = 4;
const MAX_NAMES = 5;
const DAY = 24 * 60 * 60 * 1000;

/** Fotos que sirven para este proyecto, de más antigua a más reciente: las suyas y las del coche en general. */
export const photosFor = (projectId: number, carPhotos: Photo[]) =>
  carPhotos.filter((photo) => photo.projectId === projectId || photo.projectId === null).reverse();

export const ofStage = (photos: Photo[], stage: Stage) => photos.filter((photo) => photo.stage === stage);

/** Fotos del proceso que salen, repartidas entre la primera y la última si hay demasiadas. */
export function processShots(photos: Photo[]): Photo[] {
  const during = ofStage(photos, 'DURING');
  if (during.length <= MAX_PROCESS) {
    return during;
  }
  return Array.from({ length: MAX_PROCESS }, (_, i) => during[Math.round((i * (during.length - 1)) / (MAX_PROCESS - 1))]!);
}

export function buildStory({ project, car, photos, modifications, budget }: VideoData, choices: Choices): Story {
  const { before, after } = choices;
  const installed = choices.modifications ? modifications.filter(({ status }) => status === 'INSTALLED') : [];
  const days = Math.round((Date.parse(after.takenOn) - Date.parse(before.takenOn)) / DAY);

  const stats: Stat[] = [];
  if (installed.length > 0) {
    stats.push({
      value: String(installed.length),
      label: installed.length === 1 ? 'modificación instalada' : 'modificaciones instaladas',
    });
  }
  if (days > 0) {
    stats.push({ value: String(days), label: days === 1 ? 'día del antes al después' : 'días del antes al después' });
  }
  if (choices.costs) {
    stats.push({ value: formatCost(budget.total.spentTotal), label: 'total gastado' });
  }

  const cuts: Omit<Scene, 'start'>[] = [
    { name: 'intro', length: 2 },
    { name: 'before', length: 2.2 },
    ...(choices.process ? processShots(photos) : []).map((photo) => ({
      name: 'process' as const,
      length: 1,
      shot: toShot(photo),
    })),
    { name: 'reveal', length: 4.4 },
    ...(stats.length > 0 ? [{ name: 'figures' as const, length: 3.8 }] : []),
    { name: 'final', length: 3 },
  ];
  let length = 0;
  const scenes = cuts.map((cut) => {
    const scene = { ...cut, start: length };
    length += cut.length;
    return scene;
  });

  return {
    title: project.name,
    car: `${car.brand} ${car.model} · ${car.year}`,
    before: toShot(before),
    after: toShot(after),
    ratio: Math.min(1.5, Math.max(0.9, Math.sqrt((before.width / before.height) * (after.width / after.height)))),
    stats,
    names: installed.slice(0, MAX_NAMES).map(({ name }) => name),
    more: Math.max(0, installed.length - MAX_NAMES),
    scenes,
    length,
  };
}

const toShot = (photo: Photo): Shot => ({
  photoId: photo.id,
  label: STAGES[photo.stage].toUpperCase(),
  date: formatDate(photo.takenOn),
});
