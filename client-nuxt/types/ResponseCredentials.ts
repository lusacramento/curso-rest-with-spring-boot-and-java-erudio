export interface ResponseCredentials {
    user: string,
    authenticated: boolean,
    expiration: Date | null,
    accessToken: string,
    refreshToken: string
}