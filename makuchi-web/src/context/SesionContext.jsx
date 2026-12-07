import { createContext, useContext, useState } from 'react';
import { autenticacion, guardarSesion, leerSesion } from '../services/api.js';

// Contexto de sesión: comparte el usuario conectado y su rol con toda la aplicación
const SesionContext = createContext(null);

export function SesionProvider({ children }) {
  const [sesion, setSesion] = useState(leerSesion());

  /** Inicia sesión en la API y guarda el token. Devuelve la sesión creada. */
  async function iniciarSesion(usuario, contrasena) {
    const nueva = await autenticacion.iniciarSesion(usuario, contrasena);
    guardarSesion(nueva);
    setSesion(nueva);
    return nueva;
  }

  function cerrarSesion() {
    guardarSesion(null);
    setSesion(null);
  }

  const esAdministrador = sesion?.rol === 'ADMINISTRADOR';
  return (
    <SesionContext.Provider value={{ sesion, esAdministrador, iniciarSesion, cerrarSesion }}>
      {children}
    </SesionContext.Provider>
  );
}

/** Hook para leer la sesión desde cualquier componente. */
export function useSesion() {
  return useContext(SesionContext);
}
