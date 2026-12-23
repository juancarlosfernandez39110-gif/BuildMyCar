/** Para comparar sin distinguir mayúsculas, tildes, espacios ni guiones. */
const simplify = (text: string) =>
  text
    .normalize('NFD')
    .toLowerCase()
    .replace(/[^a-z0-9]/g, '');

/** Las opciones que contienen lo escrito; primero, las que empiezan por ello. */
export function matching(options: string[], text: string) {
  const wanted = simplify(text);
  const found = options.filter((option) => simplify(option).includes(wanted));
  const starts = (option: string) => simplify(option).startsWith(wanted);
  return [...found.filter(starts), ...found.filter((option) => !starts(option))];
}

export const same = (one: string, other: string) => simplify(one) === simplify(other);
