// Wireframe toolkit: draws schematic phone screens from the app's real palette, moods and copy.
// Everything returns HTML/SVG strings. Design size of one phone is 360 x 740 px; `scale` shrinks it.

export const THEMES = {
  black: { bg: '#0B0B0E', surface: '#16161B', hi: '#212128', ink: '#F6F3EC', soft: '#A3A0AA', line: '#2C2C34', accent: '#D7F26E', on: '#15170B', dark: true },
  dusk: { bg: '#18151E', surface: '#221E2B', hi: '#2E2939', ink: '#F0E9F4', soft: '#AAA2B9', line: '#3B3548', accent: '#F2BFAE', on: '#2B1D18', dark: true },
  light: { bg: '#FBF6EE', surface: '#FFFFFF', hi: '#F1EADC', ink: '#1F1C22', soft: '#68636C', line: '#E6DCCB', accent: '#2F6B40', on: '#FFFFFF', dark: false },
};

export const FACE = '#FFD166';
export const FACE_INK = '#2A2230';
export const CHEEK = '#FF8FA8';

// Same ten feelings as domain/Mood.kt. e = [open, curve, grin, cheeks, brow, happyEyes, ears, sparkle]
export const MOODS = [
  { key: 'happy', label: 'Happy', hex: '#FFD166', e: [0.95, 0.85, 0.7, 0.65, 0, 0, 0.6, 0] },
  { key: 'calm', label: 'Calm', hex: '#8FDCBF', e: [0.5, 0.45, 0, 0.35, 0, 0, 0.25, 0] },
  { key: 'excited', label: 'Excited', hex: '#FF8A4C', e: [1.05, 1, 1, 0.8, 0, 0, 1, 1] },
  { key: 'sad', label: 'Sad', hex: '#8EC5FF', e: [0.8, -0.45, 0, 0, 0.7, 0, -0.8, 0] },
  { key: 'tired', label: 'Tired', hex: '#8E86E8', e: [0.18, 0.05, 0, 0.2, 0, 0, -0.55, 0] },
  { key: 'anxious', label: 'Anxious', hex: '#E08CF0', e: [1.1, -0.1, 0, 0.1, 0.85, 0, 0.9, 0] },
  { key: 'frustrated', label: 'Frustrated', hex: '#FF6B7A', e: [0.7, -0.35, 0, 0.15, -0.9, 0, -0.3, 0] },
  { key: 'focused', label: 'Focused', hex: '#3FC1C9', e: [0.78, 0.1, 0, 0.1, -0.25, 0, 0.8, 0] },
  { key: 'grateful', label: 'Grateful', hex: '#F5A3C7', e: [0, 0.75, 0.2, 0.85, 0, 1, 0.4, 0] },
  { key: 'not_sure', label: 'Not sure', hex: '#C9C5D6', e: [0.9, 0, 0, 0.1, 0.25, 0, 0.1, 0] },
];
export const NEUTRAL = [0.8, 0.45, 0, 0.35, 0, 0, 0.3, 0];
export const mood = (k) => MOODS.find((m) => m.key === k);

export const AREAS = [
  { name: 'Work', c: '#7DB4F5', icon: 'case' },
  { name: 'Health', c: '#A8D672', icon: 'pulse' },
  { name: 'Relationships', c: '#F28BA8', icon: 'heart' },
  { name: 'Learning', c: '#B79CF2', icon: 'book' },
  { name: 'Rest', c: '#6FD6C0', icon: 'moon' },
];

const f = (n) => Math.round(n * 100) / 100;

