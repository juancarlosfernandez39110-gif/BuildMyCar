import { useState } from 'react';
import { useNavigate } from 'react-router';
import { api } from '../api/client';
import type { Project } from '../api/types';
import { Form, TextField, textOrNull } from '../ui/Form';
import { Page, Pending } from '../ui/Page';
import { useLoad } from '../ui/useLoad';
import { useRouteId } from '../ui/useRouteId';
import { useSubmit } from '../ui/useSubmit';

/** El id de la dirección es el del coche al crear, y el del proyecto al editar. */
export function ProjectFormPage({ editing }: { editing?: boolean }) {
  const id = useRouteId();
  return editing ? <EditProject id={id} /> : <ProjectForm carId={id} />;
}

function EditProject({ id }: { id: number }) {
  const project = useLoad(`project ${id}`, () => api.get<Project>(`/projects/${id}`));
  return project.data ? <ProjectForm carId={project.data.carId} project={project.data} /> : <Pending of={project} />;
}

function ProjectForm({ carId, project }: { carId: number; project?: Project }) {
  const navigate = useNavigate();
  const form = useSubmit();
  const [name, setName] = useState(project?.name ?? '');

  const save = () =>
    form.run(async () => {
      const data = { name: textOrNull(name) };
      const saved = project
        ? await api.put<Project>(`/projects/${project.id}`, data)
        : await api.post<Project>(`/cars/${carId}/projects`, data);
      navigate(`/proyectos/${saved.id}`, { replace: true });
    });

  return (
    <Page
      title={project ? 'Cambiar nombre' : 'Añadir proyecto'}
      back={
        project ? { to: `/proyectos/${project.id}`, label: project.name } : { to: `/coches/${carId}`, label: 'Volver' }
      }
      narrow
    >
      <Form form={form} onSubmit={save}>
        <TextField
          label="Nombre del proyecto"
          name="name"
          maxLength={100}
          errors={form.fieldErrors}
          value={name}
          onChange={setName}
        />
      </Form>
    </Page>
  );
}
