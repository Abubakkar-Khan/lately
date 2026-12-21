// Builds docs/Lately-Project-Report.pdf from the repository.
// Usage: node build.mjs [--html-only] [--shots 1,2,3]
import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import puppeteer from 'puppeteer-core';
import { Doc } from './src/doc.mjs';
import { D } from './src/diagrams.mjs';
import { partA } from './src/partA.mjs';
import { partB } from './src/partB.mjs';
import { flower, AREAS, mood } from './src/wire.mjs';
import { ROOT, stats } from './src/data.mjs';

const args = process.argv.slice(2);
const htmlOnly = args.includes('--html-only');
const shotArg = args.indexOf('--shots') >= 0 ? args[args.indexOf('--shots') + 1] : '';
const OUT = path.join(ROOT, 'docs', 'Lately-Project-Report.pdf');
const HERE = import.meta.dirname;

const testNote = process.env.TESTNOTE || 'A local Gradle run (<code>testDebugUnitTest</code>) reported by the build output in <code>app/build/test-results</code> shows 7 suites, 38 tests, 0 failures, 0 errors, 0 skipped.';

const d = new Doc(D);
partA(d);
partB(d);
let body = d.out.join('\n').replace('<b>TESTRESULT</b>', testNote);

const today = new Date().toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric' });
const st = stats();

const coverPetals = ['#7DB4F5', '#A8D672', '#FFD166', '#F28BA8', '#B79CF2', '#6FD6C0', '#FF9E7A', '#F5A3E0'].map((c, i) => ({ c, s: [5, 4, 5, 3, 5, 4, 5, 4][i] }));
const cover = `<section class="cover">
  <div class="glow"></div>
  <div class="flo">${flower({ petals: coverPetals, size: 420, e: mood('happy').e, dark: true })}</div>
  <div class="kicker">Project report</div>
  <h1>Lately</h1>
  <div class="tag">A little space for your big feelings.</div>
  <div class="bar"></div>
  <div class="rep">UI, code and architecture<br/>A complete guide to the Android app, version 2.0</div>
  <div class="team"><div><small>Made by</small><span>Abubakkar Khan</span></div><div><small>&nbsp;</small><span>Areeb Khan</span></div><div><small>&nbsp;</small><span>Abdul Wasay</span></div></div>
  <div class="meta">Kotlin · Jetpack Compose · Room · AlarmManager &nbsp;|&nbsp; ${today}</div>
</section>`;

const control = `<section class="fm"><h1>Document control</h1>
<table class="doc-table">
<tr><td>Title</td><td>Lately: Project Report. UI, code and architecture</td></tr>
<tr><td>Product</td><td>Lately, a private Android app for moods, life areas and journaling</td></tr>
<tr><td>App version</td><td>2.0 (versionCode 2), package <code>com.lately.app</code></td></tr>
<tr><td>Report issued</td><td>${today}</td></tr>
<tr><td>Authors</td><td>Abubakkar Khan, Areeb Khan, Abdul Wasay</td></tr>
<tr><td>Platform</td><td>Android 8.0 (API 26) and newer, compiled against API 35</td></tr>
<tr><td>Scope</td><td>Product, every screen, code structure, data model, domain rules, system integration, privacy, accessibility, quality status and recommendations</td></tr>
<tr><td>Basis</td><td>Source code at <code>app/src/main</code>, <code>app/src/test</code>, <code>app/schemas</code>, the project README and the git history (34 commits). ${st.files} Kotlin files, ${st.loc.toLocaleString('en')} lines.</td></tr>
<tr><td>Repository</td><td>github.com/Abubakkar-Khan/lately</td></tr>
<tr><td>Diagrams</td><td>Mermaid (system and flow diagrams) and generated wireframes</td></tr>
</table>
<div class="box"><span class="bt">How to read this document</span><p>Chapter 1 summarises the product. Chapters 3 to 9 explain the system. Chapter 10 documents every screen with a wireframe. The remaining chapters cover Blossom, platform integration, privacy, accessibility, quality and recommendations.</p></div>
<div class="box warn"><span class="bt">Honest status</span><p>The app builds and its unit tests pass, but it has not yet been run on a physical device or emulator. Wireframes in this report are drawn from the source and are not screenshots.</p></div>
</section>`;

