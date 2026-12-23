import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router';
import { api } from '../api/client';
import type { BuildSearch } from '../api/types';
import { TextField } from '../ui/Form';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { BuildList } from './BuildList';

const SEARCH_DELAY_MS = 300;

/** Builds que han compartido los usuarios. */
export function ExplorePage() {
  // La búsqueda va en la dirección: al volver atrás o recargar, sigue ahí.
  const [params, setParams] = useSearchParams();
  const search = params.get('search') ?? '';
  const [text, setText] = useState(search);
  const query = search && `?${new URLSearchParams({ search })}`;
  const result = useLoad(query, () => api.get<BuildSearch>(`/builds${query}`));

  // Espera un poco mientras se escribe, para no buscar con cada letra.
  const typed = text.trim();
  useEffect(() => {
    if (typed === search) {
      return;
    }
    const timer = setTimeout(() => setParams(typed ? { search: typed } : {}, { replace: true }), SEARCH_DELAY_MS);
    return () => clearTimeout(timer);
  });

  return (
    <Page title="Explorar">
      <div className="filters">
        <TextField
          label="Buscar por coche, proyecto o usuario"
          name="search"
          type="search"
          maxLength={100}
          errors={{}}
          value={text}
          onChange={setText}
        />
      </div>
      {!result.data ? (
        <LoadState of={result} />
      ) : result.data.builds.length === 0 ? (
        <p className="empty">
          {search
            ? 'Ningún build coincide con tu búsqueda.'
            : 'Todavía no hay builds compartidos. Abre uno de tus proyectos y pulsa «Compartir» para ser el primero.'}
        </p>
      ) : (
        <>
          <BuildList builds={result.data.builds} />
          {result.data.hasMore && (
            <p className="empty">Hay más builds. Escribe algo más en el buscador para encontrarlos.</p>
          )}
        </>
      )}
    </Page>
  );
}
