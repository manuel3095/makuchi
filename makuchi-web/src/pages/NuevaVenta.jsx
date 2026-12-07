import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { clientesApi, fiadosApi, productosApi, ventasApi } from '../services/api.js';
import { cantidad as conUnidad, pesos } from '../services/formato.js';
import { validarPago } from '../services/reglasVenta.js';

/** Registro de una venta con pagos combinados o pasada a fiado (RF05.1 a RF05.5). */
export default function NuevaVenta() {
  const navegar = useNavigate();
  const [busqueda, setBusqueda] = useState('');
  const [resultados, setResultados] = useState([]);
  const [carrito, setCarrito] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [idCliente, setIdCliente] = useState('');
  const [pagos, setPagos] = useState({ efectivo: 0, recibido: 0, nequi: 0, daviplata: 0, comprobante: '' });
  const [error, setError] = useState('');

  useEffect(() => {
    clientesApi.listar().then(setClientes).catch((e) => setError(e.message));
  }, []);

  // Busca productos cuando hay al menos 2 caracteres
  useEffect(() => {
    if (busqueda.trim().length < 2) { setResultados([]); return; }
    const temporizador = setTimeout(() => productosApi.listar(busqueda).then(setResultados).catch((e) => setError(e.message)), 250);
    return () => clearTimeout(temporizador);
  }, [busqueda]);

  const total = useMemo(() => carrito.reduce((t, i) => t + i.cantidad * i.precioVenta, 0), [carrito]);
  const errorPago = validarPago(total, pagos, carrito.length > 0);
  const vuelto = pagos.recibido > pagos.efectivo ? pagos.recibido - pagos.efectivo : 0;

  function agregar(producto) {
    setCarrito((actual) => {
      const existente = actual.find((i) => i.idProducto === producto.idProducto);
      if (existente) return actual.map((i) => (i === existente ? { ...i, cantidad: i.cantidad + 1 } : i));
      return [...actual, { ...producto, cantidad: 1 }];
    });
    setBusqueda('');
  }

  const cambiarCantidad = (id, valor) => setCarrito((a) => a.map((i) => (i.idProducto === id && valor > 0 ? { ...i, cantidad: valor } : i)));
  const quitar = (id) => setCarrito((a) => a.filter((i) => i.idProducto !== id));
  const cambiarPago = (campo) => (e) => setPagos({ ...pagos, [campo]: campo === 'comprobante' ? e.target.value : Number(e.target.value) || 0 });
  const items = () => carrito.map((i) => ({ idProducto: i.idProducto, cantidad: i.cantidad }));

  async function confirmar() {
    const lista = [];
    if (pagos.efectivo) lista.push({ medioPago: 'EFECTIVO', valor: pagos.efectivo, valorRecibido: pagos.recibido });
    if (pagos.nequi) lista.push({ medioPago: 'NEQUI', valor: pagos.nequi, numeroComprobante: pagos.comprobante });
    if (pagos.daviplata) lista.push({ medioPago: 'DAVIPLATA', valor: pagos.daviplata, numeroComprobante: pagos.comprobante });
    try {
      const venta = await ventasApi.registrar({ items: items(), pagos: lista });
      navegar('/ventas/' + venta.idVenta);
    } catch (e) { setError(e.message); }
  }

  async function pasarAFiado() {
    try {
      const fiado = await fiadosApi.registrar({ idCliente: Number(idCliente), valor: total, items: items() });
      navegar(`/clientes/${fiado.idCliente}/estado-cuenta?fiado=${fiado.estado}`);
    } catch (e) { setError(e.message); }
  }

  return (
    <>
      <h1 className="h3 text-mk mb-3">Nueva venta</h1>
      <Alerta>{error}</Alerta>
      <div className="row g-3">
        <div className="col-lg-7">
          <div className="card p-3">
            <label htmlFor="buscar" className="form-label">Buscar producto (nombre o código de barras)</label>
            <input id="buscar" className="form-control" placeholder="Ej.: arroz o 7702001…" autoComplete="off"
              value={busqueda} onChange={(e) => setBusqueda(e.target.value)} aria-describedby="ayudaBuscar" />
            <div id="ayudaBuscar" className="form-text">Escriba al menos 2 letras y elija el producto.</div>
            <div className="list-group mt-2">
              {resultados.slice(0, 6).map((p) => (
                <button type="button" key={p.idProducto} className="list-group-item list-group-item-action d-flex justify-content-between" onClick={() => agregar(p)}>
                  <span>{p.nombre} <small className="text-secondary">({conUnidad(p.existencia, p.unidadVenta)})</small></span>
                  <span className="text-nowrap">{pesos(p.precioVenta)}</span>
                </button>
              ))}
            </div>
            <h2 className="h6 mt-3">Productos de la venta</h2>
            <TablaDatos columnas={['Producto', 'Cantidad', 'Precio', 'Subtotal', '']} vacio="Aún no hay productos en la venta."
              filas={carrito.map((i) => [
                i.nombre,
                <input key="c" type="number" min="0.001" step={i.unidadVenta === 'UNIDAD' ? 1 : 0.5} className="form-control form-control-sm" style={{ width: 90 }}
                  aria-label={'Cantidad de ' + i.nombre} value={i.cantidad} onChange={(e) => cambiarCantidad(i.idProducto, Number(e.target.value))} />,
                pesos(i.precioVenta), pesos(i.cantidad * i.precioVenta),
                <button key="q" type="button" className="btn btn-sm btn-outline-alerta" onClick={() => quitar(i.idProducto)} aria-label={'Quitar ' + i.nombre}>
                  <i className="bi bi-x-lg" aria-hidden="true"></i>
                </button>
              ])} />
          </div>
        </div>
        <div className="col-lg-5">
          <div className="card p-3">
            <div className="d-flex justify-content-between align-items-center">
              <span className="fw-bold">Total</span><span className="fs-3 fw-bold text-mk" data-testid="total">{pesos(total)}</span>
            </div>
            <hr />
            {[['efectivo', 'Efectivo'], ['recibido', 'Efectivo recibido'], ['nequi', 'Nequi'], ['daviplata', 'Daviplata']].map(([campo, etiqueta]) => (
              <div className="mb-2" key={campo}>
                <label htmlFor={campo} className="form-label">{etiqueta}</label>
                <input id={campo} type="number" min="0" className="form-control" value={pagos[campo] || ''} onChange={cambiarPago(campo)} />
              </div>
            ))}
            <div className="mb-2">
              <label htmlFor="comprobante" className="form-label">N.° de comprobante (Nequi o Daviplata)</label>
              <input id="comprobante" className="form-control" value={pagos.comprobante} onChange={cambiarPago('comprobante')} />
            </div>
            <p className="mb-2">Vuelto: <strong data-testid="vuelto">{pesos(vuelto)}</strong></p>
            <Alerta tipo={errorPago ? 'error' : 'ok'}>{errorPago || 'Pago completo.'}</Alerta>
            <div className="d-grid gap-2">
              <button className="btn btn-mk btn-lg" type="button" disabled={!!errorPago} onClick={confirmar}>Confirmar venta</button>
              <label htmlFor="cliente" className="form-label mt-2 mb-0">Pasar a fiado de</label>
              <select id="cliente" className="form-select" value={idCliente} onChange={(e) => setIdCliente(e.target.value)}>
                <option value="">Seleccione el cliente…</option>
                {clientes.map((c) => (
                  <option key={c.idCliente} value={c.idCliente}>{c.nombre}{c.apodo ? ` (${c.apodo})` : ''} – disponible {pesos(c.disponible)}</option>
                ))}
              </select>
              <button className="btn btn-outline-mk" type="button" disabled={!carrito.length || !idCliente} onClick={pasarAFiado}>Pasar a fiado</button>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
