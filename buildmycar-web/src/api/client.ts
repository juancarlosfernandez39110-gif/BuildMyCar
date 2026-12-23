import { session } from '../session/session';

const CONNECTION = 'No se puede conectar con el servidor. Comprueba tu conexión.';
export const UNEXPECTED = 'Ha ocurrido un error. Inténtalo de nuevo.';

/** Fallo de una petición, con un mensaje que se puede enseñar al usuario. */
export class ApiError extends Error {
  readonly status: number;
  /** Mensaje de cada campo con datos incorrectos; vacío si el fallo es otro. */
  readonly fieldErrors: Record<string, string>;

  constructor(message: string, status = 0, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function send(method: string, path: string, body?: unknown): Promise<Response> {
  const token = session.token();
  const headers = new Headers();
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }
  const isForm = body instanceof FormData;
  if (body !== undefined && !isForm) {
    headers.set('Content-Type', 'application/json');
  }

  let response: Response;
  try {
    response = await fetch(`/api${path}`, {
      method,
      headers,
      body: isForm ? body : body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(CONNECTION);
  }
  if (response.ok) {
    return response;
  }
  if (response.status === 401 && token) {
    session.expire(token);
  }
  throw await toError(response);
}

async function toError(response: Response) {
  try {
    const problem = await response.json();
    return new ApiError(problem.detail ?? UNEXPECTED, response.status, problem.errors ?? {});
  } catch {
    // La respuesta no viene de la API: lo normal es que esté apagada y conteste el intermediario.
    return new ApiError(response.status >= 500 ? CONNECTION : UNEXPECTED, response.status);
  }
}

async function json<T>(response: Promise<Response>): Promise<T> {
  const answer = await response;
  // 204: hecho, sin nada que contar.
  return answer.status === 204 ? (undefined as T) : answer.json();
}

export const api = {
  get: <T>(path: string) => json<T>(send('GET', path)),
  post: <T>(path: string, body: unknown) => json<T>(send('POST', path, body)),
  put: <T>(path: string, body: unknown) => json<T>(send('PUT', path, body)),
  delete: async (path: string) => {
    await send('DELETE', path);
  },
  image: async (path: string) => (await send('GET', path)).blob(),
  logout: async () => {
    await send('POST', '/auth/logout');
  },
};
