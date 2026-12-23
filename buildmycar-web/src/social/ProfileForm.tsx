import { useState } from 'react';
import { api } from '../api/client';
import type { OwnProfile } from '../api/types';
import { Form, TextArea, TextField, textOrNull } from '../ui/Form';
import { useSubmit } from '../ui/useSubmit';

interface ProfileFormProps {
  profile: OwnProfile | null;
  onSaved: (profile: OwnProfile) => void;
}

export function ProfileForm({ profile, onSaved }: ProfileFormProps) {
  const form = useSubmit();
  const [username, setUsername] = useState(profile?.username ?? '');
  const [bio, setBio] = useState(profile?.bio ?? '');

  const save = () =>
    form.run(async () => {
      onSaved(await api.put<OwnProfile>('/profile', { username: textOrNull(username), bio: textOrNull(bio) }));
    });

  return (
    <Form form={form} onSubmit={save} submitLabel={profile ? 'Guardar' : 'Crear perfil público'}>
      <TextField
        label="Nombre de usuario"
        name="username"
        maxLength={20}
        autoCapitalize="none"
        autoComplete="off"
        spellCheck={false}
        help="Entre 3 y 20 letras sin tildes, números o guiones bajos. No uses tu correo."
        errors={form.fieldErrors}
        value={username}
        onChange={setUsername}
      />
      <TextArea
        label="Presentación (opcional)"
        name="bio"
        maxLength={300}
        errors={form.fieldErrors}
        value={bio}
        onChange={setBio}
      />
    </Form>
  );
}
