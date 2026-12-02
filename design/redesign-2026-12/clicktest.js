const { chromium } = require('/root/.npm/_npx/e41f203b7505f1fb/node_modules/playwright');
const files = ['dir-1', 'dir-2', 'dir-3', 'dir-4'];
(async () => {
  const browser = await chromium.launch();
  for (const f of files) {
    const page = await browser.newPage({ viewport: { width: 1440, height: 1080 } });
    const errors = [];
    page.on('pageerror', e => errors.push(String(e)));
    page.on('console', m => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
    await page.goto('file:///root/wireguard-rs/design/redesign-2026-12/design-demos/' + f + '.html');
    await page.waitForTimeout(1200);

    const before = await page.evaluate(() => document.body.innerText.length);
    // toggle first switch on phone A
    const switches = page.locator('.screen').first().locator('[data-act="toggle"]');
    const n = await switches.count();
    let toggled = false;
    if (n) { await switches.first().click({ force: true }); toggled = true; await page.waitForTimeout(120); }
    const afterToggle = await page.evaluate(() => document.body.innerText.length);
    // open first row -> detail
    const rows = page.locator('.screen').first().locator('[data-act="open"]');
    let opened = false;
    if (await rows.count()) { await rows.first().click({ force: true }); opened = true; await page.waitForTimeout(120); }
    const hasDetail = await page.locator('.screen').first().evaluate(el => /wg0/.test(el.innerText));
    // back
    const back = page.locator('.screen').first().locator('[data-act="list"]');
    let backed = false;
    if (await back.count()) { await back.first().click({ force: true }); backed = true; await page.waitForTimeout(120); }

    // collect font sizes + contrast-ish info
    const metrics = await page.evaluate(() => {
      const els = [...document.querySelectorAll('.screen *')].filter(e => e.childNodes.length && [...e.childNodes].some(c => c.nodeType === 3 && c.textContent.trim()));
      const sizes = els.map(e => parseFloat(getComputedStyle(e).fontSize)).filter(Boolean);
      return { min: Math.min(...sizes), under10: sizes.filter(s => s < 10).length, total: sizes.length };
    });
    console.log(JSON.stringify({ f, errors, textBefore: before, textAfterToggle: afterToggle, toggled, opened, backed, hasDetail, metrics }));
    await page.close();
  }
  await browser.close();
})();
