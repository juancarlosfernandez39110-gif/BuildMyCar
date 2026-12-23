import { CEILING } from '../ui/NightCar';
import type { Scene, Shot, Story } from './story';

/** Medidas de un vídeo vertical de Instagram y TikTok. La app Android dibuja lo mismo en VideoPainter.java. */
export const WIDTH = 1080;
export const HEIGHT = 1920;

/** Centro de las fotos: algo por encima de la mitad, porque abajo Instagram y TikTok ponen el texto y los botones. */
const CENTER = 900;
const MARGIN = 72;
/** Cuánto se acercan las fotos mientras se ven. */
const ZOOM = 0.06;
/** Momento de «reveal» en que la luz empieza a cruzar la imagen, y lo que tarda. */
const WIPE_START = 0.5;
const WIPE_LENGTH = 1.3;

const ACCENT = '#ffb300';
const TEXT = '#f7f4ee';
const SOFT = '#d8cfbd';

interface ShotArt {
  /** Foto recortada al hueco. */
  photo: HTMLCanvasElement;
  /** La misma foto recortada para la comparación final. */
  half: HTMLCanvasElement;
  /** Fondo: la foto muy desenfocada y oscura, bajo las luces del taller. */
  backdrop: HTMLCanvasElement;
}

/** Todo lo que no cambia de un fotograma a otro, ya dibujado. */
export interface Art {
  story: Story;
  /** Foto del antes a pantalla completa, tras el título. */
  cover: HTMLCanvasElement;
  shots: Map<number, ShotArt>;
}

export interface Box {
  x: number;
  y: number;
  width: number;
  height: number;
}

export async function loadFonts() {
  await document.fonts.load('700 80px "Saira Variable"', 'Después 0123 €');
}

/** Ids de las fotos que salen en el vídeo, sin repetir. */
export const photoIds = ({ before, after, scenes }: Story) => [
  ...new Set([before, after, ...scenes.flatMap(({ shot }) => shot ?? [])].map(({ photoId }) => photoId)),
];

export function prepare(story: Story, images: Map<number, ImageBitmap>): Art {
  const shots = new Map<number, ShotArt>();
  const slot = slotOf(story.ratio);
  const [half] = finalBoxes(story.ratio);
  for (const id of photoIds(story)) {
    const image = images.get(id)!;
    shots.set(id, {
      photo: crop(image, slot.width * (1 + ZOOM), slot.height * (1 + ZOOM)),
      half: crop(image, half.width, half.height),
      backdrop: backdropOf(image),
    });
  }
  const cover = crop(images.get(story.before.photoId)!, WIDTH, HEIGHT);
  const context = cover.getContext('2d')!;
  const shade = context.createLinearGradient(0, 0, 0, HEIGHT);
  shade.addColorStop(0, 'rgb(0 0 0 / 35%)');
  shade.addColorStop(0.35, 'rgb(0 0 0 / 45%)');
  shade.addColorStop(0.75, 'rgb(0 0 0 / 88%)');
  shade.addColorStop(1, 'rgb(0 0 0 / 94%)');
  context.fillStyle = shade;
  context.fillRect(0, 0, WIDTH, HEIGHT);
  drawCeiling(context);
  return { story, cover, shots };
}

/** Dibuja el instante «time», en segundos. Con el mismo instante sale siempre la misma imagen. */
export function drawFrame(context: CanvasRenderingContext2D, art: Art, time: number) {
  const { story } = art;
  const scene = story.scenes.findLast(({ start }) => start <= time) ?? story.scenes[0]!;
  const elapsed = time - scene.start;
  switch (scene.name) {
    case 'intro':
      return drawIntro(context, art, elapsed);
    case 'before':
      return drawShot(context, art, story.before, (ZOOM * elapsed) / scene.length);
    case 'process':
      return drawShot(context, art, scene.shot!, ZOOM * (1 - easeOut(elapsed / scene.length)));
    case 'reveal':
      return drawReveal(context, art, scene, elapsed);
    case 'figures':
      return drawFigures(context, art, elapsed);
    case 'final':
      return drawFinal(context, art, elapsed);
  }
}

