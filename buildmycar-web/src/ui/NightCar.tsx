import { useId } from 'react';

/** Coche genérico iluminado de noche. Es un dibujo propio que no representa ningún modelo real. */
const BODY =
  'M42 214C34 196 40 176 62 164C120 140 220 128 322 120C392 86 462 62 556 61C670 60 776 88 868 108L930 96L956 98L946 116L950 128C960 156 958 186 952 206C948 220 936 224 916 226L856 228A76 76 0 0 0 704 228L292 230A76 76 0 0 0 140 230L72 230C54 230 46 224 42 214Z';
const WINDOWS = 'M356 120C410 92 466 77 540 74L548 118Z M562 74C650 74 730 92 800 112L566 118Z';
const HEADLIGHT = 'M50 180C70 168 96 162 126 158L112 170L58 188Z';
const TAILLIGHT = 'M918 128L950 130L953 146L922 142Z';
const SPOKES = Array.from({ length: 10 }, (_, i) => {
  const angle = (i * Math.PI) / 5;
  const point = (radius: number, turn: number) =>
    `${(radius * Math.cos(angle + turn)).toFixed(1)} ${(radius * Math.sin(angle + turn)).toFixed(1)}`;
  return `M${point(10, 0)}L${point(44, -0.09)}M${point(10, 0.12)}L${point(44, 0.21)}`;
}).join('');

/** El dibujo solo, sin <svg>, en un lienzo de 1000 × 300. */
function CarShape({ id }: { id: string }) {
  return (
    <>
      <path d={BODY} fill={`url(#${id}-body)`} stroke={`url(#${id}-rim)`} strokeWidth="3" />
      <path d={WINDOWS} fill={`url(#${id}-glass)`} stroke="#ffb300" strokeOpacity=".33" />
      <path
        d="M70 176C240 150 420 144 620 144S880 138 946 140"
        fill="none"
        stroke="#ffd980"
        strokeOpacity=".6"
        strokeWidth="2"
      />
      <path d="M300 212L700 210" stroke="#ffb300" strokeOpacity=".33" strokeWidth="3" />
      <path d="M556 118C552 160 556 190 566 210M352 122C336 150 330 180 336 212" stroke="#000" strokeWidth="2" fill="none" />
      <ellipse cx="80" cy="174" rx="95" ry="46" fill={`url(#${id}-glow)`} />
      <path d={HEADLIGHT} fill="#fff3d0" />
      <path d={TAILLIGHT} fill="#ff4a26" stroke="#ff4a26" strokeOpacity=".3" strokeWidth="9" />
      {[216, 780].map((x) => (
        <g key={x} transform={`translate(${x} 226)`}>
          <circle r="62" fill="#050505" stroke={`url(#${id}-rim)`} strokeWidth="2" />
          <circle r="46" fill="#0d0b08" stroke="#c98a10" strokeWidth="2" />
          <path d={SPOKES} stroke="#b98a35" strokeWidth="2.6" />
          <circle r="8" fill="#ffb300" />
        </g>
      ))}
    </>
  );
}

function Lights({ id }: { id: string }) {
  return (
    <defs>
      <linearGradient id={`${id}-body`} x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stopColor="#4a3512" />
        <stop offset=".3" stopColor="#1c140a" />
        <stop offset=".62" stopColor="#080604" />
        <stop offset=".8" stopColor="#2a1d08" />
        <stop offset="1" stopColor="#050403" />
      </linearGradient>
      <linearGradient id={`${id}-rim`} x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stopColor="#ffd980" />
        <stop offset=".45" stopColor="#ffb300" stopOpacity=".55" />
        <stop offset="1" stopColor="#ffb300" stopOpacity=".08" />
      </linearGradient>
      <linearGradient id={`${id}-glass`} x1="0" y1="0" x2="1" y2="1">
        <stop offset="0" stopColor="#6d5524" />
        <stop offset=".4" stopColor="#0c0a07" />
      </linearGradient>
      <radialGradient id={`${id}-glow`}>
        <stop offset="0" stopColor="#ffb300" stopOpacity=".55" />
        <stop offset="1" stopColor="#ffb300" stopOpacity="0" />
      </radialGradient>
      <linearGradient id={`${id}-floor`} x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stopColor="#3a2706" />
        <stop offset="1" stopColor="#000" />
      </linearGradient>
    </defs>
  );
}

/** Ocupa el sitio de una foto que todavía no existe. */
export function NightCar({ label }: { label?: string }) {
  const id = useId();
  return (
    <svg
      className="night-car"
      viewBox="-110 -120 1220 560"
      role={label ? 'img' : undefined}
      aria-label={label}
      aria-hidden={!label}
    >
      <Lights id={id} />
      <ellipse cx="500" cy="290" rx="600" ry="110" fill={`url(#${id}-glow)`} opacity=".5" />
      <CarShape id={id} />
    </svg>
  );
}

/** Rejilla de luces hexagonales, como la de los talleres de detallado. */
export const CEILING = Array.from({ length: 18 }, (_, i) => {
  const column = Math.floor(i / 2) - 1;
  const [x, y] = [column * 174 - 40, (i % 2) * 87 + (column % 2 ? 44 : 0) - 10];
  const corners = Array.from({ length: 6 }, (_, corner) => {
    const angle = (corner * Math.PI) / 3;
    return `${(x + 116 * Math.cos(angle)).toFixed(1)} ${(y + 49 * Math.sin(angle)).toFixed(1)}`;
  });
  return `M${corners.join('L')}Z`;
}).join('');

/** Taller de noche con las luces encendidas: la escena de la entrada. */
export function Studio() {
  const id = useId();
  return (
    <div className="studio" aria-hidden="true">
      <svg className="studio-ceiling" viewBox="0 0 1230 200" preserveAspectRatio="xMidYMin slice">
        <g fill="none" stroke="#ffb300" strokeLinejoin="round">
          <path d={CEILING} strokeWidth="30" strokeOpacity=".07" />
          <path d={CEILING} strokeWidth="18" strokeOpacity=".13" />
          <path d={CEILING} strokeWidth="9" strokeOpacity=".4" />
          <path d={CEILING} strokeWidth="3.5" stroke="#ffe9b5" />
        </g>
      </svg>
      <svg className="studio-car" viewBox="-60 40 1120 480">
        <Lights id={id} />
        <rect x="-4000" y="262" width="9000" height="270" fill={`url(#${id}-floor)`} />
        <ellipse cx="500" cy="320" rx="720" ry="130" fill={`url(#${id}-glow)`} opacity=".7" />
        <g transform="matrix(1 0 0 -1 0 576)" opacity=".2">
          <CarShape id={id} />
        </g>
        <CarShape id={id} />
      </svg>
    </div>
  );
}
