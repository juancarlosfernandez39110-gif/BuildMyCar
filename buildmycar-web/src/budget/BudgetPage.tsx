import { api } from '../api/client';
import { CATEGORIES, type Budget } from '../api/types';
import { CategoryIcon } from '../ui/CategoryIcon';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { BudgetCard } from './BudgetCard';

const TEXTS = {
  car: { title: 'Presupuesto del coche', api: '/cars', path: '/coches', back: 'Volver al coche' },
  project: { title: 'Presupuesto del proyecto', api: '/projects', path: '/proyectos', back: 'Volver al proyecto' },
};

/** Total y detalle por categorías del presupuesto de un coche o de un proyecto. */
export function BudgetPage({ of }: { of: 'car' | 'project' }) {
  const id = useRouteId();
  const texts = TEXTS[of];
  const budget = useLoad(`budget ${of} ${id}`, () => api.get<Budget>(`${texts.api}/${id}/budget`));
  if (!budget.data) {
    return <Pending of={budget} />;
  }
  return (
    <Page title={texts.title} back={{ to: `${texts.path}/${id}`, label: texts.back }}>
      <BudgetCard title="Total" totals={budget.data.total} />
      <div className="budgets">
        {budget.data.categories.map(({ category, total }) => (
          <BudgetCard
            key={category}
            title={CATEGORIES[category]}
            icon={<CategoryIcon category={category} />}
            totals={total}
          />
        ))}
      </div>
    </Page>
  );
}
