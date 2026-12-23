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
        <p className="notice">Tu preparador virtual todavía no está disponible. El resto funciona con normalidad.</p>
      ) : subscriptionRequired && !subscription ? (
        <p className="notice">
          Tu preparador virtual te espera: te propone piezas y te resume cómo va cada proyecto. Suscríbete en la app de
          Android, en el menú «Preparador virtual», y podrás usarlo también aquí.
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
      Plan {PLANS[plan]}: te quedan {remaining} de {monthlyLimit} consultas este mes.{' '}
      {!renews
        ? `Termina el ${formatDay(until)} y no se renovará.`
        : nextPlan
          ? `El ${formatDay(until)} cambia al plan ${PLANS[nextPlan]}.`
          : `Se renueva el ${formatDay(until)}.`}
    </p>
  );
}

export function AiWarning() {
  return <p className="soft">Tu preparador virtual es una IA y puede equivocarse.</p>;
}
