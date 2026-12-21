export const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

export class Doc {
  constructor(diagrams) { this.out = []; this.toc = []; this.c = 0; this.s = 0; this.D = diagrams; this.figs = 0; }
  add(h) { this.out.push(h); return this; }
  ch(title) {
    this.c++; this.s = 0;
    const id = `ch${this.c}`;
    this.toc.push({ lvl: 1, n: String(this.c), title, id });
    this.out.push(`<h1 class="ch" id="${id}"><span class="num">Chapter ${String(this.c).padStart(2, '0')}</span><span class="tt">${title}</span></h1>`);
    return this;
  }
  appendix(letter, title) {
    this.c = letter; this.s = 0;
    const id = `app${letter}`;
    this.toc.push({ lvl: 1, n: letter, title, id });
    this.out.push(`<h1 class="ch" id="${id}"><span class="num">Appendix ${letter}</span><span class="tt">${title}</span></h1>`);
    return this;
  }
  sec(title) {
    this.s++;
    const id = `s${this.c}-${this.s}`;
    this.toc.push({ lvl: 2, n: `${this.c}.${this.s}`, title, id });
    this.out.push(`<h2 id="${id}"><span class="n">${this.c}.${this.s}</span>${title}</h2>`);
    return this;
  }
  p(t) { return this.add(`<p>${t}</p>`); }
  lead(t) { return this.add(`<p class="lead">${t}</p>`); }
  h3(t) { return this.add(`<h3>${t}</h3>`); }
  h4(t) { return this.add(`<h4>${t}</h4>`); }
  ul(items) { return this.add(`<ul>${items.map((i) => `<li>${i}</li>`).join('')}</ul>`); }
  ol(items) { return this.add(`<ol>${items.map((i) => `<li>${i}</li>`).join('')}</ol>`); }
  box(title, body, kind = '') { return this.add(`<div class="box ${kind}"><span class="bt">${title}</span>${body.startsWith('<') ? body : `<p>${body}</p>`}</div>`); }
  code(t) { return this.add(`<pre><code>${esc(t)}</code></pre>`); }
  table(head, rows, cls = '') {
    return this.add(`<table class="t ${cls}"><thead><tr>${head.map((h) => `<th>${h}</th>`).join('')}</tr></thead><tbody>${rows.map((r) => `<tr>${r.map((c) => `<td>${c}</td>`).join('')}</tr>`).join('')}</tbody></table>`);
  }
  fig(key, caption, cls = '') {
    this.figs++;
    const src = this.D[key];
    if (!src) throw new Error('missing diagram ' + key);
    return this.add(`<figure class="${cls}"><div class="diagram"><div class="mermaid-host"><pre class="mermaid">${esc(src)}</pre></div></div><figcaption><b>Figure ${this.figs}.</b> ${caption}</figcaption></figure>`);
  }
  raw(html, caption = '', cls = '') {
    this.figs++;
    return this.add(`<figure class="${cls}"><div class="diagram">${html}</div><figcaption><b>Figure ${this.figs}.</b> ${caption}</figcaption></figure>`);
  }
  screen({ title, ph, desc, legend = [], meta = [] }) {
    return this.add(`<div class="screen"><div class="pwrap">${ph}</div><div class="info"><h3>${title}</h3>${desc.startsWith('<') ? desc : `<p>${desc}</p>`}${legend.length ? `<ol class="legend">${legend.map((l, i) => `<li data-n="${i + 1}">${l}</li>`).join('')}</ol>` : ''}${meta.length ? `<div class="meta">${meta.map(([k, v]) => `<div><b>${k}:</b> ${v}</div>`).join('')}</div>` : ''}</div></div>`);
  }
  strip(cells) {
    return this.add(`<div class="strip">${cells.map(([ph, cap, sm]) => `<div class="cell">${ph}<div class="cap">${cap}${sm ? `<small>${sm}</small>` : ''}</div></div>`).join('')}</div>`);
  }
  tocHtml() {
    return `<section class="toc"><h1>Contents</h1><ol>${this.toc.map((t) => `<li class="l${t.lvl}"><a href="#${t.id}"><span class="n">${t.n}</span><span class="t">${t.title}</span><span class="d"></span><span class="pg">0</span></a></li>`).join('')}</ol></section>`;
  }
}
