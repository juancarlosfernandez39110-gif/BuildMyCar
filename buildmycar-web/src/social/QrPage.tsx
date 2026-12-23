import { Link } from 'react-router';
import { api } from '../api/client';
import type { Build, Sharing } from '../api/types';
import { DeleteButton } from '../ui/DeleteButton';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';
import './qr.css';

/** Sin crear, url y modules son null. */
interface Qr {
  active: boolean;
  url: string | null;
  /** La web todavía no está en internet. */
  local: boolean;
  /** Filas del dibujo: «1» es un cuadro negro. */
  modules: string[] | null;
}

async function load(id: number) {
  const [sharing, qr] = await Promise.all([
    api.get<Sharing>(`/projects/${id}/sharing`),
    api.get<Qr>(`/projects/${id}/qr`),
  ]);
  const visible = sharing.shared && !sharing.removed;
  return { sharing, qr, build: visible ? await api.get<Build>(`/builds/${id}`) : null };
}

/** Cartel con el QR de un build propio, para ponerlo en el coche. */
export function QrPage() {
  const id = useRouteId();
  const loaded = useLoad(`qr of ${id}`, () => load(id));
  const creating = useSubmit();
  if (!loaded.data) {
    return <Pending of={loaded} />;
  }
  const { sharing, qr, build } = loaded.data;

  if (!build) {
    return (
      <Page title="Cartel con QR" back={{ to: `/proyectos/${id}`, label: 'Proyecto' }} narrow>
        <p className="empty">
          {sharing.removed
            ? 'Este proyecto se ha retirado por incumplir las normas y nadie puede verlo con el QR.'
            : 'Para tener un QR, primero comparte el proyecto.'}
        </p>
        {!sharing.removed && (
          <Link className="button" to={`/proyectos/${id}/compartir`}>
            Compartir
          </Link>
        )}
      </Page>
    );
  }

  return (
    <Page
      title="Cartel con QR"
      back={{ to: `/builds/${id}`, label: build.name }}
      actions={
        qr.active && (
          <>
            <button className="button" onClick={() => window.print()}>
              Imprimir cartel
            </button>
            <DeleteButton
              title="¿Anular este QR?"
              message="Los carteles que ya hayas impreso dejarán de funcionar para siempre. Después puedes crear otro QR."
              label="Anular QR"
              onDelete={async () => {
                await api.delete(`/projects/${id}/qr`);
                loaded.reload();
              }}
            />
          </>
        )
      }
      narrow
    >
      {qr.local && (
        <div className="notice" role="note">
          <p>
            <strong>Este QR todavía no funciona en el móvil de otra persona.</strong> BuildMyCar aún no está publicada
            en internet. Cuando lo esté, el QR cambiará: espera a entonces para imprimir el cartel.
          </p>
        </div>
      )}
      <div className="notice">
        <p>
          <strong>Quien escanee el QR verá este build sin tener cuenta:</strong> el coche, tu nombre de usuario, las
          modificaciones y las fotos{build.budget ? ', y también los costes, porque los enseñas' : ', pero no los costes'}.
        </p>
        <p>No verá nada más de ti. Puedes anular el QR cuando quieras.</p>
      </div>
      {qr.active && qr.modules ? (
        <Poster build={build} modules={qr.modules} />
      ) : (
        <>
          {creating.error && (
            <p className="error" role="alert">
              {creating.error}
            </p>
          )}
          <button
            className="button"
            disabled={creating.busy}
            onClick={() =>
              creating.run(async () => {
                await api.put(`/projects/${id}/qr`, {});
                loaded.reload();
              })
            }
          >
            Crear QR
          </button>
        </>
      )}
    </Page>
  );
}

function Poster({ build, modules }: { build: Build; modules: string[] }) {
  return (
    <section className="poster" aria-label="Cartel">
      <p className="poster-car">
        {build.brand} {build.model}
      </p>
      <p className="poster-build">
        {build.name} · {build.year}
      </p>
      <QrDrawing modules={modules} />
      <p className="poster-call">Escanéame y mira qué lleva</p>
      <p className="poster-foot">@{build.username} en BuildMyCar</p>
    </section>
  );
}

/** Borde blanco que necesitan los lectores alrededor del QR. */
const QUIET = 4;

function QrDrawing({ modules }: { modules: string[] }) {
  const size = modules.length + QUIET * 2;
  const path = modules
    .flatMap((row, y) => [...row].map((dark, x) => (dark === '1' ? `M${x + QUIET} ${y + QUIET}h1v1h-1z` : '')))
    .join('');
  return (
    <svg className="poster-qr" viewBox={`0 0 ${size} ${size}`} role="img" aria-label="Código QR" shapeRendering="crispEdges">
      <rect width={size} height={size} fill="#fff" />
      <path d={path} fill="#000" />
    </svg>
  );
}
