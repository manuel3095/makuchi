import { useEffect, useState } from 'react';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { ventasApi } from '../services/api.js';
import { capitalizar, pesos } from '../services/formato.js';

/** Ventas registradas hoy (RF05.6). */
export default function VentasDia() {
  const [ventas, setVentas] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => { ventasApi.delDia().then(setVentas).catch((e) => setError(e.message)); }, []);
  if (error) return <Alerta>{error}</Alerta>;
  if (!ventas) return <Cargando />;
  return (
    <>
      <h1 className="h3 text-mk mb-3">Ventas del día</h1>
      <TablaDatos columnas={['Hora', 'Venta', 'Medios de pago', 'Total', 'Estado']} vacio="Hoy no se han registrado ventas."
        filas={ventas.map((v) => [v.fecha.slice(11, 16), 'V-' + v.idVenta, (v.pagos.length ? v.pagos.map((p) => capitalizar(p.medioPago)).join(' + ') : 'Fiado'), pesos(v.total), capitalizar(v.estado)])} />
    </>
  );
}
