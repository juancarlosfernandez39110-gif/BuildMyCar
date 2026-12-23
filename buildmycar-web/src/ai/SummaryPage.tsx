import { useState } from 'react';
import { api } from '../api/client';
import type { ProjectSummary } from '../api/types';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { AiPage, AiWarning, useRefreshRequests } from './AiPage';

/** El resumen no se pide solo al abrir la pantalla, porque cada petición cuesta dinero. */
export function SummaryPage() {
  const projectId = useRouteId();
  return (
    <AiPage title="Resumen con IA" projectId={projectId}>
      <Summary projectId={projectId} />
    </AiPage>
  );
}

function Summary({ projectId }: { projectId: number }) {
  const refreshRequests = useRefreshRequests();
  const { busy, error, run } = useSubmit();
  const [summary, setSummary] = useState<string>();

  const ask = () =>
    run(async () => {
      try {
        setSummary((await api.post<ProjectSummary>(`/projects/${projectId}/ai/summary`, {})).summary);
      } finally {
        refreshRequests();
      }
    });

  return (
    <div className="stack">
      {summary === undefined ? (
        <>
          <p>Un texto corto con lo que llevas hecho, lo que falta y cómo va el dinero.</p>
          <p className="soft">
            Se envían a Anthropic, la empresa de la IA, los datos del coche y del proyecto. No se envían tu correo,
            la matrícula, las notas ni las fotos. Puede tardar un minuto.
          </p>
        </>
      ) : (
        <div className="stack" aria-live="polite">
          <p className="ai-text">{summary}</p>
          <AiWarning />
        </div>
      )}
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <button className="button button-wide" onClick={ask} disabled={busy}>
        {busy ? 'Un momento…' : summary === undefined ? 'Crear resumen' : 'Crear otro resumen'}
      </button>
    </div>
  );
}
