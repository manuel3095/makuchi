// Evaluación automática de accesibilidad (WCAG 2.1 A y AA) con axe-core en las pantallas de MAKUCHI.
// Uso: BASE=... CLAVE_ADMIN=... SALIDA=accesibilidad node e2e/accesibilidad.mjs
import { chromium } from 'playwright';
import { AxeBuilder } from '@axe-core/playwright';
import { mkdirSync, writeFileSync } from 'node:fs';

const BASE = process.env.BASE || 'http://localhost:4173';
const SALIDA = process.env.SALIDA || 'accesibilidad';
mkdirSync(SALIDA, { recursive: true });
const navegador = await chromium.launch();
const contexto = await navegador.newContext({ viewport: { width: 1280, height: 800 }, locale: 'es-CO' });
const pagina = await contexto.newPage();
const resultados = [];
async function evaluar(nombre, ruta) {
  await pagina.goto(BASE + ruta);
  await pagina.waitForLoadState('networkidle');
  await pagina.waitForTimeout(500);
  const r = await new AxeBuilder({ page: pagina }).withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa']).analyze();
  resultados.push({ pantalla: nombre, ruta, aprobadas: r.passes.length,
    violaciones: r.violations.map((v) => ({ regla: v.id, impacto: v.impact, descripcion: v.help, elementos: v.nodes.length })) });
}
await evaluar('Ingreso', '/login');
await pagina.fill('#usuario', 'admin');
await pagina.fill('#contrasena', process.env.CLAVE_ADMIN || '');
await pagina.click('button[type=submit]');
await pagina.waitForURL('**/panel');
for (const [n, r] of [['Panel', '/panel'], ['Nueva venta', '/ventas/nueva'], ['Ventas del día', '/ventas/hoy'], ['Clientes', '/clientes'],
  ['Nuevo cliente', '/clientes/nuevo'], ['Estado de cuenta', '/clientes/1/estado-cuenta'], ['Registrar abono', '/clientes/1/abono'],
  ['Registrar fiado', '/clientes/2/fiado'], ['Autorizaciones', '/fiados/autorizaciones'], ['Productos', '/productos']]) {
  await evaluar(n, r);
}
await navegador.close();
writeFileSync(`${SALIDA}/accesibilidad.json`, JSON.stringify(resultados, null, 2));
const lineas = ['Pantalla | Reglas aprobadas | Violaciones | Detalle'];
let total = 0;
for (const r of resultados) {
  total += r.violaciones.length;
  lineas.push(`${r.pantalla} | ${r.aprobadas} | ${r.violaciones.length} | ${r.violaciones.map((v) => `${v.regla} (${v.impacto}, ${v.elementos})`).join('; ')}`);
}
lineas.push(`Total de violaciones: ${total}`);
writeFileSync(`${SALIDA}/accesibilidad.txt`, lineas.join('\n') + '\n');
console.log(lineas.join('\n'));
