import type { ReactNode } from 'react';
import { api } from '../api/client';
import type { AiStatus } from '../api/types';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';

interface AiPageProps {
  title: string;
  projectId: number;
  children: ReactNode;
}

/** Pantalla con ayuda de IA: si el servidor no la tiene activada, lo dice en vez de enseñar el contenido. */
export function AiPage({ title, projectId, children }: AiPageProps) {
  const status = useLoad('ai', () => api.get<AiStatus>('/ai'));
  return (
    <Page title={title} back={{ to: `/proyectos/${projectId}`, label: 'Volver al proyecto' }} narrow>
      {!status.data ? (
        <LoadState of={status} />
      ) : status.data.available ? (
        children
      ) : (
        <p className="notice">Las ayudas de IA todavía no están disponibles. El resto funciona con normalidad.</p>
      )}
    </Page>
  );
}

export function AiWarning() {
  return <p className="soft">Lo ha escrito una IA y puede equivocarse.</p>;
}
