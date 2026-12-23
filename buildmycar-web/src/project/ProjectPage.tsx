import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { api } from '../api/client';
import { CATEGORIES, STATUSES, type Budget, type Car, type Modification, type Project } from '../api/types';
import { BudgetSummary } from '../budget/BudgetCard';
import { carName } from '../garage/GaragePage';
import { Cover } from '../photo/Cover';
import { CategoryIcon } from '../ui/CategoryIcon';
import { DeleteButton } from '../ui/DeleteButton';
import { Dialog } from '../ui/Dialog';
import { formatCost } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';

async function load(id: number) {
  const [project, modifications, budget] = await Promise.all([
    api.get<Project>(`/projects/${id}`),
    api.get<Modification[]>(`/projects/${id}/modifications`),
    api.get<Budget>(`/projects/${id}/budget`),
  ]);
  return { project, modifications, budget, car: await api.get<Car>(`/cars/${project.carId}`) };
}

/** Un proyecto con sus modificaciones. */
export function ProjectPage() {
  const id = useRouteId();
  const navigate = useNavigate();
  const [adding, setAdding] = useState(false);
  const loaded = useLoad(`project ${id}`, () => load(id));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { project, modifications, budget, car } = loaded.data;

  return (
    <Page
      title={project.name}
      cover={
        <Cover
          photoId={project.coverPhotoId}
          name={project.name}
          to={project.coverPhotoId === null ? `/proyectos/${id}/fotos/nueva` : `/proyectos/${id}/fotos`}
        />
      }
      back={{ to: `/coches/${car.id}`, label: carName(car) }}
      actions={
        <>
          <Link className="button button-quiet" to={`/proyectos/${id}/compartir`}>
            Compartir
          </Link>
          <Link className="button button-quiet" to={`/proyectos/${id}/resumen`}>
            Resumen del proyecto
          </Link>
          <Link className="button button-quiet" to={`/proyectos/${id}/homologacion`}>
            ITV y homologación
          </Link>
          <Link className="button button-quiet" to={`/proyectos/${id}/editar`}>
            Cambiar nombre
          </Link>
          <DeleteButton
            title="¿Borrar este proyecto?"
            message="También se borrarán sus modificaciones, que no se pueden recuperar. Sus fotos se quedan en el coche."
            onDelete={async () => {
              await api.delete(`/projects/${id}`);
              navigate(`/coches/${car.id}`, { replace: true });
            }}
          />
        </>
      }
    >
      <div className="columns">
        <section>
          <div className="section-head">
            <h2>Modificaciones</h2>
            <button className="button" onClick={() => setAdding(true)}>
              Añadir modificación
            </button>
          </div>
          {modifications.length === 0 ? (
            <p className="empty">Este proyecto todavía no tiene modificaciones.</p>
          ) : (
            <ul className="list">
              {modifications.map((modification) => (
                <li key={modification.id}>
                  <ModificationRow modification={modification} />
                </li>
              ))}
            </ul>
          )}
        </section>
        <aside>
          <BudgetSummary budget={budget} to={`/proyectos/${id}/presupuesto`} />
        </aside>
      </div>
      {adding && (
        <Dialog title="Añadir modificación" onClose={() => setAdding(false)}>
          <div className="stack">
            <Link className="button" to={`/proyectos/${id}/piezas`}>
              Elegir del catálogo
            </Link>
            <Link className="button button-quiet" to={`/proyectos/${id}/modificaciones/nueva`}>
              Escribirla a mano
            </Link>
            <Link className="button button-quiet" to={`/proyectos/${id}/ideas`}>
              Pedir ideas a tu preparador
            </Link>
            <button className="link link-center" onClick={() => setAdding(false)}>
              Cancelar
            </button>
          </div>
        </Dialog>
      )}
    </Page>
  );
}

function ModificationRow({ modification }: { modification: Modification }) {
  const { quantity, plannedCost, plannedTotal, actualCost, actualTotal } = modification;
  return (
    <Link className="card card-body modification" to={`/modificaciones/${modification.id}`}>
      <CategoryIcon category={modification.category} />
      <div>
        <h3>{modification.name}</h3>
        <p className={`soft status status-${modification.status}`}>
          {STATUSES[modification.status]} · {CATEGORIES[modification.category]}
        </p>
      </div>
      <div className="costs">
        <p>Previsto: {costs(quantity, plannedCost, plannedTotal)}</p>
        {actualCost !== null && actualTotal !== null && <p>Real: {costs(quantity, actualCost, actualTotal)}</p>}
      </div>
    </Link>
  );
}

/** Con varias unidades muestra también el total, que es lo que suma en el presupuesto. */
export function costs(quantity: number, unitCost: number, total: number) {
  return quantity === 1 ? formatCost(unitCost) : `${quantity} × ${formatCost(unitCost)} = ${formatCost(total)}`;
}
