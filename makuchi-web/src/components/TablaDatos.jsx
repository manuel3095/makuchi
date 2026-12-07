/**
 * Tabla adaptable con estado vacío.
 * @param {{columnas: string[], filas: React.ReactNode[][], vacio?: string}} props
 */
export default function TablaDatos({ columnas, filas, vacio = 'No hay datos.' }) {
  if (!filas.length) return <p className="text-secondary">{vacio}</p>;
  return (
    <div className="table-responsive">
      <table className="table table-hover align-middle bg-white">
        <thead>
          <tr>{columnas.map((c) => <th scope="col" key={c}>{c}</th>)}</tr>
        </thead>
        <tbody>
          {filas.map((fila, i) => (
            <tr key={i}>{fila.map((celda, j) => <td key={j}>{celda}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
