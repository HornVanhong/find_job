import assert from 'node:assert/strict'
import test from 'node:test'
import { formatTelegramHandleLabel, normalizeTelegramLink } from '../src/utils/telegramLink.ts'

test('normalizeTelegramLink normalizes usernames and Telegram URLs', () => {
  assert.equal(normalizeTelegramLink(''), null)
  assert.equal(normalizeTelegramLink('@nextstep_hr'), 'https://t.me/nextstep_hr')
  assert.equal(normalizeTelegramLink('t.me/angkor_jobs'), 'https://t.me/angkor_jobs')
  assert.equal(
    normalizeTelegramLink('http://telegram.me/cambodia_hiring'),
    'https://t.me/cambodia_hiring',
  )
  assert.equal(formatTelegramHandleLabel('https://t.me/nextstep_hr'), '@nextstep_hr')
})

test('normalizeTelegramLink rejects non-Telegram or malformed links', () => {
  assert.throws(() => normalizeTelegramLink('https://evil.com/phish'), /Telegram link/)
  assert.throws(() => normalizeTelegramLink('javascript:alert(1)'), /Telegram link/)
  assert.throws(() => normalizeTelegramLink('@ab'), /Telegram link/)
})
