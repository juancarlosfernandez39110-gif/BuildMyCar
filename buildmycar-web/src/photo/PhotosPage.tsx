import { Link } from 'react-router';
import { api } from '../api/client';
import { STAGES, type Photo } from '../api/types';
import { formatDate } from '../ui/format';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { PhotoImage } from './PhotoImage';
import { photosOf, type PhotoOwner } from './photosOf';

/** Fotos de un coche o de un proyecto: el antes y el después, y la cronología. */
export function PhotosPage({ of }: { of: PhotoOwner }) {
  const owner = photosOf(of, useRouteId());
  const photos = useLoad(owner.path, () => api.get<Photo[]>(owner.api));
  if (!photos.data) {
    return <Pending of={photos} />;
  }
  return (
    <Page
      title="Fotos y progreso"
      back={{ to: owner.parentPath, label: owner.back }}
      actions={
        <Link className="button" to={`${owner.path}/nueva`}>
          Añadir foto
        </Link>
      }
    >
      <Comparison photos={photos.data} />
      {photos.data.length === 0 ? (
        <p className="empty">
          Todavía no hay fotos. Añade una de cómo está el coche ahora, para poder comparar después.
        </p>
      ) : (
        <ol className="timeline">
          {photos.data.map((photo) => (
            <li key={photo.id}>
              <Link to={`/fotos/${photo.id}?desde=${of}`}>
                <h2>{formatDate(photo.takenOn)}</h2>
                <p className="soft">
                  {STAGES[photo.stage]}
                  {photo.projectName && ` · ${photo.projectName}`}
                </p>
                <div className="timeline-photo" style={{ aspectRatio: ratio(photo) }}>
                  <PhotoImage id={photo.id} alt={photoText(photo)} full />
                </div>
              </Link>
            </li>
          ))}
        </ol>
      )}
    </Page>
  );
}

const photoText = (photo: Photo) => `Foto: ${STAGES[photo.stage]}, ${formatDate(photo.takenOn)}`;

/** Una foto muy alta o muy alargada se recorta para que no ocupe toda la pantalla ni quede diminuta. */
const ratio = (photo: Photo) => Math.min(2.5, Math.max(0.75, photo.width / photo.height));

/** El primer «antes» junto al último «después», o nada si falta alguno. Las fotos llegan de más reciente a más antigua. */
function Comparison({ photos }: { photos: Photo[] }) {
  const before = photos.findLast((photo) => photo.stage === 'BEFORE');
  const after = photos.find((photo) => photo.stage === 'AFTER');
  if (!before || !after) {
    return null;
  }
  return (
    <section className="comparison" aria-label="Antes y después">
      <h2>Antes y después</h2>
      <div>
        {[before, after].map((photo) => (
          <figure key={photo.id}>
            <PhotoImage id={photo.id} alt={photoText(photo)} full />
            <figcaption>
              <strong className={photo.stage === 'AFTER' ? 'accent' : undefined}>{STAGES[photo.stage]}</strong>
              <span className="soft">{formatDate(photo.takenOn)}</span>
            </figcaption>
          </figure>
        ))}
      </div>
    </section>
  );
}
