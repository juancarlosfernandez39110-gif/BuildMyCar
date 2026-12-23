import { useEffect, useRef, useState } from 'react';
import { drawFrame, HEIGHT, WIDTH, type Art } from './scene';

/** Vista previa: dibuja el vídeo en directo, sin tener que crearlo antes. */
export function VideoPlayer({ art, paused }: { art: Art; paused: boolean }) {
  const canvas = useRef<HTMLCanvasElement>(null);
  const [playing, setPlaying] = useState(() => !matchMedia('(prefers-reduced-motion: reduce)').matches);
  const time = useRef(0);
  const running = playing && !paused;

  useEffect(() => {
    const context = canvas.current!.getContext('2d', { alpha: false })!;
    time.current %= art.story.length;
    drawFrame(context, art, time.current);
    if (!running) {
      return;
    }
    let last = performance.now();
    let request = requestAnimationFrame(function next(now) {
      time.current = (time.current + Math.max(0, now - last) / 1000) % art.story.length;
      last = now;
      drawFrame(context, art, time.current);
      request = requestAnimationFrame(next);
    });
    return () => cancelAnimationFrame(request);
  }, [art, running]);

  return (
    <div className="video-player">
      <canvas ref={canvas} width={WIDTH} height={HEIGHT} role="img" aria-label="Vista previa del vídeo" />
      <button className="button button-quiet button-wide" onClick={() => setPlaying(!playing)} disabled={paused}>
        {playing ? 'Pausar' : 'Reproducir'}
      </button>
    </div>
  );
}
