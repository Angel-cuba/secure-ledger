export interface ILoginRequest {
  username: string;
  password: string;
}

export interface IRegisterRequest {
  username: string;
  password: string;
}

export interface IAuthResponse {
  accessToken: string;
  tokenType: string;
}

export interface JwtPayload {
  iss: string;
  sub: string;
  username: string;
  iat: number;
  exp: number;
}
