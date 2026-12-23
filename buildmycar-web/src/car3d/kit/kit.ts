import type { Category, Status } from '../../api/types';
import { plain } from '../bodyOf';

/** Lo que el visor necesita saber de una modificación. */
export interface CarModification {
  name: string;
  category: Category;
  status: Status;
}

/** Piezas genéricas que lleva el coche en 3D. Lo que falta va de serie. */
export interface Kit {
  /** `size` son las pulgadas, si el nombre las dice. */
  wheels?: { color: string; size?: number };
  /** Cuánto cambia la altura del coche, en metros; negativo si baja. */
  height?: number;
  spacers?: true;
  spoiler?: 'LIP' | 'WING';
  splitter?: true;
  skirts?: true;
  diffuser?: true;
  arches?: true;
  exhaust?: 'SINGLE' | 'DOUBLE';
  /** `big`: equipo de frenos con discos y pinzas más grandes. */
  brakes?: { color: string; big: boolean };
}

/** Los nombres se comparan en singular, sin tildes ni mayúsculas (ver `words`). */
const COLORS: [name: RegExp, value: string][] = [
  [/\b(negr[oa]|black)\b/, '#0d0d0f'],
  [/\b(blanc[oa]|white)\b/, '#e8e8ea'],
  [/\b(bronce|bronze|cobre)\b/, '#6e4a2a'],
  [/\b(dorad[oa]|oro|gold)\b/, '#c8962e'],
  [/\b(plata|platead[oa]|silver|cromad[oa]|pulid[oa])\b/, '#c9ccd2'],
  [/\b(grise?|antracita|grafito|gunmetal)\b/, '#45484e'],
  [/\b(roj[oa]|red)\b/, '#b3121a'],
  [/\b(azul|blue)\b/, '#1c56b0'],
  [/\b(verde|green)\b/, '#1f7a3f'],
  [/\b(amarill[oa]|yellow)\b/, '#f2c40c'],
  [/\b(naranja|orange)\b/, '#e0600f'],
];

function colorIn(name: string, otherwise: string) {
  return COLORS.find(([pattern]) => pattern.test(name))?.[1] ?? otherwise;
}

interface Rule {
  categories: Category[];
  name: RegExp;
  /** Palabras que indican que se trata de otra cosa. */
  not?: RegExp;
  adds: (name: string) => Kit;
}

const LOOKS: Category[] = ['EXTERIOR', 'OTHER'];

/** Una pieza puede cumplir varias reglas: un kit de carrocería añade splitter, taloneras y difusor. */
const RULES: Rule[] = [
  {
    categories: ['WHEELS', ...LOOKS],
    name: /\b(llanta|rin)\b/,
    not: /\b(limpia\w*|tornillo|tuerca|tapa|tapacubo|valvula|protector|sensor|cera|sellador)\b/,
    adds: (name) => ({ wheels: { color: colorIn(name, '#35373c'), size: inchesIn(name) } }),
  },
  { categories: ['WHEELS', 'SUSPENSION', ...LOOKS], name: /\bseparador\b/, adds: () => ({ spacers: true }) },
  {
    categories: ['SUSPENSION', ...LOOKS],
    name: /\b(muelle|rebaje|rebajar|rebajad[oa])\b/,
    not: /\b(elevad[oa]|elevacion)\b/,
    adds: () => ({ height: -0.03 }),
  },
  {
    categories: ['SUSPENSION', ...LOOKS],
    name: /\b(roscad[oa]|coilover|cuerpo roscado|suspension neumatica|suspension de aire|air ride)\b/,
    not: /\b(elevad[oa]|elevacion)\b/,
    adds: () => ({ height: -0.045 }),
  },
  { categories: ['SUSPENSION', ...LOOKS], name: /\b(elevad[oa]|elevacion|lift)\b/, adds: () => ({ height: 0.05 }) },
  {
    categories: LOOKS,
    name: /\b(aleron|spoiler|ducktail|ala trasera|lip trasero|labio trasero)\b/,
    not: /\bdelanter[oa]\b/,
    adds: () => ({ spoiler: 'LIP' }),
  },
  {
    categories: LOOKS,
    name: /\b(ala trasera|gt wing|aleron (de )?(gt|competicion|carreras)|aleron (alto|grande))\b/,
    adds: () => ({ spoiler: 'WING' }),
  },
  {
    categories: LOOKS,
    name: /\b(splitter|(lip|labio|spoiler|aleron|faldon) delantero)\b/,
    not: /\b(trasero|lateral)\b/,
    adds: () => ({ splitter: true }),
  },
  { categories: LOOKS, name: /\b(talonera|faldon lateral|faldon|estribera|splitter lateral)\b/, not: /\b(delantero|trasero)\b/, adds: () => ({ skirts: true }) },
  { categories: LOOKS, name: /\b(difusor|splitter trasero|faldon trasero)\b/, adds: () => ({ diffuser: true }) },
  {
    categories: LOOKS,
    name: /\b(body ?kit|kit (de )?(carroceria|estetic[oa]|aerodinamic[oa]))\b/,
    adds: () => ({ splitter: true, skirts: true, diffuser: true }),
  },
  { categories: LOOKS, name: /\b(aletin|ensanche|wide ?body|aleta ancha|overfender)\b/, adds: () => ({ arches: true }) },
  {
    categories: ['EXHAUST'],
    name: /\b(escape|silencioso|cola|cat ?back|axle ?back)\b/,
    not: /\b(colector|catalizador|downpipe|sensor|junta|soporte|cinta|abrazadera)\b/,
    adds: (name) => ({ exhaust: /\b(doble|cuadruple|cuatro)\b/.test(name) ? 'DOUBLE' : 'SINGLE' }),
  },
  {
    categories: ['BRAKES', ...LOOKS],
    name: /\b(pinza|kit de freno|big brake|equipo de freno)\b/,
    adds: (name) => ({
      brakes: { color: colorIn(name, '#b3121a'), big: !/\b(pintura|pintar|pintad[oa]|vinilo|cubre\w*|funda)\b/.test(name) },
    }),
  },
];

