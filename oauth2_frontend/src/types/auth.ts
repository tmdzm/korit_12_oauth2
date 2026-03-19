export interface SignupRequest {//인터페이스
  email : string;
  password : string;
  name : string;
}

export interface LoginRequest {
  email : string;
  password : string;
}

export interface AuthResponse {//응답 타입
  token : string;//?로 옵셔널하지 않게 하는 이유는 없으면 막혀야 하는 것이 있어야 하기 때문
  email : string;
  name : string;
  role : string;
}

//localStorage와 Context에 저장하는 사용자 정보
// token은 별개로 저장할 것이다.
export interface UserInfo {
  email : string;
  name : string;
  role : string;
}

//Partial<T> : T의 모든 field를 선택적(Optional)으로 만들어 준다.
export type SignupFormErrors = Partial<SignupRequest>;
export type LoginFormErrors = Partial<LoginRequest>;

// Context Type
export interface AuthContextType {
  user : UserInfo | null;
  login: (token : string, userInfo : UserInfo) => void;
  logout: () => void;
  getToken: () => string | null;
  isLoggedIn: boolean;
}

