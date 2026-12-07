// Video tutorial de MAKUCHI para el rol vendedor: graba el navegador con rótulos explicativos.
// Uso: BASE=... CLAVE_VENDEDOR=... VIDEO=tutorial-video node e2e/tutorial.mjs
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';

const BASE = process.env.BASE || 'http://localhost:4173';
const VIDEO = process.env.VIDEO || 'tutorial-video';
mkdirSync(VIDEO, { recursive: true });
const navegador = await chromium.launch({ slowMo: 250 });
const contexto = await navegador.newContext({ viewport: { width: 1280, height: 800 }, locale: 'es-CO', recordVideo: { dir: VIDEO, size: { width: 1280, height: 800 } } });
const pagina = await contexto.newPage();
pagina.on('dialog', (d) => d.dismiss());
let rotulo = '';

async function pintarRotulo() {
  if (!rotulo) return;
  await pagina.evaluate((t) => {
    let r = document.getElementById('rotulo-tutorial');
    if (!r) {
      r = document.createElement('div');
      r.id = 'rotulo-tutorial';
      r.style.cssText = 'position:fixed;left:0;right:0;bottom:0;z-index:99999;background:rgba(15,32,52,.92);color:#fff;font:600 20px Arial,sans-serif;padding:14px 24px;line-height:1.35;pointer-events:none';
      document.body.appendChild(r);
    }
    r.textContent = t;
  }, rotulo).catch(() => {});
}
pagina.on('load', () => { pintarRotulo(); });
async function decir(texto, ms = 4200) { rotulo = texto; await pintarRotulo(); await pagina.waitForTimeout(ms); }
async function escribir(selector, texto) { await pagina.locator(selector).fill(''); await pagina.locator(selector).pressSequentially(texto, { delay: 90 }); }
async function portada(titulo, subtitulo, ms = 4500, volverA = null) {
  rotulo = '';
  await pagina.setContent(`<body style="margin:0;height:100vh;display:flex;flex-direction:column;justify-content:center;align-items:center;font-family:Arial,sans-serif;background:#fff;color:#0f2034">
    <div style="font-size:56px;font-weight:700;letter-spacing:6px">MAKUCHI</div>
    <div style="font-size:32px;font-weight:700;margin-top:24px">${titulo}</div>
    <div style="font-size:22px;margin-top:16px;color:#333;max-width:900px;text-align:center">${subtitulo}</div></body>`);
  await pagina.waitForTimeout(ms);
  if (volverA) await pagina.goto(volverA);
}

