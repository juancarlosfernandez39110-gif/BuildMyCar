import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError, UNEXPECTED } from '../api/client';

export interface Loaded<T> {
  data?: T;
  error?: string;
  loading: boolean;
  reload: () => void;
}

export const messageOf = (error: unknown) => (error instanceof ApiError ? error.message : UNEXPECTED);

/**
 * Pide datos al abrir la pantalla y cada vez que cambia la clave. Mientras llegan los nuevos conserva los anteriores,
 * y descarta las respuestas que llegan tarde.
 */
export function useLoad<T>(key: string, load: () => Promise<T>): Loaded<T> {
  const [state, setState] = useState<{ data?: T; error?: string; loading: boolean }>({ loading: true });
  const [attempt, setAttempt] = useState(0);
  const latest = useRef(load);
  latest.current = load;

  useEffect(() => {
    let current = true;
    setState((previous) => ({ data: previous.data, loading: true }));
    latest.current().then(
      (data) => current && setState({ data, loading: false }),
      (error: unknown) => current && setState({ error: messageOf(error), loading: false }),
    );
    return () => {
      current = false;
    };
  }, [key, attempt]);

  return { ...state, reload: useCallback(() => setAttempt((value) => value + 1), []) };
}
