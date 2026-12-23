import { createContext, useContext, useRef, type ReactNode } from 'react';
import { api } from '../api/client';
import { PLANS, type AiStatus, type Subscription } from '../api/types';
import { formatDay } from '../ui/format';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';

interface AiPageProps {
  title: string;
  projectId: number;
  children: ReactNode;
}

const Refresh = createContext(() => {});

/** Para actualizar las peticiones que quedan después de cada una, haya ido bien o mal. */
export const useRefreshRequests = () => useContext(Refresh);

/**
 * Pantalla con ayuda de IA: si el servidor no la tiene activada o el usuario no está suscrito, lo dice en vez de
 * enseñar el contenido. Los planes se contratan en la app, porque se pagan con Google Play.
 */
export function AiPage({ title, projectId, children }: AiPageProps) {
  const status = useLoad('ai', () => api.get<AiStatus>('/ai'));
  // Si falla una actualización, se conserva lo anterior para no borrar la respuesta de la IA.
  const latest = useRef<AiStatus>(undefined);
  latest.current = status.data ?? latest.current;
  const { available, subscriptionRequired, subscription } = latest.current ?? {};
  return (
    <Page title={title} back={{ to: `/proyectos/${projectId}`, label: 'Volver al proyecto' }} narrow>
      {!latest.current ? (
        <LoadState of={status} />
      ) : !available ? (
        <p className="notice">Las ayudas de IA todavía no están disponibles. El resto funciona con normalidad.</p>
      ) : subscriptionRequired && !subscription ? (
        <p className="notice">
          Las ayudas de IA son para suscriptores. Puedes ver los planes y suscribirte en la app de Android, en el menú
          «Suscripción a la IA». Después podrás usarlas también aquí.
        </p>
      ) : (
        <Refresh.Provider value={status.reload}>
          {subscription && <Requests subscription={subscription} />}
          {children}
        </Refresh.Provider>
      )}
    </Page>
  );
}

function Requests({ subscription }: { subscription: Subscription }) {
  const { plan, remaining, monthlyLimit, until, renews, nextPlan } = subscription;
  return (
    <p className="soft">
      Plan {PLANS[plan]}: te quedan {remaining} de {monthlyLimit} peticiones este mes.{' '}
      {!renews
        ? `Termina el ${formatDay(until)} y no se renovará.`
        : nextPlan
          ? `El ${formatDay(until)} cambia al plan ${PLANS[nextPlan]}.`
          : `Se renueva el ${formatDay(until)}.`}
    </p>
  );
}

export function AiWarning() {
  return <p className="soft">Lo ha escrito una IA y puede equivocarse.</p>;
}
