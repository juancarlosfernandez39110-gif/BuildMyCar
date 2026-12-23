import { useState } from 'react';
import { api } from '../api/client';
import { REPORT_REASONS, type ReportReason } from '../api/types';
import { Dialog } from '../ui/Dialog';
import { Form, Select, TextArea, textOrNull } from '../ui/Form';
import { useSubmit } from '../ui/useSubmit';

/** Denuncia un build o un perfil; «path» es su ruta en la API. */
export function ReportButton({ path }: { path: string }) {
  const [open, setOpen] = useState(false);
  const [sent, setSent] = useState(false);
  const [reason, setReason] = useState<ReportReason | ''>('');
  const [details, setDetails] = useState('');
  const form = useSubmit();

  const send = () =>
    form.run(async () => {
      await api.post(`${path}/reports`, { reason: reason || null, details: textOrNull(details) });
      setSent(true);
      setOpen(false);
    });

  if (sent) {
    return (
      <p className="soft" role="status">
        Denuncia enviada. Gracias por avisar.
      </p>
    );
  }
  return (
    <>
      <button className="button button-quiet" type="button" onClick={() => setOpen(true)}>
        Denunciar
      </button>
      {open && (
        <Dialog title="Denunciar" onClose={() => !form.busy && setOpen(false)}>
          <Form form={form} onSubmit={send} submitLabel="Enviar denuncia">
            <Select
              label="¿Qué ocurre?"
              name="reason"
              options={REPORT_REASONS}
              empty="Elige un motivo"
              errors={form.fieldErrors}
              value={reason}
              onChange={setReason}
            />
            <TextArea
              label="Explícalo (opcional)"
              name="details"
              maxLength={500}
              errors={form.fieldErrors}
              value={details}
              onChange={setDetails}
            />
          </Form>
          <button className="link link-center" type="button" disabled={form.busy} onClick={() => setOpen(false)}>
            Cancelar
          </button>
        </Dialog>
      )}
    </>
  );
}
