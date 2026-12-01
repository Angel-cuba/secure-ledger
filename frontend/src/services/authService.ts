import api from "./api";

import type {
  ILoginRequest,
  IRegisterRequest,
  IAuthResponse,
} from "../types/auth";

export const authService = {
  async login(request: ILoginRequest): Promise<IAuthResponse> {
    const response = await api.post<IAuthResponse>("/auth/login", request);

    return response.data;
  },

  async register(request: IRegisterRequest): Promise<IAuthResponse> {
    const response = await api.post<IAuthResponse>("/auth/register", request);

    return response.data;
  },
};
