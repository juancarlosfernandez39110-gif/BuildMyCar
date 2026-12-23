import { useId, type FormEvent, type InputHTMLAttributes, type ReactNode } from 'react';
import type { FieldErrors, useSubmit } from './useSubmit';

interface FormProps {
  form: ReturnType<typeof useSubmit>;
  onSubmit: () => void;
  submitLabel?: string;
  children: ReactNode;
}

export function Form({ form, onSubmit, submitLabel = 'Guardar', children }: FormProps) {
  function submit(event: FormEvent) {
    event.preventDefault();
    onSubmit();
  }

  // noValidate: los mensajes son los de la API, no los del navegador, que pueden salir en otro idioma.
  return (
    <form className="form" onSubmit={submit} noValidate>
      {children}
      {form.error && (
        <p className="error" role="alert">
          {form.error}
        </p>
      )}
      <button className="button button-wide" type="submit" disabled={form.busy}>
        {form.busy ? 'Un momento…' : submitLabel}
      </button>
    </form>
  );
}

export interface FieldProps {
  label: string;
  name: string;
  errors: FieldErrors;
  help?: string;
}

export function useField({ name, errors, help }: FieldProps) {
  const id = useId();
  const error = errors[name];
  const note = error ?? help;
  return {
    control: {
      id,
      name,
      'aria-invalid': error ? true : undefined,
      'aria-describedby': note ? `${id}-note` : undefined,
    },
    note: note && (
      <p className={error ? 'error' : 'soft'} id={`${id}-note`}>
        {note}
      </p>
    ),
  };
}

interface TextFieldProps
  extends FieldProps,
    Omit<InputHTMLAttributes<HTMLInputElement>, 'name' | 'value' | 'onChange' | 'id'> {
  value: string;
  onChange: (value: string) => void;
}

export function TextField({ label, name, errors, help, value, onChange, ...input }: TextFieldProps) {
  const field = useField({ label, name, errors, help });
  return (
    <div className="field">
      <label htmlFor={field.control.id}>{label}</label>
      <input type="text" {...input} {...field.control} value={value} onChange={(e) => onChange(e.target.value)} />
      {field.note}
    </div>
  );
}

interface TextAreaProps extends FieldProps {
  value: string;
  maxLength: number;
  onChange: (value: string) => void;
}

export function TextArea({ label, name, errors, help, value, maxLength, onChange }: TextAreaProps) {
  const field = useField({ label, name, errors, help });
  return (
    <div className="field">
      <label htmlFor={field.control.id}>{label}</label>
      <textarea
        {...field.control}
        rows={4}
        maxLength={maxLength}
        value={value}
        onChange={(e) => onChange(e.target.value)}
      />
      {field.note}
    </div>
  );
}

interface SelectProps<T extends string> extends FieldProps {
  value: T | '';
  options: Record<T, string>;
  /** Texto de la opción vacía; sin él, no se puede dejar sin elegir. */
  empty?: string;
  onChange: (value: T | '') => void;
}

export function Select<T extends string>({
  label,
  name,
  errors,
  help,
  value,
  options,
  empty,
  onChange,
}: SelectProps<T>) {
  const field = useField({ label, name, errors, help });
  return (
    <div className="field">
      <label htmlFor={field.control.id}>{label}</label>
      <select {...field.control} value={value} onChange={(e) => onChange(e.target.value as T | '')}>
        {empty !== undefined && <option value="">{empty}</option>}
        {(Object.entries(options) as [T, string][]).map(([key, text]) => (
          <option key={key} value={key}>
            {text}
          </option>
        ))}
      </select>
      {field.note}
    </div>
  );
}

/** Un texto vacío equivale a no enviarlo. */
export const textOrNull = (text: string) => text.trim() || null;

export const INVALID_COST = 'Escribe un importe como 120 o 120,50';
