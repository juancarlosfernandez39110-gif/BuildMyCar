import { useEffect, useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import { api, ApiError } from '../api/client';
import { STAGES, type Photo, type Stage } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Form, TextField } from '../ui/Form';
import { today } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { PhotoImage } from './PhotoImage';
import { photoDate } from './photoDate';
import { photosOf, type PhotoOwner } from './photosOf';
import { preparePhoto } from './preparePhoto';

/** Alta de una foto en un coche o proyecto o, sin «of», edición de una ya subida. */
export function PhotoFormPage({ of }: { of?: PhotoOwner }) {
  const id = useRouteId();
  return of ? <AddPhoto of={of} id={id} /> : <EditPhoto id={id} />;
}

function AddPhoto({ of, id }: { of: PhotoOwner; id: number }) {
  const owner = photosOf(of, id);
  const navigate = useNavigate();
  const form = useSubmit();
  const [file, setFile] = useState<File>();
  const [preview, setPreview] = useState<string>();
  const [stage, setStage] = useState<Stage>('DURING');
  const [takenOn, setTakenOn] = useState(today);
  const dateTouched = useRef(false);

  useEffect(() => {
    if (!file) {
      return;
    }
    const url = URL.createObjectURL(file);
    setPreview(url);
    return () => {
      URL.revokeObjectURL(url);
      setPreview(undefined);
    };
  }, [file]);

  async function choose(chosen: File) {
    setFile(chosen);
    form.reject({});
    const date = await photoDate(chosen);
    // Solo es una propuesta: no pisa la fecha que haya puesto el usuario.
    if (!dateTouched.current) {
      setTakenOn(date && date <= today() ? date : today());
    }
  }

  const save = () =>
    form.run(async () => {
      if (!file) {
        throw new ApiError('Elige una foto');
      }
      const data = new FormData();
      data.set('stage', stage);
      data.set('takenOn', takenOn);
      data.set('file', await preparePhoto(file), 'foto.jpg');
      await api.post(owner.api, data);
      navigate(owner.path, { replace: true });
    });

  return (
    <Page title="Añadir foto" back={{ to: owner.path, label: 'Volver a las fotos' }} narrow>
      <Form form={form} onSubmit={save}>
        <label className={preview ? 'picker picker-full' : 'picker'}>
          {preview && <img src={preview} alt="Foto elegida" />}
          <span className="button button-quiet">{file ? 'Elegir otra foto' : 'Elegir foto'}</span>
          <input
            type="file"
            accept="image/*"
            onChange={(event) => {
              const chosen = event.target.files?.[0];
              if (chosen) {
                choose(chosen);
              }
            }}
          />
        </label>
        <PhotoFields
          errors={form.fieldErrors}
          stage={stage}
          onStage={setStage}
          takenOn={takenOn}
          onTakenOn={(day) => {
            dateTouched.current = true;
            setTakenOn(day);
          }}
        />
      </Form>
    </Page>
  );
}

function EditPhoto({ id }: { id: number }) {
  const photo = useLoad(`photo ${id}`, () => api.get<Photo>(`/photos/${id}`));
  return photo.data ? <EditPhotoForm photo={photo.data} /> : <Pending of={photo} />;
}

function EditPhotoForm({ photo }: { photo: Photo }) {
  const [search] = useSearchParams();
  const navigate = useNavigate();
  const form = useSubmit();
  const [stage, setStage] = useState(photo.stage);
  const [takenOn, setTakenOn] = useState(photo.takenOn);

  // Una foto de un proyecto se ve también desde su coche: se vuelve a la lista desde la que se abrió.
  const list =
    photo.projectId !== null && search.get('desde') !== 'car'
      ? photosOf('project', photo.projectId).path
      : photosOf('car', photo.carId).path;
  const leave = () => navigate(list, { replace: true });

  return (
    <Page
      title="Editar foto"
      back={{ to: list, label: 'Volver a las fotos' }}
      actions={
        <DeleteButton
          title="¿Borrar esta foto?"
          message="No se puede recuperar."
          onDelete={async () => {
            await api.delete(`/photos/${photo.id}`);
            leave();
          }}
        />
      }
      narrow
    >
      <div className="photo-full" style={{ aspectRatio: photo.width / photo.height }}>
        <PhotoImage id={photo.id} alt="Foto" full />
      </div>
      <Form
        form={form}
        onSubmit={() =>
          form.run(async () => {
            await api.put(`/photos/${photo.id}`, { stage, takenOn: takenOn || null });
            leave();
          })
        }
      >
        <PhotoFields
          errors={form.fieldErrors}
          stage={stage}
          onStage={setStage}
          takenOn={takenOn}
          onTakenOn={setTakenOn}
        />
      </Form>
    </Page>
  );
}

interface PhotoFieldsProps {
  errors: Record<string, string>;
  stage: Stage;
  onStage: (stage: Stage) => void;
  takenOn: string;
  onTakenOn: (day: string) => void;
}

function PhotoFields({ errors, stage, onStage, takenOn, onTakenOn }: PhotoFieldsProps) {
  return (
    <>
      <fieldset className="stages">
        <legend>¿Qué momento muestra?</legend>
        <div>
          {(Object.keys(STAGES) as Stage[]).map((option) => (
            <label key={option}>
              <input type="radio" name="stage" checked={stage === option} onChange={() => onStage(option)} />
              <span>{STAGES[option]}</span>
            </label>
          ))}
        </div>
      </fieldset>
      <TextField
        label="Fecha de la foto"
        name="takenOn"
        type="date"
        max={today()}
        errors={errors}
        value={takenOn}
        onChange={onTakenOn}
      />
    </>
  );
}
