import { useEffect, useMemo, useState } from 'react'
import axios from 'axios'
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip } from 'recharts'

type Row=Record<string,string|number|null>
type Dashboard={active:number;inactive:number;total:number;present:number;absent:number;pending:number;on_leave:number;departments:Row[];trend:Row[];leaveStatuses:Row[];recentEmployees:Row[];recentLeaves:Row[]}
const sections=['Overview','Employees','Attendance','Leave review','Reports'] as const
type Section=typeof sections[number]
function Records({rows,actions,onSort}:{rows:Row[];onSort?:(field:string)=>void;actions?:(row:Row)=>React.ReactNode}){
  if(!rows.length)return <p>No matching records.</p>
  const columns=Object.keys(rows[0]).filter(k=>!['address','profileImageUrl','createdAt','updatedAt','phone'].includes(k))
  return <div className="scroll"><table><thead><tr>{columns.map(k=><th key={k}>{onSort?<button className="sort" onClick={()=>onSort(k)}>{k.replace(/_/g,' ')} ↕</button>:k.replace(/_/g,' ')}</th>)}{actions&&<th>Actions</th>}</tr></thead>
    <tbody>{rows.map((r,i)=><tr key={String(r.id??i)}>{columns.map(k=><td key={k}>{r[k]??'—'}</td>)}{actions&&<td>{actions(r)}</td>}</tr>)}</tbody></table></div>
}
function exportRows(rows:Row[]){
  if(!rows.length)return
  const cell=(v:unknown)=>{let s=String(v??'');if(/^[=+@\-\t\r]/.test(s))s="'"+s;return '"'+s.replace(/"/g,'""')+'"'}
  const keys=Object.keys(rows[0])
  const csv=[keys,...rows.map(r=>keys.map(k=>r[k]))].map(row=>row.map(cell).join(',')).join('\r\n')
  const url=URL.createObjectURL(new Blob([csv],{type:'text/csv;charset=utf-8'}))
  const a=document.createElement('a');a.href=url;a.download='nexhr-report.csv';a.click();setTimeout(()=>URL.revokeObjectURL(url),500)
}
export default function Admin({token}:{token:string}){
  const api=useMemo(()=>axios.create({baseURL:'/api',headers:{Authorization:'Bearer '+token}}),[token])
  const [section,setSection]=useState<Section>('Overview')
  const [data,setData]=useState<Dashboard|null>(null),[rows,setRows]=useState<Row[]>([])
  const [message,setMessage]=useState(''),[busy,setBusy]=useState(false),[revision,refresh]=useState(0)
  const [q,setQ]=useState(''),[department,setDepartment]=useState(''),[status,setStatus]=useState(''),[kind,setKind]=useState('employees')
  const [employee,setEmployee]=useState(''),[title,setTitle]=useState(''),[type,setType]=useState('')
  const [start,setStart]=useState(''),[end,setEnd]=useState(''),[page,setPage]=useState(0),[count,setCount]=useState(0)
  const [size,setSize]=useState(10),[sort,setSort]=useState('name,asc'),[editing,setEditing]=useState<Row|null>(null)
  useEffect(()=>{
    const c=new AbortController();setBusy(true);setMessage('')
    const timer=setTimeout(async()=>{
      try{
        const path=section==='Overview'?'/dashboard/admin':section==='Employees'?'/employees':section==='Leave review'?'/leaves':section==='Attendance'?'/attendance':'/reports/'+kind
        const res=await api.get(path,{signal:c.signal,params:{q,department,status,employee:employee||undefined,jobTitle:title,type,start:start||undefined,end:end||undefined,page,size,sort}})
        if(section==='Overview')setData(res.data)
        else if(section==='Reports'){const [field,direction]=sort.split(',');setRows((res.data as Row[]).sort((a,b)=>String(a[field]??'').localeCompare(String(b[field]??''),undefined,{numeric:true})*(direction==='desc'?-1:1)))}
        else {setRows(res.data.content);setCount(res.data.totalPages)}
      }catch{if(!c.signal.aborted)setMessage('Unable to load records. Check your session and filters.')}
      finally{if(!c.signal.aborted)setBusy(false)}
    },220)
    return ()=>{clearTimeout(timer);c.abort()}
  },[api,section,kind,q,department,status,start,end,page,size,sort,revision,employee,title,type])
  async function mutate(method:string,url:string,body?:unknown){
    try{await api.request({method,url,data:body});setEditing(null);refresh(n=>n+1)}
    catch{setMessage('Change could not be saved. Check the values and permissions.')}
  }
  const reset=()=>{setEmployee('');setTitle('');setType('');setQ('');setDepartment('');setStatus('');setStart('');setEnd('');setPage(0);setEditing(null);setSort('id,desc')}
  return <section className="workflow admin"><nav aria-label="Administration">{sections.map(s=><button key={s} aria-pressed={s===section} onClick={()=>{reset();setSection(s)}}>{s}</button>)}</nav>
    <h2>{section}</h2>{message&&<p role="alert">{message}</p>}
    {section==='Overview'&&data&&<><div className="actions">{[['Add employee','Employees'],['View employees','Employees'],['Manage attendance','Attendance'],['Review leave','Leave review'],['Generate report','Reports']].map(([label,target])=><button key={label} onClick={()=>{reset();setSection(target as Section);if(label==='Add employee')setEditing({})}}>{label}</button>)}</div><div className="metrics">{Object.entries({Employees:data.total,Active:data.active,Inactive:data.inactive,'Present today':data.present,'Absent today':data.absent,'On leave':data.on_leave,Pending:data.pending,'Attendance %':data.active?Math.round(data.present*100/data.active):0}).map(([k,v])=><article key={k}><small>{k}</small><strong>{v}</strong></article>)}</div>
      {[['Department distribution',data.departments,'name','total'],['Attendance trend',data.trend,'date','present'],['Leave status',data.leaveStatuses,'name','total'],['Employment status',[{name:'Active',total:data.active},{name:'Inactive',total:data.inactive}],'name','total']].map(([title,series,x,y])=><section key={String(title)}><h3>{String(title)}</h3>
        {(series as Row[]).length?<ResponsiveContainer width="100%" height={180}><BarChart data={series as Row[]}><XAxis dataKey={String(x)}/><YAxis allowDecimals={false}/><Tooltip/><Bar dataKey={String(y)} fill="#685ec5" radius={[5,5,0,0]}/></BarChart></ResponsiveContainer>:<p>No records yet.</p>}</section>)}
      <h3>Recent employees</h3><Records rows={data.recentEmployees}/><h3>Recent leave</h3><Records rows={data.recentLeaves}/></>}
    {section==='Employees'&&<><label>Job title<input value={title} onChange={e=>{setTitle(e.target.value);setPage(0)}}/></label><div className="actions"><button onClick={()=>setEditing({})}>Add employee</button><label>Search<input value={q} onChange={e=>{setQ(e.target.value);setPage(0)}}/></label>
      <label>Sort<select value={sort} onChange={e=>setSort(e.target.value)}><option value="name,asc">Name A–Z</option><option value="name,desc">Name Z–A</option><option value="department,asc">Department</option></select></label></div>
      {editing&&<form key={String(editing.id??'new')} onSubmit={e=>{e.preventDefault();const values=Object.fromEntries(new FormData(e.currentTarget));mutate(editing.id?'put':'post','/employees'+(editing.id?'/'+editing.id:''),values)}}>
        {['firstName','lastName','email','department','jobTitle','joiningDate','phone','address','profileImageUrl',...(!editing.id?['password']:[])].map(k=><label key={k}>{k.replace(/([A-Z])/g,' $1')}<input name={k} required={!['phone','address','profileImageUrl'].includes(k)} type={k==='joiningDate'?'date':k==='password'?'password':k==='email'?'email':'text'} defaultValue={editing[k]??''}/></label>)}
        <label>Role<select name="role" defaultValue={editing.role??'EMPLOYEE'}><option>EMPLOYEE</option><option>ADMIN</option></select></label>
        <label>Status<select name="employmentStatus" defaultValue={editing.employmentStatus??'ACTIVE'}>{['ACTIVE','INACTIVE','TERMINATED'].map(s=><option key={s}>{s}</option>)}</select></label>
        <button>Save employee</button><button type="button" onClick={()=>setEditing(null)}>Cancel</button></form>}</>}
    {section==='Reports'&&<div className="actions"><label>Report<select aria-label="Report" value={kind} onChange={e=>{setKind(e.target.value);if(e.target.value==='attendance'){const today=new Intl.DateTimeFormat('en-CA',{timeZone:'Asia/Kolkata',year:'numeric',month:'2-digit',day:'2-digit'}).format(new Date());setStart(today);setEnd(today)}else{setStart('');setEnd('')}}}>{Object.entries({employees:'Employee directory',departments:'Department totals',attendance:'Daily attendance',monthly:'Monthly attendance','employee-summary':'Employee attendance summary',leaves:'Leave requests and decisions'}).map(([k,label])=><option value={k} key={k}>{label}</option>)}</select></label>
      <label>From<input type="date" value={start} onChange={e=>setStart(e.target.value)}/></label><label>Through<input type="date" value={end} onChange={e=>setEnd(e.target.value)}/></label>
      <button disabled={!rows.length||busy} onClick={()=>exportRows(rows)}>Export CSV</button><button onClick={()=>window.print()}>Print</button></div>}
    {(section==='Leave review'||section==='Attendance'||section==='Reports')&&<div className="actions"><label>Employee record ID<input type="number" min="1" value={employee} onChange={e=>{setEmployee(e.target.value);setPage(0)}}/></label>
    {section!=='Reports'&&<><label>From<input type="date" value={start} onChange={e=>{setStart(e.target.value);setPage(0)}}/></label><label>Through<input type="date" value={end} onChange={e=>{setEnd(e.target.value);setPage(0)}}/></label></>}
    {section==='Leave review'&&<label>Leave type<select value={type} onChange={e=>{setType(e.target.value);setPage(0)}}>{['','CASUAL','SICK','EARNED','UNPAID'].map(t=><option key={t} value={t}>{t||'All types'}</option>)}</select></label>}</div>}
    {section!=='Overview'&&<div className="actions">{section!=='Leave review'&&<label>Department<input value={department} onChange={e=>{setDepartment(e.target.value);setPage(0)}}/></label>}
      <label>Status<input value={status} onChange={e=>{setStatus(e.target.value);setPage(0)}}/></label><button onClick={reset}>Clear filters</button></div>}
    {section==='Reports'&&!busy&&rows.length>0&&<ReportSummary rows={rows} kind={kind}/>}
    {busy?<p role="status">Loading…</p>:section!=='Overview'&&!message&&<Records rows={rows} onSort={field=>{
      const mapped=section==='Employees'?({lastName:'name',firstName:'firstName'}[field]??field):section==='Attendance'&&field==='date'?'attendanceDate':section==='Leave review'?({type:'leaveType',days:'numberOfDays',appliedAt:'applicationDate',remarks:'adminRemarks'}[field]??field):field
      setSort(mapped+(sort===mapped+',asc'?',desc':',asc'))
    }} actions={section==='Employees'?r=><><button onClick={()=>setEditing(r)}>Edit</button><button onClick={async()=>{try{const {data}=await api.post('/employees/'+r.id+'/recovery');prompt('Share this one-time code privately with the employee.',data.code)}catch{setMessage('Could not issue a recovery code.')}}}>Issue recovery code</button><button onClick={()=>{if(confirm('Deactivate this employee?'))mutate('delete','/employees/'+r.id)}}>Deactivate</button></>:section==='Leave review'?r=>r.status==='PENDING'&&['approve','reject'].map(op=><button key={op} onClick={()=>{const remarks=prompt('Review remarks');if(remarks!==null)mutate('put','/leaves/'+r.id+'/'+op,{remarks})}}>{op}</button>):undefined}/>}
    {(section==='Employees'||section==='Leave review'||section==='Attendance')&&<div className="actions"><label>Rows<select value={size} onChange={e=>{setSize(Number(e.target.value));setPage(0)}}>{[10,25,50].map(n=><option key={n}>{n}</option>)}</select></label>
      <button disabled={page===0} onClick={()=>setPage(n=>n-1)}>Previous</button><button disabled={page+1>=count} onClick={()=>setPage(n=>n+1)}>Next</button></div>}
  </section>
}

function ReportSummary({rows,kind}:{rows:Row[];kind:string}){
  const totals=new Map<string,number>()
  rows.forEach(r=>{
    const group=String(r.category??r.department??r.status??'Unassigned')
    const amount=Number(r.hours??r.employees??1)
    totals.set(group,(totals.get(group)??0)+amount)
  })
  const values=Array.from(totals,([name,total])=>({name,total})).sort((a,b)=>b.total-a.total)
  const measure=['monthly','employee-summary'].includes(kind)?'Working hours':kind==='departments'?'Employees':'Records'
  return <section><div className="metrics"><article><small>{measure}</small><strong>{Number(values.reduce((s,r)=>s+r.total,0).toFixed(2))}</strong></article><article><small>Groups</small><strong>{values.length}</strong></article></div>
    <ResponsiveContainer width="100%" height={160}><BarChart data={values.slice(0,12)}><XAxis dataKey="name"/><YAxis/><Tooltip/><Bar dataKey="total" name={measure} fill="#5772b5"/></BarChart></ResponsiveContainer></section>
}
