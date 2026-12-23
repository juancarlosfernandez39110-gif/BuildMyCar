import { Link, useNavigate } from 'react-router';
import { api } from '../api/client';
import type { Budget, Car, Project } from '../api/types';
import { BudgetSummary } from '../budget/BudgetCard';
import { CoverWith3D } from '../car3d/CoverWith3D';
import { MaintenanceSummary } from '../maintenance/MaintenanceSummary';
import { Cover } from '../photo/Cover';
import { PhotoImage } from '../photo/PhotoImage';
import { PowerCard } from '../power/PowerCard';
import { SimilarBuilds } from '../social/SimilarBuilds';
import { DeleteButton } from '../ui/DeleteButton';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { carName } from './GaragePage';

/** Ficha de un coche con sus proyectos. */
export function CarPage() {
  const id = useRouteId();
  const navigate = useNavigate();
  const loaded = useLoad(`car ${id}`, () =>
    Promise.all([
      api.get<Car>(`/cars/${id}`),
      api.get<Project[]>(`/cars/${id}/projects`),
      api.get<Budget>(`/cars/${id}/budget`),
    ]),
  );
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const [car, projects, budget] = loaded.data;

  return (
    <Page
      title={carName(car)}
      subtitle={`${car.year} · ${car.engine}`}
      cover={
        <CoverWith3D key={id} car={car}>
          <Cover
            photoId={car.coverPhotoId}
            name={carName(car)}
            to={car.coverPhotoId === null ? `/coches/${id}/fotos/nueva` : `/coches/${id}/fotos`}
          />
        </CoverWith3D>
      }
      back={{ to: '/', label: 'Mi garaje' }}
      actions={
        <>
          <Link className="button button-quiet" to={`/coches/${id}/editar`}>
            Editar
          </Link>
          <DeleteButton
            title="¿Borrar este coche?"
            message="También se borrarán sus proyectos, modificaciones, mantenimiento y fotos. No se pueden recuperar."
            onDelete={async () => {
              await api.delete(`/cars/${id}`);
              navigate('/', { replace: true });
            }}
          />
        </>
      }
    >
      <div className="columns">
        <section>
          <div className="section-head">
            <h2>Proyectos</h2>
            <Link className="button" to={`/coches/${id}/proyectos/nuevo`}>
              Añadir proyecto
            </Link>
          </div>
          {projects.length === 0 ? (
            <p className="empty">Este coche todavía no tiene proyectos. Crea uno, por ejemplo «Stage 1» o «Estética».</p>
          ) : (
            <ul className="list">
              {projects.map((project) => (
                <li key={project.id}>
                  <Link className="card project-row" to={`/proyectos/${project.id}`}>
                    <PhotoImage id={project.coverPhotoId} alt="" />
                    <h3>{project.name}</h3>
                  </Link>
                </li>
              ))}
            </ul>
          )}
        </section>
        <aside>
          {(car.licensePlate || car.notes) && (
            <div className="car-data">
              {car.licensePlate && <p className="plate">{car.licensePlate}</p>}
              {car.notes && <p className="notes">{car.notes}</p>}
            </div>
          )}
          <BudgetSummary budget={budget} to={`/coches/${id}/presupuesto`} />
          <MaintenanceSummary carId={id} />
          <PowerCard carId={id} />
        </aside>
      </div>
      <SimilarBuilds car={car} />
    </Page>
  );
}
