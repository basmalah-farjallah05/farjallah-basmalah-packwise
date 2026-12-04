import { TripStatusPipe } from './trip-status.pipe';

describe('TripStatusPipe (pipe personnalisé)', () => {
  it('écrit le statut en toutes lettres', () => {
    const pipe = new TripStatusPipe();
    expect(pipe.transform('EN_COURS')).toBe('En cours');
    expect(pipe.transform('PLANIFIE')).toBe('Planifié');
    expect(pipe.transform('BROUILLON')).toBe('Brouillon');
  });
});
