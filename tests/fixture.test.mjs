import { test } from 'node:test'
import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'

const desk = JSON.parse(readFileSync(new URL('../fixtures/apartment.json', import.meta.url), 'utf8'))

test('preview preserves two distinct, non-overlapping, front-facing panels', () => {
  assert.equal(desk.schemaVersion, 1)
  assert.equal(desk.panels.length, 2)
  const [left, right] = desk.panels
  assert.notEqual(left.id, right.id)
  assert.ok(left.positionM[0] + left.sizeM[0]/2 < right.positionM[0] - right.sizeM[0]/2)
  for (const p of desk.panels) {
    assert.deepEqual(p.rotationXYZW, [0, 0, 0, 1])
    assert.ok(p.positionM[2] < 0 && p.sizeM.every(n => n > 0))
    assert.deepEqual([...p.paragraphOrder].sort(), Object.keys(p.paragraphs).sort())
    assert.ok(Object.hasOwn(p.paragraphs, p.firstVisible))
  }
})

test('focus and selection identify the outstanding question', () => {
  const p = desk.panels.find(p => p.id === desk.focusedPanel)
  assert.equal(p.title, 'Oak Court')
  assert.equal(p.id, desk.selection.panel)
  assert.equal(p.paragraphs[desk.selection.paragraph], 'Parking fee not listed')
})

test('the note uses the actual rent difference without assuming a fee', () => {
  const [a, b] = desk.panels.map(p => Number(p.paragraphs.rent.match(/[0-9,]+/)[0].replaceAll(',', '')))
  assert.equal(a - b, 75)
  assert.equal(desk.nextAction, 'Does Oak Court parking cost more than $' + (a-b) + ' a month?')
})
