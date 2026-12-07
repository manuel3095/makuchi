import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { useSesion } from '../context/SesionContext.jsx';
import { clientesApi } from '../services/api.js';
import { pesos } from '../services/formato.js';

/** Lista y búsqueda de clientes con cupo, saldo y disponible (RF02.2). */
export default function Clientes() {
  const { esAdministrador } = useSesion();
  const [busqueda, setBusqueda] = useState('');
  const [clientes, setClientes] = useState([]);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  const cargar = (q) => clientesApi.listar(q).then(setClientes).catch((e) => setError(e.message));
  useEffect(() => { cargar(busqueda); }, [busqueda]);

  async function desactivar(cliente) {
    if (!window.confirm(`¿Desactivar a ${cliente.nombre}? Ya no aparecerá en la lista.`)) return;
    try {
      await clientesApi.desactivar(cliente.idCliente);
      setMensaje(`${cliente.nombre} fue desactivado.`);
      cargar(busqueda);
    } catch (e) { setError(e.message); }
  }

  return (
    <>
      <h1 className="h3 text-mk mb-3">Clientes</h1>
      <Alerta>{error}</Alerta>
      <Alerta tipo="ok">{mensaje}</Alerta>
      <div className="d-flex flex-wrap gap-2 mb-3">
        <div className="flex-grow-1">
          <label htmlFor="buscarCliente" className="visually-hidden">Buscar cliente</label>
          <input id="buscarCliente" className="form-control" placeholder="Buscar por nombre o apodo" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
        </div>
        {esAdministrador && <Link className="btn btn-mk" to="/clientes/nuevo"><i className="bi bi-plus-lg" aria-hidden="true"></i> Nuevo cliente</Link>}
      </div>
      <TablaDatos columnas={['Cliente', 'Teléfono', 'Cupo', 'Saldo', 'Disponible', '']} vacio="No se encontraron clientes."
        filas={clientes.map((c) => [
          <>{c.nombre} {c.apodo && <small className="text-secondary">({c.apodo})</small>}</>,
          c.telefono, pesos(c.cupo), pesos(c.saldo), <strong>{pesos(c.disponible)}</strong>,
          <div className="d-flex flex-wrap gap-1">
            <Link className="btn btn-sm btn-outline-mk" to={`/clientes/${c.idCliente}/estado-cuenta`}>Ver cuenta</Link>
            <Link className="btn btn-sm btn-mk" to={`/clientes/${c.idCliente}/fiado`}>Fiar</Link>
            {esAdministrador && <Link className="btn btn-sm btn-outline-mk" to={`/clientes/${c.idCliente}/editar`}>Editar</Link>}
            {esAdministrador && <button className="btn btn-sm btn-outline-alerta" type="button" onClick={() => desactivar(c)}>Desactivar</button>}
          </div>
        ])} />
    </>
  );
}
