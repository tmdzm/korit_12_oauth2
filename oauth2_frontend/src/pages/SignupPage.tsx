import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useMutation } from "@tanstack/react-query";
import { Container,Box, TextField, Button, Typography, Alert, Divider, CircularProgress, Paper } from "@mui/material";
import PersonAddIcon from '@mui/icons-material/PersonAdd';
import GoogleIcon from '@mui/icons-material/Google';

import { signupApi, startGoogleLogin} from "../api/authapi";
import {useAuth} from "../store/authStore";
import { SignupRequest, SignupFormErrors } from "../types/auth";
import { ChangeEvent, FormEvent } from "react";
// import { Email } from "@mui/icons-material";

export default function SignupPage() {//홈페이지로 보낸다
  const navigate = useNavigate();
  const { login } = useAuth();

  const [form,setForm] = useState<SignupRequest>({
    email: '',
    password: '',
    name: ''
  });

  const [errors, setErrors] = useState<SignupFormErrors>({});

  const validate = (): boolean => {
    const newErrors: SignupFormErrors = {};
  
    if(!form.name.trim()) newErrors.name = '이름을 입력해주세요.';
    if(!form.email.trim()) newErrors.email = 'email을 입력해주세요.'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) newErrors.email    = '올바른 이메일 형식이 아닙니다.';

    if(!form.password) newErrors.password = '비밀번호를 입력해주세요.';
    else if(form.password.length < 8) newErrors.password = '비밀번호는 8자 이상이어야 합니다.';

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  }

  const signupMutation = useMutation({
    mutationFn : signupApi,
    onSuccess: data => {
      login(data.token, {//authapi의 signupApi의 return 타입이 data이다., token은 별개의 키로 관리
        email: data.email,
        name : data.name,
        role : data.role
      });
      navigate('/');
    } 
  });

  const handleSubmit = (e: FormEvent<HTMLFormElement>): void => {
    e.preventDefault();
    if(validate()){
      signupMutation.mutate(form);
    }
  };

  const handleChange = (e:ChangeEvent<HTMLInputElement>) : void => {//여기서 몇이 생략되도 실행은 된다. 이건 풀 파워 버전이다.
    const {name,value} = e.target; // 객체 구조 분해
    setForm(prev => ({...prev, [name]:value}));
    if(errors[name as keyof SignupFormErrors]){//errors는 객체, 
      setErrors(prev => ({...prev, [name]:''}));
    }
  };

  return(
    <Container maxWidth="xs">
      <Box sx = {{mt: 8, display:'flex',flexDirection: 'column', alignItems: 'center'}}>
        <Paper elevation={3} sx={{ p: 4, width: '100%'}}>
          <Box sx={{display: 'flex', flexDirection: 'column', alignItems: 'center', mb: 3}}>
            <PersonAddIcon color="primary" sx={{ fontSize: 48, mb:1}}/>
            <Typography>회원 가입</Typography>
          </Box>

          {signupMutation.isError && (
            <Alert severity="error" sx={{mb:2}}> {/**당연히 경고문, mb는 마진 바턴 */}
              {/* error 자체는 unknown 타입으로 명확하게 Error 인스턴스라고 볼수 없기 때문에 삼한연산 자를 통해ㅔ 메시지를 별개로 출력 */}
              {signupMutation.error instanceof Error ? signupMutation.error.message : '회원가입 중 오류가 발생했습니다.'} 
            </Alert>
          )}

          <Box component='form' onSubmit={handleSubmit}>
              <TextField
                fullWidth label='이름' name='name' value={form.name} onChange={handleChange} error={!!errors.name} helperText = {errors.name}
                margin="normal" autoFocus
              />
              <TextField 
                fullWidth label='email' name='email' value={form.email} onChange={handleChange} error={!!errors.email} helperText = {errors.email}
                margin="normal" type="email"
              />
              <TextField
                fullWidth label='비밀번호 (8자 이상)' name='password' value={form.password} onChange={handleChange} error={!!errors.password} 
                helperText = {errors.password} margin="normal" type="password"
              />
              <Button
                type="submit" fullWidth variant="contained" size="large" sx={{mt:2}} disabled={signupMutation.isPending} //pending의 3가지 상태중 대기 상태일때 버튼을 비활성화하게 만들기 위함
              >
                {/* CircularProgress로 진행상태를 동그라미로 확인 가능 */}
                {signupMutation.isPending ? <CircularProgress size={24} color="inherit" /> : '회원가입'}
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
              이미 계정이 있으신가요?
              <Link to='/login' style={{color: '#4285f4'}}>로그인</Link> {/*link는 왜 sx가 아니라 style인가? AppUI가 아니라서 */}
            </Typography>
          </Box>

        </Paper>
      </Box>
    </Container>
  )
}