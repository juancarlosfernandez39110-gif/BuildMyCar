import { Link } from 'react-router';
import { PhotoImage } from './PhotoImage';

/** Portada de un coche o de un proyecto, con el acceso a sus fotos. */
export function Cover({ photoId, name, to }: { photoId: number | null; name: string; to: string }) {
  return (
    <div className="cover">
      <PhotoImage id={photoId} alt={`Foto de ${name}`} full />
      <Link className="button button-over" to={to}>
        {photoId === null ? 'Añadir la primera foto' : 'Fotos y progreso'}
      </Link>
    </div>
  );
}
