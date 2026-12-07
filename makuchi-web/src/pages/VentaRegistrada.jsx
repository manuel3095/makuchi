import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import Cargando from '../components/Cargando.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { ventasApi } from '../services/api.js';
import { capitalizar, cantidad, pesos } from '../services/formato.js';

/** Confirmación de la venta con el vuelto que se debe entregar. */
export default function VentaRegistrada() {
  const { id } = useParams();
  const [venta, setVenta] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => { ventasApi.obtener(id).then(setVenta).catch((e) => setError(e.message)); }, [id]);

  if (error) return <Alerta>{error}</Alerta>;
  if (!venta) return <Cargando />;
  return (
    <>
      <h1 className="h3 text-mk mb-3">Venta registrada</h1>
      <Alerta tipo="ok">
        Venta <strong>V-{venta.idVenta}</strong> registrada por <strong>{pesos(venta.total)}</strong>.
        {venta.vuelto > 0 && <> Entregue <strong>{pesos(venta.vuelto)}</strong> de vuelto.</>}
      </Alerta>
      <div className="card p-3 mb-3" style={{ maxWidth: 680 }}>
        <TablaDatos columnas={['Producto', 'Cantidad', 'Subtotal']} filas={venta.detalle.map((d) => [d.nombre, cantidad(d.cantidad, d.unidadVenta), pesos(d.subtotal)])} />
        <TablaDatos columnas={['Medio de pago', 'Valor']} filas={venta.pagos.map((p) => [capitalizar(p.medioPago) + (p.numeroComprobante ? ` (${p.numeroComprobante})` : ''), pesos(p.valor)])} />
      </div>
      <div className="d-flex flex-wrap gap-2">
        <Link className="btn btn-mk" to="/ventas/nueva">Nueva venta</Link>
        <Link className="btn btn-outline-mk" to="/ventas/hoy">Ver ventas del día</Link>
      </div>
    </>
  );
}
