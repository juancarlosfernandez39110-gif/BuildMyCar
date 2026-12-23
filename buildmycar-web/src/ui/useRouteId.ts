import { useParams } from 'react-router';

/** Id de la dirección. Lo que no sea un número no llega a la API. */
export function useRouteId(): number {
  const { id = '' } = useParams();
  return /^\d{1,15}$/.test(id) ? Number(id) : 0;
}
