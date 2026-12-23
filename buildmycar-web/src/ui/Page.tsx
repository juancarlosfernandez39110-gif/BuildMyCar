import { useEffect, type ReactNode } from 'react';
import { Link } from 'react-router';
import type { Loaded } from './useLoad';

interface PageProps {
  title: string;
  /** Una línea de datos bajo el título. */
  subtitle?: string;
  /** Imagen a todo el ancho, con el título encima. */
  cover?: ReactNode;
  back?: { to: string; label: string };
  actions?: ReactNode;
  narrow?: boolean;
  children: ReactNode;
}

export function Page({ title, subtitle, cover, back, actions, narrow, children }: PageProps) {
  useEffect(() => {
    document.title = title === 'BuildMyCar' ? title : `${title} · BuildMyCar`;
  }, [title]);

  const head = (
    <div className="page-head">
      <div>
        {back && (
          <Link className="back" to={back.to}>
            <span aria-hidden="true">←</span> {back.label}
          </Link>
        )}
        <h1>{title}</h1>
        {subtitle && <p className="subtitle">{subtitle}</p>}
      </div>
      {actions && <div className="actions">{actions}</div>}
    </div>
  );

  return (
    <main className={narrow ? 'page page-narrow' : 'page'}>
      {cover ? (
        <div className="hero">
          {cover}
          {head}
        </div>
      ) : (
        head
      )}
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
