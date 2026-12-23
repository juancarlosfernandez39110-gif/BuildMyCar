import { Link, useParams } from 'react-router';
import { api } from '../api/client';
import type { Profile } from '../api/types';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { BuildList } from './BuildList';
import { ReportButton } from './ReportButton';

/** Perfil público de un usuario con los builds que comparte. */
export function ProfilePage() {
  const { username = '' } = useParams();
  const path = `/profiles/${encodeURIComponent(username)}`;
  const loaded = useLoad(path, () => api.get<Profile>(path));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const profile = loaded.data;

  return (
    <Page
      title={`@${profile.username}`}
      back={{ to: '/explorar', label: 'Explorar' }}
      actions={
        profile.own ? (
          <Link className="button button-quiet" to="/perfil">
            Editar mi perfil
          </Link>
        ) : (
          <ReportButton path={path} />
        )
      }
    >
      {profile.bio && <p className="text">{profile.bio}</p>}
      <div className="build-photos">
        <h2>Builds</h2>
        {profile.builds.length === 0 ? (
          <p className="empty">No comparte ningún build.</p>
        ) : (
          <BuildList builds={profile.builds} hideOwner />
        )}
      </div>
    </Page>
  );
}
