import { useEffect, useRef, useState, type KeyboardEvent } from 'react';
import { useField, type FieldProps } from './Form';
import { matching } from './suggestions';

interface SuggestFieldProps extends FieldProps {
  value: string;
  maxLength: number;
  options: string[];
  onChange: (value: string) => void;
}

/** Campo de texto que sugiere opciones. También se puede escribir algo que no esté entre ellas. */
export function SuggestField({ label, name, errors, help, value, maxLength, options, onChange }: SuggestFieldProps) {
  const field = useField({ label, name, errors, help });
  const [open, setOpen] = useState(false);
  // Al abrir la lista sin escribir se enseña entera, aunque el campo ya tenga algo.
  const [typed, setTyped] = useState(false);
  const [active, setActive] = useState(-1);
  const activeOption = useRef<HTMLLIElement>(null);
  const shown = open ? matching(options, typed ? value : '') : [];
  const listId = `${field.control.id}-list`;
  const optionId = (index: number) => `${field.control.id}-option-${index}`;

  // Con llaves: en los navegadores recientes scrollIntoView devuelve una promesa, y React espera una función o nada.
  useEffect(() => {
    activeOption.current?.scrollIntoView({ block: 'nearest' });
  }, [active]);

  function show(afterTyping: boolean) {
    setOpen(true);
    setTyped(afterTyping);
    setActive(-1);
  }

  function choose(option: string) {
    onChange(option);
    setOpen(false);
  }

  function onKeyDown(event: KeyboardEvent) {
    if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
      event.preventDefault();
      if (!open) {
        show(false);
      } else if (shown.length > 0) {
        const step = event.key === 'ArrowDown' ? 1 : -1;
        setActive(active < 0 && step < 0 ? shown.length - 1 : (active + step + shown.length) % shown.length);
      }
    } else if (event.key === 'Enter' && shown[active] !== undefined) {
      // Con una opción marcada, Intro la elige en lugar de enviar el formulario.
      event.preventDefault();
      choose(shown[active]);
    } else if (event.key === 'Escape') {
      setOpen(false);
    }
  }

  return (
    <div className="field">
      <label htmlFor={field.control.id}>{label}</label>
      <div className="suggest">
        <input
          {...field.control}
          type="text"
          role="combobox"
          autoComplete="off"
          aria-autocomplete="list"
          aria-expanded={shown.length > 0}
          aria-controls={shown.length > 0 ? listId : undefined}
          aria-activedescendant={shown[active] !== undefined ? optionId(active) : undefined}
          maxLength={maxLength}
          value={value}
          onChange={(e) => {
            onChange(e.target.value);
            show(true);
          }}
          onClick={() => !open && show(false)}
          onBlur={() => setOpen(false)}
          onKeyDown={onKeyDown}
        />
        {shown.length > 0 && (
          // Sin preventDefault, pulsar en la lista quitaría el foco al campo y la cerraría antes de elegir.
          <ul id={listId} role="listbox" aria-label={label} onMouseDown={(e) => e.preventDefault()}>
            {shown.map((option, index) => (
              <li
                key={option}
                id={optionId(index)}
                ref={index === active ? activeOption : undefined}
                role="option"
                aria-selected={index === active}
                onClick={() => choose(option)}
              >
                {option}
              </li>
            ))}
          </ul>
        )}
      </div>
      {field.note}
    </div>
  );
}
