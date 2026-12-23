import { Link } from 'react-router';
import './power.css';

/** Entrada a la potencia desde la ficha del coche. */
export function PowerCard({ carId }: { carId: number }) {
  return (
    <Link className="card card-body power-card" to={`/coches/${carId}/potencia`}>
      <h2>Potencia por euro</h2>
      <p className="soft">Apunta los CV antes y después de cada mejora y mira cuánto te ha costado cada uno.</p>
    </Link>
  );
}
