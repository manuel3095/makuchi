import { useEffect, useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { clientesApi } from '../services/api.js';
import { fechaHora, pesos } from '../services/formato.js';

/** Estado de cuenta del cliente con saldo acumulado (RF02.9, RF02.11). */
export default function EstadoCuenta() {
  const { id } = useParams();
  const [parametros] = useSearchParams();
  const [cuenta, setCuenta] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { clientesApi.estadoCuenta(id).then(setCuenta).catch((e) => setError(e.message)); }, [id]);

  function compartir() {
    const c = cuenta.cliente;
    const texto = `Estado de cuenta – Tienda La Gran Parada\n${c.nombre}\nSaldo: ${pesos(c.saldo)}`;
    if (navigator.share) navigator.share({ title: 'Estado de cuenta', text: texto }).catch(() => {});
    else navigator.clipboard?.writeText(texto).then(() => window.alert('Texto copiado para compartir.'));
  }

  if (error) return <Alerta>{error}</Alerta>;
  if (!cuenta) return <Cargando />;
  const c = cuenta.cliente;
  const fiado = parametros.get('fiado');
  return (
    <>
      <h1 className="h3 text-mk mb-3">Estado de cuenta</h1>
      {fiado === 'PENDIENTE' && <Alerta>El fiado supera el cupo y quedó pendiente de autorización del administrador.</Alerta>}
      {fiado === 'VIGENTE' && <Alerta tipo="ok">Fiado registrado.</Alerta>}
      {parametros.get('abono') && <Alerta tipo="ok">Abono registrado.</Alerta>}
      <div className="card p-3 mb-3">
        <p className="mb-1"><strong>{c.nombre}</strong>{c.apodo && ` (${c.apodo})`} · {c.telefono}</p>
        <p className="mb-0">Saldo: <span className="fs-3 fw-bold text-mk" data-testid="saldo">{pesos(c.saldo)}</span> · Disponible: {pesos(c.disponible)}</p>
      </div>
      <div className="d-flex flex-wrap gap-2 mb-3">
        <Link className="btn btn-mk" to={`/clientes/${id}/abono`}>Registrar abono</Link>
        <button className="btn btn-outline-mk" type="button" onClick={compartir}><i className="bi bi-share" aria-hidden="true"></i> Compartir estado de cuenta</button>
        <Link className="btn btn-outline-mk" to="/clientes">Volver a clientes</Link>
      </div>
      <TablaDatos columnas={['Fecha', 'Movimiento', 'Valor', 'Saldo']} vacio="El cliente no tiene movimientos."
        filas={cuenta.movimientos.map((m) => [fechaHora(m.fecha), m.tipo, pesos(m.valor), pesos(m.saldo)])} />
      {cuenta.pendientes.length > 0 && (
        <p className="small text-alerta">Fiados pendientes de autorización: {cuenta.pendientes.map((p) => pesos(p.valor)).join(', ')}</p>
      )}
    </>
  );
}
