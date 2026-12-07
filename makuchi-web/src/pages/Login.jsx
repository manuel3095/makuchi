import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import { useSesion } from '../context/SesionContext.jsx';

/** Pantalla de inicio de sesión (RF01.1). */
export default function Login() {
  const { sesion, iniciarSesion } = useSesion();
  const navegar = useNavigate();
  const [usuario, setUsuario] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [enviado, setEnviado] = useState(false);
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  if (sesion) return <Navigate to="/" replace />;

  async function manejarEnvio(evento) {
    evento.preventDefault();
    setEnviado(true);
    setError('');
    if (!usuario.trim() || !contrasena) return;
    setEnviando(true);
    try {
      const nueva = await iniciarSesion(usuario.trim(), contrasena);
      navegar(nueva.rol === 'ADMINISTRADOR' ? '/panel' : '/ventas/nueva');
    } catch (e) {
      setError(e.message);
      setContrasena('');
      setEnviado(false);
    } finally {
      setEnviando(false);
    }
  }

  return (
    <main id="contenido" className="container py-5" style={{ maxWidth: 440 }}>
      <div className="card p-4 shadow-sm">
        <div className="text-center mb-3">
          <div className="fw-bold text-mk" style={{ letterSpacing: 4, fontSize: '1.8rem' }}>MAKUCHI</div>
          <div className="text-secondary">Tienda La Gran Parada</div>
        </div>
        <h1 className="h4 mb-3">Iniciar sesión</h1>
        <Alerta>{error}</Alerta>
        <form onSubmit={manejarEnvio} noValidate>
          <div className="mb-3">
            <label htmlFor="usuario" className="form-label">Usuario</label>
            <input id="usuario" className={'form-control form-control-lg' + (enviado && !usuario.trim() ? ' is-invalid' : '')}
              autoComplete="username" value={usuario} onChange={(e) => setUsuario(e.target.value)} />
            <div className="invalid-feedback">Escriba el usuario.</div>
          </div>
          <div className="mb-3">
            <label htmlFor="contrasena" className="form-label">Contraseña</label>
            <input id="contrasena" type="password" className={'form-control form-control-lg' + (enviado && !contrasena ? ' is-invalid' : '')}
              autoComplete="current-password" value={contrasena} onChange={(e) => setContrasena(e.target.value)} />
            <div className="invalid-feedback">Escriba la contraseña.</div>
          </div>
          <button className="btn btn-mk btn-lg w-100" type="submit" disabled={enviando}>{enviando ? 'Ingresando…' : 'Ingresar'}</button>
        </form>
      </div>
    </main>
  );
}
