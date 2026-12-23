import { Link } from 'react-router';
import { api } from '../api/client';
import type { Build } from '../api/types';
import { buildPath } from '../photo/PhotoImage';
import { useToken } from '../session/session';
import { Header } from '../ui/Header';
import { Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { BuildView } from './BuildPage';

/** Lo que ve quien escanea el QR de un build, tenga cuenta o no. */
export function ScannedBuildPage({ code }: { code: string }) {
  const token = useToken();
  const { data: build, error, reload } = useLoad(`qr ${code}`, () =>
    api.get<Build>(buildPath(encodeURIComponent(code))),
  );

  return (
    <>
      {/* El build es para quien tiene el cartel, no para los buscadores. */}
      <meta name="robots" content="noindex" />
      {token ? <Header key={token} /> : <VisitorHeader />}
      {build ? (
        <BuildView
          build={build}
          source={code}
          owner={
            token ? (
              <Link className="link" to={`/perfiles/${build.username}`}>
                @{build.username}
              </Link>
            ) : (
              `@${build.username}`
            )
          }
        />
      ) : (
        <Page title={error ? 'No se puede ver este build' : 'BuildMyCar'}>
          {error ? (
            <div className="notice" role="alert">
              <p>{error}</p>
              <div className="actions">
                <button className="button button-quiet" onClick={reload}>
                  Reintentar
                </button>
              </div>
            </div>
          ) : (
            <p className="soft" role="status">
              Cargando…
            </p>
          )}
        </Page>
      )}
    </>
  );
}

function VisitorHeader() {
  return (
    <header className="header">
      <div className="header-row">
        <Link className="brand" to="/">
          BuildMyCar
        </Link>
        <nav aria-label="Principal">
          <Link to="/">Entrar o crear cuenta</Link>
        </nav>
      </div>
    </header>
  );
}
