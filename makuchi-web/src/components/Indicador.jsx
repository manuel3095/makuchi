/** Tarjeta del panel con un título y un valor destacado. */
export default function Indicador({ titulo, valor }) {
  return (
    <div className="col-6 col-lg-3">
      <div className="card p-3 mk-indicador h-100">
        <div className="small text-secondary">{titulo}</div>
        <div className="valor">{valor}</div>
      </div>
    </div>
  );
}