try {
  await portada('Tutorial para el vendedor', 'Tienda La Gran Parada · Cómo registrar ventas, fiados y abonos en el mostrador', 6000);
  await portada('1. Ingresar al sistema', 'Usuario y contraseña que le entrega el administrador');
  await pagina.goto(BASE + '/login');
  await decir('Abra MAKUCHI en el navegador. Escriba su usuario y su contraseña.');
  await escribir('#usuario', 'vendedor1');
  await escribir('#contrasena', process.env.CLAVE_VENDEDOR || '');
  await decir('Pulse «Ingresar». Si se equivoca, el sistema le avisa y puede intentar de nuevo.', 3000);
  await pagina.click('button[type=submit]');
  await pagina.waitForURL('**/ventas/nueva');
  await decir('El vendedor entra directo a «Nueva venta». A la izquierda está el menú: Ventas, Clientes y fiados, y Productos.', 5000);

  await portada('2. Registrar una venta', 'Buscar productos, ajustar cantidades y cobrar en efectivo, Nequi o Daviplata');
  await pagina.goto(BASE + '/ventas/nueva');
  await decir('Escriba al menos dos letras del producto o lea el código de barras.');
  await escribir('#buscar', 'arroz');
  await decir('Toque el producto para agregarlo a la venta.', 3000);
  await pagina.click('button:has-text("Arroz Diana 500 g")');
  await escribir('#buscar', 'jab');
  await pagina.click('button:has-text("Jabón de barra")');
  await decir('Cambie la cantidad si el cliente lleva más de una unidad. El total se calcula solo.');
  await pagina.fill('[aria-label="Cantidad de Arroz Diana 500 g"]', '2');
  await decir('Ahora el pago. Puede combinar medios: aquí una parte en efectivo y otra por Nequi.');
  await escribir('#efectivo', '4000');
  await escribir('#recibido', '5000');
  await decir('En «Efectivo recibido» escriba con cuánto pagó el cliente: el sistema calcula el vuelto.');
  await escribir('#nequi', '4900');
  await decir('Si pagan por Nequi o Daviplata, el número de comprobante es obligatorio.');
  await escribir('#comprobante', 'M780001');
  await pagina.waitForSelector('text=Pago completo.');
  await decir('Cuando aparece «Pago completo» puede confirmar. Revise el vuelto antes de entregarlo.', 4500);
  await pagina.click('text=Confirmar venta');
  await pagina.waitForURL(/\/ventas\/\d+$/);
  await decir('La venta queda registrada con su número y el inventario se descuenta automáticamente.', 5000);
  await pagina.goto(BASE + '/ventas/hoy');
  await decir('En «Ventas del día» ve todas las ventas de hoy con su medio de pago.', 5000);

  await portada('3. Clientes y estado de cuenta', 'Consultar el cupo, el saldo y los movimientos de un vecino');
  await pagina.goto(BASE + '/clientes');
  await decir('En «Clientes y fiados» busque al cliente por su nombre o por su apodo.');
  await escribir('#buscarCliente', 'Rosa');
  await decir('La lista muestra el cupo, lo que debe y lo que tiene disponible para fiar.', 4500);
  await pagina.locator('tr', { hasText: 'Rosa Pérez' }).getByRole('link', { name: 'Ver cuenta' }).click();
  await pagina.waitForURL('**/estado-cuenta');
  await decir('El estado de cuenta muestra cada fiado y cada abono con la fecha y el saldo que va quedando.', 5500);

  const cuentaRosa = pagina.url();
  await portada('4. Registrar un abono', 'Cuando el cliente paga parte o toda su deuda', 4500, cuentaRosa);
  await pagina.waitForSelector('[data-testid=saldo]');
  await pagina.click('text=Registrar abono');
  await decir('Escriba el valor del abono. No puede ser mayor que lo que debe el cliente.');
  await escribir('#valor', '5000');
  await pagina.selectOption('#medio', 'EFECTIVO');
  await decir('Elija el medio de pago. Para Nequi o Daviplata escriba también el comprobante.', 4000);
  await pagina.click('button[type=submit]');
  await pagina.waitForURL('**/estado-cuenta**');
  await decir('El abono aparece en el estado de cuenta y el saldo baja de inmediato.', 5000);

  await portada('5. Fiar a un cliente', 'Dentro del cupo queda registrado; si lo supera, lo autoriza el administrador');
  await pagina.goto(BASE + '/clientes');
  await escribir('#buscarCliente', 'Luis');
  await pagina.locator('tr', { hasText: 'Luis Gómez' }).getByRole('link', { name: 'Fiar' }).click();
  await decir('Escriba el valor que el cliente se lleva fiado.');
  await escribir('#valor', '12000');
  await pagina.waitForSelector('text=Dentro del cupo disponible');
  await decir('El sistema le dice si está dentro del cupo disponible.', 3500);
  await escribir('#valor', '500000');
  await pagina.waitForSelector('text=pendiente de autorización');
  await decir('Si el valor supera el cupo, el fiado no se registra de una vez: queda pendiente para que el administrador lo autorice.', 6000);
  await escribir('#valor', '12000');
  await pagina.getByRole('button', { name: 'Registrar fiado' }).click();
  await pagina.waitForURL('**/estado-cuenta**');
  await decir('Con un valor dentro del cupo, el fiado queda registrado en la cuenta del cliente.', 5000);

  await portada('6. Productos y salir', 'Consultar precios y existencias');
  await pagina.goto(BASE + '/productos');
  await decir('En «Productos» consulta el precio y la existencia. Los que llegan a la existencia mínima se marcan para pedir más.', 6000);
  await decir('Al terminar su turno pulse «Salir» para cerrar la sesión.', 3500);
  await pagina.click('text=Salir');
  await pagina.waitForURL('**/login');
  await portada('¡Listo!', 'Ya sabe registrar ventas, consultar clientes, recibir abonos y fiar con MAKUCHI.', 6000);
} catch (e) {
  console.log('ERROR ' + e.message.split('\n')[0]);
  process.exitCode = 1;
}
await contexto.close();
await navegador.close();
