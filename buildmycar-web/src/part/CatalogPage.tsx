import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { api } from '../api/client';
import { CATEGORIES, type Category, type Part, type PartSearch } from '../api/types';
import { PartHomologation } from '../homologation/PartHomologation';
import { CategoryIcon } from '../ui/CategoryIcon';
import { Dialog } from '../ui/Dialog';
import { Select, TextField } from '../ui/Form';
import { formatCost, formatDate } from '../ui/format';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { SaveWish } from '../wishlist/SaveWish';

const SEARCH_DELAY_MS = 300;

export const partName = (part: Part) => (part.brand ? `${part.brand} ${part.name}` : part.name);

/** El precio de una pieza personal lo pone el usuario, así que no es una estimación nuestra. */
export const isEstimated = (part: Part) => !part.own && part.priceCheckedOn === null;

const priceOf = (part: Part) => formatCost(part.price) + (isEstimated(part) ? ' (estimado)' : '');

/** Buscador de piezas. Abierto desde un proyecto, sirve además para elegir una y añadirla. */
export function CatalogPage({ choosing }: { choosing?: boolean }) {
  const projectId = useRouteId();
  // Los filtros van en la dirección: al volver atrás o recargar, la búsqueda sigue ahí.
  const [filters, setFilters] = useSearchParams();
  const query = filters.toString();
  // Lo elegido se guarda además aquí: la dirección cambia un instante después y la casilla parecería no responder.
  const [text, setText] = useState(filters.get('search') ?? '');
  const [category, setCategory] = useState(() => {
    const value = filters.get('category') ?? '';
    return value in CATEGORIES ? (value as Category) : '';
  });
  const [onlyOwn, setOnlyOwn] = useState(filters.get('own') === 'true');
  const [open, setOpen] = useState<Part>();
  const result = useLoad(query, () => api.get<PartSearch>(`/parts${query && `?${query}`}`));

  function setFilter(name: string, value: string) {
    setFilters(
      (current) => {
        const next = new URLSearchParams(current);
        if (value) {
          next.set(name, value);
        } else {
          next.delete(name);
        }
        return next;
      },
      { replace: true },
    );
  }

  // Espera un poco mientras se escribe, para no buscar con cada letra.
  const typed = text.trim();
  useEffect(() => {
    if (typed === (filters.get('search') ?? '')) {
      return;
    }
    const timer = setTimeout(() => setFilter('search', typed), SEARCH_DELAY_MS);
    return () => clearTimeout(timer);
  });

  const createPart = choosing ? `/catalogo/nueva?proyecto=${projectId}` : '/catalogo/nueva';
  return (
    <Page
      title={choosing ? 'Elegir pieza' : 'Catálogo de piezas'}
      back={choosing ? { to: `/proyectos/${projectId}`, label: 'Volver al proyecto' } : undefined}
      actions={
        <>
          <Link className="button button-quiet" to="/homologacion">
            ITV y homologación
          </Link>
          <Link className="button" to={createPart}>
            Crear pieza
          </Link>
        </>
      }
    >
      <div className="filters">
        <TextField
          label="Buscar por marca o pieza"
          name="search"
          type="search"
          maxLength={100}
          errors={{}}
          value={text}
          onChange={setText}
        />
        <Select
          label="Categoría"
          name="category"
          options={CATEGORIES}
          empty="Todas"
          errors={{}}
          value={category}
          onChange={(value) => {
            setCategory(value);
            setFilter('category', value);
          }}
        />
        <label className="check">
          <input
            type="checkbox"
            checked={onlyOwn}
            onChange={(event) => {
              setOnlyOwn(event.target.checked);
              setFilter('own', event.target.checked ? 'true' : '');
            }}
          />
          Solo mis piezas
        </label>
      </div>
      {!result.data ? (
        <LoadState of={result} />
      ) : (
        <>
          {result.data.parts.length === 0 && (
            <p className="empty">No hay piezas que coincidan. Prueba con otra búsqueda o crea la tuya.</p>
          )}
          <ul className="parts" aria-busy={result.loading}>
            {result.data.parts.map((part) => (
              <li key={part.id}>
                {part.own && !choosing ? (
                  <Link className="card card-body part" to={`/catalogo/${part.id}`}>
                    <PartSummary part={part} />
                  </Link>
                ) : (
                  <button className="card card-body part" onClick={() => setOpen(part)}>
                    <PartSummary part={part} />
                  </button>
                )}
              </li>
            ))}
          </ul>
          {result.data.hasMore && (
            <p className="empty">Hay más piezas. Escribe algo más en el buscador para encontrarlas.</p>
          )}
        </>
      )}
      {open && (
        <PartDialog part={open} projectId={choosing ? projectId : undefined} onClose={() => setOpen(undefined)} />
      )}
    </Page>
  );
}

export function PartSummary({ part }: { part: Part }) {
  return (
    <>
      <CategoryIcon category={part.category} />
      <span className="part-name">{partName(part)}</span>
      <span className="soft">
        {CATEGORIES[part.category]}
        {part.own && ' · Tu pieza'}
      </span>
      <span className="part-price">{priceOf(part)}</span>
    </>
  );
}

export function PartDetails({ part }: { part: Part }) {
  return (
    <>
      <p>
        {CATEGORIES[part.category]}
        <br />
        {priceOf(part)}
      </p>
      {part.priceCheckedOn ? (
        <p className="soft">
          Precio visto en una tienda el {formatDate(part.priceCheckedOn)}. Puede haber cambiado y depender de tu coche.
        </p>
      ) : (
        isEstimated(part) && <p className="soft">El precio es una estimación. Compruébalo antes de comprar.</p>
      )}
      {part.url && (
        <p>
          <a className="link" href={part.url} target="_blank" rel="noopener noreferrer">
            Ver enlace
          </a>
        </p>
      )}
      <PartHomologation name={partName(part)} />
    </>
  );
}

function PartDialog({ part, projectId, onClose }: { part: Part; projectId?: number; onClose: () => void }) {
  const navigate = useNavigate();
  const { busy, error, run } = useSubmit();

  const add = () =>
    run(async () => {
      await api.post(`/projects/${projectId}/parts`, { partId: part.id });
      navigate(`/proyectos/${projectId}`, { replace: true });
    });

  return (
    <Dialog title={partName(part)} onClose={() => !busy && onClose()}>
      <PartDetails part={part} />
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <div className="actions actions-end">
        <button className="button button-quiet" onClick={onClose} disabled={busy}>
          Cerrar
        </button>
        {projectId === undefined ? (
          <SaveWish partId={part.id} />
        ) : (
          <button className="button" onClick={add} disabled={busy}>
            Añadir al proyecto
          </button>
        )}
      </div>
    </Dialog>
  );
}
