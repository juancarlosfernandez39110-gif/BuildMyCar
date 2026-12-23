import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import type { CarBrand } from '../api/types';
import { CarViewer } from './CarViewer';
import './embedded.css';

declare global {
  interface Window {
    openCar(car: { id: number; brand: string; model: string }, brands: CarBrand[]): void;
  }
}

const root = createRoot(document.getElementById('root')!);

/** La app Android abre esta página y llama a esta función con el coche (Car3dActivity). */
window.openCar = (car, brands) =>
  root.render(
    <StrictMode>
      <CarViewer car={car} brands={brands} />
    </StrictMode>,
  );
