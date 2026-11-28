import { TestBed } from '@angular/core/testing';
import { Destination, tripTypesLabel } from '../../core/models';
import { ClimateChartComponent, monthsBetween } from './climate-chart.component';

describe('ClimateChartComponent et utilitaires', () => {
  const paris = {
    id: 1, code: 'FR-PAR', name: 'Paris', country: 'France', countryCode: 'FR', region: '', flag: '', hemisphere: 'NORD', plugType: '',
    climateHigh: [7, 8, 12, 16, 20, 23, 25, 25, 21, 16, 11, 8],
    climateLow: [3, 3, 5, 7, 11, 14, 16, 16, 13, 10, 6, 3],
    climateRainDays: [10, 9, 10, 9, 9, 8, 7, 7, 8, 10, 10, 11],
    tips: '', imageTheme: 'paris',
  } as Destination;

  it('liste les mois couverts par un voyage, même à cheval sur deux années', () => {
    expect(monthsBetween('2027-03-25', '2027-04-05')).toEqual([3, 4]);
    expect(monthsBetween('2027-12-28', '2028-01-03')).toEqual([12, 1]);
    expect(monthsBetween('2027-07-01', '2027-07-10')).toEqual([7]);
  });

  it('affiche 12 barres et met en évidence les mois du voyage', async () => {
    const fixture = TestBed.createComponent(ClimateChartComponent);
    fixture.componentInstance.destination = paris;
    fixture.componentInstance.activeMonths = [7, 8];
    await fixture.whenStable();
    fixture.detectChanges();
    const cols = fixture.nativeElement.querySelectorAll('.col');
    expect(cols.length).toBe(12);
    expect(fixture.nativeElement.querySelectorAll('.col.on').length).toBe(2);
    expect(cols[6].textContent).toContain('25°');
  });

  it('assemble les libellés de plusieurs types de voyage', () => {
    expect(tripTypesLabel(['AVENTURE', 'CULTURE'])).toBe('Aventure · Culture');
  });
});
