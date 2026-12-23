import { useState } from 'react';
import { Dialog } from './Dialog';
import { useSubmit } from './useSubmit';

interface DeleteButtonProps {
  title: string;
  message: string;
  /** Texto del botón, si la acción no es exactamente borrar. */
  label?: string;
  onDelete: () => Promise<void>;
}

/** Botón de borrar que siempre pide confirmación. */
export function DeleteButton({ title, message, label = 'Borrar', onDelete }: DeleteButtonProps) {
  const [asking, setAsking] = useState(false);
  const { busy, error, run } = useSubmit();

  return (
    <>
      <button className="button button-quiet" type="button" onClick={() => setAsking(true)}>
        {label}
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
              {label}
            </button>
          </div>
        </Dialog>
      )}
    </>
  );
}
