import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router';
import { api, ApiError } from '../api/client';
import { STAGES, type Budget, type Car, type Modification, type Photo, type Project } from '../api/types';
import { PhotoImage } from '../photo/PhotoImage';
import { formatCost, formatDate } from '../ui/format';
import { LoadState, Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import { loadFonts, photoIds, prepare, type Art } from './scene';
import { buildStory, ofStage, photosFor, processShots, type Story, type VideoData } from './story';
import { VideoPlayer } from './VideoPlayer';
import './video.css';

async function load(id: number): Promise<VideoData> {
  const [project, modifications, budget] = await Promise.all([
    api.get<Project>(`/projects/${id}`),
    api.get<Modification[]>(`/projects/${id}/modifications`),
    api.get<Budget>(`/projects/${id}/budget`),
  ]);
  const [car, photos] = await Promise.all([
    api.get<Car>(`/cars/${project.carId}`),
    api.get<Photo[]>(`/cars/${project.carId}/photos`),
  ]);
  return { project, modifications, budget, car, photos: photosFor(id, photos) };
}

/** Vídeo corto con el antes y el después de un proyecto, para descargarlo y publicarlo. */
export function VideoPage() {
  const id = useRouteId();
  const loaded = useLoad(`video ${id}`, () => load(id));
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { photos } = loaded.data;
  const missing = (['BEFORE', 'AFTER'] as const).filter((stage) => ofStage(photos, stage).length === 0);
  return (
    <Page title="Vídeo del antes y el después" back={{ to: `/proyectos/${id}/fotos`, label: 'Volver a las fotos' }}>
      {missing.length > 0 ? (
        <div className="notice">
          <p>
            Para crear el vídeo hace falta al menos una foto marcada como «Antes» y otra como «Después». Te falta{' '}
            {missing.map((stage) => `la de «${STAGES[stage]}»`).join(' y ')}.
          </p>
          <div className="actions">
            <Link className="button" to={`/proyectos/${id}/fotos/nueva`}>
              Añadir foto
            </Link>
          </div>
        </div>
      ) : (
        <Editor data={loaded.data} />
      )}
    </Page>
  );
}

function Editor({ data }: { data: VideoData }) {
  const { photos, modifications, budget, project } = data;
  const befores = ofStage(photos, 'BEFORE');
  const afters = ofStage(photos, 'AFTER');
  const own = (options: Photo[]) => options.filter(({ projectId }) => projectId !== null);
  // Igual que en la pantalla de fotos: el primer «antes» y el último «después», mejor si son de este proyecto.
  const [before, setBefore] = useState(own(befores)[0] ?? befores[0]!);
  const [after, setAfter] = useState(own(afters).at(-1) ?? afters.at(-1)!);
  const [process, setProcess] = useState(true);
  const [showModifications, setShowModifications] = useState(true);
  const [costs, setCosts] = useState(false);

  const during = processShots(photos).length;
  const installed = modifications.filter(({ status }) => status === 'INSTALLED').length;
  const story = buildStory(data, { before, after, process, modifications: showModifications, costs });
  const key = JSON.stringify(story);
  const art = useArt(story, key);
  const form = useSubmit();
  const [progress, setProgress] = useState(0);
  const [done, setDone] = useState<string>();
  const leaving = useRef<AbortController>(undefined);

  useEffect(() => {
    const controller = new AbortController();
    leaving.current = controller;
    return () => controller.abort();
  }, []);

  const create = () =>
    form.run(async () => {
      const { signal } = leaving.current!;
      setDone(undefined);
      setProgress(0);
      // Aparte, para que las demás pantallas no carguen con el codificador.
      const { canCreateVideo, encodeVideo } = await import('./encode');
      if (!(await canCreateVideo())) {
        throw new ApiError('Este navegador no puede crear vídeos. Prueba con Chrome o Edge actualizados.');
      }
      try {
        download(await encodeVideo(art.data!, signal, setProgress), project.name);
        setDone(key);
      } catch (failure) {
        if (!signal.aborted) {
          throw new ApiError('No se ha podido crear el vídeo. Cierra otras pestañas e inténtalo de nuevo.');
        }
      }
    });

  return (
    <div className="video-editor">
      {art.data ? <VideoPlayer art={art.data} paused={form.busy} /> : <LoadState of={art} />}
      <div className="stack video-options">
        <fieldset className="stack" disabled={form.busy}>
          <PhotoChoice title="Foto del antes" options={befores} value={before} onChange={setBefore} />
          <PhotoChoice title="Foto del después" options={afters} value={after} onChange={setAfter} />
          <div>
            <h2>Qué se enseña</h2>
            {during > 0 && (
              <Check checked={process} onChange={setProcess}>
                {during === 1 ? 'Una foto del proceso' : `${during} fotos del proceso`}
              </Check>
            )}
            {installed > 0 && (
              <Check checked={showModifications} onChange={setShowModifications}>
                Modificaciones instaladas
              </Check>
            )}
            <Check checked={costs} onChange={setCosts}>
              Total gastado: {formatCost(budget.total.spentTotal)}
            </Check>
          </div>
        </fieldset>
        <p className="soft">
          Ni la matrícula de la ficha ni las notas salen en el vídeo. Revisa las fotos: si en alguna se lee la matrícula,
          también se leerá en el vídeo.
        </p>
        {form.error && (
          <p className="error" role="alert">
            {form.error}
          </p>
        )}
        <button className="button button-wide" onClick={create} disabled={form.busy || !art.data || art.loading}>
          {form.busy ? `Creando el vídeo… ${Math.floor(progress * 100)} %` : 'Crear y descargar vídeo'}
        </button>
        {form.busy && (
          <>
            <progress aria-label="Avance del vídeo" value={progress} />
            <p className="soft">No cierres esta página hasta que termine.</p>
          </>
        )}
        {done === key && (
          <p role="status">
            Vídeo descargado. Pásalo al móvil y súbelo a Instagram o TikTok; no lleva sonido, así que puedes ponerle la
            música desde allí.
          </p>
        )}
      </div>
    </div>
  );
}

/** Descarga las fotos que faltan y prepara los dibujos cada vez que cambia el guion. */
function useArt(story: Story, key: string) {
  const images = useRef(new Map<number, ImageBitmap>());
  return useLoad<Art>(key, async () => {
    await Promise.all([
      loadFonts(),
      ...photoIds(story)
        .filter((id) => !images.current.has(id))
        .map(async (id) => images.current.set(id, await createImageBitmap(await api.image(`/photos/${id}/image`)))),
    ]);
    return prepare(story, images.current);
  });
}

function download(video: Blob, name: string) {
  const link = document.createElement('a');
  link.href = URL.createObjectURL(video);
  link.download = fileName(name);
  link.click();
  // El navegador necesita un momento para empezar a guardarlo.
  setTimeout(() => URL.revokeObjectURL(link.href), 60_000);
}

/** Sin tildes ni signos, para que valga en cualquier móvil u ordenador. */
export function fileName(name: string) {
  const plain = name
    .normalize('NFD')
    .replace(/\p{M}/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
  return `${plain || 'proyecto'}-antes-y-despues.mp4`;
}

interface PhotoChoiceProps {
  title: string;
  options: Photo[];
  value: Photo;
  onChange: (photo: Photo) => void;
}

/** Con una sola foto no hay nada que elegir. */
function PhotoChoice({ title, options, value, onChange }: PhotoChoiceProps) {
  if (options.length < 2) {
    return null;
  }
  return (
    <div role="radiogroup" aria-label={title}>
      <h2>{title}</h2>
      <div className="video-photos">
        {options.map((photo) => (
          <label key={photo.id}>
            <input type="radio" name={title} checked={photo === value} onChange={() => onChange(photo)} />
            <PhotoImage id={photo.id} alt="" />
            <span>{formatDate(photo.takenOn)}</span>
          </label>
        ))}
      </div>
    </div>
  );
}

interface CheckProps {
  checked: boolean;
  onChange: (checked: boolean) => void;
  children: React.ReactNode;
}

function Check({ checked, onChange, children }: CheckProps) {
  return (
    <label className="check">
      <input type="checkbox" checked={checked} onChange={(event) => onChange(event.target.checked)} />
      <span>{children}</span>
    </label>
  );
}
