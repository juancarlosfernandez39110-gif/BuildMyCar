import { StrictMode, useState } from 'react';
import { createRoot } from 'react-dom/client';
import type { CarBrand } from '../api/types';
import { CarViewer } from './CarViewer';
import './embedded.css';
import type { CarModification } from './kit/kit';
import { lookOf } from './look';

interface EmbeddedCar {
  brand: string;
  model: string;
  color?: string;
  body?: string;
}

declare global {
  interface Window {
    openCar(car: EmbeddedCar, brands: CarBrand[], modifications?: CarModification[]): void;
    /** Lo pone la app para guardar el aspecto en la cuenta. */
    app?: { saveLook(color: string, body: string | null): void };
  }
}

interface EmbeddedViewerProps {
  car: EmbeddedCar;
  brands: CarBrand[];
  modifications?: CarModification[];
}

function EmbeddedViewer({ car, brands, modifications }: EmbeddedViewerProps) {
  const [look, setLook] = useState(() => lookOf(car));
  return (
    <CarViewer
      car={car}
      brands={brands}
      modifications={modifications}
      look={look}
      onLookChange={(next) => {
        setLook(next);
        window.app?.saveLook(next.color, next.body);
      }}
    />
  );
}

const root = createRoot(document.getElementById('root')!);

/** La app Android abre esta página y llama a esta función con el coche (Car3dActivity). */
window.openCar = (car, brands, modifications) =>
  root.render(
    <StrictMode>
      <EmbeddedViewer car={car} brands={brands} modifications={modifications} />
    </StrictMode>,
  );