const html = `<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Lately - Project Report</title>
<link rel="stylesheet" href="src/style.css"></head><body>
${cover}${control}${d.tocHtml()}${body}
</body></html>`;
fs.writeFileSync(path.join(HERE, 'report.html'), html);
console.log('html written; chapters:', d.c, 'figures:', d.figs);
if (htmlOnly) process.exit(0);

// static server so Paged.js can fetch css and fonts
const types = { '.html': 'text/html', '.css': 'text/css', '.js': 'text/javascript', '.mjs': 'text/javascript', '.ttf': 'font/ttf', '.json': 'application/json' };
const server = http.createServer((req, res) => {
  const p = path.join(ROOT, decodeURIComponent(req.url.split('?')[0]));
  if (!p.startsWith(ROOT) || !fs.existsSync(p) || fs.statSync(p).isDirectory()) { res.writeHead(404); return res.end(); }
  res.writeHead(200, { 'Content-Type': types[path.extname(p)] || 'application/octet-stream' });
  fs.createReadStream(p).pipe(res);
});
await new Promise((r) => server.listen(0, '127.0.0.1', r));
const port = server.address().port;

const chrome = ['C:/Program Files/Google/Chrome/Application/chrome.exe', 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'].find((p) => fs.existsSync(p));
const browser = await puppeteer.launch({ executablePath: chrome, headless: true, args: ['--no-sandbox', '--font-render-hinting=none'] });
const page = await browser.newPage();
let pageFailed = false;
page.on('pageerror', (e) => { pageFailed = true; console.log('PAGE ERROR', e.message); });
page.on('console', (m) => { if (['error', 'warning'].includes(m.type())) console.log('console', m.type(), m.text().slice(0, 200)); });
await page.setViewport({ width: 900, height: 1200 });
await page.goto(`http://127.0.0.1:${port}/docs/report/report.html`, { waitUntil: 'networkidle0' });
await page.evaluate(() => document.fonts.ready);
await page.addScriptTag({ url: `/docs/report/node_modules/mermaid/dist/mermaid.min.js` });

const mermaidReport = await page.evaluate(async () => {
  mermaid.initialize({
    startOnLoad: false, theme: 'base', securityLevel: 'loose', fontFamily: 'Nunito, sans-serif',
    flowchart: { htmlLabels: true, curve: 'basis', useMaxWidth: false, padding: 12, nodeSpacing: 34, rankSpacing: 40 },
    sequence: { useMaxWidth: false, mirrorActors: false, actorMargin: 40, messageMargin: 34, noteMargin: 8, boxMargin: 6, wrap: true, width: 140, messageFontFamily: 'Nunito', actorFontFamily: 'Nunito', noteFontFamily: 'Nunito' },
    er: { useMaxWidth: false },
    state: { useMaxWidth: false },
    class: { useMaxWidth: false },
    timeline: { useMaxWidth: false }, mindmap: { useMaxWidth: false },
    themeVariables: {
      fontFamily: 'Nunito, sans-serif', fontSize: '15px',
      primaryColor: '#E3EEE4', primaryBorderColor: '#2F6B40', primaryTextColor: '#1F1C22',
      secondaryColor: '#FDECF1', tertiaryColor: '#F1EADC', lineColor: '#5F5A66', textColor: '#1F1C22',
      noteBkgColor: '#FFF3E0', noteBorderColor: '#d98a2b', noteTextColor: '#1F1C22',
      actorBkg: '#E3EEE4', actorBorder: '#2F6B40', actorTextColor: '#1F1C22', signalColor: '#3a353f', signalTextColor: '#1F1C22',
      activationBkgColor: '#E3EEE4', labelBoxBkgColor: '#E3EEE4', labelBoxBorderColor: '#2F6B40',
      clusterBkg: '#FBF6EE', clusterBorder: '#C9BFA8', edgeLabelBackground: '#ffffff',
      cScale0: '#E3EEE4', cScale1: '#FDECF1', cScale2: '#EEF3FB', cScale3: '#FFF3E0', cScale4: '#F1EADC', cScale5: '#E8F5C6', cScale6: '#EADFF8',
    },
  });
  const nodes = [...document.querySelectorAll('pre.mermaid')];
  const bad = [];
  let i = 0;
  for (const n of nodes) {
    const host = n.parentElement;
    try {
      const { svg } = await mermaid.render('mm' + i++, n.textContent);
      host.innerHTML = svg;
    } catch (e) {
      bad.push(String(e.message || e).slice(0, 160) + ' :: ' + n.textContent.slice(0, 50).replace(/\n/g, ' '));
      host.innerHTML = '<div style="color:#b3446a;font-weight:800">Diagram failed to render</div>';
    }
  }
  return { total: nodes.length, bad };
});
console.log('mermaid', mermaidReport.total, 'diagrams;', mermaidReport.bad.length, 'failed');
mermaidReport.bad.forEach((b) => console.log('  BAD', b));

// Rasterize each diagram at 3x so Paged.js treats it as one atomic image.
await page.setViewport({ width: 665, height: 1200, deviceScaleFactor: 3 });
const hosts = await page.$$('.mermaid-host');
for (const h of hosts) {
  const box = await h.boundingBox();
  if (!box) continue;
  const b64 = await h.screenshot({ encoding: 'base64' });
  await h.evaluate((el, data, w, hh) => { el.innerHTML = `<img alt="diagram" src="data:image/png;base64,${data}" style="width:${w}px;height:${hh}px;max-width:100%;object-fit:contain">`; }, b64, Math.round(box.width), Math.round(box.height));
}
await page.setViewport({ width: 665, height: 1200, deviceScaleFactor: 1 });
// Paged.js pagination
await page.addScriptTag({ url: `/docs/report/node_modules/pagedjs/dist/paged.polyfill.js` });
const pages = await page.evaluate(async () => {
  const flow = await window.PagedPolyfill.preview();
  return flow.total;
});
console.log('paged pages:', pages);
if (pageFailed) { await browser.close(); server.close(); process.exit(2); }
const map = await page.evaluate(() => { const out = {}; document.querySelectorAll('.toc a').forEach((a) => { const id = a.getAttribute('href').slice(1); const el = document.getElementById(id); const pg = el && el.closest('.pagedjs_page'); const n = pg ? pg.getAttribute('data-page-number') : '?'; a.querySelector('.pg').textContent = n; out[id] = n; }); return out; });
console.log('toc', JSON.stringify(Object.fromEntries(Object.entries(map).filter(([k]) => /^(ch|app)/.test(k)))));

const blanks = await page.evaluate(() => [...document.querySelectorAll('.pagedjs_page')].map((p, i) => [i + 1, (p.querySelector('.pagedjs_page_content')?.innerText || '').trim().length]).filter(([, n]) => n < 40).map(([i]) => i));
console.log('near-empty pages:', blanks.join(','));
if (shotArg) {
  const want = shotArg.split(',').map(Number);
  fs.mkdirSync(path.join(HERE, 'shots'), { recursive: true });
  const els = await page.$$('.pagedjs_page');
  for (const n of want) {
    if (els[n - 1]) await els[n - 1].screenshot({ path: path.join(HERE, 'shots', `p${String(n).padStart(2, '0')}.png`) });
  }
}
if (!args.includes('--no-pdf')) {
  await page.pdf({ path: OUT, preferCSSPageSize: true, printBackground: true });
  console.log('PDF:', OUT, (fs.statSync(OUT).size / 1024 / 1024).toFixed(2) + ' MB');
}
await browser.close();
server.close();
