import { api } from '../api/client';
import { CategoryIcon } from '../ui/CategoryIcon';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { GuideNotice, Sources, Steps } from './GuideNotice';
import { LevelLabel, TopicDetails } from './TopicDetails';
import type { Guide } from './types';

/** La guía completa, un apartado por tipo de pieza. */
export function GuidePage() {
  const guide = useLoad('homologation', () => api.get<Guide>('/homologation'));
  if (!guide.data) {
    return <Pending of={guide} />;
  }
  return (
    <Page title="ITV y homologación" back={{ to: '/catalogo', label: 'Catálogo de piezas' }}>
      <GuideNotice />
      <Steps />
      <section className="guide-section">
        <h2>Por tipo de pieza</h2>
        <ul className="list">
          {guide.data.topics.map((topic) => (
            <li key={topic.id}>
              <details className="card topic">
                <summary>
                  <CategoryIcon category={topic.category} />
                  <h3>{topic.title}</h3>
                  <LevelLabel topic={topic} />
                </summary>
                <TopicDetails topic={topic} />
              </details>
            </li>
          ))}
        </ul>
      </section>
      <Sources guide={guide.data} />
    </Page>
  );
}
