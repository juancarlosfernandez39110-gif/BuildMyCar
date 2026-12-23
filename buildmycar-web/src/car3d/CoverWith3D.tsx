import { type ReactNode, useState } from 'react';
import { api } from '../api/client';
import type { Car, CarBrand } from '../api/types';
import { useLoad } from '../ui/useLoad';
import { CarViewer } from './CarViewer';

/** Portada de un coche que alterna entre su foto y el coche en 3D. Sin foto, empieza por el 3D. */
export function CoverWith3D({ car, children }: { car: Car; children: ReactNode }) {
  const [in3D, setIn3D] = useState(car.coverPhotoId === null);
  return (
    <div className="cover-switch">
      {in3D ? <LoadedViewer car={car} /> : children}
      <div className="cover-switch-buttons" role="group" aria-label="Ver">
        <button type="button" aria-pressed={!in3D} onClick={() => setIn3D(false)}>
          Foto
        </button>
        <button type="button" aria-pressed={in3D} onClick={() => setIn3D(true)}>
          3D
        </button>
      </div>
    </div>
  );
}

function LoadedViewer({ car }: { car: Car }) {
  const brands = useLoad('car-models', () => api.get<CarBrand[]>('/car-models'));
  if (brands.loading) {
    return <div className="car3d-stage cover" />;
  }
  // Si la lista falla, el coche se ve igual, con la carrocería por defecto.
  return <CarViewer car={car} brands={brands.data ?? []} scrolls />;
}
