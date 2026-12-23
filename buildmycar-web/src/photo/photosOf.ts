export type PhotoOwner = 'car' | 'project';

/** Direcciones de las fotos de un coche o de un proyecto, en la web y en la API. */
export function photosOf(owner: PhotoOwner, id: number) {
  const parentPath = owner === 'car' ? `/coches/${id}` : `/proyectos/${id}`;
  return {
    api: owner === 'car' ? `/cars/${id}/photos` : `/projects/${id}/photos`,
    path: `${parentPath}/fotos`,
    parentPath,
    back: owner === 'car' ? 'Volver al coche' : 'Volver al proyecto',
  };
}
