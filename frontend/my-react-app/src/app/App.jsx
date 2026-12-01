import { useState } from 'react'
//import'./styles'
import './styles/variables.css'
import './styles/globals.css'

import Routing from './routing'
import Button from '@/shared/ui/button'
import Input from '@/shared/ui/input'
import  LockerIcon from '@/shared/assets/icons/lockerIcon.svg?react'
import SegmentedTabs from '@/shared/ui/segmentedTabs'
import DividerWithText from '@/shared/ui/dividerWithText'
import AuthPromo from '../widgets/authPromo'
const AUTH_TABS = [
  { id: 'login', label: 'Вход' },
  { id: 'register', label: 'Регистрация' },
];  
function App() {
  return (
    <Routing/>
  );

  
}

export default App
    {/*<>
    <AuthPromo/>
      <h1>Getj started</h1>
      <Button variant="danger">Click me</Button>
      <Input variant="primary" placeholder="Enter text" label="Text Input"/>
      <SegmentedTabs tabs={AUTH_TABS} onTabChange={setMode} />
      <DividerWithText>fvfvууууddddуууу</DividerWithText>
    </>*/}