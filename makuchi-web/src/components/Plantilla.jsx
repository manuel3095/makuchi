import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useSesion } from '../context/SesionContext.jsx';

// Opciones del menú; las marcadas como soloAdministrador no se muestran al vendedor
const OPCIONES = [
  { ruta: '/panel', icono: 'speedometer2', texto: 'Inicio', soloAdministrador: true },
  { ruta: '/ventas/nueva', icono: 'cart3', texto: 'Ventas' },
  { ruta: '/clientes', icono: 'people', texto: 'Clientes y fiados' },
  { ruta: '/productos', icono: 'box-seam', texto: 'Productos' },
  { ruta: '/fiados/autorizaciones', icono: 'shield-check', texto: 'Autorizaciones', soloAdministrador: true }
];

function Menu({ esAdministrador, alElegir }) {
  return (
    <ul className="nav flex-column gap-1">
      {OPCIONES.filter((o) => esAdministrador || !o.soloAdministrador).map((o) => (
        <li className="nav-item" key={o.ruta}>
          <NavLink className="nav-link" to={o.ruta} onClick={alElegir}>
            <i className={`bi bi-${o.icono} me-2`} aria-hidden="true"></i>{o.texto}
          </NavLink>
        </li>
      ))}
    </ul>
  );
}

/** Plantilla común: menú lateral (deslizable en el celular), barra superior y contenido. */
export default function Plantilla() {
  const { sesion, esAdministrador, cerrarSesion } = useSesion();
  const [menuAbierto, setMenuAbierto] = useState(false);
  const navegar = useNavigate();

  function manejarSalir() {
    cerrarSesion();
    navegar('/login');
  }

  return (
    <>
      <a className="visually-hidden-focusable" href="#contenido">Saltar al contenido</a>
      <div className="d-flex">
        <nav className="mk-sidebar fija p-3" aria-label="Menú principal">
          <div className="mk-marca mb-4">MAKUCHI</div>
          <Menu esAdministrador={esAdministrador} />
        </nav>
        {menuAbierto && (
          <>
            <div className="mk-fondo" onClick={() => setMenuAbierto(false)}></div>
            <nav className="mk-sidebar mk-menu-movil p-3" aria-label="Menú principal">
              <div className="d-flex justify-content-between align-items-center mb-4">
                <span className="mk-marca">MAKUCHI</span>
                <button className="btn-close btn-close-white" onClick={() => setMenuAbierto(false)} aria-label="Cerrar menú"></button>
              </div>
              <Menu esAdministrador={esAdministrador} alElegir={() => setMenuAbierto(false)} />
            </nav>
          </>
        )}
        <div className="flex-grow-1 mk-contenido">
          <header className="mk-barra d-flex align-items-center justify-content-between px-3 py-2">
            <button className="btn btn-outline-mk d-lg-none" type="button" onClick={() => setMenuAbierto(true)} aria-label="Abrir menú">
              <i className="bi bi-list" aria-hidden="true"></i> Menú
            </button>
            <span className="small d-none d-md-inline ms-auto me-3">
              <i className="bi bi-person-circle" aria-hidden="true"></i> {sesion.nombre} · {esAdministrador ? 'Administrador' : 'Vendedor'}
            </span>
            <button className="btn btn-sm btn-outline-mk" type="button" onClick={manejarSalir}>Salir</button>
          </header>
          <main id="contenido" className="p-3 p-lg-4">
            <Outlet />
          </main>
        </div>
      </div>
    </>
  );
}
