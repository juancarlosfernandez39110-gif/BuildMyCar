import type { ReactNode } from 'react';
import { Link } from 'react-router';
import type { Budget, BudgetTotals } from '../api/types';
import { formatCost, formatPercent } from '../ui/format';

/** Resumen para la ficha de un coche o proyecto. No aparece hasta que hay alguna modificación. */
export function BudgetSummary({ budget, to }: { budget: Budget; to: string }) {
  if (budget.categories.length === 0) {
    return null;
  }
  return (
    <BudgetCard title="Presupuesto" totals={budget.total}>
      <Link className="link" to={to}>
        Ver por categorías
      </Link>
    </BudgetCard>
  );
}

interface BudgetCardProps {
  title: string;
  icon?: ReactNode;
  totals: BudgetTotals;
  children?: ReactNode;
}

export function BudgetCard({ title, icon, totals, children }: BudgetCardProps) {
  const { usedPercent } = totals;
  return (
    <section className="card card-body budget">
      <h2>
        {icon}
        {title}
      </h2>
      <dl>
        <Amount label="Total previsto" value={totals.plannedTotal} />
        <Amount label="Total gastado" value={totals.spentTotal} />
      </dl>
      {usedPercent === null ? (
        <p className="soft">Sin coste previsto</p>
      ) : (
        <>
          {/* La barra se queda llena al pasar del 100 %; el texto dice cuánto. */}
          <div className={usedPercent > 100 ? 'bar bar-over' : 'bar'} aria-hidden="true">
            <div style={{ width: `${Math.min(usedPercent, 100)}%` }} />
          </div>
          <p className="used">{formatPercent(usedPercent)} usado</p>
        </>
      )}
      <dl>
        <Amount label="Margen del presupuesto" value={totals.margin} />
        <Amount label="Falta por comprar" value={totals.remainingToBuy} />
      </dl>
      {children}
    </section>
  );
}

function Amount({ label, value }: { label: string; value: number }) {
  return (
    <div>
      <dt>{label}</dt>
      <dd className={value < 0 ? 'negative' : undefined}>{formatCost(value)}</dd>
    </div>
  );
}
