import { expect, test } from 'vitest';
import { costToEdit, formatCost, parseCost } from './format';

test('lee y escribe importes como en España', () => {
  expect(parseCost('120')).toBe(120);
  expect(parseCost('120,50')).toBe(120.5);
  expect(parseCost('99999999.99')).toBe(99999999.99);
  for (const wrong of ['', '-1', '1,234', '1.200,50', '1e3', '123456789']) {
    expect(parseCost(wrong)).toBeUndefined();
  }
  expect(costToEdit(120.5)).toBe('120,50');
  expect(formatCost(1200.5)).toBe('1.200,50\u00a0€');
});
