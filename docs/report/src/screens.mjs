import {
  phone, flower, moodBlob, faceSVG, glyphBlob, icon, mk, card, btn, sw, chip, pills, top, section, h1, sub, row, gap, dew,
  sheet, dialog, sky, barChart, AREAS, MOODS, mood, NEUTRAL, FACE, FACE_INK, THEMES, accessorySVG,
} from './wire.mjs';

const S = {};
const C = (inner, st = '') => `<div style="position:relative;z-index:1;${st}">${inner}</div>`;
const center = (x, st = '') => `<div class="center" style="${st}">${x}</div>`;
const pet = (scores) => AREAS.map((a, i) => ({ c: a.c, s: scores[i] }));
const flex = (inner, st = '') => `<div style="display:flex;align-items:center;${st}">${inner}</div>`;
const fl = (opts = {}) => flower({ petals: pet([4, 3, 5, 2, 4]), ...opts });

// ======================= ONBOARDING =======================
S.onbWelcome = (o) => phone(`
  ${C(`${gap(70)}${center(flower({ petals: pet([5, 5, 5, 5, 5]), size: 230, e: mood('happy').e }))}
  ${center('<div class="ph-h1" style="font-size:46px;letter-spacing:-1px">Lately</div>', 'margin-top:10px')}
  ${center('<div class="ph-sub" style="font-size:16px;margin-top:4px">A little space for your big feelings.</div>')}
  ${gap(70)}${mk(1, btn('Get started', { ic: icon('chevron', 'currentColor', 20) }))}`)}`, o);

const dots = (n, total = 6) => `<div class="ph-dots">${Array.from({ length: total }, (_, i) => `<i class="${i === n ? 'on' : i < n ? 'd' : ''}"></i>`).join('')}</div>`;

S.onbName = (o) => phone(`${dots(1)}
  ${h1('What should we call you?', 'font-size:32px')}${gap(6)}${sub('Just a name. No account, no email.')}${gap(22)}
  ${mk(1, `<div class="ph-field" style="color:var(--ink);border-color:var(--accent)">Alex<span style="border-left:2px solid var(--accent);margin-left:2px"></span></div>`)}
  <div class="ph-sub" style="font-size:12px;margin-left:6px">1 to 24 characters. Letters, numbers, spaces, ' - . &amp;</div>
  ${gap(250)}${btn('Next')}`, o);

S.onbAreas = (o) => phone(`${dots(2)}
  ${h1('What gets your time?', 'font-size:30px')}${gap(6)}${sub('Each one becomes a petal on your flower.')}${gap(10)}
  ${center(flower({ petals: pet([3, 3, 3, 3, 3]), size: 150 }))}
  ${mk(1, `<div>${AREAS.map((a) => `<span class="ph-chip on" style="background:${a.c};color:#2A2230">${icon(a.icon, '#2A2230', 16)}${a.name}</span>`).join('')}${['Family', 'Fun', 'Spirituality'].map((n) => `<span class="ph-chip">${n}</span>`).join('')}</div>`)}
  ${mk(2, `<div class="ph-btn soft" style="height:44px;margin-top:4px">${icon('plus', 'currentColor', 18)}Add your own</div>`)}
  ${gap(14)}${btn('Next')}`, o);

S.onbLook = (o) => phone(`${dots(3)}
  ${h1('Make it yours', 'font-size:30px')}${gap(6)}${sub('Everything here can be changed later.')}${gap(4)}
  ${mk(1, center(flower({ petals: pet([4, 3, 5, 2, 4]), size: 150, e: mood('calm').e, accessory: 'bow' })))}
  <div class="ph-sec" style="margin-top:2px">Theme</div>
  ${mk(2, `<div style="display:flex;gap:7px">${['black', 'dusk', 'light'].map((t, i) => `<div style="flex:1;height:54px;border-radius:16px;background:${THEMES[t].bg};border:2px solid ${i === 0 ? 'var(--accent)' : 'var(--line)'};display:flex;align-items:center;justify-content:center"><i style="width:22px;height:22px;border-radius:50%;background:${THEMES[t].accent};display:block"></i></div>`).join('')}</div>`)}
  <div class="ph-sec">Blossom</div>
  ${mk(3, `<div>${['Cat', 'Flower', 'Mochi'].map((t, i) => chip(t, i === 0)).join('')}${['Soft', 'Leaf', 'Heart'].map((t, i) => chip(t, i === 0)).join('')}</div>`)}
  ${gap(2)}${btn('Next')}`, o);

S.onbReminder = (o) => phone(`${dots(4)}
  ${h1('A gentle nudge?', 'font-size:30px')}${gap(6)}${sub('A once-a-day reminder. You can add more later.')}${gap(16)}
  ${mk(1, `<div>${[['None', 0], ['Morning', 0], ['Afternoon', 0], ['Evening', 1], ['Custom time', 0]].map(([t, on]) => `<div class="ph-row" style="padding:14px 18px;${on ? 'outline:2px solid var(--accent)' : ''}"><div class="ph-rt"><b>${t}</b></div>${on ? icon('check', 'var(--accent)', 22, 2.6) : ''}</div>`).join('')}</div>`)}
  ${gap(30)}${btn('Next')}`, o);

S.onbPrivacy = (o) => phone(`${dots(5)}
  ${h1('Yours alone', 'font-size:32px')}${gap(14)}
  ${mk(1, `<div>${[['shield', 'Stays on this phone', 'No account, no cloud, no tracking.'], ['eye', 'Not a medical tool', 'Lately shows patterns. It never judges.'], ['download', 'You hold the keys', 'Export or delete everything, any time.']].map(([g, t, b], i) => `<div class="ph-card" style="display:flex;gap:12px;align-items:center;padding:12px">${glyphBlob(g, ['#8FDCBF', '#7DB4F5', '#F28BA8'][i], 44)}<div><b class="t">${t}</b><span class="s">${b}</span></div></div>`).join('')}</div>`)}
  ${gap(60)}${mk(2, btn('Start Lately'))}`, o);

// ======================= TODAY =======================
S.today = (o = {}) => phone(`${sky(300)}${C(`
  <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-top:4px">
    <div><div class="ph-sub" style="font-size:11.5px;font-weight:800;letter-spacing:.6px">MONDAY, 21 DECEMBER</div><div class="ph-h1" style="font-size:30px;margin-top:3px">Evening, Alex</div></div>${mk(1, dew(120), 'mid')}</div>
  ${mk(2, center(fl({ size: 262, e: mood('happy').e, accessory: 'none' }), 'margin-top:0'))}
  ${flex(`${mk(3, moodBlob('happy', 34), 'in')}<b style="font-size:17px;font-weight:800">Feeling happy, medium</b>`, 'justify-content:center;gap:10px;margin-top:-4px')}
  ${mk(4, center('<div style="font-size:19px;font-weight:800;line-height:1.25;margin:8px 8px 14px">Happy looks good on you. Hold onto this one.</div>'))}
  ${mk(5, btn('Update today', { soft: true }))}
  ${gap(16)}
  <div class="ph-card" style="padding:12px 14px"><div style="display:flex;align-items:center;gap:12px"><div style="width:44px;height:44px;border-radius:50%;background:var(--accent);color:var(--on);font-weight:900;font-size:21px;display:flex;align-items:center;justify-content:center">3</div><div style="flex:1"><b class="t">Seedling</b><span class="s">Level 3 · 540 XP</span></div></div></div>`)}`, { nav: 0, ...o });