/** El título se lee desde el primer fotograma, que es el que las redes suelen usar de portada. */
function drawIntro(context: CanvasRenderingContext2D, { story, cover }: Art, elapsed: number) {
  context.drawImage(cover, 0, 0);
  const rise = 26 * (1 - easeOut(elapsed / 0.8));
  setFont(context, 58);
  context.fillStyle = ACCENT;
  context.fillText('Antes y después', MARGIN, 860 + rise);
  const title = fit(context, story.title, WIDTH - 2 * MARGIN, 150, 84, 4);
  context.fillStyle = TEXT;
  const bottom = drawLines(context, title, MARGIN, 900 + rise);
  context.fillStyle = ACCENT;
  context.fillRect(MARGIN, bottom + 44, (WIDTH - 2 * MARGIN) * easeOut(elapsed / 1.4), 8);
  context.fillStyle = SOFT;
  drawLines(context, fit(context, story.car, WIDTH - 2 * MARGIN, 58, 40, 2), MARGIN, bottom + 80);
}

function drawShot(context: CanvasRenderingContext2D, { story, shots }: Art, shot: Shot, zoom: number) {
  const { photo, backdrop } = shots.get(shot.photoId)!;
  const slot = slotOf(story.ratio);
  const bottom = slot.y + slot.height;
  context.drawImage(backdrop, 0, 0, WIDTH, HEIGHT);

  context.save();
  context.beginPath();
  context.rect(slot.x, slot.y, slot.width, slot.height);
  context.clip();
  const [width, height] = [slot.width * (1 + zoom), slot.height * (1 + zoom)];
  context.drawImage(photo, slot.x - (width - slot.width) / 2, slot.y - (height - slot.height) / 2, width, height);
  context.restore();
  context.fillStyle = ACCENT;
  context.fillRect(0, slot.y - 6, WIDTH, 6);
  context.fillRect(0, bottom, WIDTH, 6);

  setFont(context, 38);
  context.fillStyle = SOFT;
  context.textAlign = 'right';
  context.fillText(shot.date, WIDTH - MARGIN, slot.y - 40);
  context.textAlign = 'left';
  // Al lado de la fecha, que puede ser larga.
  const space = WIDTH - 2 * MARGIN - context.measureText(shot.date).width - 36;
  context.fillStyle = shot === story.after ? ACCENT : TEXT;
  context.fillText(fit(context, shot.label, space, 84, 40, 1).lines[0]!, MARGIN, slot.y - 40);
  context.fillStyle = SOFT;
  context.fillText(fit(context, story.car, WIDTH - 2 * MARGIN, 44, 44, 1).lines[0]!, MARGIN, bottom + 80);
}

/** Una luz ámbar cruza la imagen y deja detrás el coche terminado. */
function drawReveal(context: CanvasRenderingContext2D, art: Art, scene: Scene, elapsed: number) {
  const { before, after } = art.story;
  const progress = easeInOut((elapsed - WIPE_START) / WIPE_LENGTH);
  if (progress < 1) {
    drawShot(context, art, before, ZOOM);
  }
  if (progress === 0) {
    return;
  }
  const edge = WIDTH * progress;
  context.save();
  context.beginPath();
  context.rect(0, 0, edge, HEIGHT);
  context.clip();
  drawShot(context, art, after, ZOOM * (1 - easeOut((elapsed - WIPE_START) / (scene.length - WIPE_START))));
  context.restore();
  if (progress < 1) {
    const glow = context.createLinearGradient(edge - 130, 0, edge + 60, 0);
    glow.addColorStop(0, 'rgb(255 179 0 / 0%)');
    glow.addColorStop(0.68, 'rgb(255 217 128 / 75%)');
    glow.addColorStop(1, 'rgb(255 179 0 / 0%)');
    context.fillStyle = glow;
    context.fillRect(edge - 130, 0, 190, HEIGHT);
    context.fillStyle = '#fff6df';
    context.fillRect(edge - 4, 0, 8, HEIGHT);
  }
}

function drawFigures(context: CanvasRenderingContext2D, { story, shots }: Art, elapsed: number) {
  context.drawImage(shots.get(story.after.photoId)!.backdrop, 0, 0, WIDTH, HEIGHT);
  const { stats, names, more } = story;
  const rows = more > 0 ? [...names, more === 1 ? 'y 1 más' : `y ${more} más`] : names;
  const statHeight = 250;
  const rowHeight = 78;
  const height = stats.length * statHeight + (rows.length > 0 ? 40 + rows.length * rowHeight : 0);
  let y = Math.max(250, CENTER - height / 2);
  let order = 0;

  // Cada línea entra desde la izquierda, un poco después que la anterior.
  const enter = (draw: () => void) => {
    const progress = easeOut((elapsed - 0.12 * order++) / 0.5);
    context.save();
    context.globalAlpha = progress;
    context.translate(-60 * (1 - progress), 0);
    draw();
    context.restore();
  };

  for (const { value, label } of stats) {
    enter(() => {
      const text = fit(context, value, WIDTH - 2 * MARGIN, 170, 90, 1);
      context.fillStyle = ACCENT;
      context.fillText(text.lines[0]!, MARGIN, y + 140);
      setFont(context, 50);
      context.fillStyle = TEXT;
      context.fillText(label, MARGIN, y + 200);
    });
    y += statHeight;
  }
  y += 40;
  for (const name of rows) {
    enter(() => {
      context.fillStyle = ACCENT;
      context.fillRect(MARGIN, y + 12, 8, 44);
      context.fillStyle = TEXT;
      const text = fit(context, name, WIDTH - 2 * MARGIN - 36, 46, 46, 1);
      context.fillText(text.lines[0]!, MARGIN + 36, y + 50);
    });
    y += rowHeight;
  }
}

