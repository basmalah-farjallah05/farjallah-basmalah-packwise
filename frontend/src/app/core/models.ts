/**
 * Modèles TypeScript : ils reflètent les DTO renvoyés par l'API Spring Boot.
 */
export type TripType = 'AVENTURE' | 'CULTURE' | 'DETENTE' | 'DECOUVERTE' | 'FAMILLE' | 'AFFAIRES';
export type LuggageType = 'CABINE' | 'SOUTE';
export type TripStatus = 'BROUILLON' | 'PLANIFIE' | 'EN_COURS' | 'TERMINE';
export type Season = 'HIVER' | 'PRINTEMPS' | 'ETE' | 'AUTOMNE';
export type ItemSource = 'MANUAL' | 'BASE' | 'SKILL' | 'RAG';

export interface User {
  id: number;
  name: string;
  email: string;
  preferredTripTypes: TripType[];
  luggageType: LuggageType;
  language: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Destination {
  id: number;
  code: string;
  /** Lieu : pays (« Japon »), ville (« Paris ») ou région (« Désert du Sud tunisien »). */
  name: string;
  country: string;
  countryCode: string;
  region: string;
  flag: string;
  hemisphere: string;
  plugType: string;
  /** Normales climatiques, de janvier à décembre. */
  climateHigh: number[];
  climateLow: number[];
  climateRainDays: number[];
  tips: string;
  imageTheme: string;
}

/** Photo de couverture (Wikimedia Commons) et ses crédits. */
export interface Photo {
  url: string;
  author: string;
  license: string;
  sourcePage: string;
}

/** Climat attendu pendant les dates du voyage. */
export interface Climate {
  avgHigh: number;
  avgLow: number;
  minLow: number;
  rainyDays: number;
  conditions: string[];
  summary: string;
  source: string;
}

export interface Activity {
  id: number;
  code: string;
  name: string;
  icon: string;
}

export interface Category {
  id: number;
  name: string;
  icon: string;
}

export interface Trip {
  id: number;
  title: string;
  destination: Destination;
  city: string | null;
  startDate: string;
  endDate: string;
  durationDays: number;
  tripTypes: TripType[];
  luggageType: LuggageType;
  maxWeightKg: number;
  status: TripStatus;
  season: Season;
  averageTemperature: number;
  climate: Climate;
  activities: Activity[];
  notes: string | null;
  itemCount: number;
  packedCount: number;
  missingCount: number;
  progress: number;
  totalWeightGrams: number;
}

/** Corps envoyé pour créer ou modifier un voyage. */
export interface TripRequest {
  title?: string | null;
  destinationId: number;
  city?: string | null;
  startDate: string;
  endDate: string;
  tripTypes: TripType[];
  luggageType: LuggageType;
  maxWeightKg?: number | null;
  activityIds: number[];
  draft: boolean;
  notes?: string | null;
}

export interface PackingItem {
  id: number;
  tripId: number;
  name: string;
  category: Category;
  quantity: number;
  weightGrams: number;
  packed: boolean;
  owned: boolean;
  source: ItemSource;
  sourceDetail: string | null;
  replacedFrom: string | null;
  hasAlternatives: boolean;
}

export interface ItemRequest {
  name: string;
  categoryId: number;
  quantity: number;
  weightGrams: number;
  packed?: boolean;
  owned?: boolean;
}

export interface Alternative {
  id: number;
  name: string;
  description: string;
  qualities: string[];
  drawback: string;
  weightGrams: number;
  weightDifference: number;
  icon: string;
  score: number;
  explanation: string;
}

export interface Dashboard {
  tripCount: number;
  readyCount: number;
  averageProgress: number;
  missingCount: number;
  upcoming: Trip[];
}

export interface Advice {
  mode: 'LOCAL' | 'LLM';
  summary: string | null;
  tips: string[];
  skills: string[];
  sources: { document: string; section: string; excerpt: string; score: number }[];
  notice: string;
}

export interface ApiError {
  status: number;
  message: string;
  fieldErrors?: Record<string, string>;
}

/** Libellés français réutilisés dans plusieurs écrans. */
export const TRIP_TYPE_LABELS: Record<TripType, string> = {
  AVENTURE: 'Aventure',
  CULTURE: 'Culture',
  DETENTE: 'Détente',
  DECOUVERTE: 'Découverte',
  FAMILLE: 'Famille',
  AFFAIRES: 'Affaires',
};

/** Options de type de voyage (assistant et profil). */
export const TRIP_TYPE_OPTIONS: { value: TripType; label: string; icon: string }[] = [
  { value: 'AVENTURE', label: 'Aventure', icon: '⛰️' },
  { value: 'CULTURE', label: 'Culture', icon: '🏛️' },
  { value: 'DETENTE', label: 'Détente', icon: '🌴' },
  { value: 'DECOUVERTE', label: 'Découverte', icon: '📷' },
  { value: 'FAMILLE', label: 'Famille', icon: '👨‍👩‍👧' },
  { value: 'AFFAIRES', label: 'Affaires', icon: '💼' },
];

/** « Aventure · Culture » */
export function tripTypesLabel(types: TripType[]): string {
  return types.map((t) => TRIP_TYPE_LABELS[t]).join(' · ');
}

/** Libellés des conditions climatiques calculées par le backend. */
export const CLIMATE_CONDITION_LABELS: Record<string, string> = {
  chaud: '☀️ Chaud',
  doux: '🌤️ Doux',
  froid: '🧥 Froid',
  nuits_fraiches: '🌙 Nuits fraîches',
  gel: '❄️ Gel possible',
  pluie: '🌧️ Pluie',
  neige: '🌨️ Neige',
};

/** « Paris (France) » ou « Japon ». */
export function destinationLabel(d: Destination): string {
  return d.name === d.country ? d.name : `${d.name} (${d.country})`;
}

export const SEASON_LABELS: Record<Season, string> = {
  HIVER: 'Hiver',
  PRINTEMPS: 'Printemps',
  ETE: 'Été',
  AUTOMNE: 'Automne',
};
