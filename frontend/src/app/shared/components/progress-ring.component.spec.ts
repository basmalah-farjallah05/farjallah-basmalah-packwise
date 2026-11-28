import { TestBed } from '@angular/core/testing';
import { ProgressRingComponent } from './progress-ring.component';

describe('ProgressRingComponent', () => {
  it('affiche le pourcentage et calcule le décalage du cercle', () => {
    const fixture = TestBed.createComponent(ProgressRingComponent);
    fixture.componentRef.setInput('percent', 90);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('90');
    const c = fixture.componentInstance;
    expect(c.offset).toBeCloseTo(c.circumference * 0.1, 3);
  });

  it('borne le pourcentage entre 0 et 100', () => {
    const fixture = TestBed.createComponent(ProgressRingComponent);
    fixture.componentRef.setInput('percent', 150);
    expect(fixture.componentInstance.offset).toBe(0);
  });
});
