export interface StravaConnectionStatus {
  connected: boolean;
  needsReauth: boolean;
  stravaAthleteName: string | null;
  connectedAt: string | null;
  lastSyncAt: string | null;
}

export interface StravaAuthorizeUrlResponse {
  authorizeUrl: string;
}

export interface StravaActivityPreview {
  stravaActivityId: number;
  name: string;
  sportType: string;
  startedAt: string;
  distanceMeters: number;
  durationSeconds: number;
  alreadyImported: boolean;
}

export interface StravaSyncPreviewResponse {
  activities: StravaActivityPreview[];
  lookbackDays: number;
}

export interface StravaSyncImportResponse {
  importedCount: number;
  skippedCount: number;
  importedCompletedRunIds: number[];
}