// ---------- icons (24x24, stroke) ----------
const ICONS = {
  today: '<circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6l1.4 1.4M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4"/>',
  lately: '<path d="M5 20V11M12 20V4M19 20v-6"/>',
  journal: '<path d="M5 4h11a3 3 0 013 3v13H8a3 3 0 01-3-3z"/><path d="M9 9h6M9 13h5"/>',
  me: '<circle cx="12" cy="8" r="4"/><path d="M4 21c1-4.5 4-6 8-6s7 1.5 8 6"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  bell: '<path d="M6 17V11a6 6 0 0112 0v6l1.5 2h-15z"/><path d="M10 21h4"/>',
  palette: '<path d="M12 3a9 9 0 100 18c1.5 0 2-1 1.5-2s0-2.5 1.8-2.5H18a3 3 0 003-3C21 7 17 3 12 3z"/><circle cx="8" cy="11" r="1"/><circle cx="12" cy="7.5" r="1"/><circle cx="16" cy="11" r="1"/>',
  leaf: '<path d="M5 19C5 10 10 5 20 4c0 10-5 15-14 15z"/><path d="M5 19c3-5 6-8 10-10"/>',
  shield: '<path d="M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6z"/>',
  eye: '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7.5v.5"/>',
  chevron: '<path d="M9 5l7 7-7 7"/>',
  pencil: '<path d="M4 20l1-4L16 5l3 3L8 19z"/><path d="M14 7l3 3"/>',
  spark: '<path d="M12 3l2.2 6.8L21 12l-6.8 2.2L12 21l-2.2-6.8L3 12l6.8-2.2z"/>',
  trash: '<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>',
  download: '<path d="M12 4v11M7 11l5 5 5-5M5 20h14"/>',
  close: '<path d="M6 6l12 12M18 6L6 18"/>',
  back: '<path d="M15 5l-7 7 7 7"/>',
  heart: '<path d="M12 20S4 15 4 9.5A4.5 4.5 0 0112 7a4.5 4.5 0 018 2.5C20 15 12 20 12 20z"/>',
  case: '<rect x="3" y="7" width="18" height="13" rx="3"/><path d="M9 7V5h6v2M3 13h18"/>',
  pulse: '<path d="M3 12h4l2-6 4 12 2-6h6"/>',
  moon: '<path d="M20 14.5A8.5 8.5 0 119.5 4a7 7 0 0010.5 10.5z"/>',
  home: '<path d="M4 11l8-7 8 7v9H4z"/><path d="M10 20v-6h4v6"/>',
  sun: '<circle cx="12" cy="12" r="4"/><path d="M12 3v2M12 19v2M3 12h2M19 12h2M5.6 5.6l1.4 1.4M17 17l1.4 1.4M5.6 18.4L7 17M17 7l1.4-1.4"/>',
  book: '<path d="M4 5c3-1 6-1 8 1 2-2 5-2 8-1v13c-3-1-6-1-8 1-2-2-5-2-8-1z"/><path d="M12 6v13"/>',
  check: '<path d="M5 12.5l4.5 4.5L19 7"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  gift: '<rect x="4" y="9" width="16" height="11" rx="2"/><path d="M4 13h16M12 9v11M12 9c-3 0-4-4-1-4 2 0 1 4 1 4zM12 9c3 0 4-4 1-4-2 0-1 4-1 4z"/>',
  lock: '<rect x="5" y="11" width="14" height="9" rx="2"/><path d="M8 11V8a4 4 0 018 0v3"/>',
  bolt: '<path d="M13 3L5 14h6l-1 7 8-11h-6z"/>',
};
export function icon(name, color = 'currentColor', size = 22, sw = 2) {
  return `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="${color}" stroke-width="${sw}" stroke-linecap="round" stroke-linejoin="round">${ICONS[name] || ICONS.spark}</svg>`;
}

