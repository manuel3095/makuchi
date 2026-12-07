// Capa de servicios: todas las llamadas a la API REST de MAKUCHI pasan por aquí.

// En producción VITE_API_URL trae la dirección de la API; si llega sin protocolo se usa https://
const BASE = (import.meta.env.VITE_API_URL || '').trim();
const API_URL = (BASE && !BASE.startsWith('http') ? 'https://' + BASE : BASE) + '/api';
const CLAVE_SESION = 'makuchi_sesion';

/** Error de la API con el código HTTP y los errores por campo devueltos por el servidor. */
export class ApiError extends Error {
  constructor(estado, mensaje, errores) {
    super(mensaje);
    this.estado = estado;
    this.errores = errores || {};
  }
}

/** Lee la sesión guardada en el navegador (token, nombre y rol). */
export function leerSesion() {
  try {
    return JSON.parse(sessionStorage.getItem(CLAVE_SESION) || 'null');
  } catch {
    return null;
  }
}

export function guardarSesion(sesion) {
  try {
    if (sesion) sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    else sessionStorage.removeItem(CLAVE_SESION);
  } catch {
    // Si el navegador no permite almacenamiento, la sesión dura mientras la página esté abierta.
  }
}

/** Petición genérica: agrega el token, convierte a JSON y traduce los errores. */
async function peticion(ruta, { metodo = 'GET', cuerpo } = {}) {
  const sesion = leerSesion();
  const cabeceras = { Accept: 'application/json' };
  if (cuerpo !== undefined) cabeceras['Content-Type'] = 'application/json';
  if (sesion?.token) cabeceras.Authorization = 'Bearer ' + sesion.token;

  let respuesta;
  try {
    respuesta = await fetch(API_URL + ruta, {
      method: metodo,
      headers: cabeceras,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined
    });
  } catch {
    throw new ApiError(0, 'No se pudo conectar con el servidor. Intente de nuevo.');
  }
  if (respuesta.status === 204) return null;
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    if (respuesta.status === 401 && ruta !== '/auth/login') guardarSesion(null);
    throw new ApiError(respuesta.status, datos?.mensaje || 'Ocurrió un error en el servidor.', datos?.errores);
  }
  return datos;
}

const consulta = (q) => (q ? '?q=' + encodeURIComponent(q) : '');

// Servicios agrupados por recurso; cada uno corresponde a un endpoint de la API.
export const autenticacion = {
  iniciarSesion: (usuario, contrasena) => peticion('/auth/login', { metodo: 'POST', cuerpo: { usuario, contrasena } })
};

export const productosApi = {
  listar: (q) => peticion('/productos' + consulta(q)),
  categorias: () => peticion('/categorias')
};

export const clientesApi = {
  listar: (q) => peticion('/clientes' + consulta(q)),
  obtener: (id) => peticion(`/clientes/${id}`),
  crear: (cliente) => peticion('/clientes', { metodo: 'POST', cuerpo: cliente }),
  actualizar: (id, cliente) => peticion(`/clientes/${id}`, { metodo: 'PUT', cuerpo: cliente }),
  desactivar: (id) => peticion(`/clientes/${id}`, { metodo: 'DELETE' }),
  estadoCuenta: (id) => peticion(`/clientes/${id}/estado-cuenta`)
};

export const ventasApi = {
  registrar: (venta) => peticion('/ventas', { metodo: 'POST', cuerpo: venta }),
  obtener: (id) => peticion(`/ventas/${id}`),
  delDia: () => peticion('/ventas/hoy')
};

export const fiadosApi = {
  registrar: (fiado) => peticion('/fiados', { metodo: 'POST', cuerpo: fiado }),
  pendientes: () => peticion('/fiados?estado=PENDIENTE'),
  resolver: (id, aprobar) => peticion(`/fiados/${id}/autorizacion`, { metodo: 'PATCH', cuerpo: { aprobar } })
};

export const abonosApi = {
  registrar: (abono) => peticion('/abonos', { metodo: 'POST', cuerpo: abono })
};

export const panelApi = {
  obtener: () => peticion('/panel')
};
