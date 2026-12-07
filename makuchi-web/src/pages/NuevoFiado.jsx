import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import { clientesApi, fiadosApi } from '../services/api.js';
import { pesos } from '../services/formato.js';

/** Registro de un fiado con validación del cupo (RF02.5, RF02.6). */
export default function NuevoFiado() {
  const { id } = useParams();
  const navegar = useNavigate();
  const [cliente, setCliente] = useState(null);
  const [valor, setValor] = useState('');
  const [error, setError] = useState('');

  useEffect(() => { clientesApi.obtener(id).then(setCliente).catch((e) => setError(e.message)); }, [id]);

  if (error && !cliente) return <Alerta>{error}</Alerta>;
  if (!cliente) return <Cargando />;
  const numero = Number(valor) || 0;
  const superaCupo = numero > cliente.disponible;

  async function registrar() {
    try {
      const fiado = await fiadosApi.registrar({ idCliente: cliente.idCliente, valor: numero });
      navegar(`/clientes/${cliente.idCliente}/estado-cuenta?fiado=${fiado.estado}`);
    } catch (e) { setError(e.message); }
  }

  return (
    <>
      <h1 className="h3 text-mk mb-3">Registrar fiado</h1>
      <div className="card p-3" style={{ maxWidth: 600 }}>
        <Alerta>{error}</Alerta>
        <p className="mb-1"><strong>{cliente.nombre}</strong>{cliente.apodo && ` (${cliente.apodo})`}</p>
        <p className="small">Cupo {pesos(cliente.cupo)} · Saldo {pesos(cliente.saldo)} · Disponible <strong>{pesos(cliente.disponible)}</strong></p>
        <label htmlFor="valor" className="form-label">Valor del fiado *</label>
        <div className="input-group">
          <span className="input-group-text">$</span>
          <input id="valor" type="number" min="1" className="form-control" value={valor} onChange={(e) => setValor(e.target.value)} />
        </div>
        <div className="mt-2">
          {numero > 0 && (superaCupo
            ? <Alerta>El valor supera el cupo disponible ({pesos(cliente.disponible)}). El fiado quedará pendiente de autorización del administrador.</Alerta>
            : <Alerta tipo="ok">Dentro del cupo disponible.</Alerta>)}
        </div>
        <div className="d-flex gap-2 mt-2">
          <button className="btn btn-mk" type="button" disabled={numero <= 0} onClick={registrar}>{superaCupo ? 'Enviar a autorización' : 'Registrar fiado'}</button>
          <Link className="btn btn-outline-mk" to="/clientes">Cancelar</Link>
        </div>
      </div>
    </>
  );
}
