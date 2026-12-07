import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Alerta from '../components/Alerta.jsx';
import { clientesApi } from '../services/api.js';
import { validarCliente } from '../services/reglasCliente.js';

const VACIO = { nombre: '', apodo: '', telefono: '', direccion: '', cupo: '' };

/** Registro y edición de clientes (RF02.1, RF02.3). Solo administrador. */
export default function ClienteFormulario() {
  const { id } = useParams();
  const navegar = useNavigate();
  const [cliente, setCliente] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [error, setError] = useState('');
  const [autoriza, setAutoriza] = useState(Boolean(id));

  useEffect(() => {
    if (id) clientesApi.obtener(id).then((c) => setCliente({ ...VACIO, ...c, apodo: c.apodo || '', telefono: c.telefono || '', direccion: c.direccion || '' })).catch((e) => setError(e.message));
  }, [id]);

  const cambiar = (campo) => (e) => setCliente({ ...cliente, [campo]: e.target.value });

  async function manejarEnvio(evento) {
    evento.preventDefault();
    const encontrados = validarCliente(cliente);
    if (!autoriza) encontrados.autoriza = 'Se requiere la autorización de tratamiento de datos.';
    setErrores(encontrados);
    if (Object.keys(encontrados).length) { setError('Revise los campos marcados.'); return; }
    const datos = { nombre: cliente.nombre.trim(), apodo: cliente.apodo || null, telefono: cliente.telefono || null, direccion: cliente.direccion || null, cupo: Number(cliente.cupo) };
    try {
      if (id) await clientesApi.actualizar(id, datos); else await clientesApi.crear(datos);
      navegar('/clientes');
    } catch (e) {
      setErrores(e.errores || {});
      setError(e.message);
    }
  }

  const campo = (nombre, etiqueta, props = {}) => (
    <div className="col-md-6">
      <label htmlFor={nombre} className="form-label">{etiqueta}</label>
      <input id={nombre} className={'form-control' + (errores[nombre] ? ' is-invalid' : '')} value={cliente[nombre]} onChange={cambiar(nombre)}
        aria-describedby={errores[nombre] ? nombre + 'Error' : undefined} {...props} />
      {errores[nombre] && <div id={nombre + 'Error'} className="invalid-feedback">{errores[nombre]}</div>}
    </div>
  );

  return (
    <>
      <h1 className="h3 text-mk mb-3">{id ? 'Editar cliente' : 'Registrar cliente'}</h1>
      <div className="card p-3" style={{ maxWidth: 760 }}>
        <Alerta>{error}</Alerta>
        <form onSubmit={manejarEnvio} noValidate>
          <div className="row g-3">
            {campo('nombre', 'Nombre completo *', { maxLength: 100 })}
            {campo('apodo', 'Apodo', { maxLength: 50 })}
            {campo('telefono', 'Celular', { inputMode: 'numeric', maxLength: 10 })}
            {campo('direccion', 'Dirección', { maxLength: 150 })}
            {campo('cupo', 'Cupo de crédito *', { type: 'number', min: 0, step: 1000 })}
          </div>
          {!id && (
            <div className="form-check mt-3">
              <input id="autoriza" type="checkbox" className={'form-check-input' + (errores.autoriza ? ' is-invalid' : '')} checked={autoriza} onChange={(e) => setAutoriza(e.target.checked)} />
              <label htmlFor="autoriza" className="form-check-label">El cliente autoriza el tratamiento de sus datos personales (Ley 1581 de 2012).</label>
            </div>
          )}
          <div className="d-flex gap-2 mt-3">
            <button className="btn btn-mk" type="submit">Guardar</button>
            <Link className="btn btn-outline-mk" to="/clientes">Cancelar</Link>
          </div>
          <p className="small text-secondary mt-2 mb-0">* Campos obligatorios</p>
        </form>
      </div>
    </>
  );
}