/** Sin tildes, mayúsculas ni plurales, para que «Llantas» y «llanta» valgan lo mismo. */
function words(name: string) {
  return plain(name)
    .split(' ')
    .map((word) => (word.length > 4 ? word.replace(/([aeiou][rln])es$/, '$1').replace(/s$/, '') : word))
    .join(' ');
}

/** «18 pulgadas», «18"» u «8x18». */
function inchesIn(name: string) {
  const found = name.match(/\b(\d{2}) ?(?:pulgada|inch)|\b\d{1,2}(?: \d)? ?x ?(\d{2})\b|\br(\d{2})\b/);
  const size = Number(found?.[1] ?? found?.[2] ?? found?.[3]);
  return size >= 13 && size <= 24 ? size : undefined;
}

/** Piezas que se reconocen por la categoría y el nombre; undefined si la modificación no se ve por fuera. */
export function kitOf({ name, category }: Pick<CarModification, 'name' | 'category'>): Kit | undefined {
  // Las comillas de las pulgadas se perderían al simplificar el nombre.
  const text = words(name.replace(/(\d{2})\s*(?:"|''|”|″)/g, '$1 pulgadas '));
  const matching = RULES.filter((rule) => rule.categories.includes(category) && rule.name.test(text) && !rule.not?.test(text));
  return matching.length === 0 ? undefined : Object.assign({}, ...matching.map(({ adds }) => adds(text)));
}

/** Qué modificaciones se ven puestas. */
export type FitStage = 'STOCK' | 'INSTALLED' | 'PLANNED';

/** Cuanto más tarde, más manda: unas llantas previstas sustituyen a las instaladas. */
const ORDER: Record<FitStage, Status[]> = {
  STOCK: [],
  INSTALLED: ['INSTALLED'],
  PLANNED: ['INSTALLED', 'PURCHASED', 'PLANNED'],
};

export function fitted(modifications: CarModification[], stage: FitStage) {
  const included = ORDER[stage].flatMap((status) => modifications.filter((modification) => modification.status === status));
  const kit: Kit = {};
  /** Quién ha puesto cada pieza: la última que la cambia. */
  const owners = new Map<string, CarModification>();
  const hidden: CarModification[] = [];
  for (const modification of included) {
    const pieces = kitOf(modification);
    if (!pieces) hidden.push(modification);
    Object.assign(kit, pieces);
    Object.keys(pieces ?? {}).forEach((piece) => owners.set(piece, modification));
  }
  return { kit, visible: [...new Set(owners.values())], hidden };
}
