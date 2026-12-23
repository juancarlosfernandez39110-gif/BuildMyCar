import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { api } from '../api/client';
import type { OwnProfileStatus } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { ProfileForm } from './ProfileForm';

/** Crear, editar o borrar el perfil público propio. */
export function OwnProfilePage() {
  const navigate = useNavigate();
  const [version, setVersion] = useState(0);
  const loaded = useLoad(`own profile ${version}`, () => api.get<OwnProfileStatus>('/profile'));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { profile, moderator } = loaded.data;

  return (
    <Page
      title="Mi perfil"
      actions={
        <>
          {moderator && (
            <Link className="button button-quiet" to="/moderacion">
              Denuncias
            </Link>
          )}
          {profile && !profile.removed && (
            <>
              <Link className="button button-quiet" to={`/perfiles/${profile.username}`}>
                Ver cómo se ve
              </Link>
              <DeleteButton
                title="¿Borrar tu perfil público?"
                message="Dejarás de compartir todos tus proyectos. Tus coches, proyectos y fotos no se borran."
                onDelete={async () => {
                  await api.delete('/profile');
                  setVersion((value) => value + 1);
                }}
              />
            </>
          )}
        </>
      }
      narrow
    >
      {profile?.removed ? (
        <div className="notice">
          <p>
            Tu perfil se ha retirado por incumplir las normas. Nadie puede verlo, ni tampoco los proyectos que
            compartías. Tus datos siguen en tu garaje.
          </p>
        </div>
      ) : (
        <>
          {!profile && (
            <p className="empty">
              Es opcional. Crea un perfil público si quieres compartir tus proyectos con otros usuarios. Mientras no
              compartas ninguno, solo se verán tu nombre de usuario y tu presentación.
            </p>
          )}
          <ProfileForm
            key={profile?.username ?? ''}
            profile={profile}
            onSaved={(saved) => navigate(`/perfiles/${saved.username}`)}
          />
        </>
      )}
    </Page>
  );
}
