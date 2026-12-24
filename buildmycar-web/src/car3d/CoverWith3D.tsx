import { type ReactNode, useRef, useState } from 'react';
import { api } from '../api/client';
import type { Car, CarBrand, Modification } from '../api/types';
import { messageOf, useLoad } from '../ui/useLoad';
import { CarViewer } from './CarViewer';
import { type Look, lookOf } from './look';

/** Portada de un coche que alterna entre su foto y el coche en 3D. Sin foto, empieza por el 3D. */
export function CoverWith3D({ car, children }: { car: Car; children: ReactNode }) {
  const [in3D, setIn3D] = useState(car.coverPhotoId === null);
  const [look, setLook] = useState(() => lookOf(car));
  const [error, setError] = useState<string>();
  const saving = useRef(Promise.resolve());

  /** Se ve al momento y se guarda después, de uno en uno para que quede siempre el último. */
  function change(next: Look) {
    setLook(next);
    setError(undefined);
    saving.current = saving.current
      .then(() => api.put(`/cars/${car.id}/look`, next))
      .then(
        () => undefined,
        (failure: unknown) => setError(messageOf(failure)),
      );
  }

  return (
    <div className="cover-switch">
      {in3D ? <LoadedViewer car={car} look={look} onLookChange={change} error={error} /> : children}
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

interface LoadedViewerProps {
  car: Car;
  look: Look;
  onLookChange: (look: Look) => void;
  error?: string;
}

function LoadedViewer({ car, look, onLookChange, error }: LoadedViewerProps) {
  const brands = useLoad('car-models', () => api.get<CarBrand[]>('/car-models'));
  const modifications = useLoad(`car ${car.id} modifications`, () => api.get<Modification[]>(`/cars/${car.id}/modifications`));
  if (brands.loading || modifications.loading) {
    return <div className="car3d-stage cover" />;
  }
  // Si la lista falla, el coche se ve igual, con la carrocería por defecto; sin las modificaciones, va de serie.
  return (
    <CarViewer
      car={car}
      brands={brands.data ?? []}
      modifications={modifications.data}
      look={look}
      onLookChange={onLookChange}
      error={error}
      scrolls
    />
  );
}
