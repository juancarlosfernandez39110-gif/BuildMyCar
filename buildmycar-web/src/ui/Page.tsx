import { useEffect, type ReactNode } from 'react';
import { Link } from 'react-router';
import type { Loaded } from './useLoad';

interface PageProps {
  title: string;
  back?: { to: string; label: string };
  actions?: ReactNode;
  narrow?: boolean;
  children: ReactNode;
}

export function Page({ title, back, actions, narrow, children }: PageProps) {
  useEffect(() => {
    document.title = title === 'BuildMyCar' ? title : `${title} · BuildMyCar`;
  }, [title]);

  return (
    <main className={narrow ? 'page page-narrow' : 'page'}>
      <div className="page-head">
        <div>
          {back && (
            <Link className="back" to={back.to}>
              <span aria-hidden="true">←</span> {back.label}
            </Link>
          )}
          <h1>{title}</h1>
        </div>
        {actions && <div className="actions">{actions}</div>}
      </div>
      {children}
    </main>
  );
}

/** Lo que se ve mientras no hay datos: el aviso de carga o el error con su botón para reintentar. */
export function Pending({ of }: { of: Loaded<unknown> }) {
  return (
    <main className="page">
      <LoadState of={of} />
    </main>
  );
}

export function LoadState({ of }: { of: Loaded<unknown> }) {
  if (of.error) {
    return (
      <div className="notice" role="alert">
        <p>{of.error}</p>
        <div className="actions">
          <button className="button button-quiet" onClick={of.reload}>
            Reintentar
          </button>
          <Link className="button button-quiet" to="/">
            Ir a mi garaje
          </Link>
        </div>
      </div>
    );
  }
  return (
    <p className="soft" role="status">
      Cargando…
    </p>
  );
}
