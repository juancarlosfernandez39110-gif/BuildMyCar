import { ApiError } from '../api/client';

const MAX_SIDE = 2048;
const QUALITY = 0.9;

/**
 * Foto del dispositivo lista para enviar: reducida, derecha y en JPEG, sea cual sea su formato. La copia no lleva los
 * datos ocultos del original, como el lugar donde se hizo.
 */
export async function preparePhoto(file: File): Promise<Blob> {
  let bitmap: ImageBitmap;
  try {
    bitmap = await createImageBitmap(file, { imageOrientation: 'from-image' });
  } catch {
    throw unreadable();
  }
  try {
    const scale = Math.min(1, MAX_SIDE / Math.max(bitmap.width, bitmap.height));
    const canvas = document.createElement('canvas');
    canvas.width = Math.max(1, Math.round(bitmap.width * scale));
    canvas.height = Math.max(1, Math.round(bitmap.height * scale));
    const context = canvas.getContext('2d');
    if (!context) {
      throw unreadable();
    }
    // JPEG no admite transparencias: sin fondo, saldrían en negro.
    context.fillStyle = '#fff';
    context.fillRect(0, 0, canvas.width, canvas.height);
    context.imageSmoothingQuality = 'high';
    context.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
    const blob = await new Promise<Blob | null>((done) => canvas.toBlob(done, 'image/jpeg', QUALITY));
    if (!blob) {
      throw unreadable();
    }
    return blob;
  } finally {
    bitmap.close();
  }
}

const unreadable = () => new ApiError('No se puede abrir esa foto. Elige otra.');
