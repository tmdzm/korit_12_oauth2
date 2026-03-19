import { Container, Box, Typography, Button, Paper, Chip, Avatar } from "@mui/material";
import LogoutIcon from `@mui/icons-material/Logout`;
import PersonIcon from '@mui/icons-material/Person'
import { useAuth } from '../store/authStore';
import { useNavigate } from "react-router-dom";

export default function HomePage() {
  //정의한 useAuth()를 사용해 볼거다.
  const {user,logout} = useAuth(); // store에 authstore에 
  const navigate = useNavigate();

  const handleLogout = () : void => {
    logout();
    navigate('/login');
  }

  return(
    <>
    
    </>
  )
}