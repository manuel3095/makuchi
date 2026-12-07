import { cleanup, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

// Se reemplaza la capa de servicios para probar las pantallas sin la API
vi.mock('../services/api.js', async (original) => {
  const real = await original();
  return {
    ...real,
    productosApi: { listar: vi.fn(), categorias: vi.fn() },
    clientesApi: { listar: vi.fn(), obtener: vi.fn(), crear: vi.fn(), actualizar: vi.fn(), desactivar: vi.fn(), estadoCuenta: vi.fn() },
    ventasApi: { registrar: vi.fn(), obtener: vi.fn(), delDia: vi.fn() },
    fiadosApi: { registrar: vi.fn(), pendientes: vi.fn(), resolver: vi.fn() },
    abonosApi: { registrar: vi.fn() },
    panelApi: { obtener: vi.fn() }
  };
});

const api = await import('../services/api.js');
const { SesionProvider } = await import('../context/SesionContext.jsx');
const Productos = (await import('../pages/Productos.jsx')).default;
const Panel = (await import('../pages/Panel.jsx')).default;
const Clientes = (await import('../pages/Clientes.jsx')).default;
const NuevoFiado = (await import('../pages/NuevoFiado.jsx')).default;
const RegistrarAbono = (await import('../pages/RegistrarAbono.jsx')).default;
const EstadoCuenta = (await import('../pages/EstadoCuenta.jsx')).default;
const NuevaVenta = (await import('../pages/NuevaVenta.jsx')).default;
const VentasDia = (await import('../pages/VentasDia.jsx')).default;
const Autorizaciones = (await import('../pages/Autorizaciones.jsx')).default;

const ROSA = { idCliente: 1, nombre: 'Rosa Pérez', apodo: 'La del 12', telefono: '3005550000', cupo: 150000, saldo: 8500, disponible: 141500 };
const ARROZ = { idProducto: 1, nombre: 'Arroz Diana 500 g', categoria: 'Víveres', unidadVenta: 'UNIDAD', precioVenta: 3200, existencia: 28, existenciaMinima: 10 };
const LECHE = { idProducto: 4, nombre: 'Leche 1 L', categoria: 'Lácteos', unidadVenta: 'UNIDAD', precioVenta: 4600, existencia: 5, existenciaMinima: 6 };

function montar(elemento, ruta = '/', patron = '/') {
  return render(
    <MemoryRouter initialEntries={[ruta]}>
      <SesionProvider>
        <Routes>
          <Route path={patron} element={elemento} />
          <Route path="*" element={<p>Otra pantalla</p>} />
        </Routes>
      </SesionProvider>
    </MemoryRouter>
  );
}

beforeEach(() => sessionStorage.setItem('makuchi_sesion', JSON.stringify({ token: 't', nombre: 'Leiner Cataño', rol: 'ADMINISTRADOR' })));
afterEach(() => { cleanup(); vi.clearAllMocks(); sessionStorage.clear(); });

describe('Productos (HU-13)', () => {
  it('marca en el mínimo los productos con existencia igual o menor que la mínima', async () => {
    api.productosApi.listar.mockResolvedValue([ARROZ, LECHE]);
    montar(<Productos />);
    expect(await screen.findByText('Leche 1 L')).toBeInTheDocument();
    expect(screen.getByText('En el mínimo')).toBeInTheDocument();
    expect(screen.getByText('Normal')).toBeInTheDocument();
  });
});

describe('Panel del día (HU-21)', () => {
  it('muestra los totales por medio de pago, la cartera y las alertas', async () => {
    api.panelApi.obtener.mockResolvedValue({ ventasEfectivo: 13000, ventasNequi: 10000, ventasDaviplata: 0, cartera: 111700, alertasExistencia: [LECHE], fiadosPendientes: 1 });
    montar(<Panel />);
    expect(await screen.findByText('$ 13.000')).toBeInTheDocument();
    expect(screen.getByText('$ 111.700')).toBeInTheDocument();
    expect(screen.getByText('Leche 1 L')).toBeInTheDocument();
  });
  it('muestra el error de la API', async () => {
    api.panelApi.obtener.mockRejectedValue(new Error('No tiene permiso.'));
    montar(<Panel />);
    expect(await screen.findByText('No tiene permiso.')).toBeInTheDocument();
  });
});

describe('Clientes (HU-03)', () => {
  it('lista los clientes y muestra las opciones del administrador', async () => {
    api.clientesApi.listar.mockResolvedValue([ROSA]);
    montar(<Clientes />);
    expect(await screen.findByText('Rosa Pérez')).toBeInTheDocument();
    expect(screen.getByText('$ 141.500')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Nuevo cliente/ })).toBeInTheDocument();
  });
  it('oculta las opciones del administrador al vendedor', async () => {
    sessionStorage.setItem('makuchi_sesion', JSON.stringify({ token: 't', nombre: 'Colaborador 1', rol: 'VENDEDOR' }));
    api.clientesApi.listar.mockResolvedValue([ROSA]);
    montar(<Clientes />);
    await screen.findByText('Rosa Pérez');
    expect(screen.queryByRole('link', { name: /Nuevo cliente/ })).toBeNull();
    expect(screen.queryByRole('button', { name: 'Desactivar' })).toBeNull();
  });
});

