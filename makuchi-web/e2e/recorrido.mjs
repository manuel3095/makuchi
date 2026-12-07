// Prueba de recorrido de MAKUCHI: front-end React + API Spring Boot + MySQL.
// Recorre las historias de usuario principales, verifica los resultados y guarda una captura de cada paso.
// Uso: BASE=http://localhost:4173 CLAVE_ADMIN=... CLAVE_VENDEDOR=... node e2e/recorrido.mjs
import { chromium } from 'playwright';
import { mkdirSync, writeFileSync } from 'node:fs';

const BASE = process.env.BASE || 'http://localhost:4173';
const DIR = process.env.CAPTURAS || 'e2e-capturas';
mkdirSync(DIR, { recursive: true });
const resultados = [];
let fallos = 0;

function verificar(historia, descripcion, condicion) {
  resultados.push(`${condicion ? 'CUMPLE' : 'NO CUMPLE'} | ${historia} | ${descripcion}`);
  if (!condicion) fallos++;
}

const navegador = await chromium.launch();
const pagina = await navegador.newPage({ viewport: { width: 1280, height: 800 }, locale: 'es-CO' });
pagina.on('dialog', (d) => d.accept());
const captura = (nombre) => pagina.screenshot({ path: `${DIR}/${nombre}.png`, fullPage: true });
const texto = async (selector) => (await pagina.locator(selector).first().innerText()).trim();

async function ingresar(usuario, clave) {
  await pagina.goto(BASE + '/login');
  await pagina.fill('#usuario', usuario);
  await pagina.fill('#contrasena', clave);
  await pagina.click('button[type=submit]');
}

