import { Link } from 'react-router';
import { api } from '../api/client';
import type { Car } from '../api/types';
import { carName } from '../garage/GaragePage';
import { formatCost, formatDate } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { formatPower, missingReason, SOURCES, type CarPower, type PowerGain, type PowerPerEuro } from './power';
import './power.css';

/** Mejoras de potencia de un coche y lo que ha costado cada CV. */
export function PowerPage() {
  const id = useRouteId();
  const loaded = useLoad(`power ${id}`, () =>
    Promise.all([api.get<Car>(`/cars/${id}`), api.get<CarPower>(`/cars/${id}/power-gains`)]),
  );
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const [car, { total, bestId, gains }] = loaded.data;
  const parts = new Set(
    gains.filter((gain) => gain.result.gain !== null).flatMap((gain) => gain.parts.map((part) => part.id)),
  );

  return (
    <Page
      title="Potencia por euro"
      back={{ to: `/coches/${id}`, label: carName(car) }}
      actions={
        <Link className="button" to={`/coches/${id}/potencia/nueva`}>
          Añadir mejora
        </Link>
      }
    >
      {gains.length === 0 ? (
        <p className="empty">
          Apunta los CV de tu coche antes y después de montar una pieza, por ejemplo con dos pasadas por un banco de
          potencia. Aquí verás cuánto te ha costado cada CV.
        </p>
      ) : (
        <div className="power">
          {total && gains.length > 1 && (
            <section className="card card-body power-gain power-total">
              <h2>En total</h2>
              <Result result={total} parts={parts.size} />
            </section>
          )}
          <ul className="list">
            {gains.map((gain) => (
              <li key={gain.id}>
                <GainCard gain={gain} best={gain.id === bestId} />
              </li>
            ))}
          </ul>
        </div>
      )}
    </Page>
  );
}

function GainCard({ gain, best }: { gain: PowerGain; best: boolean }) {
  return (
    <Link className="card card-body power-gain" to={`/potencia/${gain.id}`}>
      {best && <p className="power-best">Tus CV más baratos</p>}
      <h3>{gain.parts.length === 0 ? 'Sin piezas elegidas' : gain.parts.map((part) => part.name).join(' + ')}</h3>
      <p className="soft">
        {SOURCES[gain.source]} · {formatDate(gain.measuredOn)}
      </p>
      <Result result={gain.result} parts={gain.parts.length} />
    </Link>
  );
}

function Result({ result, parts }: { result: PowerPerEuro; parts: number }) {
  const { powerBefore, powerAfter, gain, cost, costPerHp, hpPer100Euros } = result;
  const missing = missingReason(result, parts);
  return (
    <>
      <p className="power-change">
        {formatPower(powerBefore)} <span aria-label="a">→</span> {powerAfter === null ? '?' : formatPower(powerAfter)}
        {gain !== null && (
          <strong className={gain < 0 ? 'negative' : 'accent'}>
            {gain > 0 && '+'}
            {formatPower(gain)}
          </strong>
        )}
      </p>
      {missing ? (
        <p className="soft">{missing}</p>
      ) : (
        costPerHp !== null &&
        hpPer100Euros !== null &&
        cost !== null && (
          <dl className="power-ratios">
            <div>
              <dt>Por cada 100 €</dt>
              <dd>{formatPower(hpPer100Euros)}</dd>
            </div>
            <div>
              <dt>Cada CV te costó</dt>
              <dd>{formatCost(costPerHp)}</dd>
            </div>
            <div>
              <dt>Gastado en piezas</dt>
              <dd>{formatCost(cost)}</dd>
            </div>
          </dl>
        )
      )}
    </>
  );
}
