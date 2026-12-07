// Reglas de validación de los datos del cliente en el navegador

/** Valida los datos del cliente y devuelve un objeto con los errores por campo. */
export function validarCliente(c) {
  const errores = {};
  if (!c.nombre.trim()) errores.nombre = 'Escriba el nombre.';
  else if (c.nombre.trim().length > 100) errores.nombre = 'Máximo 100 caracteres.';
  else if (!/^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+$/.test(c.nombre.trim())) errores.nombre = 'Use solo letras y espacios.';
  if (c.telefono && !/^3\d{9}$/.test(c.telefono)) errores.telefono = 'Escriba un celular de 10 dígitos que empiece por 3.';
  if (c.cupo === '' || Number(c.cupo) < 0 || !Number.isFinite(Number(c.cupo))) errores.cupo = 'Escriba un cupo igual o mayor que cero.';
  return errores;
}
