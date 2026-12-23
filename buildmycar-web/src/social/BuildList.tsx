import { Link } from 'react-router';
import type { BuildSummary } from '../api/types';
import { PhotoImage } from '../photo/PhotoImage';

/** Tarjetas de builds compartidos. En la página de un perfil sobra repetir de quién son. */
export function BuildList({ builds, hideOwner }: { builds: BuildSummary[]; hideOwner?: boolean }) {
  return (
    <ul className="garage">
      {builds.map((build) => (
        <li key={build.id}>
          <Link className="card car-card" to={`/builds/${build.id}`}>
            <PhotoImage id={build.coverPhotoId} alt="" buildId={build.id} />
            <div className="card-body">
              <h2>{build.name}</h2>
              <p className="soft">
                {build.brand} {build.model} · {build.year}
              </p>
              {!hideOwner && <p className="soft">@{build.username}</p>}
            </div>
          </Link>
        </li>
      ))}
    </ul>
  );
}
