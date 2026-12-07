// Funciones de formato para mostrar valores en la interfaz

/** Formatea un valor en pesos colombianos: 11500 -> "$ 11.500"; negativos con signo menos. */
export function pesos(valor) {
  const numero = Number(valor) || 0;
  const texto = '$ ' + Math.round(Math.abs(numero)).toLocaleString('es-CO');
  return numero < 0 ? '− ' + texto : texto;
}

const UNIDADES = { UNIDAD: 'und', KILOGRAMO: 'kg', LIBRA: 'lb', GRAMO: 'g' };

/** Muestra una cantidad con su unidad de venta: (1.5, 'LIBRA') -> "1,5 lb". */
export function cantidad(valor, unidad) {
  const numero = Number(valor) || 0;
  return numero.toLocaleString('es-CO', { maximumFractionDigits: 3 }) + ' ' + (UNIDADES[unidad] || '');
}

/** Convierte "2025-12-05T09:10:00" en "05/12/2025 09:10". */
export function fechaHora(texto) {
  if (!texto) return '';
  const [fecha, hora] = texto.split('T');
  const [a, m, d] = fecha.split('-');
  return `${d}/${m}/${a}` + (hora ? ' ' + hora.slice(0, 5) : '');
}

/** Primera letra en mayúscula y el resto en minúscula: "NEQUI" -> "Nequi". */
export function capitalizar(texto) {
  return texto ? texto.charAt(0) + texto.slice(1).toLowerCase() : '';
}
