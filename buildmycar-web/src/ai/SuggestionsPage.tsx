import { useState } from 'react';
import { api } from '../api/client';
import { CATEGORIES, type Suggestion, type Suggestions } from '../api/types';
import { costs } from '../project/ProjectPage';
import { isEstimated, partName } from '../part/CatalogPage';
import { Form, INVALID_COST, TextArea, TextField } from '../ui/Form';
import { formatCost, parseCost } from '../ui/format';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { AiPage, AiWarning, useRefreshRequests } from './AiPage';

/** Propone piezas para un objetivo. No añade ninguna hasta que el usuario lo pide. */
export function SuggestionsPage() {
  const projectId = useRouteId();
  return (
    <AiPage title="Ideas de tu preparador" projectId={projectId}>
      <Ideas projectId={projectId} />
    </AiPage>
  );
}

function Ideas({ projectId }: { projectId: number }) {
  const refreshRequests = useRefreshRequests();
  const form = useSubmit();
  const [goal, setGoal] = useState('');
  const [budget, setBudget] = useState('');
  const [result, setResult] = useState<Suggestions>();

  function ask() {
    const typed = budget.trim();
    const amount = parseCost(typed);
    if (typed && amount === undefined) {
      form.reject({ budget: INVALID_COST });
      return;
    }
    form.run(async () => {
      setResult(undefined);
      try {
        setResult(await api.post<Suggestions>(`/projects/${projectId}/ai/suggestions`, { goal, budget: amount }));
      } finally {
        refreshRequests();
      }
    });
  }

  return (
    <>
      <Form form={form} onSubmit={ask} submitLabel="Pedir ideas">
        <TextArea
          label="¿Qué quieres conseguir?"
          name="goal"
          help="Por ejemplo: que frene mejor y sea más bajo, sin perder comodidad."
          maxLength={500}
          errors={form.fieldErrors}
          value={goal}
          onChange={setGoal}
        />
        <TextField
          label="Presupuesto para piezas nuevas (€, opcional)"
          name="budget"
          inputMode="decimal"
          errors={form.fieldErrors}
          value={budget}
          onChange={setBudget}
        />
        <p className="soft">
          Tu preparador es una IA de la empresa Anthropic, que recibe los datos del coche y del proyecto. No se envían tu
          correo, la matrícula, las notas ni las fotos. Puede tardar un minuto.
        </p>
      </Form>
      {result && <Result result={result} projectId={projectId} />}
    </>
  );
}

function Result({ result, projectId }: { result: Suggestions; projectId: number }) {
  return (
    <section className="ai-result" aria-label="Ideas" aria-live="polite">
      <p className="ai-text">{result.advice}</p>
      {result.suggestions.length === 0 ? (
        <p className="empty">Ninguna pieza del catálogo encaja con lo que buscas.</p>
      ) : (
        <>
          <ul className="list">
            {result.suggestions.map((suggestion) => (
              <li key={suggestion.part.id}>
                <SuggestionCard suggestion={suggestion} projectId={projectId} />
              </li>
            ))}
          </ul>
          <p>
            Total de las ideas: <strong>{formatCost(result.total)}</strong>
          </p>
          {result.overBudget > 0 && (
            <p className="negative">Supera tu presupuesto en {formatCost(result.overBudget)}.</p>
          )}
        </>
      )}
      <AiWarning />
      <p className="soft">Antes de comprar, comprueba el precio y que la pieza sirve para tu coche.</p>
    </section>
  );
}

function SuggestionCard({ suggestion, projectId }: { suggestion: Suggestion; projectId: number }) {
  const { part, quantity, total, reason } = suggestion;
  const { busy, error, run } = useSubmit();
  const [added, setAdded] = useState(false);

  const add = () =>
    run(async () => {
      await api.post(`/projects/${projectId}/parts`, { partId: part.id, quantity });
      setAdded(true);
    });

  return (
    <article className="card card-body stack">
      <div>
        <h3>{partName(part)}</h3>
        <p className="soft">{CATEGORIES[part.category]}</p>
      </div>
      <p>{reason}</p>
      <p>
        {costs(quantity, part.price, total)}
        {isEstimated(part) && ' (estimado)'}
      </p>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <button className="button button-quiet" onClick={add} disabled={busy || added}>
        {added ? 'Añadida al proyecto' : 'Añadir al proyecto'}
      </button>
    </article>
  );
}
