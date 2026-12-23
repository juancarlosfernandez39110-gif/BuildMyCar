import { useEffect, useRef, useState } from 'react';
import { api } from '../api/client';

interface PhotoImageProps {
  id: number | null;
  alt: string;
  full?: boolean;
  /** Build compartido al que pertenece la foto; sin él, es una foto propia. */
  buildId?: number;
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
        api.image(`${buildId === undefined ? '' : `/builds/${buildId}`}/photos/${id}/${full ? 'image' : 'thumbnail'}`).then(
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
      {url ? <img src={url} alt={alt} /> : (id === null || failed) && <CarIcon label={failed ? alt : undefined} />}
      {failed && <p className="soft">No se ha podido cargar la foto</p>}
    </div>
  );
}

function CarIcon({ label }: { label?: string }) {
  return (
    <svg viewBox="0 0 24 24" role={label ? 'img' : undefined} aria-label={label} aria-hidden={!label}>
      <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z" />
    </svg>
  );
}
