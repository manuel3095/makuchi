// Reglas de la venta que se validan en el navegador antes de enviar a la API
import { pesos } from './formato.js';

/** Calcula el estado del pago y devuelve el mensaje de error o null si el pago está completo. */
export function validarPago(total, pagos, hayProductos) {
  const pagado = pagos.efectivo + pagos.nequi + pagos.daviplata;
  if (!hayProductos) return 'Agregue productos a la venta.';
  if (pagado < total) return 'Falta por pagar ' + pesos(total - pagado) + '.';
  if (pagado > total) return 'Los pagos superan el total en ' + pesos(pagado - total) + '.';
  if (pagos.efectivo > 0 && pagos.recibido < pagos.efectivo) return 'El efectivo recibido es menor que el valor en efectivo.';
  if ((pagos.nequi > 0 || pagos.daviplata > 0) && !pagos.comprobante.trim()) return 'Escriba el número de comprobante de Nequi o Daviplata.';
  return null;
}