try {
  // HU-01 Iniciar sesión
  await pagina.goto(BASE + '/login');
  await captura('01_login');
  await ingresar('admin', 'clave-equivocada');
  await pagina.waitForSelector('[role=alert]');
  verificar('HU-01', 'Con contraseña incorrecta muestra el mensaje de error en la autenticación', (await texto('[role=alert]')).includes('Error en la autenticación'));
  await captura('02_login_incorrecto');

  await ingresar('admin', process.env.CLAVE_ADMIN);
  await pagina.waitForURL('**/panel');
  await pagina.waitForSelector('text=Cartera total');
  verificar('HU-01 y HU-21', 'El administrador entra al panel principal', pagina.url().endsWith('/panel'));
  await captura('03_panel_administrador');

  // HU-03 Registrar cliente con validaciones
  await pagina.goto(BASE + '/clientes/nuevo');
  await pagina.fill('#nombre', 'Ana 123');
  await pagina.fill('#telefono', '12345');
  await pagina.fill('#cupo', '-1');
  await pagina.click('button[type=submit]');
  await pagina.waitForSelector('.invalid-feedback');
  verificar('HU-03', 'Muestra errores de validación en nombre, celular y cupo', (await pagina.locator('.is-invalid').count()) >= 3);
  await captura('04_cliente_validaciones');

  await pagina.fill('#nombre', 'Marta Ruiz');
  await pagina.fill('#apodo', 'La del 30');
  await pagina.fill('#telefono', '3045550030');
  await pagina.fill('#direccion', 'Calle 30');
  await pagina.fill('#cupo', '50000');
  if (await pagina.locator('#autoriza').count()) await pagina.check('#autoriza');
  await pagina.click('button[type=submit]');
  await pagina.waitForURL('**/clientes');
  await pagina.waitForSelector('text=Marta Ruiz');
  verificar('HU-03', 'El cliente registrado aparece en la lista', true);
  await captura('05_cliente_registrado');

  // HU-04 Fiado que supera el cupo
  await pagina.locator('tr', { hasText: 'Marta Ruiz' }).getByRole('link', { name: 'Fiar' }).click();
  await pagina.fill('#valor', '60000');
  await pagina.waitForSelector('text=pendiente de autorización');
  await captura('06_fiado_supera_cupo');
  await pagina.click('text=Enviar a autorización');
  await pagina.waitForURL('**/estado-cuenta**');
  await pagina.waitForSelector('text=pendientes de autorización');
  verificar('HU-04', 'El fiado que supera el cupo queda pendiente', true);
  await captura('07_estado_cuenta_pendiente');

  // HU-04 Autorizar fiado
  await pagina.goto(BASE + '/fiados/autorizaciones');
  await pagina.waitForSelector('text=Marta Ruiz');
  await captura('08_autorizaciones');
  await pagina.locator('tr', { hasText: 'Marta Ruiz' }).getByRole('button', { name: 'Autorizar' }).click();
  await pagina.waitForTimeout(800);
  verificar('HU-04', 'El fiado autorizado sale de la lista de pendientes', (await pagina.locator('tr', { hasText: 'Marta Ruiz' }).count()) === 0);
  await captura('09_fiado_autorizado');

  // HU-05 Registrar abono
  await pagina.goto(BASE + '/clientes');
  await pagina.waitForSelector('text=Marta Ruiz');
  const fila = pagina.locator('tr', { hasText: 'Marta Ruiz' });
  await fila.getByRole('link', { name: 'Ver cuenta' }).click();
  await pagina.waitForURL('**/estado-cuenta');
  const idCliente = pagina.url().match(/clientes\/(\d+)/)[1];
  await pagina.goto(`${BASE}/clientes/${idCliente}/abono`);
  await pagina.fill('#valor', '100000');
  await pagina.click('button[type=submit]');
  await pagina.waitForSelector('[role=alert], .invalid-feedback:visible');
  await captura('10_abono_mayor_que_saldo');
  verificar('HU-05', 'Rechaza un abono mayor que el saldo', /mayor que el saldo/i.test(await pagina.locator('body').innerText()));
  await pagina.fill('#valor', '20000');
  await pagina.selectOption('#medio', 'NEQUI');
  await pagina.fill('#comprobante', 'M450001');
  await pagina.click('button[type=submit]');
  await pagina.waitForURL('**/estado-cuenta**');
  await pagina.waitForSelector('text=Abono');
  verificar('HU-05 y HU-06', 'El abono aparece en el estado de cuenta', /Abono/.test(await pagina.locator('table').innerText()));
  await captura('11_estado_cuenta_con_abono');

  // HU-09 Vendedor: venta con pago combinado
  await pagina.click('text=Salir');
  await ingresar('vendedor1', process.env.CLAVE_VENDEDOR);
  await pagina.waitForURL('**/ventas/nueva');
  verificar('HU-01', 'El vendedor entra directamente a Ventas', pagina.url().endsWith('/ventas/nueva'));
  await pagina.fill('#buscar', 'arroz');
  await pagina.click('button:has-text("Arroz Diana 500 g")');
  await pagina.fill('#buscar', 'gaseosa');
  await pagina.click('button:has-text("Gaseosa 1,5 L")');
  await pagina.fill('[aria-label="Cantidad de Arroz Diana 500 g"]', '2');
  await pagina.fill('#efectivo', '6500');
  await pagina.fill('#recibido', '10000');
  await pagina.fill('#nequi', '5000');
  await pagina.fill('#comprobante', 'M450002');
  await pagina.waitForSelector('text=Pago completo.');
  verificar('HU-09', 'Calcula total $ 11.500 y vuelto $ 3.500', (await texto('[data-testid=total]')).includes('11.500') && (await texto('[data-testid=vuelto]')).includes('3.500'));
  await captura('12_nueva_venta_pago_combinado');
  await pagina.click('text=Confirmar venta');
  await pagina.waitForURL(/\/ventas\/\d+$/);
  await pagina.waitForSelector('text=registrada');
  verificar('HU-09', 'La venta queda registrada con su número', true);
  await captura('13_venta_registrada');

  await pagina.goto(BASE + '/ventas/hoy');
  await pagina.waitForSelector('table');
  verificar('HU-10', 'La venta aparece en las ventas del día', /Efectivo \+ Nequi/.test(await pagina.locator('table').innerText()));
  await captura('14_ventas_del_dia');

  // HU-02 Control de acceso por rol
  await pagina.goto(BASE + '/panel');
  await pagina.waitForURL('**/acceso-denegado');
  verificar('HU-02', 'El vendedor no puede abrir el panel del administrador', pagina.url().endsWith('/acceso-denegado'));
  await captura('15_acceso_denegado_vendedor');

  // Diseño responsivo
  await pagina.setViewportSize({ width: 390, height: 844 });
  await pagina.goto(BASE + '/ventas/nueva');
  await pagina.waitForSelector('#buscar');
  await captura('16_venta_celular');
} catch (e) {
  fallos++;
  resultados.push('ERROR | ' + e.message.split('\n')[0]);
  await captura('error').catch(() => {});
} finally {
  await navegador.close();
}

const informe = resultados.join('\n') + `\n\nVerificaciones: ${resultados.length} · Fallidas: ${fallos}\n`;
writeFileSync(`${DIR}/resultados.txt`, informe);
console.log(informe);
process.exit(fallos ? 1 : 0);
