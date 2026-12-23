import { render } from '@testing-library/react';
import { BrowserRouter } from 'react-router';
import { vi } from 'vitest';
import { App } from '../App';
import { session } from '../session/session';

export interface Call {
  method: string;
  path: string;
  token: string | null;
  body: unknown;
}

type Answer = unknown | ((call: Call) => unknown);

export const reply = (status: number, body?: unknown) =>
  new Response(body === undefined ? null : JSON.stringify(body), { status });

/** Sustituye al servidor: responde a cada «GET /cars» con lo indicado y guarda las peticiones recibidas. */
export function fakeApi(answers: Record<string, Answer>) {
  const calls: Call[] = [];
  vi.stubGlobal('fetch', async (url: string, init: RequestInit) => {
    const call: Call = {
      method: init.method ?? 'GET',
      path: url.replace(/^\/api/, ''),
      token: new Headers(init.headers).get('Authorization'),
      body: typeof init.body === 'string' ? JSON.parse(init.body) : init.body,
    };
    calls.push(call);
    const key = `${call.method} ${call.path}`;
    if (!(key in answers)) {
      return reply(404, { detail: `Sin respuesta preparada: ${key}` });
    }
    const answer = answers[key];
    const result = typeof answer === 'function' ? answer(call) : answer;
    return result instanceof Response ? result : reply(200, result);
  });
  return calls;
}

export function open(path: string, token: string | null = 'token-1') {
  if (token) {
    session.open(token);
  }
  window.history.replaceState(null, '', path);
  render(
    <BrowserRouter>
      <App />
    </BrowserRouter>,
  );
}

export const car = {
  id: 1,
  brand: 'BMW',
  model: '325i E30',
  year: 1989,
  engine: '2.5 M20',
  licensePlate: null,
  notes: null,
  color: null,
  body: null,
  coverPhotoId: null,
};

export const project = { id: 2, carId: 1, name: 'Estética', coverPhotoId: null };

export const modification = {
  id: 3,
  projectId: 2,
  name: 'Llantas BBS',
  category: 'WHEELS',
  status: 'PLANNED',
  quantity: 4,
  plannedCost: 295,
  actualCost: null,
  plannedTotal: 1180,
  actualTotal: null,
};

export const totals = { plannedTotal: 200, spentTotal: 250.5, margin: -50.5, remainingToBuy: 0, usedPercent: 125.3 };