describe('Registrar fiado (HU-04)', () => {
  it('avisa que el fiado queda pendiente cuando supera el cupo disponible', async () => {
    api.clientesApi.obtener.mockResolvedValue(ROSA);
    montar(<NuevoFiado />, '/clientes/1/fiado', '/clientes/:id/fiado');
    await userEvent.type(await screen.findByLabelText('Valor del fiado *'), '200000');
    expect(screen.getByText(/pendiente de autorización/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Enviar a autorización' })).toBeEnabled();
  });
  it('registra un fiado dentro del cupo', async () => {
    api.clientesApi.obtener.mockResolvedValue(ROSA);
    api.fiadosApi.registrar.mockResolvedValue({ idFiado: 9, estado: 'VIGENTE' });
    montar(<NuevoFiado />, '/clientes/1/fiado', '/clientes/:id/fiado');
    await userEvent.type(await screen.findByLabelText('Valor del fiado *'), '12000');
    expect(screen.getByText('Dentro del cupo disponible.')).toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Registrar fiado' }));
    expect(api.fiadosApi.registrar).toHaveBeenCalledWith({ idCliente: 1, valor: 12000 });
    expect(await screen.findByText('Otra pantalla')).toBeInTheDocument();
  });
});

describe('Registrar abono (HU-05)', () => {
  it('no permite abonar más que el saldo', async () => {
    api.clientesApi.obtener.mockResolvedValue(ROSA);
    montar(<RegistrarAbono />, '/clientes/1/abono', '/clientes/:id/abono');
    await userEvent.type(await screen.findByLabelText('Valor del abono *'), '20000');
    await userEvent.click(screen.getByRole('button', { name: 'Guardar abono' }));
    expect(screen.getByText(/no mayor que el saldo/)).toBeInTheDocument();
    expect(api.abonosApi.registrar).not.toHaveBeenCalled();
  });
  it('exige el comprobante para Nequi y registra el abono', async () => {
    api.clientesApi.obtener.mockResolvedValue(ROSA);
    api.abonosApi.registrar.mockResolvedValue({});
    montar(<RegistrarAbono />, '/clientes/1/abono', '/clientes/:id/abono');
    await userEvent.type(await screen.findByLabelText('Valor del abono *'), '5000');
    await userEvent.selectOptions(screen.getByLabelText('Medio de pago *'), 'NEQUI');
    await userEvent.click(screen.getByRole('button', { name: 'Guardar abono' }));
    expect(screen.getByText('Escriba el número de comprobante.')).toBeInTheDocument();
    await userEvent.type(screen.getByLabelText('N.° de comprobante'), 'M1');
    await userEvent.click(screen.getByRole('button', { name: 'Guardar abono' }));
    expect(api.abonosApi.registrar).toHaveBeenCalledWith({ idCliente: 1, valor: 5000, medioPago: 'NEQUI', numeroComprobante: 'M1' });
  });
});

describe('Estado de cuenta (HU-06)', () => {
  it('muestra el saldo y los movimientos', async () => {
    api.clientesApi.estadoCuenta.mockResolvedValue({ cliente: ROSA, movimientos: [
      { fecha: '2025-12-05T14:10:00', tipo: 'Fiado', valor: 13500, saldo: 13500 },
      { fecha: '2025-12-05T22:00:00', tipo: 'Abono (nequi)', valor: -5000, saldo: 8500 }], pendientes: [] });
    montar(<EstadoCuenta />, '/clientes/1/estado-cuenta', '/clientes/:id/estado-cuenta');
    expect(await screen.findByTestId('saldo')).toHaveTextContent('$ 8.500');
    expect(screen.getByText('05/12/2025 14:10')).toBeInTheDocument();
  });
});

describe('Nueva venta (HU-09)', () => {
  it('calcula el total y el vuelto y registra la venta con pago combinado', async () => {
    api.clientesApi.listar.mockResolvedValue([]);
    api.productosApi.listar.mockResolvedValue([ARROZ]);
    api.ventasApi.registrar.mockResolvedValue({ idVenta: 7 });
    montar(<NuevaVenta />);
    await userEvent.type(screen.getByLabelText(/Buscar producto/), 'arroz');
    await userEvent.click(await screen.findByRole('button', { name: /Arroz Diana 500 g/ }));
    await userEvent.tripleClick(screen.getByLabelText('Cantidad de Arroz Diana 500 g'));
    await userEvent.keyboard('2');
    expect(screen.getByTestId('total')).toHaveTextContent('$ 6.400');
    await userEvent.type(screen.getByLabelText('Efectivo'), '4000');
    await userEvent.type(screen.getByLabelText('Efectivo recibido'), '5000');
    await userEvent.type(screen.getByLabelText('Nequi'), '2400');
    await userEvent.type(screen.getByLabelText(/N.° de comprobante/), 'M9');
    expect(screen.getByTestId('vuelto')).toHaveTextContent('$ 1.000');
    await userEvent.click(screen.getByRole('button', { name: 'Confirmar venta' }));
    await waitFor(() => expect(api.ventasApi.registrar).toHaveBeenCalled());
    expect(api.ventasApi.registrar.mock.calls[0][0].pagos).toEqual([
      { medioPago: 'EFECTIVO', valor: 4000, valorRecibido: 5000 }, { medioPago: 'NEQUI', valor: 2400, numeroComprobante: 'M9' }]);
  });
});

describe('Ventas del día (HU-10)', () => {
  it('lista las ventas del día', async () => {
    api.ventasApi.delDia.mockResolvedValue([{ idVenta: 3, fecha: '2025-12-05T16:32:00', total: 11500, estado: 'VIGENTE',
      pagos: [{ medioPago: 'EFECTIVO', valor: 6500 }, { medioPago: 'NEQUI', valor: 5000 }] }]);
    montar(<VentasDia />);
    expect(await screen.findByText('V-3')).toBeInTheDocument();
  });
});

describe('Autorizaciones (HU-07)', () => {
  it('autoriza un fiado pendiente', async () => {
    api.fiadosApi.pendientes.mockResolvedValueOnce([{ idFiado: 5, fecha: '2025-12-05T23:00:00', nombreCliente: 'Luis Gómez', cliente: 'Luis Gómez', valor: 120000, cupo: 100000, saldo: 0 }]).mockResolvedValue([]);
    api.fiadosApi.resolver.mockResolvedValue({});
    montar(<Autorizaciones />);
    await userEvent.click(await screen.findByRole('button', { name: 'Autorizar' }));
    expect(api.fiadosApi.resolver).toHaveBeenCalledWith(5, true);
  });
});
