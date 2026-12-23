import { Link } from 'react-router';
import { api } from '../api/client';
import { CategoryIcon } from '../ui/CategoryIcon';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { GuideNotice, Sources, Steps } from './GuideNotice';
import { LevelLabel, TopicDetails } from './TopicDetails';
import type { Guide, ProjectHomologation } from './types';

async function load(id: number) {
  const [guide, project] = await Promise.all([
    api.get<Guide>('/homologation'),
    api.get<ProjectHomologation>(`/projects/${id}/homologation`),
  ]);
  return { guide, modifications: project.modifications };
}

/** Qué dice la guía de cada modificación de un proyecto. */
export function ProjectHomologationPage() {
  const id = useRouteId();
  const loaded = useLoad(`project homologation ${id}`, () => load(id));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { guide, modifications } = loaded.data;
  return (
    <Page
      title="ITV y homologación"
      back={{ to: `/proyectos/${id}`, label: 'Volver al proyecto' }}
      actions={
        <Link className="button button-quiet" to="/homologacion">
          Ver la guía completa
        </Link>
      }
    >
      <GuideNotice />
      <section className="guide-section">
        <h2>Tus modificaciones</h2>
        {modifications.length === 0 ? (
          <p className="empty">Este proyecto todavía no tiene modificaciones que revisar.</p>
        ) : (
          <>
            <p className="soft">
              La guía busca cada pieza por su nombre. Si alguna no encaja, cambia el nombre de la modificación. Las
              descartadas no aparecen.
            </p>
            <ul className="list">
              {modifications.map(({ modificationId, name, category, topic }) => (
                <li key={modificationId}>
                  <details className="card topic">
                    <summary>
                      <CategoryIcon category={category} />
                      <h3>{name}</h3>
                      <LevelLabel topic={topic} />
                    </summary>
                    {topic && <p className="soft">Apartado de la guía: {topic.title}</p>}
                    <TopicDetails topic={topic} />
                  </details>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>
      <Steps />
      <Sources guide={guide} />
    </Page>
  );
}
