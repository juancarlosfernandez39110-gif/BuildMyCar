import { useState } from 'react';
import { Link } from 'react-router';
import { api } from '../api/client';
import { useSubmit } from '../ui/useSubmit';

/** Botón que guarda una pieza en la lista de deseos. Si ya estaba, el servidor no la repite. */
export function SaveWish({ partId }: { partId: number }) {
  const [saved, setSaved] = useState(false);
  const { busy, error, run } = useSubmit();

  if (saved) {
    return (
      <Link className="button button-quiet" to="/deseos">
        Guardada. Ver lista de deseos
      </Link>
    );
  }
  return (
    <>
      <button
        className="button button-quiet"
        type="button"
        disabled={busy}
        onClick={() =>
          run(async () => {
            await api.put(`/wishlist/${partId}`, undefined);
            setSaved(true);
          })
        }
      >
        Guardar en la lista de deseos
      </button>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
    </>
  );
}
