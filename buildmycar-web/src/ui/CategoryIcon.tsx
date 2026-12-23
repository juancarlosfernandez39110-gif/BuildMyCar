import type { Category } from '../api/types';

const DRAWINGS: Record<Category, string> = {
  ENGINE: 'M7 9V6h8v3h3v3h3v6h-3v2H9l-3-3H4v2H2v-7h2v2h2V9zM9 6V3.5M13 6V3.5M7 3.5h8',
  EXHAUST: 'M2 8h6l2-2h9v9h-9l-2-2H2zM19 8.5h3v4h-3',
  TRANSMISSION: 'M5 5v14M12 5v14M19 5v7H5M5 5h.01M12 5h.01M19 5h.01M5 19h.01M12 19h.01',
  SUSPENSION: 'M12 1.5v4M7 5.5h10M7 9l10-2.5M7 12.5L17 10M7 16l10-2.5M7 17.5h10M12 17.5v5M9.5 22.5h5',
  BRAKES:
    'M12 3a9 9 0 1 0 9 9M12 8.5a3.5 3.5 0 1 0 3.5 3.5M14.5 2.5a10 10 0 0 1 7 7l-4 1a6 6 0 0 0-4-4zM7 12h.01M12 17h.01',
  WHEELS:
    'M12 2.5a9.5 9.5 0 1 0 0 19 9.5 9.5 0 0 0 0-19zM12 10a2 2 0 1 0 0 4 2 2 0 0 0 0-4zM12 10V2.5M13.9 11.4L21 9.1M13.2 13.6l4.4 6.1M10.8 13.6l-4.4 6.1M10.1 11.4L3 9.1',
  EXTERIOR: 'M2 16v-3l3-1.5L8.5 7H15l4 4.5 3 1V16h-2M6 16h10M4 16H2M4 16a2 2 0 1 0 4 0 2 2 0 1 0-4 0M16 16a2 2 0 1 0 4 0 2 2 0 1 0-4 0',
  INTERIOR: 'M12 2.5a9.5 9.5 0 1 0 0 19 9.5 9.5 0 0 0 0-19zM9 11h6l-1 4h-4zM9 11l-6.4-1M15 11l6.4-1M10.5 15l-1 6M13.5 15l1 6',
  ELECTRONICS: 'M7 7h10v10H7zM10 10h4v4h-4zM9.5 7V3M14.5 7V3M9.5 21v-4M14.5 21v-4M7 9.5H3M7 14.5H3M21 9.5h-4M21 14.5h-4',
  OTHER: 'M14.5 6.5a4.5 4.5 0 0 1 6-3.5l-3 3 .5 2 2 .5 3-3a4.5 4.5 0 0 1-6 5.7L8 20.5A2.5 2.5 0 0 1 4 17l9.5-8.5a4.500 4.500 0 0 1 1-2z',
};

/** Dibujo de la categoría de una pieza o modificación. Siempre acompaña a su nombre, así que no se lee en voz alta. */
export function CategoryIcon({ category }: { category: Category }) {
  return (
    <svg className="category-icon" viewBox="0 0 24 24" aria-hidden="true">
      <path d={DRAWINGS[category]} />
    </svg>
  );
}
