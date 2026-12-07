import { useEffect, useState } from 'react';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { fiadosApi } from '../services/api.js';
import { fechaHora, pesos } from '../services/formato.js';

/** Autorización o rechazo de fiados que superan el cupo. Solo administrador. */
export default function Autorizaciones() {
  const [fiados, setFiados] = useState(null);
  const [error, setError] = useState('');
  const [mensaje, setMensaje] = useState('');

  const cargar = () => fiadosApi.pendientes().then(setFiados).catch((e) => setError(e.message));
  useEffect(() => { cargar(); }, []);

  async function resolver(fiado, aprobar) {
    try {
      await fiadosApi.resolver(fiado.idFiado, aprobar);
      setMensaje(`Fiado de ${fiado.cliente.nombre} ${aprobar ? 'autorizado' : 'rechazado'}.`);
      cargar();
    } catch (e) { setError(e.message); }
  }

  if (!fiados) return error ? <Alerta>{error}</Alerta> : <Cargando />;
  return (
    <>
      <h1 className="h3 text-mk mb-3">Autorizaciones de fiado</h1>
      <Alerta>{error}</Alerta>
      <Alerta tipo="ok">{mensaje}</Alerta>
      <TablaDatos columnas={['Fecha', 'Cliente', 'Valor', 'Cupo', 'Saldo', '']} vacio="No hay fiados pendientes de autorización."
        filas={fiados.map((f) => [fechaHora(f.fecha), f.cliente.nombre, pesos(f.valor), pesos(f.cliente.cupo), pesos(f.cliente.saldo),
          <div className="d-flex gap-1">
            <button className="btn btn-sm btn-mk" type="button" onClick={() => resolver(f, true)}>Autorizar</button>
            <button className="btn btn-sm btn-outline-alerta" type="button" onClick={() => resolver(f, false)}>Rechazar</button>
          </div>])} />
    </>
  );
}
