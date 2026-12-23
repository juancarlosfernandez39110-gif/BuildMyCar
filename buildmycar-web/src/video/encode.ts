import { BufferTarget, canEncodeVideo, CanvasSource, Mp4OutputFormat, Output, Quality } from 'mediabunny';
import { drawFrame, HEIGHT, WIDTH, type Art } from './scene';

const FRAMES_PER_SECOND = 30;
const QUALITY = new Quality({ bitrate: 8_000_000 });

/** Instagram y TikTok piden H.264. Solo lo crean los navegadores recientes, y solo en direcciones seguras. */
export const canCreateVideo = async () =>
  typeof VideoEncoder !== 'undefined' && canEncodeVideo('avc', { width: WIDTH, height: HEIGHT, quality: QUALITY });

/** Crea el MP4 en el propio ordenador: las fotos no salen de él. Avisa del avance, de 0 a 1. */
export async function encodeVideo(art: Art, signal: AbortSignal, onProgress: (progress: number) => void) {
  const canvas = document.createElement('canvas');
  canvas.width = WIDTH;
  canvas.height = HEIGHT;
  const context = canvas.getContext('2d', { alpha: false })!;
  const target = new BufferTarget();
  const output = new Output({ format: new Mp4OutputFormat({ fastStart: 'in-memory' }), target });
  const source = new CanvasSource(canvas, { codec: 'avc', quality: QUALITY });
  output.addVideoTrack(source, { frameRate: FRAMES_PER_SECOND });
  await output.start();
  try {
    const frames = Math.round(art.story.length * FRAMES_PER_SECOND);
    for (let frame = 0; frame < frames; frame++) {
      signal.throwIfAborted();
      drawFrame(context, art, frame / FRAMES_PER_SECOND);
      await source.add(frame / FRAMES_PER_SECOND, 1 / FRAMES_PER_SECOND);
      onProgress((frame + 1) / frames);
    }
    await output.finalize();
  } catch (failure) {
    await output.cancel();
    throw failure;
  }
  return new Blob([target.buffer!], { type: 'video/mp4' });
}
