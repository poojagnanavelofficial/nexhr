import { useCallback, useEffect, useState } from 'react'
import axios from 'axios'

type Shift={id:number;date:string;checkIn:string;checkOut:string|null;status:string;workingHours:number|null}
type Leave={id:number;type:string;startDate:string;endDate:string;status:string;remarks:string|null}
type Page<T>={content:T[];totalPages:number}
const empty = {content:[],totalPages:0}
const time=(value:string)=>new Date(value).toLocaleTimeString([],{hour:'2-digit',minute:'2-digit'})
export default function Workday({token,onExpired,onChange}:{token:string;onExpired:()=>void;onChange:()=>void}){
  const [section,setSection]=useState<'Attendance'|'Leave'>('Attendance')
  const [page,setPage]=useState(0)
  const [shifts,setShifts]=useState<Page<Shift>>(empty)
  const [leaves,setLeaves]=useState<Page<Leave>>(empty)
  const [todayShift,setTodayShift]=useState<Shift|null>(null)
  const [message,setMessage]=useState('')
  const [busy,setBusy]=useState(false)
  const [revision,setRevision]=useState(0)
  const headers={Authorization:'Bearer '+token}
  const expired=useCallback(onExpired,[onExpired])
  useEffect(()=>{
    const controller=new AbortController()
    setBusy(true);setMessage('')
    const path=section==='Attendance'?'attendance':'leaves'
    axios.get('/api/'+path+'/my',{headers:{Authorization:'Bearer '+token},params:{page,size:10,sort:'id,desc'},signal:controller.signal})
      .then(({data})=>section==='Attendance'?setShifts(data):setLeaves(data))
      .catch(error=>{if(controller.signal.aborted)return;if(error.response?.status===401)expired();else setMessage('History could not be loaded.')})
      .finally(()=>{if(!controller.signal.aborted)setBusy(false)})
    return ()=>controller.abort()
  },[section,page,token,revision,expired])
  useEffect(()=>{
    const c=new AbortController()
    const today=new Intl.DateTimeFormat('en-CA',{timeZone:'Asia/Kolkata',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date())
    axios.get<Page<Shift>>('/api/attendance/my',{headers:{Authorization:'Bearer '+token},params:{size:1,sort:'id,desc'},signal:c.signal})
      .then(r=>setTodayShift(r.data.content[0]?.date===today?r.data.content[0]:null))
      .catch(()=>{if(!c.signal.aborted)setMessage("Could not load today's attendance.")})
    return ()=>c.abort()
  },[token,revision])
  async function action(path:string,body:unknown={},method='post'){
    setBusy(true);setMessage('')
    try{await axios.request({url:'/api/'+path,method,data:body,headers});setRevision(n=>n+1);onChange();return true}
    catch(error){const status=axios.isAxiosError(error)?error.response?.status:0
      if(status===401)expired()
      setMessage(status===409?'This action conflicts with an existing record.':status===400?'Check the dates and required fields.':'The request could not be completed.');return false
    }finally{setBusy(false)}
  }
  const count=section==='Attendance'?shifts.totalPages:leaves.totalPages
  return <section className="workflow">
    <nav aria-label="Employee tools">{(['Attendance','Leave'] as const).map(s=><button key={s} aria-pressed={section===s} onClick={()=>{setSection(s);setPage(0)}}>{s}</button>)}</nav>
    <h2>{section==='Attendance'?'Attendance history':'Leave requests'}</h2>
    {message && <p role="alert">{message}</p>}
    {section==='Attendance'?<>
      <div className="metrics"><article><small>Today's attendance</small><strong>{todayShift?todayShift.status.replace('_',' '):'No check-in'}</strong></article><article><small>Check-in</small><strong>{todayShift?time(todayShift.checkIn):'—'}</strong></article><article><small>Check-out</small><strong>{todayShift?.checkOut?time(todayShift.checkOut):'—'}</strong></article></div>
      <div className="actions"><button disabled={busy||!!todayShift} onClick={()=>action('attendance/check-in')}>Check in</button>
      <button disabled={busy||!todayShift||!!todayShift.checkOut} onClick={()=>action('attendance/check-out')}>Check out</button></div>
      <table><thead><tr>{['Date','In','Out','Hours','Status'].map(h=><th key={h}>{h}</th>)}</tr></thead><tbody>
      {shifts.content.map(s=><tr key={s.id}><td>{s.date}</td><td>{time(s.checkIn)}</td><td>{s.checkOut?time(s.checkOut):'—'}</td><td>{s.workingHours??'—'}</td><td>{s.status}</td></tr>)}</tbody></table>
    </>:<>
      <form onSubmit={async e=>{e.preventDefault();const form=e.currentTarget;const data=Object.fromEntries(new FormData(form));if(await action('leaves',data))form.reset()}}>
        <label>Leave type<select name="type">{['CASUAL','SICK','EARNED','UNPAID'].map(t=><option key={t}>{t}</option>)}</select></label>
        <label>From<input required type="date" name="startDate"/></label><label>Through<input required type="date" name="endDate"/></label>
        <label>Reason<input required maxLength={2000} name="reason"/></label><button disabled={busy}>Apply for leave</button>
      </form>
      <table><thead><tr>{['Type','From','Through','Status','Remarks','Action'].map(h=><th key={h}>{h}</th>)}</tr></thead><tbody>
      {leaves.content.map(l=><tr key={l.id}><td>{l.type}</td><td>{l.startDate}</td><td>{l.endDate}</td><td>{l.status}</td><td>{l.remarks??'—'}</td><td>{l.status==='PENDING'&&<button disabled={busy} onClick={()=>{if(window.confirm('Cancel this leave request?'))action('leaves/'+l.id+'/cancel',{},'put')}}>Cancel</button>}</td></tr>)}</tbody></table>
    </>}
    {busy?<p role="status">Loading…</p>:!count&&!message&&<p>No records yet.</p>}
    {count>1&&<div className="actions"><button disabled={busy||page===0} onClick={()=>setPage(n=>n-1)}>Previous</button><span>{page+1} / {count}</span><button disabled={busy||page+1>=count} onClick={()=>setPage(n=>n+1)}>Next</button></div>}
  </section>
}
