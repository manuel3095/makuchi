import { Navigate, Route, Routes } from 'react-router-dom';
import Plantilla from './components/Plantilla.jsx';
import RutaProtegida from './components/RutaProtegida.jsx';
import { useSesion } from './context/SesionContext.jsx';
import Login from './pages/Login.jsx';
import Panel from './pages/Panel.jsx';
import NuevaVenta from './pages/NuevaVenta.jsx';
import VentaRegistrada from './pages/VentaRegistrada.jsx';
import VentasDia from './pages/VentasDia.jsx';
import Clientes from './pages/Clientes.jsx';
import ClienteFormulario from './pages/ClienteFormulario.jsx';
import EstadoCuenta from './pages/EstadoCuenta.jsx';
import NuevoFiado from './pages/NuevoFiado.jsx';
import RegistrarAbono from './pages/RegistrarAbono.jsx';
import Autorizaciones from './pages/Autorizaciones.jsx';
import Productos from './pages/Productos.jsx';
import AccesoDenegado from './pages/AccesoDenegado.jsx';

/** Rutas de la aplicación; la página inicial depende del rol (RF01.6). */
export default function App() {
  const { sesion, esAdministrador } = useSesion();
  const inicio = !sesion ? '/login' : esAdministrador ? '/panel' : '/ventas/nueva';
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<RutaProtegida />}>
        <Route element={<Plantilla />}>
          <Route path="/ventas/nueva" element={<NuevaVenta />} />
          <Route path="/ventas/:id" element={<VentaRegistrada />} />
          <Route path="/ventas/hoy" element={<VentasDia />} />
          <Route path="/clientes" element={<Clientes />} />
          <Route path="/clientes/:id/estado-cuenta" element={<EstadoCuenta />} />
          <Route path="/clientes/:id/fiado" element={<NuevoFiado />} />
          <Route path="/clientes/:id/abono" element={<RegistrarAbono />} />
          <Route path="/productos" element={<Productos />} />
          <Route path="/acceso-denegado" element={<AccesoDenegado />} />
          <Route element={<RutaProtegida soloAdministrador />}>
            <Route path="/panel" element={<Panel />} />
            <Route path="/clientes/nuevo" element={<ClienteFormulario />} />
            <Route path="/clientes/:id/editar" element={<ClienteFormulario />} />
            <Route path="/fiados/autorizaciones" element={<Autorizaciones />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to={inicio} replace />} />
    </Routes>
  );
}