/** Las dos fotos juntas, para quien pare el vídeo a comparar. */
function drawFinal(context: CanvasRenderingContext2D, { story, shots }: Art, elapsed: number) {
  context.drawImage(shots.get(story.after.photoId)!.backdrop, 0, 0, WIDTH, HEIGHT);
  const away = 1 - easeOut(elapsed / 0.6);
  const boxes = finalBoxes(story.ratio);
  [story.before, story.after].forEach((shot, i) => {
    const box = boxes[i]!;
    const x = box.x + (i === 0 ? -1 : 1) * away * WIDTH;
    context.drawImage(shots.get(shot.photoId)!.half, x, box.y, box.width, box.height);
    const shade = context.createLinearGradient(0, box.y + box.height - 170, 0, box.y + box.height);
    shade.addColorStop(0, 'rgb(0 0 0 / 0%)');
    shade.addColorStop(1, 'rgb(0 0 0 / 80%)');
    context.fillStyle = shade;
    context.fillRect(x, box.y + box.height - 170, box.width, 170);
    setFont(context, 60);
    context.fillStyle = i === 0 ? TEXT : ACCENT;
    context.fillText(shot.label, x + (box.width === WIDTH ? MARGIN : 40), box.y + box.height - 36);
  });

  const bottom = boxes[1].y + boxes[1].height;
  context.globalAlpha = 1 - away;
  context.fillStyle = TEXT;
  const end = drawLines(context, fit(context, story.title, WIDTH - 2 * MARGIN, 72, 52, 2), MARGIN, bottom + 30);
  setFont(context, 40);
  context.fillStyle = SOFT;
  context.fillText('Hecho con BuildMyCar', MARGIN, end + 60);
  context.globalAlpha = 1;
}

/** Hueco de las fotos: siempre a todo el ancho. */
export function slotOf(ratio: number): Box {
  const height = Math.round(WIDTH / ratio);
  return { x: 0, y: CENTER - height / 2, width: WIDTH, height };
}

/** En la comparación final, las fotos apaisadas van una sobre otra y las verticales, una al lado de otra. */
export function finalBoxes(ratio: number): [Box, Box] {
  const gap = 12;
  if (ratio >= 1.1) {
    const height = 600;
    return [
      { x: 0, y: 200, width: WIDTH, height },
      { x: 0, y: 200 + height + gap, width: WIDTH, height },
    ];
  }
  const width = (WIDTH - gap) / 2;
  return [
    { x: 0, y: 340, width, height: 960 },
    { x: width + gap, y: 340, width, height: 960 },
  ];
}

function newCanvas(width: number, height: number) {
  const canvas = document.createElement('canvas');
  canvas.width = Math.round(width);
  canvas.height = Math.round(height);
  const context = canvas.getContext('2d')!;
  context.imageSmoothingQuality = 'high';
  return { canvas, context };
}

/** Recorta el centro de la imagen, sin deformarla. */
function crop(image: ImageBitmap | HTMLCanvasElement, width: number, height: number) {
  const { canvas, context } = newCanvas(width, height);
  const scale = Math.max(canvas.width / image.width, canvas.height / image.height);
  const [w, h] = [image.width * scale, image.height * scale];
  context.drawImage(image, (canvas.width - w) / 2, (canvas.height - h) / 2, w, h);
  return canvas;
}

