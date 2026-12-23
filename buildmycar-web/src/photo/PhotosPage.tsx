import { Link } from 'react-router';
import { api } from '../api/client';
import type { Photo } from '../api/types';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { Comparison, Timeline } from './Timeline';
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
        <>
          {of === 'project' && (
            <Link className="button button-quiet" to={`${owner.parentPath}/video`}>
              Crear vídeo
            </Link>
          )}
          <Link className="button" to={`${owner.path}/nueva`}>
            Añadir foto
          </Link>
        </>
      }
    >
      <Comparison photos={photos.data} />
      {photos.data.length === 0 ? (
        <p className="empty">
          Todavía no hay fotos. Añade una de cómo está el coche ahora, para poder comparar después.
        </p>
      ) : (
        <Timeline photos={photos.data} linkTo={(photo) => `/fotos/${photo.id}?desde=${of}`} />
      )}
    </Page>
  );
}
