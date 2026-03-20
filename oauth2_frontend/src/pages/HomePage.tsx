import { Container, Box, Typography, Button, Paper, Chip, Avatar } from "@mui/material";
import LogoutIcon from '@mui/icons-material/Logout';
import PersonIcon from '@mui/icons-material/Person'
import { useAuth } from '../store/authStore';
import { useNavigate } from "react-router-dom";

export default function HomePage() {
  //정의한 useAuth()를 사용해 볼거다.
  const {user,logout} = useAuth(); // store에 authstore에 , 커스텀 훅, 전역 관리를 위해 ContextAPI를 통해서 구현했다는 것을 알 수 있다
  const navigate = useNavigate();

  const handleLogout = () : void => {
    logout();
    navigate('/login');
  }

  return(
    <Container maxWidth='sm'>
      <Box sx={{mt:8}}>
        <Paper elevation={3} sx={{p:4, textAlign:'center'}}> {/**elevation은 그림자 효과를 줘서 마치 '올라온' 것으로 보이게 만들어준다 */}
          <Avatar sx={{width : 80, height: 80, mx: 'auto', mb:2, bgcolor: 'primary.main'}}//sx는 프롭스 드릴링으로 받고, 괄호안에 괄호는 css가 아니라 자바스크립트 형시라는 걸 명시
          >
            <PersonIcon fontSize="large"/>
          </Avatar>
          
          {/* user?.name : user가 UserInfo 자료형을 따르는 객체거나 null이라는 뜻인데, null이면 name이 없습니다. 그때 오류 발생 안하고 undefined를 리턴해주게 된다 */}

          <Typography variant="h5" fontWeight='bold' gutterBottom>
            환영합니다, {user?.name} 님! 
          </Typography>

          <Box sx={{textAlign: 'left', bgcolor: 'grey.50', p: 2, borderRadius: 1, mb: 3}}> {/**특정한 기능별로 , 단위별로 묶는데 사용 */}
            <Typography variant="body2" color="text.secondary">이메일</Typography>
            <Typography variant="body1" fontWeight='medium'>{user?.email}</Typography>
            <Typography variant="body2" color="text.secondary">권한</Typography>
            <Typography variant="body1" fontWeight='medium'>{user?.role}</Typography>
          </Box>
          <Button
            variant="outlined"
            color="error"
            startIcon={<LogoutIcon/>}
            onClick={handleLogout}
            fullWidth
          >
            logout
          </Button>

        </Paper>
      </Box>
    </Container>
  )
}