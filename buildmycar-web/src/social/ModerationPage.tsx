import { Link } from 'react-router';
import { api } from '../api/client';
import { REPORT_REASONS, type ReportedItem } from '../api/types';
import { formatDate } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useSubmit } from '../ui/useSubmit';

/** Denuncias recibidas. La API solo se las entrega a un moderador. */
export function ModerationPage() {
  const loaded = useLoad('reports', () => api.get<ReportedItem[]>('/moderation/reports'));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  return (
    <Page title="Denuncias" back={{ to: '/perfil', label: 'Mi perfil' }}>
      {loaded.data.length === 0 ? (
        <p className="empty">No hay denuncias.</p>
      ) : (
        <ul className="list">
          {loaded.data.map((item) => (
            <li key={item.buildId ?? item.username}>
              <Reported item={item} onDecided={loaded.reload} />
            </li>
          ))}
        </ul>
      )}
    </Page>
  );
}

function Reported({ item, onDecided }: { item: ReportedItem; onDecided: () => void }) {
  const { busy, error, run } = useSubmit();
  const isBuild = item.buildId !== null;
  const target = isBuild ? `builds/${item.buildId}` : `profiles/${encodeURIComponent(item.username)}`;

  const decide = (decision: 'REMOVE' | 'KEEP') =>
    run(async () => {
      await api.put(`/moderation/${target}`, { decision });
      onDecided();
    });

  return (
    <article className="card card-body reported">
      <div>
        <h2>
          <Link to={isBuild ? `/builds/${item.buildId}` : `/perfiles/${item.username}`}>
            {isBuild ? item.buildName : `@${item.username}`}
          </Link>
        </h2>
        <p className="soft">
          {isBuild ? `Build de @${item.username}` : 'Perfil'}
          {item.removed && ' · Retirado'}
        </p>
      </div>
      {item.text && <p className="text">{item.text}</p>}
      <ul className="stack">
        {item.reports.map((report, index) => (
          <li key={index}>
            <p>{REPORT_REASONS[report.reason]}</p>
            {report.details && <p className="text soft">{report.details}</p>}
            <p className="soft">{formatDate(report.createdAt.slice(0, 10))}</p>
          </li>
        ))}
      </ul>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <div className="actions">
        {!item.removed && (
          <button className="button button-danger" type="button" disabled={busy} onClick={() => decide('REMOVE')}>
            Retirar
          </button>
        )}
        <button className="button button-quiet" type="button" disabled={busy} onClick={() => decide('KEEP')}>
          {item.removed ? 'Volver a mostrar' : 'Dejar visible y descartar'}
        </button>
      </div>
    </article>
  );
}