// ---------- faces ----------
export function faceSVG(cx, cy, r, e = NEUTRAL, { cat = true, ink = FACE_INK, fill = FACE, ears = true, disc = true } = {}) {
  const [open, curve, grin, cheeks, brow, happy, earV, spark] = e;
  let s = '';
  if (cat && ears) {
    for (const sg of [-1, 1]) {
      const tipX = cx + sg * r * (0.84 + 0.2 * (1 - earV) / 2);
      const tipY = cy - r * (1.0 + 0.38 * earV);
      const b1 = [cx + sg * r * 0.95, cy - r * 0.3];
      const b2 = [cx + sg * r * 0.3, cy - r * 0.97];
      s += `<path d="M${f(b1[0])} ${f(b1[1])} L${f(tipX)} ${f(tipY)} L${f(b2[0])} ${f(b2[1])}Z" fill="${fill}" stroke="${ink}" stroke-opacity=".25" stroke-width="${f(r * 0.04)}" stroke-linejoin="round"/>`;
      s += `<path d="M${f(cx + sg * r * 0.86)} ${f(cy - r * 0.5)} L${f(tipX - sg * r * 0.03)} ${f(tipY + r * 0.2)} L${f(cx + sg * r * 0.45)} ${f(cy - r * 0.86)}Z" fill="${CHEEK}" fill-opacity=".55"/>`;
    }
  }
  if (disc) s += `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${fill}"/>`;
  const ey = cy - r * 0.1;
  const dx = r * 0.36;
  for (const sg of [-1, 1]) {
    const x = cx + sg * dx;
    if (happy > 0.5) {
      s += `<path d="M${f(x - r * 0.13)} ${f(ey + r * 0.05)} Q${f(x)} ${f(ey - r * 0.2)} ${f(x + r * 0.13)} ${f(ey + r * 0.05)}" fill="none" stroke="${ink}" stroke-width="${f(r * 0.07)}" stroke-linecap="round"/>`;
    } else {
      const ry = Math.max(r * 0.15 * open, r * 0.025);
      s += `<ellipse cx="${f(x)}" cy="${f(ey)}" rx="${f(r * 0.095)}" ry="${f(ry)}" fill="${ink}"/>`;
      if (spark > 0.5) s += `<circle cx="${f(x - r * 0.03)}" cy="${f(ey - r * 0.05)}" r="${f(r * 0.04)}" fill="#fff"/>`;
      else if (open > 0.5) s += `<circle cx="${f(x + r * 0.03)}" cy="${f(ey - ry * 0.4)}" r="${f(r * 0.03)}" fill="#fff"/>`;
    }
    if (Math.abs(brow) > 0.1) {
      const outerY = ey - r * 0.3;
      const innerY = outerY - brow * r * 0.13;
      const outerX = x + sg * r * 0.14;
      const innerX = x - sg * r * 0.14;
      s += `<path d="M${f(outerX)} ${f(outerY)} L${f(innerX)} ${f(innerY)}" stroke="${ink}" stroke-width="${f(r * 0.06)}" stroke-linecap="round"/>`;
    }
    if (cheeks > 0.15) s += `<circle cx="${f(cx + sg * r * 0.58)}" cy="${f(cy + r * 0.2)}" r="${f(r * 0.13)}" fill="${CHEEK}" fill-opacity="${f(Math.min(cheeks, 1) * 0.6)}"/>`;
  }
  const my = cy + r * 0.3;
  const w = r * 0.3;
  if (cat) s += `<ellipse cx="${cx}" cy="${f(cy + r * 0.08)}" rx="${f(r * 0.07)}" ry="${f(r * 0.05)}" fill="${CHEEK}"/>`;
  if (grin > 0.35) {
    s += `<path d="M${f(cx - w)} ${f(my)} Q${cx} ${f(my + (curve * 0.5 + grin * 0.7) * r * 0.5)} ${f(cx + w)} ${f(my)}Z" fill="${ink}"/>`;
  } else {
    s += `<path d="M${f(cx - w)} ${f(my)} Q${cx} ${f(my + curve * r * 0.5)} ${f(cx + w)} ${f(my)}" fill="none" stroke="${ink}" stroke-width="${f(r * 0.065)}" stroke-linecap="round"/>`;
  }
  return s;
}

