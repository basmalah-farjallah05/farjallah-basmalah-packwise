import { FormControl, FormGroup } from '@angular/forms';
import { dateRangeValidator } from './date-range.validator';

describe('dateRangeValidator (validateur personnalisé)', () => {
  const form = (start: string, end: string) =>
    new FormGroup(
      { startDate: new FormControl(start), endDate: new FormControl(end) },
      { validators: dateRangeValidator('startDate', 'endDate') },
    );

  it('accepte une date de fin après la date de début', () => {
    expect(form('2027-03-10', '2027-03-19').valid).toBe(true);
  });

  it('accepte un voyage d’un seul jour', () => {
    expect(form('2027-03-10', '2027-03-10').valid).toBe(true);
  });

  it('refuse une date de fin antérieure', () => {
    const f = form('2027-03-10', '2027-03-01');
    expect(f.valid).toBe(false);
    expect(f.hasError('dateRange')).toBe(true);
  });

  it('ne signale rien tant qu’une date manque', () => {
    expect(form('', '2027-03-01').hasError('dateRange')).toBe(false);
  });
});
