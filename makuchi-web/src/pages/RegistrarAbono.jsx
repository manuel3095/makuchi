import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import { abonosApi, clientesApi } from '../services/api.js';
import { pesos } from '../services/formato.js';

/** Registro de un abono a la deuda del cliente (RF02.7). */
export default function RegistrarAbono() {
  const { id } = useParams();
  const navegar = useNavigate();
  const [cliente, setCliente] = useState(null);
  const [abono, setAbono] = useState({ valor: '', medioPago: 'EFECTIVO', numeroComprobante: '' });
  const [errores, setErrores] = useState({});
  const [error, setError] = useState('');

  useEffect(() => { clientesApi.obtener(id).then(setCliente).catch((e) => setError(e.message)); }, [id]);
  if (!cliente) return error ? <Alerta>{error}</Alerta> : <Cargando />;

  const cambiar = (campo) => (e) => setAbono({ ...abono, [campo]: e.target.value });

  async function manejarEnvio(evento) {
    evento.preventDefault();
    const valor = Number(abono.valor);
    const encontrados = {};
    if (!(valor > 0) || valor > cliente.saldo) encontrados.valor = `Escriba un valor mayor que cero y no mayor que el saldo (${pesos(cliente.saldo)}).`;
    if (abono.medioPago !== 'EFECTIVO' && !abono.numeroComprobante.trim()) encontrados.numeroComprobante = 'Escriba el número de comprobante.';
    setErrores(encontrados);
    if (Object.keys(encontrados).length) { setError('Revise los campos marcados.'); return; }
    try {
      await abonosApi.registrar({ idCliente: cliente.idCliente, valor, medioPago: abono.medioPago, numeroComprobante: abono.numeroComprobante.trim() || null });
      navegar(`/clientes/${cliente.idCliente}/estado-cuenta?abono=1`);
    } catch (e) { setErrores(e.errores || {}); setError(e.message); }
  }

  return (
    <>
      <h1 className="h3 text-mk mb-3">Registrar abono</h1>
      <div className="card p-3" style={{ maxWidth: 560 }}>
        <p><strong>{cliente.nombre}</strong> · Saldo actual: <strong>{pesos(cliente.saldo)}</strong></p>
        <Alerta>{error}</Alerta>
        <form onSubmit={manejarEnvio} noValidate>
          <div className="mb-3">
            <label htmlFor="valor" className="form-label">Valor del abono *</label>
            <input id="valor" type="number" min="1" className={'form-control' + (errores.valor ? ' is-invalid' : '')} value={abono.valor} onChange={cambiar('valor')} aria-describedby="valorError" />
            <div id="valorError" className="invalid-feedback">{errores.valor}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="medio" className="form-label">Medio de pago *</label>
            <select id="medio" className="form-select" value={abono.medioPago} onChange={cambiar('medioPago')}>
              <option value="EFECTIVO">Efectivo</option><option value="NEQUI">Nequi</option><option value="DAVIPLATA">Daviplata</option>
            </select>
          </div>
          <div className="mb-3">
            <label htmlFor="comprobante" className="form-label">N.° de comprobante</label>
            <input id="comprobante" maxLength={40} className={'form-control' + (errores.numeroComprobante ? ' is-invalid' : '')} value={abono.numeroComprobante} onChange={cambiar('numeroComprobante')} aria-describedby="comprobanteAyuda comprobanteError" />
            <div id="comprobanteAyuda" className="form-text">Obligatorio para Nequi y Daviplata.</div>
            <div id="comprobanteError" className="invalid-feedback">{errores.numeroComprobante}</div>
          </div>
          <div className="d-flex gap-2">
            <button className="btn btn-mk" type="submit">Guardar abono</button>
            <Link className="btn btn-outline-mk" to={`/clientes/${id}/estado-cuenta`}>Cancelar</Link>
          </div>
        </form>
      </div>
    </>
  );
}
