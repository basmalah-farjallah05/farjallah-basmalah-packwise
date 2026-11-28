import { WeightPipe } from './weight.pipe';

// ★ NOTION A9 — Tests unitaires d'un pipe
//   Test le plus simple : on appelle transform() et on compare le résultat attendu.
describe('WeightPipe (pipe personnalisé)', () => {
  const pipe = new WeightPipe();

  it('affiche les grammes sous 1 kg', () => {
    expect(pipe.transform(850)).toBe('850 g');
  });

  it('convertit en kilogrammes avec une décimale à la française', () => {
    expect(pipe.transform(7200)).toBe('7,2 kg');
    expect(pipe.transform(10000)).toBe('10 kg');
  });

  it('gère les valeurs absentes', () => {
    expect(pipe.transform(null)).toBe('—');
  });
});
