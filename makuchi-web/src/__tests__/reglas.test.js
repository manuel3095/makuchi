import { describe, expect, it } from 'vitest';
import { validarPago } from '../services/reglasVenta.js';
import { validarCliente } from '../services/reglasCliente.js';
import { cantidad, pesos } from '../services/formato.js';

const pagos = (p) => ({ efectivo: 0, recibido: 0, nequi: 0, daviplata: 0, comprobante: '', ...p });

describe('validarPago', () => {
  it('exige productos', () => expect(validarPago(0, pagos(), false)).toBe('Agregue productos a la venta.'));
  it('informa lo que falta por pagar', () => expect(validarPago(11500, pagos({ efectivo: 6500 }), true)).toBe('Falta por pagar $ 5.000.'));
  it('rechaza efectivo recibido menor', () => expect(validarPago(5000, pagos({ efectivo: 5000, recibido: 2000 }), true)).toMatch(/recibido es menor/));
  it('exige comprobante para Nequi', () => expect(validarPago(5000, pagos({ nequi: 5000 }), true)).toMatch(/comprobante/));
  it('acepta pago combinado completo', () => expect(validarPago(11500, pagos({ efectivo: 6500, recibido: 10000, nequi: 5000, comprobante: 'M1' }), true)).toBeNull());
});

describe('validarCliente', () => {
  const base = { nombre: 'Rosa Pérez', apodo: '', telefono: '3005550000', direccion: '', cupo: '150000' };
  it('acepta datos válidos', () => expect(validarCliente(base)).toEqual({}));
  it('rechaza nombre vacío', () => expect(validarCliente({ ...base, nombre: ' ' }).nombre).toBeDefined());
  it('rechaza caracteres especiales en el nombre', () => expect(validarCliente({ ...base, nombre: 'Rosa<script>' }).nombre).toBeDefined());
  it('rechaza nombre de más de 100 caracteres', () => expect(validarCliente({ ...base, nombre: 'a'.repeat(101) }).nombre).toBe('Máximo 100 caracteres.'));
  it('rechaza celular inválido', () => expect(validarCliente({ ...base, telefono: '12345' }).telefono).toBeDefined());
  it('rechaza cupo negativo', () => expect(validarCliente({ ...base, cupo: '-1' }).cupo).toBeDefined());
});

describe('formato', () => {
  it('pesos', () => expect(pesos(11500)).toBe('$ 11.500'));
  it('pesos negativos', () => expect(pesos(-20000)).toBe('− $ 20.000'));
  it('cantidad por libra', () => expect(cantidad(1.5, 'LIBRA')).toBe('1,5 lb'));
});
