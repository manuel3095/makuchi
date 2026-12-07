import { Link } from 'react-router-dom';

/** Pantalla que se muestra cuando el rol no permite abrir una opción (RF01.6). */
export default function AccesoDenegado() {
  return (
    <div className="card p-4 text-center mx-auto" style={{ maxWidth: 520 }}>
      <i className="bi bi-shield-lock fs-1 text-alerta" aria-hidden="true"></i>
      <h1 className="h4 mt-2">Acceso no permitido</h1>
      <p>Esta opción solo está disponible para el administrador.</p>
      <Link className="btn btn-mk" to="/">Volver al inicio</Link>
    </div>
  );
}
