import { useSyncExternalStore } from 'react';

const KEY = 'buildmycar.token';

let expired = false;
const listeners = new Set<() => void>();

function notify() {
  listeners.forEach((listener) => listener());
}

function subscribe(listener: () => void) {
  // «storage» avisa de los cambios hechos en otra pestaña: al cerrar sesión en una, se cierra en todas.
  listeners.add(listener);
  window.addEventListener('storage', listener);
  return () => {
    listeners.delete(listener);
    window.removeEventListener('storage', listener);
  };
}

/** Sesión del usuario en este navegador. Se conserva al cerrarlo, como en la app. */
export const session = {
  token: () => localStorage.getItem(KEY),

  open(token: string) {
    expired = false;
    localStorage.setItem(KEY, token);
    notify();
  },

  close() {
    expired = false;
    localStorage.removeItem(KEY);
    notify();
  },

  /** El servidor ya no admite ese token. Si mientras tanto se ha abierto otra sesión, no la toca. */
  expire(token: string) {
    if (localStorage.getItem(KEY) === token) {
      expired = true;
      localStorage.removeItem(KEY);
      notify();
    }
  },
};

export function useToken() {
  return useSyncExternalStore(subscribe, session.token);
}

export function useSessionExpired() {
  return useSyncExternalStore(subscribe, () => expired);
}
