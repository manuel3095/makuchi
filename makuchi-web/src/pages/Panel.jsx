import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import Indicador from '../components/Indicador.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { panelApi } from '../services/api.js';
import { cantidad, pesos } from '../services/formato.js';

/** Panel del día para el administrador (RF10.1, RF04.5, RF02.10). */
export default function Panel() {
  const [panel, setPanel] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    panelApi.obtener().then(setPanel).catch((e) => setError(e.message));
  }, []);

  if (error) return <Alerta>{error}</Alerta>;
  if (!panel) return <Cargando />;
  return (
    <>
      <h1 className="h3 text-mk mb-3">Panel del día</h1>
      <div className="row g-3 mb-3">
        <Indicador titulo="Efectivo hoy" valor={pesos(panel.ventasEfectivo)} />
        <Indicador titulo="Nequi hoy" valor={pesos(panel.ventasNequi)} />
        <Indicador titulo="Daviplata hoy" valor={pesos(panel.ventasDaviplata)} />
        <Indicador titulo="Cartera total" valor={pesos(panel.cartera)} />
      </div>
      <div className="row g-3">
        <div className="col-lg-7">
          <div className="card p-3 h-100">
            <h2 className="h6">Productos en el mínimo o por debajo</h2>
            <TablaDatos columnas={['Producto', 'Existencia', 'Mínimo']} vacio="No hay productos en el mínimo."
              filas={panel.alertasExistencia.map((p) => [p.nombre, cantidad(p.existencia, p.unidadVenta), cantidad(p.existenciaMinima, p.unidadVenta)])} />
          </div>
        </div>
        <div className="col-lg-5">
          <div className="card p-3 h-100">
            <h2 className="h6">Fiados pendientes de autorización</h2>
            <p className="fs-3 fw-bold text-mk mb-1">{panel.fiadosPendientes}</p>
            <Link className="btn btn-sm btn-outline-mk align-self-start" to="/fiados/autorizaciones">Revisar</Link>
          </div>
        </div>
      </div>
    </>
  );
}
