import axios, { AxiosError } from "axios";
import type { SignupRequest, LoginRequest, AuthResponse } from "../types/auth";

const api = axios.create({//axios가 하는 일은? 
  baseURL: `http://localhost:8080`,
  timeout: 10000,
  headers: {
    'Content-Type' : 'application/json',
  },

});

// 요청 intercept - 특정 요청들이 들어왔을 때 사전에 가로챈 다음에 그 다음 작업이 수행될 수 있도록 함. dofilter와 유사
api.interceptors.request.use(//request가 use 될 때
  config => {
    const token = localStorage.getItem('jwt_token');
    if(token){//token이 존재한다면
        config.headers.Authorization = 'Bearer ${token}';//Authorization에 베어러를 넣는다.
    }
    return config;
  },
  (error: AxiosError) => Promise.reject(error)
);

//응답 interceptor - 401시 자동 로그아웃 구현 예정
api.interceptors.response.use(
  response => response,
  (error:AxiosError) => {
    if(error.response?.status === 401) {
      localStorage.removeItem('jwt_token');
      localStorage.removeItem('user_info');
      window.location.href='/login';
    }
    return Promise.reject(error);
  }
);

//함수들 정의
// 일반 회원 가입
export const signupApi = async (data:SignupRequest) : Promise<AuthResponse> => {
  //axios 쓸거라 , axios 객체를 위에서 구성(config) 했기 때문에 axios.post가 아니라 api.post
  const response = await api.post<AuthResponse>('/api/auth/signup',data);
  return response.data;
}

//일반 로그인
export const logingApi = async (data:LoginRequest): Promise<AuthResponse> =>{
  const response = await api.post<AuthResponse>('/api/auth/login',data);
  return response.data;//data라는 키가 있다.
}

//구글 로그인 , redirecting 적용하ㅣ기 때문에 일반 username / password 방식돠 다르다.
export const startGoogleLogin = () : void => {
  window.location.href = 'http://localhost:8080/oauth2/authorization/google';
};

export default api;