import { Navigate, Outlet } from 'react-router-dom';
import { useSesion } from '../context/SesionContext.jsx';

/**
 * Protege rutas: sin sesión lleva al inicio de sesión; si la ruta es solo para el
 * administrador y el usuario es vendedor, muestra «Acceso no permitido» (RF01.6).
 */
export default function RutaProtegida({ soloAdministrador = false }) {
  const { sesion, esAdministrador } = useSesion();
  if (!sesion) return <Navigate to="/login" replace />;
  if (soloAdministrador && !esAdministrador) return <Navigate to="/acceso-denegado" replace />;
  return <Outlet />;
}
