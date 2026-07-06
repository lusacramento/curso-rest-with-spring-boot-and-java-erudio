export interface ResponseCredentials {
  username: string;
  authenticated: boolean;
  expiration: Date | null;
  accessToken: string;
  refreshToken: string;
}
