import { useState, useCallback, useEffect } from 'react'
import axios from 'axios'
import { Link, Navigate, Route, Routes, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { ArrowRight, Layers3 } from 'lucide-react'
import './workspace.css'
import Workday from './Workday'
import Admin from './Admin'
import { Personal, Recovery } from './Personal'

const api = axios.create({ baseURL: '/api' })
type Profile = {firstName:string; lastName:string; email:string; role:string; employeeCode:string}
type Session = {accessToken:string; user:Profile}
type Fields = {email:string; password:string; firstName:string; lastName:string}
const credentials = z.object({email:z.string().email('Enter a valid email address.'), password:z.string().min(1,'Enter your password.')})
const registration = credentials.extend({firstName:z.string().trim().min(1,'Enter your first name.'), lastName:z.string().trim().min(1,'Enter your last name.'), password:z.string().min(12,'Use at least 12 characters for your password.')})

function Access({registering, onLogin}:{registering:boolean; onLogin:(s:Session)=>void}) {
  const {register,handleSubmit,formState:{isSubmitting}} = useForm<Fields>()
  const [message,setMessage] = useState('')
  const navigate=useNavigate()
  async function submit(fields:Fields) {
    const parsed=(registering?registration:credentials).safeParse(fields)
    if(!parsed.success){setMessage(parsed.error.issues[0].message);return}
    setMessage('')
    try {
      if(registering) await api.post('/auth/register',parsed.data)
      const {data}=await api.post<Session>('/auth/login',{email:fields.email,password:fields.password})
      onLogin(data)
      navigate('/')
    } catch(error) {
      const status=axios.isAxiosError(error)?error.response?.status:undefined
      setMessage(status===401?'Email or password is incorrect.':status===409?'An account already uses this email.': 'Unable to complete your request. Please try again.')
    }
  }
  return <main className="access">
    <aside className="brandpanel"><h1><Layers3 aria-hidden="true"/> NEXHR</h1>
      <div><p className="eyebrow">Employee workspace</p><h2>Your workday<br/>in one place.</h2>
      <p>Manage your profile, attendance, and time away.</p></div></aside>
    <section className="accessbody"><form onSubmit={handleSubmit(submit)} noValidate>
      <h2>{registering?'Create your account':'Welcome back'}</h2>
      <p>{registering?'Register for employee access.':'Sign in with your work email.'}</p>
      {registering && <><label>First name<input autoComplete="given-name" {...register('firstName')}/></label>
      <label>Last name<input autoComplete="family-name" {...register('lastName')}/></label></>}
      <label>Work email<input type="email" autoComplete="email" {...register('email')}/></label>
      <label>Password<input type="password" autoComplete={registering?'new-password':'current-password'} {...register('password')}/></label>
      {message && <p role="alert">{message}</p>}
      <button disabled={isSubmitting}>{isSubmitting?'Please wait…':registering?'Create account':'Sign in'} <ArrowRight size={16}/></button>
      {!registering && <Link to="/recovery">Forgot password?</Link>}
      <Link to={registering?'/login':'/register'}>{registering?'Back to sign in':'Register as an employee'}</Link>
    </form></section>
  </main>
}

export default function App(){
  const [session,setSession]=useState<Session|null>(null)
  const [revision,refresh]=useState(0)
  const expire=useCallback(()=>setSession(null),[])
  const [message,setMessage]=useState('')
  useEffect(()=>{
    if(!session)return
    const claim=JSON.parse(atob(session.accessToken.split('.')[1].replace(/-/g,'+').replace(/_/g,'/'))) as {exp:number}
    const timer=setTimeout(()=>{expire();setMessage('Your session expired. Sign in again.')},Math.max(0,claim.exp*1000-Date.now()))
    return ()=>clearTimeout(timer)
  },[session,expire])
  async function logout(){
    try {await api.post('/auth/logout',{}, {headers:{Authorization:'Bearer '+session?.accessToken}})}
    catch(error){if(!axios.isAxiosError(error)||error.response?.status!==401){setMessage('Sign out failed. Please try again.'); return}}
    setSession(null);setMessage('')
  }
  return <Routes>
    <Route path="/recovery" element={<Recovery/>}/>
    <Route path="/login" element={<Access key="login" registering={false} onLogin={setSession}/>}/>
    <Route path="/register" element={<Access key="register" registering onLogin={setSession}/>}/>
    <Route path="/" element={session?<main className="shell"><aside className="rail"><h1><Layers3/> NEXHR</h1><nav aria-label="Workspace"><a href="#profile">My profile</a>{session.user.role==='ADMIN'&&<a href="#administration">Administration</a>}<a href="#workday">My workday</a></nav><button onClick={logout}>Sign out</button></aside><div className="workspace"><header><span>People workspace</span><span className="avatar">{session.user.firstName.slice(0,1)}{session.user.lastName.slice(0,1)}</span></header><section className="profile" id="profile"><p className="eyebrow">Welcome back</p>
      <h2>{session.user.firstName} {session.user.lastName}</h2><p>{session.user.email}</p>
      <dl><dt>Employee ID</dt><dd>{session.user.employeeCode}</dd><dt>Access level</dt><dd>{session.user.role}</dd></dl>
      <Personal token={session.accessToken} revision={revision}/></section>{session.user.role==="ADMIN" && <div id="administration"><Admin token={session.accessToken}/></div>}<div id="workday"><Workday token={session.accessToken} onExpired={expire} onChange={()=>refresh(n=>n+1)}/></div>{message && <p role="alert">{message}</p>}</div></main>:<Navigate to="/login" replace/>}/>
    <Route path="*" element={<Navigate to="/" replace/>}/>
  </Routes>
}
