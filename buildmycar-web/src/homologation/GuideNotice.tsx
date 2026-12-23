import { formatDate } from '../ui/format';
import type { Guide } from './types';

/** Alcance de la guía, siempre delante de sus consejos. */
export function GuideNotice() {
  return (
    <div className="notice">
      <p>
        <strong>Es una orientación, no un consejo legal.</strong> Vale para turismos matriculados en España. Quien
        decide es la ITV: pregunta en la tuya antes de comprar o montar la pieza.
      </p>
    </div>
  );
}

export function Steps() {
  return (
    <section className="guide-section">
      <h2>Cómo se tramita una reforma</h2>
      <ol className="steps">
        <li>Antes de comprar, pregunta en tu ITV si es reforma y qué papeles piden.</li>
        <li>Si hace falta proyecto técnico, encárgalo antes del montaje.</li>
        <li>Monta la pieza en un taller que te dé el certificado, y consigue el informe de conformidad.</li>
        <li>
          Lleva el coche a la ITV con los papeles. Una vez hecha la reforma, la ley da un máximo de quince días para
          presentarlo. Si todo está bien, la ITV la anota en tu ficha técnica.
        </li>
      </ol>
    </section>
  );
}

export function Sources({ guide }: { guide: Guide }) {
  return (
    <section className="guide-section">
      <h2>De dónde sale</h2>
      <p className="soft">Fuentes consultadas el {formatDate(guide.checkedOn)}. Pueden haber cambiado desde entonces.</p>
      <ul className="bullets">
        {guide.sources.map((source) => (
          <li key={source.url}>
            <a className="link" href={source.url} target="_blank" rel="noopener noreferrer">
              {source.title}
            </a>
          </li>
        ))}
      </ul>
    </section>
  );
}
