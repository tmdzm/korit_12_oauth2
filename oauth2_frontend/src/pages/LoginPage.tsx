import {useState} from "react";
import { useNavigate, Link} from "react-router-dom";
import { useMutation } from "@tanstack/react-query";
import { Container, Box, TextField, Button, Typography, Alert, Divider, CircularProgress, Paper } from "@mui/material";
import GoogleIcon from '@mui/icons-material/Google';
import LockOpenIcon from '@mui/icons-material/LockOpen';
import { loginApi, startGoogleLogin } from "../api/authapi";
import { useAuth } from "../store/authStore";
import type { LoginRequest, LoginFormErrors } from "../types/auth";
import type { ChangeEvent, FormEvent } from "react";  

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth(); // 로그인 전역으로 사용

  const [form, setForm] = useState<LoginRequest>({//로그인엔 이름이 필요없다
      email: '',
      password: ''
  });

  const [errors, setErrors] = useState<LoginFormErrors>({});

  const validate = () : boolean => {
    const newErrors : LoginFormErrors = {};

    if(!form.email.trim()) newErrors.email = 'email을 입력해주세요.'
    if(!form.password) newErrors.password = '비밀번호를 입력해주세요.';

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  }

  const loginMutation = useMutation({
    mutationFn : loginApi,
        onSuccess: data => {
          login(data.token, {//authapi의 signupApi의 return 타입이 data이다., token은 별개의 키로 관리
            email: data.email,
            name : data.name,
            role : data.role
          });
          setTimeout(() => {//onSuccess로 뭘 확인하기 전에 navigate가 작동해서 난 오류, 강제로 navigate를 느리가 만든다.
             navigate('/', {replace:true});
          });
        } 
  });

  const handleSubmit = (e: FormEvent<HTMLFormElement>): void => {
    e.preventDefault();
    if(validate()){
      loginMutation.mutate(form);
    }
  };

  const handleChange = (e:ChangeEvent<HTMLInputElement>) : void => {//여기서 몇이 생략되도 실행은 된다. 이건 풀 파워 버전이다.
      const {name,value} = e.target; // 객체 구조 분해
      setForm(prev => ({...prev, [name]:value}));
      if(errors[name as keyof LoginFormErrors]){//errors는 객체, 
        setErrors(prev => ({...prev, [name]:''}));
      }
    };

  return(
    <Container maxWidth="xs">
      <Box sx={{mt: 8, display:'flex',flexDirection: 'column', alignItems: 'center'}}>
        <Paper elevation={3} sx={{ p: 4, width: '100%'}}>
          <Box sx={{display: 'flex', flexDirection: 'column', alignItems: 'center', mb: 3}}>
            <LockOpenIcon color="primary" sx={{ fontSize: 48, mb:1}}/>
            <Typography>로그인</Typography>
          </Box>

          {loginMutation.isError && (
            <Alert severity="error" sx={{mb:2}}>
              {loginMutation.error instanceof Error ? loginMutation.error.message : 'email또는 비밀번호를 확인해 주세요.'} 
            </Alert>
          )}

          <Box component='form' onSubmit={handleSubmit}>
            <TextField
              fullWidth label='email' name='email' value={form.email} onChange={handleChange} error={!!errors.email} helperText = {errors.email}
              margin="normal" type="email"
            />
              email
            <TextField
              fullWidth label='비밀번호' name='password' value={form.password} onChange={handleChange} error={!!errors.password} 
              helperText = {errors.password} margin="normal" type="password"
            />
              비밀번호
            <Button
              type="submit" fullWidth variant="contained" size="large" sx={{mt:2}} disabled={loginMutation.isPending}
            >
              {loginMutation.isPending ? <CircularProgress size={24} color="inherit" /> : '로그인'}
            </Button>
          </Box>

          <Divider sx={{my:3}}>
            <Typography variant="body2" color='text.secondary'>또는</Typography>
          </Divider>
          <Button
            fullWidth variant="contained" size = "large"
            startIcon={<GoogleIcon/>}
            onClick={startGoogleLogin}
            sx = {{ borderColor: '#4285f4', color: '#4285f4'}}
          >
            Google로 계속하기
          </Button>

          <Box sx={{ mt:2, textAlign: 'center'}}>
            <Typography variant="body2" color='text.secondary'>
              아직 계정이 없으신가요?
              <Link to='/signup' style={{color: '#4285f4'}}>회원가입</Link>
            </Typography>
          </Box>
        </Paper>
      </Box>
    </Container>
  )
}