function backdropOf(image: ImageBitmap) {
  // Encoger y agrandar desenfoca en cualquier navegador; el filtro «blur» no existe en Safari.
  let blurred = crop(image, 270, 480);
  for (const size of [90, 27, 90, 270]) {
    blurred = crop(blurred, size, (size * 16) / 9);
  }
  const { canvas, context } = newCanvas(WIDTH, HEIGHT);
  context.drawImage(blurred, 0, 0, WIDTH, HEIGHT);
  context.fillStyle = 'rgb(6 4 2 / 74%)';
  context.fillRect(0, 0, WIDTH, HEIGHT);
  const lamp = context.createRadialGradient(WIDTH / 2, 0, 0, WIDTH / 2, 0, 900);
  lamp.addColorStop(0, 'rgb(255 179 0 / 28%)');
  lamp.addColorStop(1, 'rgb(255 179 0 / 0%)');
  context.fillStyle = lamp;
  context.fillRect(0, 0, WIDTH, HEIGHT);
  drawCeiling(context);
  return canvas;
}

/** Las mismas luces de taller que la entrada de la web. */
function drawCeiling(context: CanvasRenderingContext2D) {
  const ceiling = new Path2D(CEILING);
  context.save();
  context.beginPath();
  context.rect(0, 0, WIDTH, 170);
  context.clip();
  context.lineJoin = 'round';
  for (const [width, color] of [
    [30, 'rgb(255 179 0 / 7%)'],
    [18, 'rgb(255 179 0 / 13%)'],
    [9, 'rgb(255 179 0 / 40%)'],
    [3.5, '#ffe9b5'],
  ] as const) {
    context.lineWidth = width;
    context.strokeStyle = color;
    context.stroke(ceiling);
  }
  context.restore();
}

function setFont(context: CanvasRenderingContext2D, size: number) {
  context.font = `700 ${size}px "Saira Variable", sans-serif`;
}

interface Lines {
  lines: string[];
  size: number;
}

/** Parte el texto en líneas y lo encoge hasta que quepa; si ni así cabe, acaba en puntos suspensivos. */
export function fit(
  context: CanvasRenderingContext2D,
  text: string,
  maxWidth: number,
  size: number,
  minSize: number,
  maxLines: number,
): Lines {
  for (let current = size; ; current = Math.max(minSize, current * 0.92)) {
    setFont(context, current);
    const lines = wrap(context, text, maxWidth);
    const fits = lines.length <= maxLines && lines.every((line) => context.measureText(line).width <= maxWidth);
    if (fits) {
      return { lines: balance(context, text, maxWidth, lines), size: current };
    }
    if (current === minSize) {
      const kept = lines.slice(0, maxLines);
      const cut = lines.length > maxLines;
      return {
        lines: kept.map((line, i) => shorten(context, line, maxWidth, cut && i === maxLines - 1)),
        size: current,
      };
    }
  }
}

function wrap(context: CanvasRenderingContext2D, text: string, maxWidth: number) {
  const lines: string[] = [];
  for (const word of text.split(/\s+/)) {
    const joined = lines.length > 0 ? `${lines.at(-1)} ${word}` : word;
    if (lines.length > 0 && context.measureText(joined).width <= maxWidth) {
      lines[lines.length - 1] = joined;
    } else {
      lines.push(word);
    }
  }
  return lines;
}

/** Iguala el largo de las líneas, sin añadir ninguna, para no dejar una palabra suelta al final. */
function balance(context: CanvasRenderingContext2D, text: string, maxWidth: number, lines: string[]) {
  let best = lines;
  for (let width = maxWidth * 0.95; width > maxWidth / 3; width -= maxWidth * 0.05) {
    const narrower = wrap(context, text, width);
    if (narrower.length > lines.length || narrower.some((line) => context.measureText(line).width > width)) {
      break;
    }
    best = narrower;
  }
  return best;
}

function shorten(context: CanvasRenderingContext2D, line: string, maxWidth: number, cut: boolean) {
  if (!cut && context.measureText(line).width <= maxWidth) {
    return line;
  }
  const letters = [...line];
  while (letters.length > 1 && context.measureText(`${letters.join('')}…`).width > maxWidth) {
    letters.pop();
  }
  return `${letters.join('').trimEnd()}…`;
}

/** Escribe las líneas bajo «top», con la letra que dejó puesta fit, y devuelve dónde acaban. */
function drawLines(context: CanvasRenderingContext2D, { lines, size }: Lines, x: number, top: number) {
  lines.forEach((line, i) => context.fillText(line, x, top + size * (0.9 + i * 1.08)));
  return top + size * (0.9 + (lines.length - 1) * 1.08 + 0.12);
}

const clamp = (value: number) => Math.min(1, Math.max(0, value));
const easeOut = (value: number) => 1 - (1 - clamp(value)) ** 3;
const easeInOut = (value: number) => {
  const x = clamp(value);
  return x < 0.5 ? 4 * x ** 3 : 1 - (-2 * x + 2) ** 3 / 2;
};