// ---------- the flower ----------
export function accessorySVG(kind, r = 34) {
  switch (kind) {
    case 'crown': return `<path d="M-18 -${r - 4} L-22 -${r + 14} L-10 -${r + 4} L0 -${r + 18} L10 -${r + 4} L22 -${r + 14} L18 -${r - 4}Z" fill="#FFC93C" stroke="#B8860B" stroke-width="1.4" stroke-linejoin="round"/>`;
    case 'bow': return `<g transform="translate(20 -${r - 2})"><path d="M0 0L-12 -8V8zM0 0L12 -8V8z" fill="#FF6FA5"/><circle r="3" fill="#E04585"/></g>`;
    case 'glasses': return `<g fill="none" stroke="${FACE_INK}" stroke-width="2.2"><circle cx="-12" cy="-4" r="8"/><circle cx="12" cy="-4" r="8"/><path d="M-4 -4h8"/></g>`;
    case 'sprout': return `<g transform="translate(0 -${r})"><path d="M0 0c0 -8 0 -10 0 -12" stroke="#5DAE5D" stroke-width="2.4" fill="none"/><path d="M0 -10c-10 -2 -12 -10 -12 -10c8 -2 12 4 12 10zM0 -10c10 -2 12 -10 12 -10c-8 -2 -12 4 -12 10z" fill="#7CC97F"/></g>`;
    case 'halo': return `<ellipse cx="0" cy="-${r + 10}" rx="18" ry="5" fill="none" stroke="#FFD84A" stroke-width="3"/>`;
    default: return '';
  }
}
function petalPath(len, wid, start) {
  // petal pointing up from (0,-start) to (0,-(start+len))
  const a = -start, b = -(start + len);
  return `M0 ${a} C${-wid} ${a - len * 0.25} ${-wid} ${b + len * 0.18} 0 ${b} C${wid} ${b + len * 0.18} ${wid} ${a - len * 0.25} 0 ${a}Z`;
}
/** petals: [{c:'#hex', s:0..5}] */
export function flower({ petals = AREAS.map((a, i) => ({ c: a.c, s: [4, 3, 5, 2, 4][i % 5] })), e = NEUTRAL, size = 220, cat = true, accessory = 'none', sleepy = false, id = 'f' + Math.random().toString(36).slice(2, 7), faceColor = FACE, dark = true } = {}) {
  const n = petals.length || 1;
  let tufts = '', body = '', defs = '';
  const L = 66, W = 25, S = 30;
  petals.forEach((p, i) => {
    const ang = (360 / n) * i;
    const d = petalPath(L, W, S);
    
    const h = (L * Math.max(0, Math.min(5, p.s))) / 5;
    body += `<g transform="rotate(${f(ang)})"><clipPath id="${id}c${i}"><path d="${d}"/></clipPath><path d="${d}" fill="${p.c}" fill-opacity="${dark ? 0.16 : 0.22}" stroke="${p.c}" stroke-width="1.8"/><g clip-path="url(#${id}c${i})"><rect x="-40" y="${f(-S - h)}" width="80" height="${f(h)}" fill="${p.c}"/>${h > 0 && h < L ? `<path d="M-40 ${f(-S - h)} q10 -4 20 0 t20 0 t20 0 t20 0" fill="none" stroke="${p.c}" stroke-width="0.01"/>` : ''}</g></g>`;
    const t = (360 / n) * (i + 0.5);
    tufts += `<g transform="rotate(${f(t)})"><path d="${petalPath(46, 15, 30)}" fill="${p.c}" fill-opacity=".55"/></g>`;
  });
  const acc = accessorySVG(accessory);
  return `<svg viewBox="-100 -100 200 200" width="${size}" height="${size}" xmlns="http://www.w3.org/2000/svg"><defs>${defs}</defs>${tufts}${body}${faceSVG(0, 0, 32, sleepy ? MOODS[4].e : e, { cat, fill: faceColor })}${acc ? `<g>${acc}</g>` : ''}${sleepy ? `<text x="38" y="-34" font-size="15" font-weight="800" fill="#A3A0AA">z</text><text x="50" y="-48" font-size="11" font-weight="800" fill="#A3A0AA">z</text>` : ''}</svg>`;
}

