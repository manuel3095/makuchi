// Prueba de recorrido de MAKUCHI: front-end React + API Spring Boot + MySQL.
// Recorre las historias de usuario principales, verifica los resultados y guarda una captura de cada paso.
// Uso: BASE=http://localhost:4173 CLAVE_ADMIN=... CLAVE_VENDEDOR=... node e2e/recorrido.mjs
// Con VIDEO=<carpeta> graba en video la ejecución, con un rótulo que indica la prueba en curso.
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

const VIDEO = process.env.VIDEO;
const navegador = await chromium.launch({ slowMo: VIDEO ? 120 : 0 });
const contexto = await navegador.newContext({
  viewport: { width: 1280, height: 800 },
  locale: 'es-CO',
  ...(VIDEO ? { recordVideo: { dir: VIDEO, size: { width: 1280, height: 800 } } } : {}),
});
const pagina = await contexto.newPage();
pagina.on('dialog', (d) => d.accept());
let rotuloActual = '';

// Rótulo visible solo en el video: indica la historia de usuario que se está probando
async function mostrarRotulo() {
  if (!VIDEO || !rotuloActual) return;
  await pagina.evaluate((t) => {
    let r = document.getElementById('rotulo-prueba');
    if (!r) {
      r = document.createElement('div');
      r.id = 'rotulo-prueba';
      r.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:99999;background:rgba(20,20,20,.88);color:#fff;font:600 18px Arial,sans-serif;padding:12px 20px;pointer-events:none';
      document.body.appendChild(r);
    }
    r.textContent = t;
  }, rotuloActual).catch(() => {});
}
async function prueba(t) {
  rotuloActual = t;
  await mostrarRotulo();
  if (VIDEO) await pagina.waitForTimeout(1200);
}
pagina.on('load', () => { mostrarRotulo(); });
const captura = async (nombre) => {
  await pagina.evaluate(() => document.getElementById('rotulo-prueba')?.remove()).catch(() => {});
  await pagina.screenshot({ path: `${DIR}/${nombre}.png`, fullPage: true });
  await mostrarRotulo();
  if (VIDEO) await pagina.waitForTimeout(900);
};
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
  await prueba('Prueba 1 · HU-01 Iniciar sesión con contraseña incorrecta');
  await captura('01_login');
  await ingresar('admin', 'clave-equivocada');
  await pagina.waitForSelector('[role=alert]');
  verificar('HU-01', 'Con contraseña incorrecta muestra el mensaje de error en la autenticación', (await texto('[role=alert]')).includes('Error en la autenticación'));
  await captura('02_login_incorrecto');

  await prueba('Prueba 2 · HU-01 y HU-21 El administrador ingresa y ve el panel del día');
  await ingresar('admin', process.env.CLAVE_ADMIN);
  await pagina.waitForURL('**/panel');
  await pagina.waitForSelector('text=Cartera total');
  verificar('HU-01 y HU-21', 'El administrador entra al panel principal', pagina.url().endsWith('/panel'));
  await captura('03_panel_administrador');

  // HU-03 Registrar cliente con validaciones
  await pagina.goto(BASE + '/clientes/nuevo');
  await prueba('Prueba 3 · HU-03 Validaciones del formulario de cliente');
  await pagina.fill('#nombre', 'Ana 123');
  await pagina.fill('#telefono', '12345');
  await pagina.fill('#cupo', '-1');
  await pagina.click('button[type=submit]');
  await pagina.waitForSelector('.invalid-feedback');
  verificar('HU-03', 'Muestra errores de validación en nombre, celular y cupo', (await pagina.locator('.is-invalid').count()) >= 3);
  await captura('04_cliente_validaciones');

  await prueba('Prueba 4 · HU-03 Registrar cliente con cupo de $ 50.000');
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
  await prueba('Prueba 5 · HU-04 Fiado de $ 60.000 que supera el cupo');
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
  await prueba('Prueba 6 · HU-07 El administrador autoriza el fiado pendiente');
  await pagina.waitForSelector('text=Marta Ruiz');
  await captura('08_autorizaciones');
  await pagina.locator('tr', { hasText: 'Marta Ruiz' }).getByRole('button', { name: 'Autorizar' }).click();
  await pagina.waitForTimeout(800);
  verificar('HU-07', 'El fiado autorizado sale de la lista de pendientes', (await pagina.locator('tr', { hasText: 'Marta Ruiz' }).count()) === 0);
  await captura('09_fiado_autorizado');

  // HU-05 Registrar abono
  await pagina.goto(BASE + '/clientes');
  await pagina.waitForSelector('text=Marta Ruiz');
  const fila = pagina.locator('tr', { hasText: 'Marta Ruiz' });
  await fila.getByRole('link', { name: 'Ver cuenta' }).click();
  await pagina.waitForURL('**/estado-cuenta');
  const idCliente = pagina.url().match(/clientes\/(\d+)/)[1];
  await pagina.goto(`${BASE}/clientes/${idCliente}/abono`);
  await prueba('Prueba 7 · HU-05 Abono mayor que el saldo');
  await pagina.fill('#valor', '100000');
  await pagina.click('button[type=submit]');
  await pagina.waitForSelector('[role=alert], .invalid-feedback:visible');
  await captura('10_abono_mayor_que_saldo');
  verificar('HU-05', 'Rechaza un abono mayor que el saldo', /mayor que el saldo/i.test(await pagina.locator('body').innerText()));
  await prueba('Prueba 8 · HU-05 y HU-06 Abono de $ 20.000 por Nequi');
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
  await prueba('Prueba 9 · HU-01 El vendedor ingresa directo a Nueva venta');
  await ingresar('vendedor1', process.env.CLAVE_VENDEDOR);
  await pagina.waitForURL('**/ventas/nueva');
  verificar('HU-01', 'El vendedor entra directamente a Ventas', pagina.url().endsWith('/ventas/nueva'));
  await prueba('Prueba 10 · HU-09 Venta con pago combinado en efectivo y Nequi');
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
  await prueba('Prueba 11 · HU-09 Confirmar y registrar la venta');
  await pagina.click('text=Confirmar venta');
  await pagina.waitForURL(/\/ventas\/\d+$/);
  await pagina.waitForSelector('text=registrada');
  verificar('HU-09', 'La venta queda registrada con su número', true);
  await captura('13_venta_registrada');

  await pagina.goto(BASE + '/ventas/hoy');
  await prueba('Prueba 12 · HU-10 La venta aparece en las ventas del día');
  await pagina.waitForSelector('table');
  verificar('HU-10', 'La venta aparece en las ventas del día', /Efectivo \+ Nequi/.test(await pagina.locator('table').innerText()));
  await captura('14_ventas_del_dia');

  // HU-13 Alerta de existencia mínima: la leche queda en el mínimo después de una venta de 5 unidades
  await pagina.goto(BASE + '/ventas/nueva');
  await prueba('Prueba 13 · HU-13 Venta de 5 litros de leche y alerta de existencia mínima');
  await pagina.fill('#buscar', 'leche');
  await pagina.click('button:has-text("Leche 1 L")');
  await pagina.fill('[aria-label="Cantidad de Leche 1 L"]', '5');
  await pagina.fill('#efectivo', '23000');
  await pagina.fill('#recibido', '23000');
  await pagina.waitForSelector('text=Pago completo.');
  await pagina.click('text=Confirmar venta');
  await pagina.waitForURL(/\/ventas\/\d+$/);
  await pagina.goto(BASE + '/productos');
  await pagina.waitForSelector('table');
  const filaLeche = await pagina.locator('tr', { hasText: 'Leche 1 L' }).innerText();
  verificar('HU-13', 'La leche aparece «En el mínimo» después de la venta', /En el mínimo/.test(filaLeche));
  await captura('15_alerta_existencia_minima');

  // HU-02 Control de acceso por rol
  await pagina.goto(BASE + '/panel');
  await pagina.waitForURL('**/acceso-denegado');
  await prueba('Prueba 14 · HU-02 El vendedor no puede abrir el panel del administrador');
  verificar('HU-02', 'El vendedor no puede abrir el panel del administrador', pagina.url().endsWith('/acceso-denegado'));
  await captura('16_acceso_denegado_vendedor');

} catch (e) {
  fallos++;
  resultados.push('ERROR | ' + e.message.split('\n')[0]);
  await captura('error').catch(() => {});
}

const informe = resultados.join('\n') + `\n\nVerificaciones: ${resultados.length} · Fallidas: ${fallos}\n`;
if (VIDEO) {
  // Pantalla final del video con el resumen de resultados
  rotuloActual = '';
  const filas = resultados.map((r) => `<tr><td>${r.split(' | ').join('</td><td>')}</td></tr>`).join('');
  await pagina.setContent(`<body style="font:16px Arial,sans-serif;margin:40px"><h2>MAKUCHI · Resultado de las pruebas de extremo a extremo</h2>
    <table border="1" cellpadding="6" style="border-collapse:collapse">${filas}</table>
    <p><b>Verificaciones: ${resultados.length} · Fallidas: ${fallos}</b></p></body>`);
  await pagina.waitForTimeout(5000);
}
await contexto.close();
await navegador.close();
writeFileSync(`${DIR}/resultados.txt`, informe);
console.log(informe);
process.exit(fallos ? 1 : 0);
