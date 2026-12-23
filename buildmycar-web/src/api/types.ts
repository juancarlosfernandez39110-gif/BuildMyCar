/** Datos tal como los envía la API. Los importes se calculan siempre en el servidor; la web solo los muestra. */

export const CATEGORIES = {
  ENGINE: 'Motor',
  EXHAUST: 'Escape',
  TRANSMISSION: 'Transmisión',
  SUSPENSION: 'Suspensión',
  BRAKES: 'Frenos',
  WHEELS: 'Llantas y neumáticos',
  EXTERIOR: 'Estética exterior',
  INTERIOR: 'Interior',
  ELECTRONICS: 'Electrónica',
  OTHER: 'Otros',
} as const;
export type Category = keyof typeof CATEGORIES;

export const STATUSES = {
  PLANNED: 'Planificada',
  PURCHASED: 'Comprada',
  INSTALLED: 'Instalada',
  DISCARDED: 'Descartada',
} as const;
export type Status = keyof typeof STATUSES;

export const STAGES = {
  BEFORE: 'Antes',
  DURING: 'En proceso',
  AFTER: 'Después',
} as const;
export type Stage = keyof typeof STAGES;

export interface Car {
  id: number;
  brand: string;
  model: string;
  year: number;
  engine: string;
  licensePlate: string | null;
  notes: string | null;
  /** Aspecto elegido para el coche en 3D; null si no se ha elegido. */
  color: string | null;
  body: string | null;
  coverPhotoId: number | null;
}

/** Una marca y sus modelos, para sugerirlos al añadir un coche. */
export interface CarBrand {
  brand: string;
  models: { name: string; body: string }[];
}

export interface Project {
  id: number;
  carId: number;
  name: string;
  coverPhotoId: number | null;
}

/** Para elegir entre todos los proyectos del usuario. */
export interface ProjectOption {
  id: number;
  name: string;
  carBrand: string;
  carModel: string;
}

export interface Modification {
  id: number;
  projectId: number;
  name: string;
  category: Category;
  status: Status;
  quantity: number;
  plannedCost: number;
  actualCost: number | null;
  plannedTotal: number;
  actualTotal: number | null;
}

export interface BudgetTotals {
  plannedTotal: number;
  spentTotal: number;
  margin: number;
  remainingToBuy: number;
  usedPercent: number | null;
}

export interface Budget {
  total: BudgetTotals;
  categories: { category: Category; total: BudgetTotals }[];
}

export interface Part {
  id: number;
  brand: string | null;
  name: string;
  category: Category;
  price: number;
  priceCheckedOn: string | null;
  url: string | null;
  own: boolean;
}

export interface PartSearch {
  parts: Part[];
  hasMore: boolean;
}

export interface Photo {
  id: number;
  carId: number;
  projectId: number | null;
  projectName: string | null;
  stage: Stage;
  takenOn: string;
  width: number;
  height: number;
}

/** Lo que otros pueden ver de una foto. */
export type BuildPhoto = Pick<Photo, 'id' | 'stage' | 'takenOn' | 'width' | 'height'>;

export interface OwnProfile {
  username: string;
  bio: string | null;
  removed: boolean;
}

export interface OwnProfileStatus {
  profile: OwnProfile | null;
  moderator: boolean;
}

export interface Sharing {
  shared: boolean;
  description: string | null;
  showCosts: boolean;
  removed: boolean;
}

export interface BuildSummary {
  id: number;
  name: string;
  brand: string;
  model: string;
  year: number;
  username: string;
  coverPhotoId: number | null;
}

export interface BuildSearch {
  builds: BuildSummary[];
  hasMore: boolean;
}

export interface Profile {
  username: string;
  bio: string | null;
  own: boolean;
  builds: BuildSummary[];
}

/** Los importes son null si el dueño no enseña los costes. */
export interface BuildModification {
  name: string;
  category: Category;
  status: Status;
  quantity: number;
  plannedCost: number | null;
  actualCost: number | null;
  plannedTotal: number | null;
  actualTotal: number | null;
}

export interface Build extends BuildSummary {
  description: string | null;
  own: boolean;
  engine: string;
  budget: BudgetTotals | null;
  modifications: BuildModification[];
  photos: BuildPhoto[];
}

export const REPORT_REASONS = {
  OFFENSIVE: 'Es ofensivo o inapropiado',
  PERSONAL_DATA: 'Muestra datos personales, como una matrícula',
  STOLEN_PHOTOS: 'Usa fotos de otra persona',
  SPAM: 'Es publicidad o spam',
  OTHER: 'Otro motivo',
} as const;
export type ReportReason = keyof typeof REPORT_REASONS;

/** En un perfil denunciado, buildId y buildName son null. */
export interface ReportedItem {
  buildId: number | null;
  buildName: string | null;
  username: string;
  text: string | null;
  removed: boolean;
  reports: { reason: ReportReason; details: string | null; createdAt: string }[];
}

export const PLANS = { BASIC: 'Básico', PREMIUM: 'Premium' };
export type Plan = keyof typeof PLANS;

export interface Subscription {
  plan: Plan;
  monthlyLimit: number;
  remaining: number;
  /** Momento en que se renueva o, si no se renueva, en que termina. */
  until: string;
  renews: boolean;
  /** Plan al que cambia al renovarse. */
  nextPlan: Plan | null;
}

export interface AiStatus {
  available: boolean;
  subscriptionRequired: boolean;
  subscription: Subscription | null;
}

export interface Suggestion {
  part: Part;
  quantity: number;
  total: number;
  reason: string;
}

export interface Suggestions {
  advice: string;
  suggestions: Suggestion[];
  total: number;
  /** Lo que el total supera al presupuesto indicado; 0 si no lo supera. */
  overBudget: number;
}

export interface ProjectSummary {
  summary: string;
}