export function moodBlob(m, size = 54, { selected = true, ring = false } = {}) {
  const mm = typeof m === 'string' ? mood(m) : m;
  const r = size / 2;
  const blob = `M${r} ${f(r * 0.06)} C${f(r * 1.55)} ${f(r * 0.02)} ${f(r * 1.98)} ${f(r * 0.5)} ${f(r * 1.95)} ${r} C${f(r * 1.98)} ${f(r * 1.55)} ${f(r * 1.5)} ${f(r * 1.97)} ${r} ${f(r * 1.94)} C${f(r * 0.45)} ${f(r * 1.98)} ${f(r * 0.03)} ${f(r * 1.5)} ${f(r * 0.06)} ${r} C${f(r * 0.02)} ${f(r * 0.45)} ${f(r * 0.5)} ${f(r * 0.03)} ${r} ${f(r * 0.06)}Z`;
  return `<svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}"><g opacity="${selected ? 1 : 0.55}"><path d="${blob}" fill="${mm.hex}" ${ring ? `stroke="#fff" stroke-width="2.5"` : ''}/>${faceSVG(r, r * 1.04, r * 0.62, mm.e, { cat: false, disc: false })}</g></svg>`;
}

export function glyphBlob(name, color, size = 42, ink = FACE_INK) {
  const r = size / 2;
  return `<span class="gb" style="width:${size}px;height:${size}px;background:${color};border-radius:${f(size * 0.46)}px ${f(size * 0.36)}px ${f(size * 0.46)}px ${f(size * 0.4)}px">${icon(name, ink, size * 0.52, 2.2)}</span>`;
}

// ---------- layout atoms ----------
/** Numbered callout attached to an element's top-right corner. */
export const mk = (n, html, cls = '') => `<div class="mk ${cls}" data-n="${n}">${html}</div>`;
export const status = () => `<div class="ph-status"><span>9:41</span><span class="ph-sicons"><i></i><i></i><i class="b"></i></span></div>`;
export const card = (inner, style = '', cls = '') => `<div class="ph-card ${cls}" style="${style}">${inner}</div>`;
export const btn = (text, { soft = false, ic = '', style = '' } = {}) => `<div class="ph-btn ${soft ? 'soft' : ''}" style="${style}">${ic}${text}</div>`;
export const sw = (on = true) => `<span class="ph-sw ${on ? 'on' : ''}"><i></i></span>`;
export const chip = (t, on = false, color = '') => `<span class="ph-chip ${on ? 'on' : ''}" ${color ? `style="--c:${color}"` : ''}>${t}</span>`;
export const pills = (items, sel = 0, style = '') => `<div class="ph-pills" style="${style}">${items.map((t, i) => `<span class="${i === sel ? 'on' : ''}">${t}</span>`).join('')}</div>`;
export const top = (title, back = true, right = '') => `<div class="ph-top">${back ? `<span class="ph-gbtn">${icon('back', 'var(--ink)', 20)}</span>` : ''}<b>${title}</b>${right}</div>`;
export const section = (t) => `<div class="ph-sec">${t}</div>`;
export const h1 = (t, st = '') => `<div class="ph-h1" style="${st}">${t}</div>`;
export const sub = (t, st = '') => `<div class="ph-sub" style="${st}">${t}</div>`;
export const row = (title, subtitle, glyph, { right = '', color = '#7DB4F5' } = {}) =>
  `<div class="ph-row">${glyphBlob(glyph, color, 40)}<div class="ph-rt"><b>${title}</b>${subtitle ? `<span>${subtitle}</span>` : ''}</div>${right || icon('chevron', 'var(--soft)', 18)}</div>`;
export const gap = (px) => `<div style="height:${px}px"></div>`;
export const dew = (n) => `<span class="ph-dew"><i></i>${n}</span>`;