S.todayScroll = (o = {}) => phone(`
  ${gap(2)}
  ${mk(1, `<div class="ph-card"><div style="display:flex;align-items:center;gap:12px"><div style="width:48px;height:48px;border-radius:50%;background:var(--accent);color:var(--on);font-weight:900;font-size:23px;display:flex;align-items:center;justify-content:center">3</div><div style="flex:1"><b class="t">Seedling</b><span class="s">Level 3 · 540 XP</span></div><span class="ph-dew" style="padding:5px 10px">${icon('bolt', '#FFC93C', 14)}4</span></div>
   <div style="margin:10px 0 3px" class="ph-prog"><i style="width:62%"></i></div><div class="s" style="font-size:11px">140 / 240 XP to level 4</div>
   ${[['Say hello', 'Do today\'s check-in', 10, 1], ['Name the feeling', 'Pick a mood', 8, 1], ['A few words', 'Add a note or write', 10, 0]].map(([t, h, r, d]) => `<div style="display:flex;align-items:center;gap:10px;margin-top:9px;padding:8px 10px;border-radius:16px;background:${d ? 'var(--accent)' : 'var(--hi)'};color:${d ? 'var(--on)' : 'var(--ink)'}"><div style="flex:1;line-height:1.15"><b style="font-size:14px">${t}</b><br><span style="font-size:11px;opacity:.75">${h}</span></div><span style="font-weight:900;font-size:12px">${d ? 'Claim' : '+' + r}</span></div>`).join('')}</div>`)}
  ${mk(2, `<div class="ph-card"><b class="t">Little things</b><span class="s">Tiny moments that earn Dew</span>${[['spark', '#FFCB45', 'Daily gift', 'Open today\'s surprise', '+9'], ['heart', '#F28BA8', 'Pet Blossom', 'Hold Blossom\'s face for two seconds', 'Done'], ['pencil', '#8FDCBF', 'One good thing', 'Write one nice thing', '+8']].map(([g, c, t, h, r]) => `<div style="display:flex;align-items:center;gap:10px;margin-top:8px">${glyphBlob(g, c, 34)}<div style="flex:1;line-height:1.15"><b style="font-size:14px">${t}</b><br><span style="font-size:11px;color:var(--soft)">${h}</span></div><span style="font-size:12px;font-weight:900;color:var(--soft)">${r}</span></div>`).join('')}</div>`)}
  ${mk(3, `<div class="ph-card"><b class="t">Play</b><span class="s">Gentle little games. No losing.</span><div style="display:flex;gap:8px;margin-top:10px">${[['leaf', '#F28BA8', 'Petal catch'], ['today', '#8EC5FF', 'Mood memory'], ['sun', '#8FDCBF', 'Zen garden']].map(([g, c, t]) => `<div style="flex:1;background:var(--hi);border-radius:18px;padding:10px 4px;text-align:center">${glyphBlob(g, c, 34)}<div style="font-size:11.5px;font-weight:800;margin-top:5px">${t}</div></div>`).join('')}</div></div>`)}
  ${mk(4, `<div class="ph-card" style="margin-bottom:0"><div style="display:flex;justify-content:space-between"><div><b class="t">This week</b><span class="s">4 of 7 days, tap for Lately</span></div>${icon('chevron', 'var(--soft)', 20)}</div><div style="display:flex;justify-content:space-between;margin-top:12px">${['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((d, i) => `<div class="center"><i style="display:block;width:30px;height:30px;border-radius:46% 40% 46% 42%;background:${[1, 1, 0, 1, 0, 1, 0][i] ? `rgba(215,242,110,${[.9, .6, 0, 1, 0, .7, 0][i] || .5})` : 'var(--hi)'}"></i><span style="font-size:10.5px;font-weight:800;color:${i === 0 ? 'var(--ink)' : 'var(--soft)'}">${d}</span></div>`).join('')}</div></div>`)}`, { nav: 0, ...o });

S.todaySleepy = (o = {}) => phone(`${sky(300)}${C(`
  <div class="ph-sub" style="font-size:11.5px;font-weight:800;letter-spacing:.6px;margin-top:4px">TUESDAY, 22 DECEMBER</div><div class="ph-h1" style="font-size:30px;margin-top:3px">Still up, Alex</div>
  ${center(fl({ size: 262, sleepy: true }))}
  ${center('<div style="font-size:19px;font-weight:800;line-height:1.25;margin:8px 8px 14px">Shh, Blossom is asleep. A tiny check-in, then rest?</div>')}
  ${btn('Check in', { ic: icon('plus', 'currentColor', 20, 2.8) })}`)}`, { nav: 0, ...o });

S.littleGift = (o = {}) => phone(`${gap(4)}${dialog(`<div class="gb" style="width:76px;height:76px;margin:0 auto 10px;background:#FFCB45;border-radius:36px 28px 36px 30px">${icon('gift', FACE_INK, 40, 2.2)}</div><div class="dt">Daily gift</div><div class="ph-sub" style="margin-bottom:14px">Today's surprise is waiting.</div>${mk(1, btn('Open'))}`)}`, { nav: 0, ...o });
S.levelUp = (o = {}) => phone(`${gap(4)}${dialog(`<div style="width:84px;height:84px;margin:0 auto 12px;border-radius:50%;background:var(--accent);color:var(--on);font-weight:900;font-size:40px;display:flex;align-items:center;justify-content:center">4</div><div class="dt">Level 4!</div><div class="ph-sub" style="margin-bottom:16px">Blossom says you are now a Bud.</div>${btn('Lovely')}`)}`, { nav: 0, ...o });
S.goodThing = (o = {}) => phone(`${dialog(`<div class="dt" style="text-align:left">One good thing</div><div class="ph-sub" style="text-align:left;margin-bottom:12px">Big or tiny. A warm drink counts.</div><div class="ph-field" style="text-align:left;color:var(--ink);min-height:84px">The first coffee of the day was perfect.</div>${btn('Save, +8 Dew')}`)}`, { nav: 0, ...o });

// ---- mini games ----
S.gamePetal = (o = {}) => phone(`
  ${top('Petal catch', false, `<span class="ph-gbtn">${icon('close', 'var(--ink)', 20)}</span>`)}
  <div style="position:relative;height:520px">
    ${[[40, 60, '#F28BA8'], [140, 150, '#FFD166'], [250, 40, '#B79CF2'], [90, 270, '#7DB4F5'], [220, 330, '#6FD6C0']].map(([x, y, c]) => `<svg style="position:absolute;left:${x}px;top:${y}px" width="38" height="46" viewBox="-20 -24 40 48"><path d="M0 -22 C16 -10 16 12 0 22 C-16 12 -16 -10 0 -22Z" fill="${c}"/></svg>`).join('')}
    ${mk(1, `<svg style="position:absolute;left:112px;top:440px" width="110" height="50" viewBox="0 0 110 50"><path d="M4 8 H106 C100 38 80 48 55 48 C30 48 10 38 4 8Z" fill="var(--accent)"/></svg>`)}
  </div>
  <div class="ph-sub center" style="margin-top:-16px">Slide your finger left and right to move the bowl.</div>`, { ...o });
S.gameMemory = (o = {}) => phone(`
  ${top('Mood memory', false, `<span class="ph-gbtn">${icon('close', 'var(--ink)', 20)}</span>`)}
  ${mk(1, `<div style="display:grid;grid-template-columns:repeat(3,1fr);gap:10px">${[1, 0, 0, 1, 0, 1, 0, 0, 1, 0, 1, 0].map((up, i) => {
    const m = MOODS[[0, 3, 1, 3, 5, 0, 8, 2, 1, 5, 8, 2][i]];
    return `<div style="height:104px;border-radius:24px 18px 24px 20px;background:${up ? m.hex : 'var(--surface)'};display:flex;align-items:center;justify-content:center;border:2px solid ${up ? m.hex : 'var(--line)'}">${up ? moodBlob(m, 64).replace(m.hex, 'transparent') : icon('spark', 'var(--line)', 30)}</div>`;
  }).join('')}</div>`)}
  ${center('<div class="ph-sub" style="margin-top:12px">Six moods, twelve cards. Match the faces.</div>')}`, { ...o });
S.gameZen = (o = {}) => phone(`
  ${top('Zen garden', false, `<span class="ph-gbtn">${icon('close', 'var(--ink)', 20)}</span>`)}
  ${mk(1, `<div style="height:470px;border-radius:30px;background:#E9DCBE;position:relative;overflow:hidden">
    <svg width="320" height="470" viewBox="0 0 320 470" fill="none" stroke="#C9B58B" stroke-width="3" stroke-linecap="round">${[40, 62, 84, 106, 128].map((y, i) => `<path d="M20 ${y + 40} Q80 ${y + 10 + i * 3} 160 ${y + 50} T300 ${y + 40}"/>`).join('')}${[280, 304, 328, 352].map((y) => `<path d="M30 ${y} H290" opacity=".7"/>`).join('')}
    ${[[70, 230], [140, 190], [210, 240], [260, 200], [120, 270]].map(([x, y], i) => `<g transform="translate(${x} ${y})" stroke="none">${[0, 72, 144, 216, 288].map((a) => `<ellipse cx="0" cy="-9" rx="5" ry="9" fill="${AREAS[i % 5].c}" transform="rotate(${a})"/>`).join('')}<circle r="4.5" fill="#FFD166"/></g>`).join('')}</svg></div>`)}
  ${center('<div class="ph-sub" style="margin-top:10px">Plant five flowers and rake the sand.</div>')}`, { ...o });

// ======================= CHECK-IN =======================
const ckTop = (n) => `<div style="display:flex;align-items:center;gap:10px;margin-bottom:10px"><span class="ph-gbtn">${icon('close', 'var(--ink)', 20)}</span><div class="ph-prog" style="flex:1"><i style="width:${n}%"></i></div></div>`;
const moodGrid = (selKey, size = 56) => `<div style="display:grid;grid-template-columns:repeat(5,1fr);gap:8px 4px">${MOODS.map((m) => `<div class="center">${moodBlob(m, size, { selected: !selKey || m.key === selKey })}<div style="font-size:10.5px;font-weight:800;color:${m.key === selKey ? 'var(--ink)' : 'var(--soft)'}">${m.label}</div></div>`).join('')}</div>`;

S.ckMood = (o = {}) => phone(`${ckTop(10)}
  ${mk(1, center(fl({ size: 170, e: NEUTRAL })), 'l')}
  ${h1('How are you arriving today?', 'font-size:25px;text-align:center')}
  ${center('<div class="ph-sub" style="margin:4px 0 12px">Pick what feels closest. It does not have to be perfect.</div>')}
  ${mk(2, moodGrid(null, 52))}
  ${gap(12)}${btn('Next')}`, o);

S.ckStrength = (o = {}) => phone(`${ckTop(25)}
  ${center(fl({ size: 140, e: mood('anxious').e }))}
  ${h1('Anxious', 'font-size:25px;text-align:center;color:' + mood('anxious').hex)}
  <div class="ph-sec" style="margin-top:8px">How strong?</div>
  ${mk(1, pills(['Gentle', 'Medium', 'Strong'], 1))}
  <div class="ph-sec">What is it about? (optional)</div>
  ${mk(2, `<div>${['Study', 'Friends', 'Rest', 'Work', 'Health', 'Something else'].map((t, i) => chip(t, i === 3 || i === 0)).join('')}</div>`)}
  ${gap(6)}${mk(3, `<div style="display:flex;gap:10px">${btn('Save now', { soft: true, style: 'flex:1' })}${btn('Next', { style: 'flex:1' })}</div>`)}`, o);

S.ckArea = (o = {}) => phone(`${ckTop(55)}
  <div class="ph-sub center" style="font-size:12px;font-weight:800">2 of 5</div>
  ${center(`<div style="display:inline-flex;align-items:center;gap:8px;margin:2px 0">${glyphBlob('pulse', AREAS[1].c, 34)}<b style="font-size:22px;font-weight:900">Health</b></div>`)}
  ${center('<div class="ph-sub" style="margin-bottom:6px">How much of you did it get lately?</div>')}
  ${mk(1, center(`<svg width="190" height="250" viewBox="-60 -150 120 160"><defs><clipPath id="pk"><path d="M0 -10 C-44 -40 -44 -110 0 -140 C44 -110 44 -40 0 -10Z"/></clipPath></defs><path d="M0 -10 C-44 -40 -44 -110 0 -140 C44 -110 44 -40 0 -10Z" fill="${AREAS[1].c}" fill-opacity=".18" stroke="${AREAS[1].c}" stroke-width="2.4"/><g clip-path="url(#pk)"><rect x="-60" y="-95" width="120" height="100" fill="${AREAS[1].c}"/><path d="M-60 -95 q15 -9 30 0 t30 0 t30 0 t30 0" fill="${AREAS[1].c}" stroke="${AREAS[1].c}"/></g></svg>`), 'l')}
  ${center('<b style="font-size:20px;font-weight:900;color:' + AREAS[1].c + '">A lot</b>')}
  ${mk(2, `<div style="display:flex;justify-content:center;gap:10px;margin-top:12px">${[1, 2, 3, 4, 5].map((n) => `<div style="width:46px;height:46px;border-radius:16px 14px 16px 14px;background:${n === 4 ? 'var(--accent)' : 'var(--hi)'};color:${n === 4 ? 'var(--on)' : 'var(--ink)'};font-weight:900;font-size:20px;display:flex;align-items:center;justify-content:center">${n}</div>`).join('')}</div>`)}
  ${center('<div class="ph-sub" style="margin-top:6px;font-size:12px">Hardly any · A little · Some · A lot · All in</div>')}
  ${gap(10)}<div style="display:flex;gap:10px">${btn('Back', { soft: true, style: 'flex:1' })}${btn('Next', { style: 'flex:1' })}</div>`, o);

S.ckNote = (o = {}) => phone(`${ckTop(90)}
  ${h1('What gave you energy today?', 'font-size:26px')}
  ${gap(6)}${mk(1, `<div class="ph-sub" style="color:var(--accent);font-weight:800">Ask me another</div>`, 'l')}${gap(10)}
  ${mk(2, `<div class="ph-field" style="min-height:190px;color:var(--ink)">A long walk after lunch, and a call with my sister.</div>`)}
  <div style="display:flex"><span class="ph-sub" style="flex:1">Optional. Stays on this phone.</span><span class="ph-sub">52 / 500</span></div>
  ${gap(60)}${mk(3, btn('Save check-in'))}`, o);

S.ckDone = (o = {}) => phone(`
  ${(() => { const cols = ['#7DB4F5', '#A8D672', '#F28BA8', '#B79CF2', '#6FD6C0', '#FFD166']; let s = '<svg style="position:absolute;left:0;top:0" width="346" height="640" viewBox="0 0 346 640">'; for (let i = 0; i < 38; i++) { const x = (i * 83) % 330 + 8, y = (i * 47) % 360 + 10; s += `<rect x="${x}" y="${y}" width="${6 + (i % 3) * 2}" height="${10 + (i % 4) * 2}" rx="2" fill="${cols[i % 6]}" transform="rotate(${(i * 37) % 180} ${x} ${y})" opacity=".9"/>`; } return s + '</svg>'; })()}
  ${C(`${gap(90)}${center(fl({ size: 230, e: mood('happy').e }))}
  ${mk(1, center('<div class="ph-h1" style="font-size:34px;margin-top:10px">Nailed it!</div>'))}
  ${center('<div class="ph-sub" style="font-size:16px;margin:6px 0 4px">Thanks for checking in with yourself.</div>')}
  ${mk(2, center('<div style="font-weight:800;color:var(--accent);margin-top:8px">That\'s seven check-ins. A good week.</div>'))}
  ${gap(110)}${btn('Done')}`)}`, o);

// ======================= LATELY =======================
S.lately = (o = {}) => phone(`
  ${h1('Lately', 'font-size:32px')}
  <div class="ph-sub" style="font-size:15px;margin:4px 0 12px">Mon 15 Dec to Sun 21 Dec, 5 check-ins</div>
  ${mk(1, pills(['Week', 'Month', 'Year', 'Custom'], 0))}
  ${mk(2, center(fl({ size: 200 }), 'margin-top:4px'))}
  ${mk(3, `<div class="ph-card" style="display:flex;gap:14px;align-items:center;padding:12px">${glyphBlob('heart', AREAS[2].c, 46)}<div><span class="s" style="font-weight:800">Most of your time</span><div style="font-size:15px;font-weight:700;line-height:1.25">Relationships has had the biggest share.</div></div></div>`)}
  ${mk(4, `<div class="ph-card" style="padding:12px"><div style="display:flex;align-items:center;gap:12px">${moodBlob('happy', 34)}<b style="flex:1;font-size:16px">Happy</b><span class="s">3 days</span></div><div style="display:flex;align-items:center;gap:12px;margin-top:8px">${moodBlob('calm', 34)}<b style="flex:1;font-size:16px">Calm</b><span class="s">2 days</span></div></div>`)}
  `, { nav: 1, ...o });

S.lately2 = (o = {}) => phone(`
  ${section('Mood calendar')}
  ${mk(1, `<div class="ph-card"><div style="display:flex;align-items:center"><span style="flex:1;font-size:16px;font-weight:700">Every day as a little face</span>${icon('chevron', 'var(--soft)', 20)}</div><div style="display:flex;justify-content:space-between;margin-top:12px">${['happy', 'calm', null, 'happy', 'tired', 'happy', null].map((m) => m ? moodBlob(m, 36) : '<i style="display:block;width:36px;height:36px;border-radius:46% 40% 46% 42%;background:var(--hi)"></i>').join('')}</div></div>`)}
  ${section('Keepsakes')}
  ${mk(2, `<div class="ph-card" style="display:flex;gap:12px;align-items:center;padding:10px 12px">${glyphBlob('heart', '#F28BA8', 44)}<div><b class="t">First hello</b><span class="s">You checked in for the first time.</span></div></div><div class="ph-card" style="display:flex;gap:12px;align-items:center;padding:10px 12px">${glyphBlob('sun', '#FFD166', 44)}<div><b class="t">A good week</b><span class="s">Seven check-ins. Blossom noticed.</span></div></div>`)}
  ${section('By area')}
  ${mk(3, AREAS.slice(0, 3).map((a, i) => `<div class="ph-row" style="padding:10px 14px 10px 10px">${glyphBlob(a.icon, a.c, 42)}<div class="ph-rt"><b>${a.name}</b><span>${['4.2', '3.1', '4.6'][i]} average</span></div><div style="display:flex;align-items:flex-end;gap:3px;height:30px">${[[.6, .8, .5, .9, .7, 0, .8], [.4, .5, .3, .6, .5, 0, .4], [.9, .8, 1, .7, .9, 0, .9]][i].map((v) => `<i style="display:block;width:7px;height:${Math.max(4, v * 30)}px;border-radius:3px;background:${v ? a.c : 'var(--hi)'}"></i>`).join('')}</div></div>`).join(''))}
  ${section('Your notes')}
  <div class="ph-card"><span class="s" style="font-size:11px;font-weight:800">SUN, 21 DEC</span><div style="font-size:15px;font-weight:600;margin-top:2px">A long walk after lunch, and a call with my sister.</div></div>`, { nav: 1, ...o });

S.areaSheet = (o = {}) => phone(`${top('Lately', false)}${sheet(`
  <div style="display:flex;align-items:center;gap:12px">${glyphBlob('pulse', AREAS[1].c, 46)}<div><b style="font-size:22px;font-weight:900;display:block">Health</b><span class="ph-sub">This week, 5 check-ins</span></div></div>
  ${mk(1, `<div style="margin:12px 0 6px">${barChart([4, 3, 4, 5, 4, null, 3], AREAS[1].c, 3, 90, 304, ['M', 'T', 'W', 'T', 'F', 'S', 'S'])}</div>`)}
  <div style="font-size:15px;font-weight:700;line-height:1.3">Averaging 3.8. A little above your aim of 3.</div>
  <div class="ph-sub" style="margin-top:6px">Highest on Thursday.</div>
  ${mk(2, `<div style="margin-top:12px"><b style="font-size:16px;font-weight:800">Your aim for Health</b><div style="display:flex;gap:8px;margin-top:8px">${[0, 1, 2, 3, 4, 5].map((n) => `<div style="flex:1;height:38px;border-radius:14px;background:${n === 3 ? 'var(--accent)' : 'var(--surface)'};color:${n === 3 ? 'var(--on)' : 'var(--ink)'};font-weight:900;display:flex;align-items:center;justify-content:center">${n || '-'}</div>`).join('')}</div><div class="ph-sub" style="font-size:12px;margin-top:6px">Optional. The score you'd like it to usually get. It's just a guide.</div></div>`)}
`, 540)}`, { nav: 1, ...o });

S.moodMonth = (o = {}) => {
  const days = [];
  const pick = { 1: 'happy', 2: 'calm', 3: 'calm', 5: 'happy', 6: 'excited', 8: 'tired', 9: 'sad', 10: 'calm', 12: 'happy', 13: 'grateful', 15: 'focused', 16: 'happy', 17: 'anxious', 19: 'calm', 20: 'happy', 21: 'happy' };
  for (let d = 1; d <= 31; d++) {
    const m = pick[d];
    const today = d === 21;
    days.push(`<div class="center" style="height:42px;position:relative">${m ? moodBlob(m, 34) : d < 22 && d % 7 === 4 ? '<i style="display:block;width:34px;height:34px;margin:0 auto;border-radius:46% 40% 46% 42%;background:rgba(215,242,110,.35)"></i>' : `<span style="display:inline-block;margin-top:9px;font-size:11.5px;font-weight:800;color:var(--soft)">${d}</span>`}${today ? '<i style="position:absolute;left:50%;top:0;margin-left:-19px;width:38px;height:38px;border-radius:50%;border:2px solid var(--ink)"></i>' : ''}</div>`);
  }
  const lead = '<div></div>'.repeat(0);
  return phone(`${top('Mood calendar')}
  ${mk(1, `<div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:6px"><span class="ph-gbtn">${icon('back', 'var(--ink)', 18)}</span><b style="font-size:19px;font-weight:900">December 2026</b><span class="ph-gbtn">${icon('chevron', 'var(--ink)', 18)}</span></div>`)}
  ${pills(['Month', 'Year'], 0, 'margin-bottom:10px')}
  <div style="display:grid;grid-template-columns:repeat(7,1fr);font-size:10.5px;font-weight:800;color:var(--soft);text-align:center;margin-bottom:2px">${['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((d) => `<span>${d}</span>`).join('')}</div>
  ${mk(2, `<div style="display:grid;grid-template-columns:repeat(7,1fr);row-gap:2px"><div></div>${days.join('')}</div>`)}
  <div class="ph-sub" style="font-size:12px;margin-top:10px">Tap a day to see it. A face is the mood you picked; a colored day without one is a check-in.</div>
  ${mk(3, `<div class="ph-card" style="margin-top:8px;padding:10px 14px"><span class="s">Mostly happy this month</span></div>`)}`, { ...o });
};
S.moodYear = (o = {}) => {
  const mini = (mi) => `<div class="ph-card" style="padding:8px;margin:0 0 8px;border-radius:20px"><b style="font-size:11.5px">${['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'][mi]}</b><div style="display:grid;grid-template-columns:repeat(7,1fr);gap:2.5px;margin-top:5px">${Array.from({ length: 30 }, (_, d) => { const r = (d * 7 + mi * 13) % 9; const col = mi > 8 && r < 5 ? MOODS[(d + mi) % 10].hex : 'var(--hi)'; return `<i style="display:block;aspect-ratio:1;border-radius:50%;background:${col}"></i>`; }).join('')}</div></div>`;
  return phone(`${top('Mood calendar')}
  <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:6px"><span class="ph-gbtn">${icon('back', 'var(--ink)', 18)}</span><b style="font-size:19px;font-weight:900">2026</b><span class="ph-gbtn">${icon('chevron', 'var(--ink)', 18)}</span></div>
  ${pills(['Month', 'Year'], 1, 'margin-bottom:10px')}
  ${mk(1, `<div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px">${Array.from({ length: 12 }, (_, i) => mini(i)).join('')}</div>`)}`, { ...o });
};
S.daySheet = (o = {}) => phone(`${top('Mood calendar')}${sheet(`
  <div style="display:flex;align-items:center;gap:12px">${moodBlob('anxious', 54)}<div><b style="font-size:20px;font-weight:900;display:block">Thursday, 17 December</b><span class="ph-sub">Anxious, medium</span></div></div>
  ${mk(1, `<div style="margin-top:10px">${chip('Work', true)}${chip('Study', true)}</div>`)}
  ${mk(2, `<div class="ph-card" style="padding:10px 14px">${[['Work', 5, 0], ['Health', 2, 1], ['Relationships', 3, 2]].map(([n, s, i]) => `<div style="display:flex;align-items:center;gap:10px;margin:5px 0"><i style="width:12px;height:12px;border-radius:50%;background:${AREAS[i].c};display:block"></i><b style="flex:1;font-size:15px">${n}</b><span class="s">${s} of 5</span></div>`).join('')}</div>`)}
  ${mk(3, `<div style="font-size:15px;font-weight:600;line-height:1.35">Deadline week. Took a walk to clear my head.</div>`)}
`, 470)}`, { ...o });

// ======================= JOURNAL =======================
S.journalList = (o = {}) => phone(`
  <div style="display:flex;align-items:center;margin-bottom:12px"><div class="ph-h1" style="flex:1;font-size:32px">Journal</div>${mk(1, `<span class="ph-gbtn acc">${icon('pencil', 'var(--on)', 20)}</span>`)}</div>
  ${mk(2, [['Today', '17:42', 'The first coffee of the day was perfect.', 'One good thing', 'happy'], ['Sunday', '21:10', 'I keep thinking about the project deadline. If I write it down maybe it gets smaller...', 'Something I\'m carrying right now', 'anxious'], ['Draft', 'Saturday', 'Want to remember how quiet the', '', null], ['Friday', '08:05', 'Slow morning. Tea, window, nothing else.', 'What would feel kind to do for myself?', 'calm']].map(([d, t, b, p, m], i) => `<div class="ph-card" style="padding:12px 14px;${i === 2 ? 'border:1.5px dashed var(--line);background:transparent' : ''}"><div style="display:flex;align-items:center;gap:8px"><span class="s" style="font-size:11.5px;font-weight:800;flex:1">${d.toUpperCase()} · ${t}</span>${m ? moodBlob(m, 26) : '<span class="ph-chip" style="margin:0;padding:3px 9px;font-size:10.5px">Draft</span>'}</div>${p ? `<div class="s" style="font-size:12px;font-style:italic;margin-top:3px">${p}</div>` : ''}<div style="font-size:15px;font-weight:600;line-height:1.3;margin-top:3px">${b}</div></div>`).join(''))}`, { nav: 2, ...o });

S.journalEmpty = (o = {}) => phone(`
  <div style="display:flex;align-items:center;margin-bottom:12px"><div class="ph-h1" style="flex:1;font-size:32px">Journal</div><span class="ph-gbtn acc">${icon('pencil', 'var(--on)', 20)}</span></div>
  ${gap(70)}${center(fl({ size: 170, petals: pet([1, 1, 1, 1, 1]), e: mood('calm').e }))}
  ${center('<div class="ph-h1" style="font-size:24px;margin-top:8px">Nothing written yet</div><div class="ph-sub" style="margin:6px 20px 16px">A few lines is plenty. Your words stay on this phone.</div>')}
  ${btn('Write something', { soft: true })}`, { nav: 2, ...o });

S.journalCompose = (o = {}) => phone(`
  <div style="display:flex;align-items:center;gap:10px;margin-bottom:12px"><span class="ph-gbtn">${icon('close', 'var(--ink)', 20)}</span><div class="ph-sub" style="flex:1;font-size:12.5px">Saved automatically as you write.</div>${mk(1, `<span class="ph-gbtn">${icon('spark', 'var(--ink)', 20)}</span>`)}<span class="ph-btn" style="height:40px;padding:0 18px;font-size:14px">Save</span></div>
  ${mk(2, `<div class="ph-card" style="padding:12px"><b style="font-size:15px;display:block;margin-bottom:6px">Need a nudge?</b>${['What made today feel good?', 'Who would I love to tell about this?', 'What gave me energy today?'].map((t, i) => `<div style="padding:8px 12px;border-radius:16px;background:var(--hi);margin-bottom:5px;font-size:13.5px;font-weight:700">${t}</div>`).join('')}</div>`)}
  ${mk(3, `<div style="display:flex;align-items:center;gap:8px;margin:2px 0 8px"><span class="ph-chip on" style="margin:0">What made today feel good?<span style="margin-left:4px">${icon('close', 'var(--on)', 13, 3)}</span></span></div>`)}
  <div style="font-size:16px;font-weight:600;line-height:1.5;min-height:180px">Slow sunlight on the kitchen floor, and a message from an old friend. I want to remember how easy today felt<span style="border-left:2px solid var(--accent);margin-left:2px"></span></div>
  ${mk(4, `<div style="display:flex;gap:6px;flex-wrap:wrap">${MOODS.slice(0, 5).map((m) => moodBlob(m, 34, { selected: m.key === 'happy' })).join('')}</div>`)}`, { ...o });

S.journalDetail = (o = {}) => phone(`
  <div style="display:flex;align-items:center;gap:10px;margin-bottom:12px"><span class="ph-gbtn">${icon('back', 'var(--ink)', 20)}</span><div style="flex:1"></div><span class="ph-gbtn">${icon('pencil', 'var(--ink)', 19)}</span><span class="ph-gbtn">${icon('trash', 'var(--ink)', 19)}</span></div>
  <div class="ph-sub" style="font-size:12px;font-weight:800;letter-spacing:.6px">SUNDAY, 20 DECEMBER · 21:10</div>
  <div style="display:flex;align-items:center;gap:10px;margin:8px 0">${moodBlob('anxious', 38)}<span class="ph-chip on" style="margin:0">Anxious</span></div>
  <div class="ph-sub" style="font-style:italic;margin-bottom:8px">Something I'm carrying right now</div>
  <div style="font-size:16.5px;font-weight:600;line-height:1.55">I keep thinking about the project deadline. If I write it down maybe it gets smaller. Three things left: the report, the slides, and a quiet hour to check both.</div>
  ${dialog(`<div class="dt">Delete this entry?</div><div class="ph-sub" style="margin-bottom:14px">It will be gone for good.</div><div style="display:flex;gap:10px"><span class="ph-btn soft" style="flex:1">Cancel</span><span class="ph-btn" style="flex:1">Delete</span></div>`)}`, { ...o });

// ======================= YOU =======================
S.you = (o = {}) => phone(`
  <div class="ph-h1" style="font-size:32px">You</div>${gap(2)}<div class="ph-sub" style="margin-bottom:12px">Stored only on this phone</div>
  ${mk(1, row('Look and Blossom', 'Theme, petals, face and extras', 'palette', { color: '#B79CF2' }))}
  ${row('Check-in questions', 'Pick Blossom\'s questions or write your own', 'journal', { color: '#7DB4F5' })}
  ${row('Blossom shop', 'Spend Dew on petals, hats and themes', 'spark', { color: '#FFCB45' })}
  ${row('Reminders', 'Daily at 20:30', 'bell', { color: '#F28BA8' })}
  ${row('Your areas', 'Add or remove parts of life', 'leaf', { color: '#A8D672' })}
  ${row('Privacy and data', 'Export, clear, start over', 'shield', { color: '#6FD6C0' })}
  ${row('Accessibility', 'Text size, motion, haptics', 'eye', { color: '#8EC5FF' })}
  ${row('About', 'Version and credits', 'info', { color: '#F5A3C7' })}`, { nav: 3, ...o });

S.look = (o = {}) => phone(`
  ${top('Look and Blossom')}
  ${mk(1, `<div class="ph-card" style="padding:6px 0;text-align:center">${fl({ size: 140, accessory: 'crown', e: mood('happy').e })}</div>`)}
  <div class="ph-sec" style="margin-top:0">Character</div>${mk(2, `<div>${['Cat', 'Flower', 'Mochi'].map((t, i) => chip(t, i === 0)).join('')}</div>`)}
  <div class="ph-sec">Petal shape</div><div>${['Soft', 'Leaf', 'Heart', 'Mane', 'Daisy'].map((t, i) => chip(t, i === 2)).join('')}</div>
  <div class="ph-sec">Theme</div>${mk(3, `<div style="display:flex;gap:6px;flex-wrap:wrap">${['black', 'dusk', 'light'].map((t, i) => `<div style="width:92px;height:50px;border-radius:14px;background:${THEMES[t].bg};border:2px solid ${i === 0 ? 'var(--accent)' : 'var(--line)'};display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:800;color:${THEMES[t].ink}">${['Black', 'Dusk', 'Light'][i]}</div>`).join('')}</div>`)}
  <div class="ph-sec">Button style</div>${mk(4, `<div>${['Flat', 'Chunky', 'Outline', 'Soft depth', 'Liquid glass'].map((t, i) => chip(t, i === 0)).join('')}</div>`)}
  <div class="ph-sec">Font</div><div>${['Friendly', 'Clean', 'Classic', 'Typewriter'].map((t, i) => chip(t, i === 0)).join('')}</div>`, { ...o });

S.shop = (o = {}) => phone(`
  ${top('Blossom shop')}
  ${mk(1, `<div class="ph-card" style="display:flex;align-items:center;gap:12px"><span class="ph-dew" style="padding:6px 12px 6px 8px"><i style="width:24px;height:24px"></i></span><div class="ph-h1" style="font-size:34px">120 Dew</div></div>`)}
  <div style="font-size:16px;font-weight:800;margin:4px 0 8px">Hats and extras</div>
  ${mk(2, `<div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px">${[['Bow', 40, 'bow'], ['Glasses', 40, 'glasses'], ['Crown', 120, 'crown'], ['Halo', 90, 'halo'], ['Sprout', 0, 'sprout'], ['Shades', 60, 'glasses']].map(([n, p, a], i) => `<div style="background:var(--surface);border-radius:22px 16px 22px 18px;padding:8px 4px 8px;text-align:center;${p === 0 ? 'outline:2px solid var(--accent)' : ''}"><svg width="64" height="64" viewBox="-50 -62 100 100"><circle r="30" fill="${FACE}"/>${faceSVG(0, 0, 30, mood('happy').e, { cat: false, disc: false })}<g transform="scale(.9)">${a ? require_acc(a) : ''}</g></svg><div style="font-size:12.5px;font-weight:800">${n}</div><div style="font-size:11px;font-weight:900;color:${p && p <= 120 ? 'var(--soft)' : 'var(--accent)'}">${p === 0 ? 'Free' : p + ' Dew'}</div></div>`).join('')}</div>`)}
  <div style="font-size:16px;font-weight:800;margin:10px 0 6px">Options</div>
  ${mk(3, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Show levels and Dew</b><span>Turn the game cards on Today off if you prefer it plain</span></div>${sw(true)}</div>`)}
  <div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Unlock everything</b><span>Open every item at once, no Dew needed</span></div>${sw(false)}</div>`, { ...o });

function require_acc(a) { return accessorySVG(a, 30); }

S.buyDialog = (o = {}) => phone(`${top('Blossom shop')}${dialog(`
  <svg width="90" height="90" viewBox="-50 -62 100 100" style="margin:0 auto"><circle r="30" fill="${FACE}"/>${faceSVG(0, 0, 30, mood('happy').e, { cat: false, disc: false })}${accessorySVG('crown', 30)}</svg>
  <div class="dt">Crown</div>
  ${mk(1, `<div style="display:flex;justify-content:space-around;margin:8px 0 14px"><div><span class="ph-sub" style="font-size:11px">Price</span><br>${dew(120)}</div><div><span class="ph-sub" style="font-size:11px">You have</span><br>${dew(180)}</div><div><span class="ph-sub" style="font-size:11px">After</span><br>${dew(60)}</div></div>`)}
  <div style="display:flex;gap:10px"><span class="ph-btn soft" style="flex:1">Not now</span>${mk(2, '<span class="ph-btn" style="flex:1">Unlock</span>')}</div>`)}`, { ...o });

S.questions = (o = {}) => phone(`
  ${top('Check-in questions')}
  ${mk(1, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Ask a question at the end</b><span>Blossom picks one that fits your mood</span></div>${sw(true)}</div>`)}
  <div style="font-size:16px;font-weight:800;margin:6px 0 6px">Yours</div>
  ${mk(2, `<div class="ph-card" style="display:flex;align-items:center;padding:10px 14px"><span style="flex:1;font-weight:700;font-size:14.5px">What did I do for future me?</span>${icon('trash', 'var(--soft)', 18)}</div>`)}
  <div class="ph-field" style="margin-top:4px">Write a question of your own</div>${btn('Add', { soft: true, style: 'height:42px' })}
  <div style="font-size:16px;font-weight:800;margin:12px 0 6px">Blossom's questions</div>
  ${['What colored today, even a little?', 'What gave you energy today?', 'What took more of you than you expected?', 'What are you quietly proud of?'].map((q, i) => `<div class="ph-row" style="padding:9px 14px"><span style="flex:1;font-weight:700;font-size:14px">${q}</span>${sw(i !== 2)}</div>`).join('')}`, { ...o });

S.reminders = (o = {}) => phone(`
  ${top('Reminders')}
  ${mk(1, `<div class="ph-card" style="padding:12px 14px"><div style="display:flex;align-items:center;gap:10px"><div style="flex:1"><b class="t">Daily check-in</b><span class="s">Every day at 20:30</span></div>${sw(true)}</div></div><div class="ph-card" style="padding:12px 14px"><div style="display:flex;align-items:center;gap:10px"><div style="flex:1"><b class="t">Midday pause</b><span class="s">Every 3 hours, 09:00 to 18:00, Mon to Fri</span></div>${sw(true)}</div></div>`)}
  ${btn('Add a reminder', { soft: true, ic: icon('plus', 'currentColor', 18), style: 'height:44px;margin-bottom:6px' })}
  <div style="font-size:16px;font-weight:800;margin:8px 0 2px">Voice</div><div class="ph-sub" style="font-size:12.5px;margin-bottom:6px">How Blossom talks in the notification.</div>
  ${mk(2, `<div>${['Cheerful', 'Calm', 'Sassy', 'Poetic'].map((t, i) => chip(t, i === 0)).join('')}</div>`)}
  <div style="font-size:16px;font-weight:800;margin:4px 0 6px">Sound</div>
  ${mk(3, `<div>${['Pop', 'Chime', 'Bubble', 'Sparkle', 'Phone default', 'Silent'].map((t, i) => chip(t, i === 1)).join('')}</div>`)}
  <div style="font-size:16px;font-weight:800;margin:4px 0 6px">Snooze</div>
  <div>${['5 min', '10 min', '15 min', '30 min'].map((t, i) => chip(t, i === 2)).join('')}</div>`, { ...o });

S.reminders2 = (o = {}) => phone(`
  ${top('Reminders')}
  ${mk(1, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Quiet hours</b><span>22:00 to 07:30</span></div>${sw(true)}</div>`)}
  ${mk(2, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Skip if I already checked in</b><span>No nudge on a day you have done today's check-in</span></div>${sw(true)}</div>`)}
  ${mk(3, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Private notifications</b><span>Say only "Something is waiting for you"</span></div>${sw(false)}</div>`)}
  ${mk(4, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Allow exact times</b><span>Without this, reminders can arrive a few minutes late</span></div>${icon('chevron', 'var(--soft)', 18)}</div>`)}
  ${gap(6)}${mk(5, `<div class="ph-card"><div style="font-size:19px;font-weight:900;margin-bottom:8px">Edit reminder</div><div class="ph-field" style="padding:10px 14px">Midday pause</div><div style="font-size:13px;font-weight:900;color:var(--soft);margin:4px 0">HOW OFTEN</div>${pills(['Once a day', 'Every 3 hours'], 1)}<div style="font-size:13px;font-weight:900;color:var(--soft);margin:8px 0 4px">DAYS</div><div style="display:flex;gap:5px">${['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((d, i) => `<span style="flex:1;height:32px;border-radius:12px;background:${i < 5 ? 'var(--accent)' : 'var(--hi)'};color:${i < 5 ? 'var(--on)' : 'var(--soft)'};font-weight:900;font-size:13px;display:flex;align-items:center;justify-content:center">${d}</span>`).join('')}</div></div>`)}`, { ...o });

S.areas = (o = {}) => phone(`
  ${top('Your areas')}
  <div class="ph-sub" style="margin-bottom:10px">Each area is one petal on your flower. Removing one deletes its history.</div>
  ${mk(1, AREAS.map((a, i) => `<div class="ph-row" style="padding:7px 7px 7px 12px"><span style="position:relative">${glyphBlob(a.icon, a.c, 40)}</span><div class="ph-rt"><b style="font-size:16px">${a.name}</b><span style="font-size:11.5px">Tap the badge to change its color</span></div><span class="ph-gbtn">${icon('trash', 'var(--ink)', 18)}</span></div>`).join(''))}
  ${mk(2, btn('Add an area', { soft: true, ic: icon('plus', 'currentColor', 18), style: 'height:46px' }))}
  ${gap(6)}${dialog(`<div class="dt">Remove Rest?</div><div class="ph-sub" style="margin-bottom:14px">Its petal and its past scores will be deleted.</div><div style="display:flex;gap:10px"><span class="ph-btn soft" style="flex:1">Cancel</span><span class="ph-btn" style="flex:1">Remove</span></div>`)}`, { ...o });

S.areasForm = (o = {}) => phone(`
  ${top('Your areas')}
  ${AREAS.slice(0, 2).map((a) => `<div class="ph-row" style="padding:7px 7px 7px 12px">${glyphBlob(a.icon, a.c, 40)}<div class="ph-rt"><b style="font-size:16px">${a.name}</b></div><span class="ph-gbtn">${icon('trash', 'var(--ink)', 18)}</span></div>`).join('')}
  ${btn('Close', { soft: true, ic: icon('close', 'currentColor', 18), style: 'height:44px;margin-bottom:8px' })}
  ${mk(1, `<div class="ph-field" style="color:var(--ink);padding:12px 14px">Prayer</div>`)}
  <div style="font-size:15px;font-weight:800;margin:4px 0 6px">Icon</div>
  ${mk(2, `<div style="display:flex;gap:6px;flex-wrap:wrap">${['heart', 'pulse', 'book', 'case', 'leaf', 'moon', 'home', 'spark', 'sun'].map((g, i) => `<span style="outline:${i === 5 ? '2px solid var(--accent)' : 'none'};border-radius:16px">${glyphBlob(g, 'var(--hi)', 38, 'var(--ink)')}</span>`).join('')}</div>`)}
  <div style="font-size:15px;font-weight:800;margin:8px 0 6px">Color</div>
  ${mk(3, `<div style="display:flex;gap:7px;align-items:center">${['#E2C27A', '#9AD1F0', '#F5A3E0', '#FF9E7A'].map((c, i) => `<i style="display:block;width:34px;height:34px;border-radius:50%;background:${c};outline:${i === 0 ? '3px solid var(--ink)' : 'none'};outline-offset:2px"></i>`).join('')}<i style="display:block;width:34px;height:34px;border-radius:50%;background:conic-gradient(#f66,#fd6,#6f9,#6df,#96f,#f6c,#f66)"></i></div>`)}
  <div class="ph-sub" style="font-size:12px;margin-top:6px">Looks distinct. Nice.</div>
  ${gap(6)}${btn('Add')}`, { ...o });

S.privacy = (o = {}) => phone(`
  ${top('Privacy and data')}
  ${mk(1, `<div class="ph-card" style="padding:12px 14px;font-size:13.5px;font-weight:600;line-height:1.35">Everything you write, score and save stays on this phone. There is no account, no sync and no tracking. Backups follow your Android settings.</div>`)}
  ${mk(2, row('Export my data', 'Check-ins and journal entries as a file', 'download', { color: '#7DB4F5' }))}
  ${row('Back up everything', 'One file with your data, settings, reminders and unlocks', 'download', { color: '#A8D672' })}
  ${row('Restore from a backup', 'Replaces what is on this phone with a backup file', 'today', { color: '#FFD166' })}
  ${mk(3, row('Clear check-ins', 'Moods, scores and check-in notes', 'today', { color: '#F5A3C7' }))}
  ${row('Clear journal', 'Every entry and draft', 'journal', { color: '#B79CF2' })}
  ${mk(4, row('Start over', 'Delete everything, including your profile', 'trash', { color: '#FF6B7A' }))}`, { ...o });

S.access = (o = {}) => phone(`
  ${top('Accessibility')}
  <div style="font-size:17px;font-weight:800">Text size</div><div class="ph-sub" style="font-size:12.5px;margin-bottom:6px">This adds to your phone's font size. Try it here before you pick.</div>
  <div class="ph-card" style="padding:10px 14px"><div style="font-size:19px;font-weight:800;line-height:1.2">A little space for your big feelings.</div></div>
  ${mk(1, `<div>${['Default', 'Large', 'Larger', 'Largest'].map((t, i) => chip(t, i === 0)).join('')}</div>`)}
  <div style="font-size:17px;font-weight:800;margin:8px 0 6px">Motion</div>
  ${mk(2, pills(['Calm', 'Normal', 'Extra poppy'], 1))}
  ${gap(8)}${mk(3, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Reduce motion</b><span>Calmer, simpler animations. Lately also follows your phone's setting.</span></div>${sw(false)}</div>`)}
  ${mk(4, `<div class="ph-row" style="padding:10px 14px"><div class="ph-rt"><b style="font-size:15px">Haptics</b><span>Soft taps when you press and fill petals. Off by default.</span></div>${sw(false)}</div>`)}`, { ...o });

S.about = (o = {}) => phone(`
  ${top('About')}
  <div class="ph-card center" style="padding:10px">${fl({ size: 130, e: mood('happy').e, petals: [['#7DB4F5', 4], ['#A8D672', 5], ['#FFD166', 3], ['#F28BA8', 5], ['#B79CF2', 4], ['#6FD6C0', 3]].map(([c, s]) => ({ c, s })) })}<div class="ph-h1" style="font-size:28px">Lately 2.0</div><div class="ph-sub">A little space for your big feelings.</div></div>
  ${mk(1, `<div class="ph-card"><b class="t" style="margin-bottom:8px">Made with care by</b>${[['Abubakkar Khan', '#7DB4F5'], ['Areeb Khan', '#F28BA8'], ['Abdul Wasay', '#8FDCBF']].map(([n, c]) => `<div style="display:flex;align-items:center;gap:12px;margin-top:8px"><span class="gb" style="width:40px;height:40px;background:${c};border-radius:46% 40% 46% 42%;color:${FACE_INK};font-weight:900;font-size:17px">${n[0]}</span><b style="font-size:16px">${n}</b></div>`).join('')}</div>`)}
  ${mk(2, `<div class="ph-card"><b class="t">Good to know</b><span class="s">Lately describes patterns in what you share. It is not a medical tool and it never judges. If things feel heavy, talking to someone you trust can help.</span></div>`)}`, { ...o });

S.quick = (o = {}) => phone(`${sky(300)}${C(`<div class="ph-h1" style="font-size:30px;margin-top:8px">Evening, Alex</div>${center(fl({ size: 230 }))}`)}${sheet(`
  <div style="font-size:26px;font-weight:800;margin-bottom:12px">Start something</div>
  ${mk(1, row('Check in', 'How you feel and where your time went', 'today', { color: '#D7F26E' }))}
  ${mk(2, row('Write', 'A journal entry, with or without a prompt', 'journal', { color: '#B79CF2' }))}
`, 250)}`, { nav: 0, ...o });

// ======================= WIDGET / NOTIFICATION =======================
S.widget = (o = {}) => phone(`<div style="height:100%;background:linear-gradient(160deg,#274b6e,#4b2e6e 70%,#2a1b3c);margin:-14px -20px 0;padding:60px 20px 0;position:relative">
  <div style="color:#fff;text-align:center;font-size:44px;font-weight:300;margin-bottom:26px">9:41</div>
  ${mk(1, `<div style="background:rgba(11,11,14,.86);border-radius:28px;padding:14px 14px 12px"><div style="font-weight:900;font-size:16px;color:#F6F3EC">How are you feeling?</div><div style="font-size:12px;color:#A3A0AA;margin-bottom:10px">Tap one. Blossom does the rest.</div><div style="display:grid;grid-template-columns:repeat(5,1fr);gap:6px 4px">${MOODS.map((m) => `<div class="center">${moodBlob(m, 42)}<div style="font-size:9px;font-weight:800;color:#C9C5D6">${m.label}</div></div>`).join('')}</div></div>`)}
  </div>`, { statusBar: true, ...o });
S.notif = (o = {}) => phone(`<div style="height:100%;background:linear-gradient(160deg,#274b6e,#4b2e6e 70%,#2a1b3c);margin:-14px -20px 0;padding:50px 14px 0">
  <div style="color:#fff;text-align:center;font-size:44px;font-weight:300;margin-bottom:22px">20:30</div>
  ${mk(1, `<div style="background:rgba(246,243,236,.96);color:#1F1C22;border-radius:24px;padding:14px 16px"><div style="display:flex;align-items:center;gap:8px;font-size:11.5px;font-weight:800;color:#5F5A66"><span style="width:16px;height:16px;border-radius:50%;background:#2F6B40;display:inline-block"></span>Lately · Reminders: Chime · now</div><div style="font-size:16px;font-weight:900;margin-top:6px">Hey you!</div><div style="font-size:14px;font-weight:600;margin-top:2px">Blossom is waving. Got a minute to check in?</div><div style="display:flex;gap:18px;margin-top:10px;font-weight:900;font-size:13px;color:#2F6B40"><span>CHECK IN</span><span>SNOOZE 15 MIN</span></div></div>`)}
  ${gap(10)}${mk(2, `<div style="background:rgba(246,243,236,.96);color:#1F1C22;border-radius:24px;padding:14px 16px"><div style="display:flex;align-items:center;gap:8px;font-size:11.5px;font-weight:800;color:#5F5A66"><span style="width:16px;height:16px;border-radius:50%;background:#2F6B40;display:inline-block"></span>Lately · private</div><div style="font-size:16px;font-weight:900;margin-top:6px">Lately</div><div style="font-size:14px;font-weight:600;margin-top:2px">Something is waiting for you.</div></div>`)}
  </div>`, { ...o });

export default S;
