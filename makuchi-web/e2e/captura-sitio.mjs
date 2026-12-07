// Toma capturas de MAKUCHI en un servidor ya instalado: pantalla de ingreso y panel del administrador.
// Uso: BASE=http://localhost CLAVE_ADMIN=... PREFIJO=ubuntu CAPTURAS=carpeta [NAVEGADOR=chromium|firefox|webkit] node e2e/captura-sitio.mjs
import { chromium, firefox, webkit } from 'playwright';
import { mkdirSync } from 'node:fs';
const BASE = process.env.BASE || 'http://localhost';
const DIR = process.env.CAPTURAS || 'capturas-sitio';
const P = process.env.PREFIJO || 'sitio';
mkdirSync(DIR, { recursive: true });
const motor = { chromium, firefox, webkit }[process.env.NAVEGADOR || 'chromium'];
const navegador = await motor.launch();
const pagina = await navegador.newPage({ viewport: { width: 1280, height: 800 }, locale: 'es-CO' });
await pagina.goto(BASE + '/login');
await pagina.waitForSelector('#usuario');
await pagina.screenshot({ path: `${DIR}/${P}_01_ingreso.png` });
await pagina.fill('#usuario', 'admin');
await pagina.fill('#contrasena', process.env.CLAVE_ADMIN || '');
await pagina.click('button[type=submit]');
await pagina.waitForURL('**/panel');
await pagina.waitForSelector('text=Cartera total');
await pagina.screenshot({ path: `${DIR}/${P}_02_panel.png` });
await pagina.goto(BASE + '/api/estado');
await pagina.screenshot({ path: `${DIR}/${P}_03_api_estado.png` });
await navegador.close();
console.log(motor.name() + ' ' + navegador.version() + ': capturas de ' + BASE + ' guardadas en ' + DIR);
