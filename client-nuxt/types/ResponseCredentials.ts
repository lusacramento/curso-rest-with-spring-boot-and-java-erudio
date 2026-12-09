export interface ResponseCredentials {
  idUser: number;
  username: string;
  authenticated: boolean;
  expiration: Date | null;
  accessToken: string;
  refreshToken: string;
  roles: string[];
}
