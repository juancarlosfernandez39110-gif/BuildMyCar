import { useEffect, useRef, useState } from 'react';
import type { CarBrand } from '../api/types';
import type { BodyType } from './bodies';
import { bodyOf } from './bodyOf';
import './car3d.css';
import { type CarColor, COLORS, type Look } from './look';
import type { CarView } from './scene';

const BODY_NAMES: Record<BodyType, string> = {
  HATCHBACK: 'Compacto',
  SEDAN: 'Berlina',
  ESTATE: 'Familiar',
  SUV: 'SUV',
  COUPE: 'Coupé',
  CONVERTIBLE: 'Descapotable',
  MPV: 'Monovolumen',
  VAN: 'Furgoneta',
  PICKUP: 'Pick-up',
};

interface CarViewerProps {
  car: { brand: string; model: string };
  brands: CarBrand[];
  look: Look;
  onLookChange: (look: Look) => void;
  /** Fallo al guardar el aspecto. */
  error?: string;
  /** Deja que un gesto vertical desplace la página en vez de inclinar el coche. */
  scrolls?: boolean;
}

/** Coche en 3D que se gira con el ratón, el dedo o las flechas, con su color y su carrocería. */
export function CarViewer({ car, brands, look, onLookChange, error, scrolls }: CarViewerProps) {
  const canvas = useRef<HTMLCanvasElement>(null);
  const view = useRef<CarView>(undefined);
  const [state, setState] = useState<'loading' | 'ready' | 'failed'>('loading');
  const body = look.body ?? bodyOf(car, brands);
  const { paint } = COLORS[look.color];
  const currentPaint = useRef(paint);
  currentPaint.current = paint;

  useEffect(() => {
    let current = true;
    setState('loading');
    // Three.js pesa bastante: solo se descarga al ver un coche en 3D.
    import('./scene')
      .then(({ showCar }) => {
        if (!current || !canvas.current) return;
        view.current = showCar(canvas.current, body, {
          color: currentPaint.current,
          scrolls,
          still: window.matchMedia?.('(prefers-reduced-motion: reduce)').matches,
        });
        setState('ready');
      })
      .catch(() => current && setState('failed'));
    return () => {
      current = false;
      view.current?.dispose();
      view.current = undefined;
    };
  }, [body, scrolls]);

  useEffect(() => view.current?.setPaint(paint), [paint]);

  return (
    <div className="car3d">
      <div className={scrolls ? 'car3d-stage cover' : 'car3d-stage'}>
        <canvas
          key={body}
          ref={canvas}
          tabIndex={0}
          role="img"
          aria-label={`${car.brand} ${car.model} en 3D. Gíralo arrastrando o con las flechas izquierda y derecha.`}
          onKeyDown={(event) => {
            const turn = { ArrowLeft: -0.2, ArrowRight: 0.2 }[event.key];
            if (turn) view.current?.turn(turn);
          }}
        />
        {state !== 'ready' && (
          <p className="car3d-message" role="status">
            {state === 'loading' ? 'Preparando el coche…' : 'Este dispositivo no puede mostrar el coche en 3D.'}
          </p>
        )}
      </div>
      <div className="car3d-controls">
        <div className="car3d-colors" role="group" aria-label="Color">
          {Object.entries(COLORS).map(([color, { name, paint }]) => (
            <button
              key={color}
              type="button"
              aria-label={name}
              title={name}
              aria-pressed={look.color === color}
              style={{ background: paint }}
              onClick={() => onLookChange({ ...look, color: color as CarColor })}
            />
          ))}
        </div>
        <label>
          Carrocería
          <select value={body} onChange={(event) => onLookChange({ ...look, body: event.target.value as BodyType })}>
            {Object.entries(BODY_NAMES).map(([value, name]) => (
              <option key={value} value={value}>
                {name}
              </option>
            ))}
          </select>
        </label>
        {error && (
          <p className="error" role="alert">
            No se ha guardado el cambio. {error}
          </p>
        )}
        <p>Es un modelo orientativo según la carrocería, no una copia exacta de tu coche.</p>
      </div>
    </div>
  );
}
