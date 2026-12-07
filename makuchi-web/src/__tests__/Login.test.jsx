import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import Login from '../pages/Login.jsx';
import { SesionProvider } from '../context/SesionContext.jsx';

const montar = () => render(<MemoryRouter><SesionProvider><Login /></SesionProvider></MemoryRouter>);
afterEach(() => { cleanup(); vi.restoreAllMocks(); });

describe('Login', () => {
  it('marca los campos vacíos como obligatorios', async () => {
    montar();
    await userEvent.click(screen.getByRole('button', { name: 'Ingresar' }));
    expect(screen.getByLabelText('Usuario')).toHaveClass('is-invalid');
    expect(screen.getByLabelText('Contraseña')).toHaveClass('is-invalid');
  });

  it('muestra el mensaje de la API cuando las credenciales son incorrectas', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(JSON.stringify({ estado: 401, mensaje: 'Usuario o contraseña incorrectos.' }), { status: 401 }));
    montar();
    await userEvent.type(screen.getByLabelText('Usuario'), 'vendedor1');
    await userEvent.type(screen.getByLabelText('Contraseña'), 'mala');
    await userEvent.click(screen.getByRole('button', { name: 'Ingresar' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Usuario o contraseña incorrectos.');
  });
});
