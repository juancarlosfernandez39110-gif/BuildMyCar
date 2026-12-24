import type { CarModification, FitStage, fitted } from './kit';
import './kit.css';

const STAGES: Record<FitStage, string> = {
  STOCK: 'De serie',
  INSTALLED: 'Instalado',
  PLANNED: 'Con lo previsto',
};

interface KitControlsProps {
  modifications: CarModification[];
  stage: FitStage;
  onStageChange: (stage: FitStage) => void;
  shown: ReturnType<typeof fitted>;
}

/** Elige qué modificaciones lleva puestas el coche y dice cuáles se ven. */
export function KitControls({ modifications, stage, onStageChange, shown }: KitControlsProps) {
  if (modifications.every(({ status }) => status === 'DISCARDED')) {
    return <p>Añade llantas, un alerón o unos muelles a un proyecto y los verás puestos en el coche.</p>;
  }
  const { visible, hidden } = shown;
  return (
    <div className="car3d-kit">
      <div className="car3d-stages" role="group" aria-label="Modificaciones que se ven">
        {Object.entries(STAGES).map(([value, name]) => (
          <button key={value} type="button" aria-pressed={stage === value} onClick={() => onStageChange(value as FitStage)}>
            {name}
          </button>
        ))}
      </div>
      <div role="status">
        {visible.length > 0 && <p>Puesto: {names(visible)}.</p>}
        {hidden.length > 0 && <p>No se ve en el 3D: {names(hidden)}.</p>}
        {stage === 'INSTALLED' && visible.length + hidden.length === 0 && <p>Todavía no hay nada instalado.</p>}
      </div>
    </div>
  );
}

const names = (modifications: CarModification[]) => modifications.map(({ name }) => name).join(' · ');
