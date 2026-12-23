import { useRef, useState } from 'react';
import { ApiError } from '../api/client';
import { messageOf } from './useLoad';

export type FieldErrors = Record<string, string>;

/** Envía un cambio al servidor una sola vez, aunque se pulse dos veces, y recoge sus errores. */
export function useSubmit() {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string>();
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const running = useRef(false);

  async function run(action: () => Promise<void>) {
    if (running.current) {
      return;
    }
    running.current = true;
    setBusy(true);
    setError(undefined);
    setFieldErrors({});
    try {
      await action();
    } catch (failure) {
      const fields = failure instanceof ApiError ? failure.fieldErrors : {};
      setFieldErrors(fields);
      setError(Object.keys(fields).length > 0 ? undefined : messageOf(failure));
    } finally {
      running.current = false;
      setBusy(false);
    }
  }

  function reject(fields: FieldErrors) {
    setError(undefined);
    setFieldErrors(fields);
  }

  return { busy, error, fieldErrors, run, reject };
}
