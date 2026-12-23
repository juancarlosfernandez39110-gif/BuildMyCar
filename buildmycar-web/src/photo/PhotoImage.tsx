import { useEffect, useRef, useState } from 'react';
import { api } from '../api/client';
import { NightCar } from '../ui/NightCar';

/** Un build compartido: su id o, si se ha abierto con el QR, su código, que no necesita cuenta. */
export type BuildRef = number | string;

export const buildPath = (build: BuildRef) => `${typeof build === 'string' ? '/public' : ''}/builds/${build}`;

interface PhotoImageProps {
  id: number | null;
  alt: string;
  full?: boolean;
  /** Build compartido al que pertenece la foto; sin él, es una foto propia. */
  buildId?: BuildRef;
}

/**
 * Imagen de una foto. La API exige la sesión también para las imágenes, así que no basta con poner su dirección en
 * un <img>: se descarga aparte, y solo cuando está a punto de verse.
 */
export function PhotoImage({ id, alt, full, buildId }: PhotoImageProps) {
  const [url, setUrl] = useState<string>();
  const [failed, setFailed] = useState(false);
  const box = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (id === null || !box.current) {
      return;
    }
    let current = true;
    let created: string | undefined;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (!entry?.isIntersecting) {
          return;
        }
        observer.disconnect();
        api.image(`${buildId === undefined ? '' : buildPath(buildId)}/photos/${id}/${full ? 'image' : 'thumbnail'}`).then(
          (blob) => {
            if (current) {
              created = URL.createObjectURL(blob);
              setUrl(created);
            }
          },
          () => current && setFailed(true),
        );
      },
      { rootMargin: '300px' },
    );
    observer.observe(box.current);
    return () => {
      current = false;
      observer.disconnect();
      if (created) {
        URL.revokeObjectURL(created);
      }
      setUrl(undefined);
      setFailed(false);
    };
  }, [id, full, buildId]);

  return (
    <div className="photo" ref={box}>
      {url ? <img src={url} alt={alt} /> : (id === null || failed) && <NightCar label={failed ? alt : undefined} />}
      {failed && <p className="soft">No se ha podido cargar la foto</p>}
    </div>
  );
}