export function bottomBar(active = 0) {
  const tabs = [['today', 'Today'], ['lately', 'Lately'], null, ['journal', 'Journal'], ['me', 'You']];
  let cells = '';
  tabs.forEach((t, i) => {
    if (!t) { cells += '<div class="ph-tab"></div>'; return; }
    const idx = i < 2 ? i : i - 1;
    const on = idx === active;
    cells += `<div class="ph-tab ${on ? 'on' : ''}">${on ? '<i class="pill"></i>' : ''}<span class="ico">${icon(t[0], on ? 'var(--on)' : 'var(--soft)', 22)}</span><em>${t[1]}</em></div>`;
  });
  return `<div class="ph-bar">${cells}<div class="ph-plus">${icon('plus', 'var(--bg)', 26, 2.8)}</div></div>`;
}

export const sheet = (inner, h = 360) => `<div class="ph-dim"></div><div class="ph-sheet" style="height:${h}px"><i class="grab"></i>${inner}</div>`;
export const dialog = (inner) => `<div class="ph-dim"></div><div class="ph-dialog">${inner}</div>`;

/** A whole phone. */
export function phone(inner, { theme = 'black', scale = 0.58, nav = null, label = '', statusBar = true } = {}) {
  const t = THEMES[theme];
  const vars = `--bg:${t.bg};--surface:${t.surface};--hi:${t.hi};--ink:${t.ink};--soft:${t.soft};--line:${t.line};--accent:${t.accent};--on:${t.on};`;
  const W = 360, H = 740;
  return `<div class="pw" style="width:${f(W * scale)}px;height:${f(H * scale)}px"><div class="phone" style="${vars}transform:scale(${scale})">${statusBar ? status() : ''}<div class="ph-body">${inner}</div>${nav === null ? '' : bottomBar(nav)}</div>${label ? `<div class="plabel">${label}</div>` : ''}</div>`;
}

/** Sky scene used on Today. */
export function sky(h = 300) {
  return `<svg class="ph-sky" width="360" height="${h}" viewBox="0 0 360 ${h}"><defs><linearGradient id="skyg" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#7DB4F5" stop-opacity=".38"/><stop offset="1" stop-color="#7DB4F5" stop-opacity="0"/></linearGradient></defs><rect width="360" height="${h}" fill="url(#skyg)"/><circle cx="296" cy="64" r="22" fill="#FFD166" fill-opacity=".85"/><g fill="#fff" fill-opacity=".30"><ellipse cx="80" cy="96" rx="38" ry="12"/><ellipse cx="104" cy="86" rx="22" ry="12"/><ellipse cx="250" cy="150" rx="34" ry="10"/><ellipse cx="270" cy="141" rx="18" ry="10"/></g></svg>`;
}

export function barChart(vals, color, goal = null, h = 70, w = 280, labels = []) {
  const n = vals.length, bw = w / n;
  let s = `<svg width="${w}" height="${h + 16}" viewBox="0 0 ${w} ${h + 16}">`;
  vals.forEach((v, i) => {
    const bh = v == null ? 3 : (v / 5) * h;
    s += `<rect x="${f(i * bw + bw * 0.16)}" y="${f(h - bh)}" width="${f(bw * 0.68)}" height="${f(bh)}" rx="${f(bw * 0.2)}" fill="${v == null ? 'var(--hi)' : color}" ${v == null ? '' : ''}/>`;
    if (labels[i]) s += `<text x="${f(i * bw + bw / 2)}" y="${h + 13}" text-anchor="middle" font-size="9.5" font-weight="800" fill="var(--soft)">${labels[i]}</text>`;
  });
  if (goal) s += `<line x1="0" x2="${w}" y1="${f(h - (goal / 5) * h)}" y2="${f(h - (goal / 5) * h)}" stroke="${color}" stroke-dasharray="5 4" stroke-width="1.6"/>`;
  return s + '</svg>';
}
