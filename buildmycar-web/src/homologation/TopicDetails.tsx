import './homologation.css';
import { LEVELS, type Topic } from './types';

const UNKNOWN = 'La guía no reconoce esta pieza. Pregunta en tu ITV antes de montarla.';

export function LevelLabel({ topic }: { topic: Topic | null }) {
  return (
    <p className={`level level-${topic?.level ?? 'UNKNOWN'}`}>{topic ? LEVELS[topic.level] : 'Consulta con tu ITV'}</p>
  );
}

/** Qué dice la guía de un tipo de pieza y qué papeles suele pedir la ITV. */
export function TopicDetails({ topic }: { topic: Topic | null }) {
  if (!topic) {
    return <p>{UNKNOWN}</p>;
  }
  return (
    <div className="topic-details">
      <p>{topic.summary}</p>
      {topic.notes.length > 0 && (
        <ul className="bullets">
          {topic.notes.map((note) => (
            <li key={note}>{note}</li>
          ))}
        </ul>
      )}
      {topic.papers.length > 0 && (
        <>
          <h4>{topic.level === 'REFORM' ? 'Papeles que suele pedir la ITV' : 'Papeles si es reforma'}</h4>
          <ul className="bullets">
            {topic.papers.map((paper) => (
              <li key={paper.id}>
                <strong>{paper.name}.</strong> {paper.help}
              </li>
            ))}
          </ul>
        </>
      )}
      {topic.codes.length > 0 && (
        <p className="soft">
          {topic.codes.length === 1 ? 'Código' : 'Códigos'} en el Manual de Reformas: {topic.codes.join(', ')}
        </p>
      )}
    </div>
  );
}
