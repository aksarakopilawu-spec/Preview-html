const fs = require('node:fs');
const assert = require('node:assert/strict');
const { JSDOM, VirtualConsole } = require('jsdom');

const html = fs.readFileSync('app/src/main/assets/dashboard.html', 'utf8');
const virtualConsole = new VirtualConsole();
virtualConsole.on('jsdomError', error => {
  if (!String(error.message).includes('Not implemented')) console.error(error);
});

let fakeNow = Date.now();
let nextTimerId = 1;
const intervals = new Map();
const context = new Proxy({}, {
  get(_target, property) {
    if (property === 'measureText') return () => ({ width: 10 });
    if (property === 'createLinearGradient' || property === 'createRadialGradient') return () => ({ addColorStop() {} });
    if (property === 'getLineDash') return () => [];
    if (property === 'isPointInPath' || property === 'isPointInStroke') return () => false;
    if (property === 'canvas') return null;
    return () => {};
  },
  set() { return true; }
});

const dom = new JSDOM(html, {
  url: 'https://nitikopi.test/',
  runScripts: 'dangerously',
  pretendToBeVisual: true,
  virtualConsole,
  beforeParse(window) {
    window.NitiKopiAndroid = { isDemoBuild: () => true };
    window.HTMLCanvasElement.prototype.getContext = () => context;
    window.Date.now = () => fakeNow;
    window.setInterval = (callback, delay = 0) => {
      const id = nextTimerId++;
      intervals.set(id, { callback, delay });
      return id;
    };
    window.clearInterval = id => intervals.delete(id);
    window.requestAnimationFrame = callback => window.setTimeout(callback, 0);
    window.URL.createObjectURL = () => 'blob:https://nitikopi.test/test';
    window.URL.revokeObjectURL = () => {};
    window.alert = message => { throw new Error('Unexpected alert: ' + message); };
    window.confirm = () => true;
    window.scrollTo = () => {};
  }
});

const { window } = dom;
const grid = window.document.querySelector('.grid');
assert.ok(grid, 'Monitoring grid not found');
const $ = id => {
  const element = window.document.getElementById(id);
  assert.ok(element, 'Missing element #' + id);
  return element;
};
const click = id => $(id).click();
const setValue = (id, value) => {
  const element = $(id);
  element.value = String(value);
  element.dispatchEvent(new window.Event('input', { bubbles: true }));
};
const advanceSeconds = seconds => {
  for (let second = 0; second < seconds; second++) {
    fakeNow += 1000;
    for (const [id, timer] of [...intervals]) {
      if (intervals.has(id)) timer.callback();
    }
  }
};
const assertSavedControls = (gas, airflow) => {
  const summary = window.document.querySelector('.saved-manual-summary');
  assert.ok(summary, 'Saved GAS/AIRFLOW summary is not visible');
  assert.match(summary.textContent, new RegExp('SAVED GAS\\s*' + gas.toFixed(1) + ' PSI'));
  assert.match(summary.textContent, new RegExp('SAVED AIRFLOW\\s*' + airflow.toFixed(0) + ' %'));
};

try {
  for (let cycle = 1; cycle <= 3; cycle++) {
    click('demoRoastButton');
    assert.equal($('startView').hidden, true, 'Simulator did not enter Monitoring');
    assert.equal(grid.hidden, false, 'Monitoring grid should be visible');
    assert.equal($('timer').textContent, '00:00', 'Timer must remain stopped on Monitoring entry');
    assert.equal($('phaseButton').textContent, 'CHARGE', 'First phase must remain CHARGE');
    assert.equal($('connection-state').textContent, 'DEMO READY', 'Simulator should wait in ready state');

    // Waiting in Monitoring must not advance the roast clock or generate roast events.
    advanceSeconds(15);
    assert.equal($('timer').textContent, '00:00', 'Timer advanced before CHARGE');
    assert.equal($('events').querySelectorAll('.event').length, 0, 'Roast events appeared before CHARGE');

    click('phaseButton');
    assert.equal($('phaseButton').textContent, 'YELLOWING', 'CHARGE should start the batch and advance the phase control');
    assert.equal($('connection-state').textContent, 'DEMO SIMULATOR', 'Simulation should start only after CHARGE');
    advanceSeconds(5);

    // GAS/AIRFLOW changes are independent events in the same timeline as aroma notes.
    const gas = 6 + cycle / 10;
    const airflow = 40 + cycle;
    setValue('gasPressureInput', gas);
    click('saveGasButton');
    setValue('airflowInput', airflow);
    click('saveAirflowButton');
    assertSavedControls(gas, airflow);
    assert.equal($('aromaInput').value, '', 'Aroma must not be required to save GAS/AIRFLOW');
    const controlRows = [...$('aromaNotes').querySelectorAll('.aroma-entry')];
    assert.equal(controlRows.length, 2, 'Both manual-control changes should appear in the shared timeline');
    assert.match(controlRows[0].textContent, /GAS/);
    assert.match(controlRows[0].textContent, /RoR BT/);
    assert.match(controlRows[1].textContent, /AIRFLOW/);
    assert.match(controlRows[1].textContent, /RoR ET/);
    setValue('aromaInput', 'Caramel');
    click('saveAromaButton');
    assert.equal($('aromaInput').value, '', 'Aroma should clear after saving its snapshot');
    advanceSeconds(445);

    assert.equal($('timer').textContent, '07:30', 'A full simulator roast should finish at 07:30');
    assert.equal($('connection-state').textContent, 'DEMO COMPLETE', 'Simulator did not complete');
    assert.match($('events').textContent, /CHARGE/);
    assert.match($('events').textContent, /YELLOWING/);
    assert.match($('events').textContent, /BROWNING/);
    assert.match($('events').textContent, /FC/);
    assert.match($('events').textContent, /DROP/);
    assert.equal($('yieldWeight').value, '830', 'Simulator yield should be populated at DROP');
    assertSavedControls(gas, airflow);

    click('saveButton');
    const stored = JSON.parse(window.localStorage.getItem('nitikopiBatches') || '[]');
    assert.equal(stored.length, cycle, 'Saved batch count mismatch after cycle ' + cycle);
    assert.equal(stored[0].events[0].phase, 'CHARGE');
    assert.equal(stored[0].manualControlEvents.length, 2, 'GAS/AIRFLOW events should persist with the batch');
    assert.equal(stored[0].aromaNotes[0].text, 'Caramel');
    assert.ok(Number.isFinite(stored[0].aromaNotes[0].DBT));
    assert.equal(stored[0].events.at(-1).phase, 'DROP');
    assert.equal(stored[0].roastResult.yieldWeightG, 830);

    click('resetButton');
    assert.equal($('startView').hidden, false, 'NEW BATCH should return to setup');
    assert.equal($('grid').hidden, true, 'Monitoring should be hidden after NEW BATCH');
    assert.equal($('timer').textContent, '00:00', 'Timer should reset for NEW BATCH');
    assert.equal($('phaseButton').textContent, 'CHARGE', 'Phase should reset for NEW BATCH');
    console.log('PASS cycle ' + cycle + ': READY hold, GAS/AIRFLOW save, CHARGE, full roast, DROP, SAVE, NEW BATCH');
  }
  console.log('PASS: 3 complete simulator roast cycles');
} finally {
  window.close();
}
