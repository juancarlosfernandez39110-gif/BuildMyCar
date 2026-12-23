import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { api } from '../api/client';
import type { Part, ProjectOption } from '../api/types';
import { PartDetails, partName, PartSummary } from '../part/CatalogPage';
import { Dialog } from '../ui/Dialog';
import { Select } from '../ui/Form';
import { LoadState, Page } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useSubmit } from '../ui/useSubmit';

/** Piezas que el usuario quiere, hasta que las pasa a un proyecto o las quita. */
export function WishlistPage() {
  const [open, setOpen] = useState<Part>();
  const wishes = useLoad('wishlist', () => api.get<Part[]>('/wishlist'));

  return (
    <Page
      title="Lista de deseos"
      subtitle="No cuenta en tus presupuestos hasta que pasas una pieza a un proyecto."
      actions={
        <Link className="button" to="/catalogo">
          Buscar piezas
        </Link>
      }
    >
      {!wishes.data ? (
        <LoadState of={wishes} />
      ) : wishes.data.length === 0 ? (
        <p className="empty">Tu lista está vacía. Abre una pieza del catálogo y guárdala aquí.</p>
      ) : (
        <ul className="parts" aria-busy={wishes.loading}>
          {wishes.data.map((part) => (
            <li key={part.id}>
              <button className="card card-body part" onClick={() => setOpen(part)}>
                <PartSummary part={part} />
              </button>
            </li>
          ))}
        </ul>
      )}
      {open && (
        <WishDialog
          part={open}
          onClose={() => setOpen(undefined)}
          onRemoved={() => {
            setOpen(undefined);
            wishes.reload();
          }}
        />
      )}
    </Page>
  );
}

interface WishDialogProps {
  part: Part;
  onClose: () => void;
  onRemoved: () => void;
}

function WishDialog({ part, onClose, onRemoved }: WishDialogProps) {
  const navigate = useNavigate();
  const { busy, error, fieldErrors, run, reject } = useSubmit();
  const projects = useLoad('projects', () => api.get<ProjectOption[]>('/projects'));
  const [chosen, setChosen] = useState('');
  const options = Object.fromEntries(
    (projects.data ?? []).map(({ id, name, carBrand, carModel }) => [id, `${carBrand} ${carModel} · ${name}`]),
  );

  const remove = () =>
    run(async () => {
      await api.delete(`/wishlist/${part.id}`);
      onRemoved();
    });

  function move() {
    if (!chosen) {
      reject({ project: 'Elige un proyecto' });
      return;
    }
    run(async () => {
      await api.post(`/wishlist/${part.id}/move`, { projectId: Number(chosen) });
      navigate(`/proyectos/${chosen}`);
    });
  }

  return (
    <Dialog title={partName(part)} onClose={() => !busy && onClose()}>
      <PartDetails part={part} />
      {!projects.data ? (
        <LoadState of={projects} />
      ) : projects.data.length === 0 ? (
        <p className="soft">Para pasarla a un proyecto, crea antes uno en la ficha de tu coche.</p>
      ) : (
        <Select
          label="Proyecto"
          name="project"
          options={options}
          empty="Elige un proyecto"
          errors={fieldErrors}
          value={chosen}
          onChange={setChosen}
        />
      )}
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}
      <div className="actions actions-end">
        <button className="button button-quiet" onClick={onClose} disabled={busy}>
          Cerrar
        </button>
        <button className="button button-quiet" onClick={remove} disabled={busy}>
          Quitar de la lista
        </button>
        {projects.data && projects.data.length > 0 && (
          <button className="button" onClick={move} disabled={busy}>
            Pasar al proyecto
          </button>
        )}
      </div>
    </Dialog>
  );
}
