import { useState } from 'react';
import { Dialog } from './Dialog';
import { useSubmit } from './useSubmit';

interface DeleteButtonProps {
  title: string;
  message: string;
  onDelete: () => Promise<void>;
}

/** Botón de borrar que siempre pide confirmación. */
export function DeleteButton({ title, message, onDelete }: DeleteButtonProps) {
  const [asking, setAsking] = useState(false);
  const { busy, error, run } = useSubmit();

  return (
    <>
      <button className="button button-quiet" type="button" onClick={() => setAsking(true)}>
        Borrar
      </button>
      {asking && (
        <Dialog title={title} onClose={() => !busy && setAsking(false)}>
          <p>{message}</p>
          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}
          <div className="actions actions-end">
            <button className="button button-quiet" type="button" disabled={busy} onClick={() => setAsking(false)}>
              Cancelar
            </button>
            <button className="button button-danger" type="button" disabled={busy} onClick={() => run(onDelete)}>
              Borrar
            </button>
          </div>
        </Dialog>
      )}
    </>
  );
}
