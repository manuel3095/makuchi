import { useEffect, useState } from 'react';
import Alerta from '../components/Alerta.jsx';
import TablaDatos from '../components/TablaDatos.jsx';
import { productosApi } from '../services/api.js';
import { capitalizar, cantidad, pesos } from '../services/formato.js';

/** Consulta de productos, precios y existencias con alertas de mínimo (RF03.3, RF04.5). */
export default function Productos() {
  const [busqueda, setBusqueda] = useState('');
  const [productos, setProductos] = useState([]);
  const [error, setError] = useState('');
  useEffect(() => { productosApi.listar(busqueda).then(setProductos).catch((e) => setError(e.message)); }, [busqueda]);
  return (
    <>
      <h1 className="h3 text-mk mb-3">Productos</h1>
      <Alerta>{error}</Alerta>
      <label htmlFor="buscarProducto" className="visually-hidden">Buscar producto</label>
      <input id="buscarProducto" className="form-control mb-3" placeholder="Buscar producto o código" value={busqueda} onChange={(e) => setBusqueda(e.target.value)} />
      <TablaDatos columnas={['Producto', 'Categoría', 'Unidad', 'Precio', 'Existencia', 'Estado']} vacio="No se encontraron productos."
        filas={productos.map((p) => [p.nombre, p.categoria, capitalizar(p.unidadVenta), pesos(p.precioVenta), cantidad(p.existencia, p.unidadVenta),
          Number(p.existencia) <= Number(p.existenciaMinima) ? <span className="badge badge-alerta">En el mínimo</span> : 'Normal'])} />
    </>
  );
}
