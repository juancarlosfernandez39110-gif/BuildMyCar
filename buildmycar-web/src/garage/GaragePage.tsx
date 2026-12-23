import { Link } from 'react-router';
import { api } from '../api/client';
import type { Car } from '../api/types';
import { MaintenanceAlerts } from '../maintenance/MaintenanceAlerts';
import { PhotoImage } from '../photo/PhotoImage';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';

export const carName = (car: Car) => `${car.brand} ${car.model}`;

export function GaragePage() {
  const cars = useLoad('cars', () => api.get<Car[]>('/cars'));

  return (
    <Page
      title="Mi garaje"
      actions={
        <Link className="button" to="/coches/nuevo">
          Añadir coche
        </Link>
      }
    >
      {cars.data && cars.data.length > 0 && <MaintenanceAlerts />}
      {!cars.data ? (
        <LoadState of={cars} />
      ) : cars.data.length === 0 ? (
        <p className="empty">Todavía no tienes coches. Añade el primero.</p>
      ) : (
        <ul className="garage">
          {cars.data.map((car) => (
            <li key={car.id}>
              <Link className="card car-card" to={`/coches/${car.id}`}>
                <PhotoImage id={car.coverPhotoId} alt="" />
                <div className="card-body">
                  <h2>{carName(car)}</h2>
                  <p className="soft">
                    {car.year} · {car.engine}
                  </p>
                  {car.licensePlate && <p className="soft">{car.licensePlate}</p>}
                </div>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </Page>
  );
}
