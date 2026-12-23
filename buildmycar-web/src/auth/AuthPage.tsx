import { useState } from 'react';
import { api } from '../api/client';
import { session, useSessionExpired } from '../session/session';
import { Form, TextField } from '../ui/Form';
import { Page } from '../ui/Page';
import { Studio } from '../ui/NightCar';
import { useSubmit } from '../ui/useSubmit';

/** Inicio de sesión y creación de cuenta. Al entrar se abre la dirección que se había pedido. */
export function AuthPage() {
  const expired = useSessionExpired();
  const [registering, setRegistering] = useState(false);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const form = useSubmit();

  const submit = () =>
    form.run(async () => {
      // La contraseña se envía tal cual: los espacios pueden formar parte de ella.
      const credentials = { email: email.trim(), password };
      if (registering) {
        await api.post('/auth/register', credentials);
        // La cuenta ya existe: si fallara el inicio de sesión, no hay que volver a crearla.
        setRegistering(false);
      }
      const { accessToken } = await api.post<{ accessToken: string }>('/auth/login', credentials);
      session.open(accessToken);
    });

  return (
    <div className="auth">
      <Studio />
      <Page title="BuildMyCar" narrow>
        {expired && (
          <p className="notice" role="status">
            Tu sesión ha terminado. Vuelve a iniciar sesión.
          </p>
        )}
        <Form form={form} onSubmit={submit} submitLabel={registering ? 'Crear cuenta' : 'Iniciar sesión'}>
          <TextField
            label="Correo"
            name="email"
            type="email"
            autoComplete="email"
            errors={form.fieldErrors}
            value={email}
            onChange={setEmail}
          />
          <TextField
            label="Contraseña"
            name="password"
            type="password"
            autoComplete={registering ? 'new-password' : 'current-password'}
            help={registering ? 'Mínimo 8 caracteres' : undefined}
            errors={form.fieldErrors}
            value={password}
            onChange={setPassword}
          />
        </Form>
        <button
          className="link link-center"
          disabled={form.busy}
          onClick={() => {
            setRegistering(!registering);
            form.reject({});
          }}
        >
          {registering ? '¿Ya tienes cuenta? Inicia sesión' : '¿No tienes cuenta? Crea una'}
        </button>
      </Page>
    </div>
  );
}
