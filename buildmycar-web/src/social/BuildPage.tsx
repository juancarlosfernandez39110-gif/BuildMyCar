import { Link } from 'react-router';
import { api } from '../api/client';
import { CATEGORIES, STATUSES, type Build, type BuildModification } from '../api/types';
import { BudgetCard } from '../budget/BudgetCard';
import { PhotoImage } from '../photo/PhotoImage';
import { Comparison, Timeline } from '../photo/Timeline';
import { costs } from '../project/ProjectPage';
import { CategoryIcon } from '../ui/CategoryIcon';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { ReportButton } from './ReportButton';

/** Un build compartido, tal como lo ven los demás. */
export function BuildPage() {
  const id = useRouteId();
  const loaded = useLoad(`build ${id}`, () => api.get<Build>(`/builds/${id}`));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const build = loaded.data;

  return (
    <Page
      title={build.name}
      subtitle={`${build.brand} ${build.model} · ${build.year} · ${build.engine}`}
      cover={
        build.coverPhotoId !== null && (
          <div className="cover">
            <PhotoImage id={build.coverPhotoId} alt={`Foto de ${build.name}`} full buildId={id} />
          </div>
        )
      }
      back={{ to: '/explorar', label: 'Explorar' }}
      actions={
        build.own ? (
          <Link className="button button-quiet" to={`/proyectos/${id}/compartir`}>
            Cambiar lo que compartes
          </Link>
        ) : (
          <ReportButton path={`/builds/${id}`} />
        )
      }
    >
      <div className="build-facts">
        <p>
          <Link className="link" to={`/perfiles/${build.username}`}>
            @{build.username}
          </Link>
        </p>
        {build.description && <p className="text">{build.description}</p>}
      </div>
      <div className={build.budget ? 'columns' : 'build-photos'}>
        <section>
          <div className="section-head">
            <h2>Modificaciones</h2>
          </div>
          {build.modifications.length === 0 ? (
            <p className="empty">Este build todavía no tiene modificaciones.</p>
          ) : (
            <ul className="list">
              {build.modifications.map((modification, index) => (
                <li className="card card-body modification" key={index}>
                  <ModificationFacts modification={modification} />
                </li>
              ))}
            </ul>
          )}
        </section>
        {build.budget && build.modifications.length > 0 && (
          <aside>
            <BudgetCard title="Presupuesto" totals={build.budget} />
          </aside>
        )}
      </div>
      {build.photos.length > 0 && (
        <section className="build-photos">
          <Comparison photos={build.photos} buildId={id} />
          <h2>Progreso</h2>
          <Timeline photos={build.photos} buildId={id} />
        </section>
      )}
    </Page>
  );
}

function ModificationFacts({ modification }: { modification: BuildModification }) {
  const { quantity, plannedCost, plannedTotal, actualCost, actualTotal } = modification;
  const showsCosts = plannedCost !== null && plannedTotal !== null;
  return (
    <>
      <CategoryIcon category={modification.category} />
      <div>
        <h3>{modification.name}</h3>
        <p className={`soft status status-${modification.status}`}>
          {STATUSES[modification.status]} · {CATEGORIES[modification.category]}
          {!showsCosts && quantity > 1 && ` · ${quantity} unidades`}
        </p>
      </div>
      {showsCosts && (
        <div className="costs">
          <p>Previsto: {costs(quantity, plannedCost, plannedTotal)}</p>
          {actualCost !== null && actualTotal !== null && <p>Real: {costs(quantity, actualCost, actualTotal)}</p>}
        </div>
      )}
    </>
  );
}
