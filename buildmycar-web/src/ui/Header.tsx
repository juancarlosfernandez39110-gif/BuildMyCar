import { Link, NavLink, useNavigate } from 'react-router';
import { api, ApiError } from '../api/client';
import { session } from '../session/session';
import { useSubmit } from './useSubmit';

export function Header() {
  const navigate = useNavigate();
  const { busy, error, run } = useSubmit();

  async function logout() {
    try {
      await api.logout();
    } catch (failure) {
      // Con un 401, el servidor ya había terminado esa sesión: no queda nada que cerrar.
      if (!(failure instanceof ApiError && failure.status === 401)) {
        throw failure;
      }
    }
    navigate('/');
    session.close();
  }

  return (
    <header className="header">
      <div className="header-row">
        <Link className="brand" to="/">
          BuildMyCar
        </Link>
        <nav aria-label="Principal">
          <NavLink to="/" end>
            Mi garaje
          </NavLink>
          <NavLink to="/catalogo">Catálogo de piezas</NavLink>
          <NavLink to="/deseos">Lista de deseos</NavLink>
          <NavLink to="/explorar">Explorar</NavLink>
          <NavLink to="/perfil">Mi perfil</NavLink>
          <button className="link" onClick={() => run(logout)} disabled={busy}>
            Cerrar sesión
          </button>
        </nav>
      </div>
      {error && (
        <p className="error header-error" role="alert">
          {error}
        </p>
      )}
    </header>
  );
}
