const HEADER_BYTES = 128 * 1024;
const EXIF_POINTER = 0x8769;
const DATE_TAKEN = 0x9003;

/** Día en que la cámara dice que se hizo la foto, como 2026-03-14, o undefined si no lo guarda. Solo mira en JPEG. */
export async function photoDate(file: Blob): Promise<string | undefined> {
  try {
    return readDate(new DataView(await file.slice(0, HEADER_BYTES).arrayBuffer()));
  } catch {
    // Archivo cortado o mal formado: la fecha la pone el usuario.
    return undefined;
  }
}

function readDate(view: DataView): string | undefined {
  if (view.getUint16(0) !== 0xffd8) {
    return undefined;
  }
  // Un JPEG empieza con una serie de bloques: marca, longitud y contenido. El de Exif lleva la marca 0xffe1.
  let block = 2;
  while (view.getUint16(block) !== 0xffe1 || text(view, block + 4, 4) !== 'Exif') {
    if (view.getUint8(block) !== 0xff || view.getUint16(block) === 0xffda) {
      return undefined;
    }
    block += 2 + view.getUint16(block + 2);
  }

  const start = block + 10;
  const little = view.getUint16(start) === 0x4949;
  const find = (directory: number, tag: number) => {
    const entries = view.getUint16(directory, little);
    for (let entry = directory + 2; entry < directory + 2 + entries * 12; entry += 12) {
      if (view.getUint16(entry, little) === tag) {
        return start + view.getUint32(entry + 8, little);
      }
    }
    return undefined;
  };
  const exif = find(start + view.getUint32(start + 4, little), EXIF_POINTER);
  const date = exif && find(exif, DATE_TAKEN);
  const match = date && /^(\d{4}):(\d\d):(\d\d)$/.exec(text(view, date, 10));
  if (!match) {
    return undefined;
  }
  const day = `${match[1]}-${match[2]}-${match[3]}`;
  return Number.isNaN(Date.parse(day)) ? undefined : day;
}

function text(view: DataView, start: number, length: number) {
  return String.fromCharCode(...Array.from({ length }, (_, index) => view.getUint8(start + index)));
}
