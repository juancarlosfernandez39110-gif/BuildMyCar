import { Link } from 'react-router';
import { api } from '../api/client';
import { useLoad } from '../ui/useLoad';
import { LevelLabel } from './TopicDetails';
import type { PartHomologation as Answer } from './types';

/** Aviso breve dentro de la ficha de una pieza. Es una ayuda: si no se puede cargar, no aparece. */
export function PartHomologation({ name }: { name: string }) {
  const { data } = useLoad(`homologation ${name}`, () =>
    api.get<Answer>(`/homologation/part?${new URLSearchParams({ name })}`),
  );
  if (!data) {
    return null;
  }
  return (
    <section className="part-homologation" aria-label="ITV y homologación">
      <h3>ITV y homologación</h3>
      <LevelLabel topic={data.topic} />
      <p>{data.topic ? data.topic.summary : 'La guía no reconoce esta pieza.'}</p>
      {data.topic && data.topic.papers.length > 0 && (
        <p className="soft">
          {data.topic.level === 'REFORM' ? 'Papeles habituales: ' : 'Papeles si es reforma, según el caso: '}
          {data.topic.papers.map((paper) => paper.name.toLowerCase()).join(', ')}.
        </p>
      )}
      <p className="soft">
        Es una orientación: confírmalo en tu ITV antes de comprar.{' '}
        <Link className="link" to="/homologacion">
          Ver la guía
        </Link>
      </p>
    </section>
  );
}
