// Capturas de todas las pantallas de MAKUCHI para el manual de usuario.
// Uso: BASE=http://localhost:4173 CLAVE_ADMIN=... CLAVE_VENDEDOR=... CAPTURAS=manual-capturas node e2e/capturas-manual.mjs
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';

const BASE = process.env.BASE || 'http://localhost:4173';
const DIR = process.env.CAPTURAS || 'manual-capturas';
mkdirSync(DIR, { recursive: true });
const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 1280, height: 800 }, locale: 'es-CO' });
pagina.on('dialog', (d) => d.dismiss());
const captura = async (nombre) => { await pagina.waitForTimeout(400); await pagina.screenshot({ path: `${DIR}/${nombre}.png` }); };
let fallos = 0;
async function paso(nombre, accion) {
  try { await accion(); await captura(nombre); console.log('OK   ' + nombre); }
  catch (e) { fallos++; console.log('FALLA ' + nombre + ': ' + e.message.split('\n')[0]); }
}
async function ingresar(usuario, clave) {
  await pagina.goto(BASE + '/login');
  await pagina.fill('#usuario', usuario);
  await pagina.fill('#contrasena', clave);
  await pagina.click('button[type=submit]');
}
async function abrirCuenta(nombre) {
  await pagina.goto(BASE + '/clientes');
  await pagina.fill('#buscarCliente', nombre.split(' ')[0]);
  await pagina.locator('tr', { hasText: nombre }).getByRole('link', { name: 'Ver cuenta' }).click();
  await pagina.waitForURL('**/estado-cuenta');
  await pagina.waitForSelector('[data-testid=saldo]');
}

await paso('01_ingreso', async () => { await pagina.goto(BASE + '/login'); await pagina.waitForSelector('#usuario'); });
await paso('02_ingreso_error', async () => { await ingresar('admin', 'clave-equivocada'); await pagina.waitForSelector('[role=alert]'); });
await paso('03_panel_administrador', async () => { await ingresar('admin', process.env.CLAVE_ADMIN); await pagina.waitForURL('**/panel'); await pagina.waitForSelector('text=Cartera total'); });
await paso('04_clientes', async () => { await pagina.goto(BASE + '/clientes'); await pagina.waitForSelector('table'); });
await paso('05_clientes_busqueda', async () => { await pagina.fill('#buscarCliente', 'Rosa'); await pagina.waitForTimeout(600); });
await paso('06_cliente_nuevo', async () => { await pagina.goto(BASE + '/clientes/nuevo'); await pagina.waitForSelector('#nombre'); });
await paso('07_cliente_editar', async () => {
  await pagina.goto(BASE + '/clientes'); await pagina.waitForSelector('table');
  await pagina.locator('tr', { hasText: 'Rosa Pérez' }).getByRole('link', { name: 'Editar' }).click();
  await pagina.waitForSelector('#cupo');
});
await paso('08_estado_cuenta', async () => { await abrirCuenta('Rosa Pérez'); });
await paso('09_abono', async () => { await pagina.click('text=Registrar abono'); await pagina.waitForSelector('#valor'); });
await paso('10_fiado_dentro_cupo', async () => {
  await pagina.goto(BASE + '/clientes'); await pagina.waitForSelector('table');
  await pagina.locator('tr', { hasText: 'Luis Gómez' }).getByRole('link', { name: 'Fiar' }).click();
  await pagina.fill('#valor', '10000'); await pagina.waitForSelector('text=Dentro del cupo disponible');
});
await paso('11_fiado_supera_cupo', async () => { await pagina.fill('#valor', '500000'); await pagina.waitForSelector('text=pendiente de autorización'); });
await paso('12_autorizaciones', async () => { await pagina.goto(BASE + '/fiados/autorizaciones'); await pagina.waitForTimeout(800); });
await paso('13_productos', async () => { await pagina.goto(BASE + '/productos'); await pagina.waitForSelector('table'); });
await paso('14_ventas_del_dia', async () => { await pagina.goto(BASE + '/ventas/hoy'); await pagina.waitForTimeout(800); });
await paso('15_nueva_venta', async () => { await pagina.goto(BASE + '/ventas/nueva'); await pagina.waitForSelector('#buscar'); });
await paso('16_nueva_venta_busqueda', async () => { await pagina.fill('#buscar', 'leche'); await pagina.waitForSelector('button:has-text("Leche 1 L")'); });
await paso('17_nueva_venta_pago', async () => {
  await pagina.click('button:has-text("Leche 1 L")');
  await pagina.fill('#efectivo', '4600'); await pagina.fill('#recibido', '5000');
  await pagina.waitForSelector('text=Pago completo.');
});
await paso('18_venta_registrada', async () => { await pagina.click('text=Confirmar venta'); await pagina.waitForURL(/\/ventas\/\d+$/); await pagina.waitForSelector('text=registrada'); });
await paso('19_menu_vendedor', async () => { await pagina.click('text=Salir'); await ingresar('vendedor1', process.env.CLAVE_VENDEDOR); await pagina.waitForURL('**/ventas/nueva'); });
await paso('20_clientes_vendedor', async () => { await pagina.goto(BASE + '/clientes'); await pagina.waitForSelector('table'); });
await paso('21_acceso_denegado', async () => { await pagina.goto(BASE + '/panel'); await pagina.waitForURL('**/acceso-denegado'); });

await navegador.close();
console.log(`Capturas con fallas: ${fallos}`);
process.exit(fallos ? 1 : 0);
