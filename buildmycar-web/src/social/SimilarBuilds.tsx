import { Link } from 'react-router';
import { api } from '../api/client';
import type { BudgetTotals, BuildSummary, Car } from '../api/types';
import { PhotoImage } from '../photo/PhotoImage';
import { formatCost } from '../ui/format';
import { useLoad } from '../ui/useLoad';
import './similarBuilds.css';

/** El presupuesto es null si el dueño no enseña los costes. */
interface SimilarBuild extends BuildSummary {
  modifications: string[];
  budget: BudgetTotals | null;
}

interface Similar {
  builds: SimilarBuild[];
  hasMore: boolean;
}

const SHOWN_PARTS = 3;

/** Qué han hecho otros con el mismo coche. Carga aparte: si falla, la ficha del coche se ve igual. */
export function SimilarBuilds({ car }: { car: Car }) {
  const { data, error, reload } = useLoad(`similar ${car.id}`, () => api.get<Similar>(`/cars/${car.id}/similar-builds`));
  const name = `${car.brand} ${car.model}`;

  return (
    <section className="similar">
      <h2>Otros {name}</h2>
      {error ? (
        <p className="empty">
          No se han podido cargar los builds de otros usuarios.{' '}
          <button className="link" onClick={reload}>
            Volver a cargar
          </button>
        </p>
      ) : !data ? (
        <p className="soft">Cargando…</p>
      ) : data.builds.length === 0 ? (
        <p className="empty">Todavía nadie más ha compartido un build de un {name}.</p>
      ) : (
        <>
          <ul className="similar-list">
            {data.builds.map((build) => (
              <li key={build.id}>
                <Link className="card similar-build" to={`/builds/${build.id}`}>
                  <PhotoImage id={build.coverPhotoId} alt="" buildId={build.id} />
                  <div className="card-body">
                    <h3>{build.name}</h3>
                    <p className="soft">
                      {build.model} · {build.year} · @{build.username}
                    </p>
                    <p>{parts(build.modifications)}</p>
                    <Costs budget={build.budget} />
                  </div>
                </Link>
              </li>
            ))}
          </ul>
          {data.hasMore && (
            <p className="empty">
              Hay más. Búscalos en{' '}
              <Link className="link" to={`/explorar?${new URLSearchParams({ search: name })}`}>
                Explorar
              </Link>
              .
            </p>
          )}
        </>
      )}
    </section>
  );
}

function parts(names: string[]) {
  if (names.length === 0) {
    return 'Todavía sin modificaciones';
  }
  const rest = names.length - SHOWN_PARTS;
  return names.slice(0, SHOWN_PARTS).join(', ') + (rest > 0 ? ` y ${rest} más` : '');
}

function Costs({ budget }: { budget: BudgetTotals | null }) {
  if (!budget) {
    return <p className="soft">No enseña los costes</p>;
  }
  return (
    <p>
      <strong className="accent">{formatCost(budget.spentTotal)}</strong> gastados
      <span className="soft"> de {formatCost(budget.plannedTotal)} previstos</span>
    </p>
  );
}
