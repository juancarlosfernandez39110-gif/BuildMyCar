import { Link } from 'react-router';
import { STAGES, type BuildPhoto, type Photo } from '../api/types';
import { formatDate } from '../ui/format';
import { PhotoImage, type BuildRef } from './PhotoImage';

interface TimelineProps<T> {
  photos: T[];
  /** Build compartido del que son las fotos; sin él, son propias. */
  buildId?: BuildRef;
  /** Dirección que abre cada foto; sin ella, solo se miran. */
  linkTo?: (photo: T) => string;
}

/** Cronología: cada foto con su fecha y su momento. */
export function Timeline<T extends BuildPhoto & Partial<Photo>>({ photos, buildId, linkTo }: TimelineProps<T>) {
  return (
    <ol className="timeline">
      {photos.map((photo) => {
        const content = (
          <>
            <h2>{formatDate(photo.takenOn)}</h2>
            <p className="soft">
              {STAGES[photo.stage]}
              {photo.projectName && ` · ${photo.projectName}`}
            </p>
            <div className="timeline-photo" style={{ aspectRatio: ratio(photo) }}>
              <PhotoImage id={photo.id} alt={photoText(photo)} full buildId={buildId} />
            </div>
          </>
        );
        return <li key={photo.id}>{linkTo ? <Link to={linkTo(photo)}>{content}</Link> : content}</li>;
      })}
    </ol>
  );
}

const photoText = (photo: BuildPhoto) => `Foto: ${STAGES[photo.stage]}, ${formatDate(photo.takenOn)}`;

/** Una foto muy alta o muy alargada se recorta para que no ocupe toda la pantalla ni quede diminuta. */
const ratio = (photo: BuildPhoto) => Math.min(2.5, Math.max(0.75, photo.width / photo.height));

/** El primer «antes» junto al último «después», o nada si falta alguno. Las fotos llegan de más reciente a más antigua. */
export function Comparison({ photos, buildId }: { photos: BuildPhoto[]; buildId?: BuildRef }) {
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
            <PhotoImage id={photo.id} alt={photoText(photo)} full buildId={buildId} />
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
