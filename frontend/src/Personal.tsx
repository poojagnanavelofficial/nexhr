import { useEffect,useState } from 'react'
import axios from 'axios'
import { Link } from 'react-router-dom'

export function Recovery(){
  const [msg,setMsg]=useState('')
  return <main className="profile workflow"><h1>Reset your password</h1><p>Ask your workspace administrator for a recovery code. It expires after 15 minutes.</p>
    <form onSubmit={async e=>{e.preventDefault();const f=e.currentTarget;try{await axios.post('/api/auth/reset',Object.fromEntries(new FormData(f)));f.reset();setMsg('Password updated. You can now sign in.')}catch{setMsg('Check your recovery code and password.')}}}>
    <label>Recovery code<input name="code" required autoComplete="off"/></label><label>New password<input name="password" required type="password" minLength={12} maxLength={72} autoComplete="new-password"/></label><button>Reset password</button></form>
    <p role="status">{msg}</p><Link to="/login">Back to sign in</Link></main>
}
type Contact={phone:string|null;address:string|null;profileImageUrl:string|null;department:string|null;jobTitle:string}
export function Personal({token,revision}:{token:string;revision:number}){
  const [summary,setSummary]=useState<{pending:number;approved_days:number;month_hours:number}|null>(null)
  const [profile,setProfile]=useState<Contact|null>(null),[msg,setMsg]=useState(''),[editing,edit]=useState(false)
  useEffect(()=>{const c=new AbortController();axios.get('/api/dashboard/employee',{headers:{Authorization:'Bearer '+token},signal:c.signal}).then(r=>{setProfile(r.data.profile);setSummary(r.data.summary)}).catch(()=>{if(!c.signal.aborted)setMsg('Could not load profile.')});return ()=>c.abort()},[token,revision])
  return <section className="workflow">{summary&&<div className="metrics">{Object.entries({'Hours this month':summary.month_hours,'Pending requests':summary.pending,'Approved leave days':summary.approved_days}).map(([k,v])=><article key={k}><small>{k}</small><strong>{v}</strong></article>)}</div>}{profile&&<><p>{profile.jobTitle}{profile.department?' · '+profile.department:''}</p><button onClick={()=>edit(!editing)}>{editing?'Close settings':'Profile settings'}</button>
    {editing&&<form onSubmit={async e=>{e.preventDefault();try{const r=await axios.put('/api/profile',Object.fromEntries(new FormData(e.currentTarget)),{headers:{Authorization:'Bearer '+token}});setProfile(r.data);setMsg('Contact details saved.');edit(false)}catch{setMsg('Unable to save contact details.')}}}>
    {(['phone','address','profileImageUrl'] as const).map(k=><label key={k}>{k==='profileImageUrl'?'Profile image URL':k}<input name={k} defaultValue={profile[k]??''}/></label>)}<button>Save details</button></form>}</>}<p role="status">{msg}</p></section>
}
