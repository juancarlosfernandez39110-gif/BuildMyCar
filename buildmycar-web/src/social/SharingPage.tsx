import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import type { OwnProfileStatus, Project, Sharing } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, TextArea, textOrNull } from '../ui/Form';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { ProfileForm } from './ProfileForm';

async function load(id: number) {
  const [project, sharing, own] = await Promise.all([
    api.get<Project>(`/projects/${id}`),
    api.get<Sharing>(`/projects/${id}/sharing`),
    api.get<OwnProfileStatus>('/profile'),
  ]);
  return { project, sharing, profile: own.profile };
}

/** Compartir un proyecto, cambiar lo que se enseña o dejar de compartirlo. */
export function SharingPage() {
  const id = useRouteId();
  const navigate = useNavigate();
  const loaded = useLoad(`sharing ${id}`, () => load(id));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { project, sharing, profile } = loaded.data;
  const removed = sharing.removed || profile?.removed;

  return (
    <Page
      title={sharing.shared ? 'Proyecto compartido' : 'Compartir proyecto'}
      back={{ to: `/proyectos/${id}`, label: project.name }}
      actions={
        sharing.shared &&
        !removed && (
          <DeleteButton
            title="¿Dejar de compartir este proyecto?"
            message="Los demás dejarán de verlo. El proyecto no se borra y puedes volver a compartirlo."
            label="Dejar de compartir"
            onDelete={async () => {
              await api.delete(`/projects/${id}/sharing`);
              navigate(`/proyectos/${id}`, { replace: true });
            }}
          />
        )
      }
      narrow
    >
      {removed ? (
        <div className="notice">
          <p>
            {sharing.removed
              ? 'Este proyecto se ha retirado por incumplir las normas y los demás no pueden verlo. Sigue en tu garaje.'
              : 'Tu perfil se ha retirado por incumplir las normas, así que no puedes compartir proyectos.'}
          </p>
        </div>
      ) : !profile ? (
        <>
          <p className="empty">
            Para compartir necesitas un perfil público. Los demás verán tu nombre de usuario, nunca tu correo.
          </p>
          <ProfileForm profile={null} onSaved={loaded.reload} />
        </>
      ) : (
        <SharingForm id={id} sharing={sharing} />
      )}
    </Page>
  );
}

function SharingForm({ id, sharing }: { id: number; sharing: Sharing }) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [description, setDescription] = useState(sharing.description ?? '');
  const [showCosts, setShowCosts] = useState(sharing.showCosts);

  const save = () =>
    form.run(async () => {
      await api.put<Sharing>(`/projects/${id}/sharing`, { description: textOrNull(description), showCosts });
      navigate(`/builds/${id}`, { replace: true });
    });

  return (
    <>
      <div className="notice">
        <p>
          <strong>Se verá:</strong> el coche (marca, modelo, año y motor), el nombre del proyecto, sus modificaciones y
          todas sus fotos, también las que añadas después.
        </p>
        <p>
          <strong>No se verá:</strong> la matrícula escrita en la ficha, las notas, tu correo ni las piezas
          descartadas.
        </p>
        <p>Revisa las fotos: si en alguna se lee la matrícula, los demás también la leerán.</p>
      </div>
      <Form form={form} onSubmit={save} submitLabel={sharing.shared ? 'Guardar' : 'Compartir'}>
        <TextArea
          label="Descripción (opcional)"
          name="description"
          maxLength={1000}
          errors={form.fieldErrors}
          value={description}
          onChange={setDescription}
        />
        <label className="check">
          <input type="checkbox" checked={showCosts} onChange={(event) => setShowCosts(event.target.checked)} />
          Enseñar también los costes
        </label>
      </Form>
    </>
  );
}
