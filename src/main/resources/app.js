'use strict';
const $=id=>document.getElementById(id);
let catalog,state,screen='form',selected,all=false,paused=false,busy=false,focusId,zoom=1,showZones=true,showRoutes=true;
const esc=v=>String(v??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const button=(text,act,id='',cls='')=>`<button type="button" class="${cls}" data-act="${act}" data-id="${id}">${text}</button>`;
const card=html=>`<section class="card">${html}</section>`;
const pill=s=>`<span class="pill ${['REJECTED','OPEN'].includes(s)?'bad':['APPROVED','RESOLVED'].includes(s)?'good':'info'}">${esc(s)}</span>`;
const date=s=>s?.replace('T',' ').slice(0,19)||'—';
let noticeTimer;
function note(s,error=false){$('notice').hidden=false;$('notice').textContent=s;$('notice').className=error?'error':'';clearTimeout(noticeTimer);noticeTimer=setTimeout(()=>$('notice').hidden=true,6500)}
async function api(action,values={}){
 const r=await fetch('/api',{method:'POST',body:new URLSearchParams({action,...values})});
 const data=await r.json();if(!r.ok)throw Error(data.error);return data;
}
function shell(page,title){
 screen=page;
 let supervisor=page==='map';
 $('role').value=supervisor?'supervisor':'operator';
 $('links').innerHTML=supervisor?button('◎　Live Map','map','','active'):button('☷　My Flight Plans','list','',page!=='form'?'active':'')+button('＋　Submit Flight Plan','form','',page==='form'?'active':'');
 $('title').textContent=title;$('crumb').textContent='New Cairo UAA　›　'+title;
 $('who').innerHTML=supervisor?`<b>Eng. Tarek Mansour</b><br><small>UTM Supervisor · ${state.open.length} active alerts</small>`:'<b>Nadia El-Sayed</b><br><small>Chief Remote Pilot · Delta Aero</small>';
}
function draw(paths,flights=[],live=false){
 const center=live&&flights.find(p=>p.id===focusId)?.report;
 const scale=live?zoom:1;
 const xy=p=>[350+(p.lon-(center?.lon||31.46))*5100*scale,194-(p.lat-(center?.lat||30.034))*5900*scale];
 const pts=path=>path.map(xy).join(' ');
 const lines=['M-5 248L250 211L472 215L740 170','M20 95L500 70L720 54','M65 0L106 425','M569 0L619 410','M45 326L700 292','M255 0L242 394','M300 365L395 127L668 152'];
 return `<svg class="map" viewBox="0 0 700 395" role="img" aria-label="New Cairo corridor schematic">
 <defs><pattern id="grid" width="54" height="54" patternUnits="userSpaceOnUse"><path d="M54 0H0V54" fill="none" stroke="#d7e1e8" stroke-dasharray="3 3"/></pattern></defs>
 <rect width="700" height="395" fill="url(#grid)"/>
 <g transform="translate(${xy({lon:31.46,lat:30.034})[0]} ${xy({lon:31.46,lat:30.034})[1]}) scale(${scale}) translate(-350 -194)">
 ${lines.map(d=>`<path d="${d}" fill="none" stroke="#d6e0e8" stroke-width="8"/><path d="${d}" fill="none" stroke="white" stroke-width="5"/>`).join('')}
 <rect x="405" y="85" width="107" height="29" rx="5" fill="#d7ecdf"/><text x="420" y="104">Al Rehab City</text><text x="275" y="194">90th Street North</text><text x="61" y="240">Festival City</text><text x="499" y="228">AUC Campus</text><text x="308" y="351">Fifth Settlement</text></g>
 ${(!live||showZones)?catalog.zones.map(z=>`<polygon points="${pts(z)}" stroke="#d85156" fill="#ef6a7038"/>`).join(''):''}
 ${(!live||showRoutes)?paths.map(path=>`<polyline points="${pts(path)}" fill="none" stroke="#008a91" stroke-width="3" stroke-dasharray="6 5"/>`+path.map(p=>`<circle cx="${xy(p)[0]}" cy="${xy(p)[1]}" r="4" fill="#007d86"/>`).join('')).join(''):''}
 ${flights.filter(p=>p.report).map((p,i)=>{
  let a=state.open.find(x=>x.plan===p.id),color=a?(a.type==='SIGNAL_LOST'?'#677a8f':'#da3437'):'#149855';
  return `<g class="marker" data-act="locate" data-id="${p.id}" transform="translate(${xy(p.report).join(' ')})"><circle r="${p.id===focusId?17:12}" fill="${color}" stroke="white" stroke-width="3"/><path d="M-5 -5L7 0L-5 5L-2 0Z" fill="white"/><text class="tag" x="15" y="${i%2?17:-8}">${esc(p.callsign)}</text></g>`;
 }).join('')}<rect x="12" y="12" width="248" height="30" rx="5" fill="white"/><text x="22" y="32">●　New Cairo Airspace Sector (HECA-E)</text></svg>`;
}
function form(p={}){
 shell('form',p.id?'Revise Flight Plan':'Submit Flight Plan');
 const options=items=>items.map(x=>`<option value="${esc(x.id)}">${esc(x.label)}</option>`).join('');
 const select=(label,n,items,cls='')=>`<label class="${cls}">${label} *<select name="${n}" required>${options(items)}</select></label>`;
 const field=(label,n,v,attrs='')=>`<label>${label} *<input name="${n}" required value="${esc(v)}" ${attrs}></label>`;
 const fixed=(label,id)=>`<label>${label}<input readonly id="${id}"></label>`;
 const future=minutes=>new Date(Date.parse(state.now+'Z')+minutes*60000).toISOString().slice(0,16);
 const choices=a=>a.map(s=>({id:s,label:s}));
 $('screen').innerHTML=`<div class="layout"><form id="plan">${p.id?`<div class="bad">Revising FP-${p.id} · ${p.reasons.map(esc).join(' ')}</div>`:''}
 ${card(`<h2>1. Operator &amp; Aircraft Identification</h2><small>Fields marked * are required.</small><hr><div class="fields">
 ${field('Flight Callsign','callsign','DAL-125','pattern="[A-Za-z]{3}-[0-9]{3}" title="Example DAL-125"')}
 <label>Operator Organization<input readonly value="Delta Aero Logistics"></label>
 ${select('Remote Pilot-in-Command','pilotLicense',catalog.pilots)}${fixed('ECAA Pilot License ID','license')}
 ${select('Aircraft Model','registrationNumber',catalog.drones)}${fixed('UAS Registration ID','registration')}</div>`)}
 ${card(`<h2>2. Airspace Corridor &amp; Flight Profile</h2><small>Use Cairo local time. Maximum urban altitude is 120 m AGL.</small><hr><div class="fields">
 ${select('Authorized Corridor','corridorId',catalog.corridors.map(c=>({...c,label:c.id+' — '+c.label})),'wide')}
 ${select('Mission Category','missionCategory',choices(['Medical Supply Delivery','Parcel Delivery','Aerial Cinema Shoot','Grid Inspection']))}
 ${select('Priority class','priorityClass',choices(['COMMERCIAL','EMERGENCY','LEISURE']))}
 ${select('Operation Mode','operationMode',choices(['BVLOS','VLOS']),'wide')}
 ${field('Max Altitude (m AGL)','maxAltitude',85,'type="number" step="any"')}
 ${field('Payload Weight (kg)','payloadWeight',3.2,'type="number" step="any"')}
 ${field('Window start','windowStart',future(30),'type="datetime-local"')}
 ${field('Window end','windowEnd',future(75),'type="datetime-local"')}</div>`)}
 <div class="buttons">${button('Cancel','list')}<button class="primary">${p.id?'Resubmit plan':'Submit flight plan'}</button></div></form>
 <aside>${card('<h2>Corridor Preview</h2><div id="preview"></div>')}${card('<h2>Pre-Submission Airspace Rules</h2><ul><li>Choose an aircraft with Remote ID and current maintenance.</li><li>Keep 20% battery reserve.</li><li>Plan between 15 and 120 m AGL.</li><li>Red areas are restricted. The final route is calculated at submission.</li></ul>')}</aside></div>`;
 const f=$('plan');
 for(let n of f.elements)if(n.name&&p[n.name]!=null)n.value=p[n.name];
 f.onchange=()=>{let c=catalog.corridors.find(c=>c.id===f.elements.corridorId.value);
 $('preview').innerHTML=`<small>${esc(c.label)}</small>${draw([c.path])}<small>Direct path · before checks</small>`;
 $('license').value=f.elements.pilotLicense.value;$('registration').value=f.elements.registrationNumber.value};
 f.onchange();f.onsubmit=e=>{e.preventDefault();run('submit',0,Object.fromEntries(new FormData(f)))};
}
function plans(){
 shell('list','My Flight Plans');
 $('screen').innerHTML=card(`<div class="row"><h2>Flight plans (${state.plans.length})</h2>${button('＋ Submit flight plan','form','','primary')}</div>
 ${state.plans.length?`<table><thead><tr><th>Plan</th><th>Callsign</th><th>Departure window</th><th>Priority</th><th>Status</th><th></th></tr></thead><tbody>${state.plans.map(p=>`<tr><td>FP-${p.id}</td><td>${esc(p.callsign)}</td><td>${date(p.windowStart)}</td><td>${p.priorityClass}</td><td>${pill(p.status)}</td><td>${button('View details','details',p.id)}</td></tr>`).join('')}</tbody></table>`:'<p>No submitted plans yet.</p>'}`);
}
function details(p){
 shell('details','Flight Plan FP-'+p.id);
 const route=p.routes.at(-1),path=route?.points||catalog.corridors.find(c=>c.id===p.corridorId).path;
 const info=[['Pilot license',p.pilotLicense],['Aircraft registration',p.registrationNumber],['Priority',p.priorityClass],['Corridor',p.corridorId],['Payload',p.payloadWeight+' kg'],['Ceiling',p.maxAltitude+' m AGL'],['Window start',date(p.windowStart)],['Window end',date(p.windowEnd)]];
 $('screen').innerHTML=`<div class="row">${button('← My Flight Plans','list')}${pill(p.status)}</div><br><div class="layout"><div>
 ${card(`<h2>${esc(p.callsign)} — ${esc(p.missionCategory)}</h2><small>${esc(p.operationMode)} · Delta Aero Logistics</small><hr><dl class="fields">${info.map(([k,v])=>`<div><dt>${k}</dt><dd>${esc(v)}</dd></div>`).join('')}</dl>`)}
 ${card(`<h2>Planned Corridor Geometry</h2>${draw([path])}${p.routes.map(v=>`<details ${v===route?'open':''}><summary>V${v.version} · ${esc(v.reason)}</summary>${v.points.map(w=>`<p>${date(w.at)} · ${w.lat.toFixed(5)}, ${w.lon.toFixed(5)} · ${w.alt} m</p>`).join('')}</details>`).join('')}`)}</div>
 <aside>${card(`<h2>Clearance Decision</h2><small>New Cairo Urban Air Authority</small>
 ${p.status==='REJECTED'?`<div class="bad"><b>Flight plan rejected</b><ul>${p.reasons.map(r=>`<li>${esc(r)}</li>`).join('')}</ul></div>${button('Revise plan','revise',p.id,'primary')}`:`<div class="good">Flight ${p.status.toLowerCase()}</div>${p.review?'<p>Emergency review · '+esc(p.review)+'</p>':''}${p.status==='APPROVED'?button('Launch in simulator','NORMAL',p.id,'primary'):button('Live map','map')}`}`)}</aside></div>`;
}
function map(){
 shell('map','Live Map');
 const flights=state.plans.filter(p=>p.status==='FLYING');
 const alerts=all?state.alerts:state.open;
 const a=alerts.find(x=>x.id===selected)||alerts[0];selected=a?.id;
 const stat=(name,n,color)=>`<div class="card">${name}<b style="color:${color}">${n}</b></div>`;
 const active=state.open;
 const fmt=x=>x.type==='DEVIATION'?`Off-route deviation · ${x.distance} m`:'Telemetry silent · ≥10 s';
 let detail='';
 if(a){
 const p=state.plans.find(p=>p.id===a.plan);
 detail=`<hr><div class="row"><b>ALT-${a.id} · ${esc(a.callsign)}</b>${pill(a.status)}</div>
 <div class="${a.status==='RESOLVED'?'good':'bad'}">${fmt(a)}</div>
 <p>Raised ${date(a.raised)}<br>Last report ${date(p.report?.at)}<br>Altitude ${p.report?.alt??'—'} m<br>Keep-away warnings ${a.warnings.map(id=>'FP-'+id).join(', ')||'—'}</p>
 ${a.handler?`<p>${esc(a.handler)} · ${date(a.ack)}</p>`:''}${a.resolved?`Resolved ${date(a.resolved)}`:''}
 <div class="controls">${a.status==='OPEN'?button('Acknowledge','ack',a.id,'primary'):a.status==='ACKNOWLEDGED'?button('Mark resolved','resolve',a.id)+button('Order landing','land',a.id,'danger'):''}${a.status!=='RESOLVED'?button('Locate on map','locate',a.plan):''}</div>`;
 }
 $('screen').innerHTML=`<div class="layout"><div><div class="stats">${stat('On route',flights.length-active.length,'green')}${stat('Off route',active.filter(x=>x.type==='DEVIATION').length,'#cb3335')}${stat('Silent',active.filter(x=>x.type==='SIGNAL_LOST').length,'#62758a')}</div>
 ${card(`<div class="row"><h2>New Cairo Real-Time Traffic Picture</h2>${button(paused?'Resume feed':'Pause feed','pause')}</div>
 <small>${date(state.now)} Cairo · Schematic · Display refreshes every 2 s</small>
 <div class="controls">${button('Zones','zones','',showZones?'dark':'')}${button('Corridors','routes','',showRoutes?'dark':'')}${button('−','out')}${button('Fit','fit')}${button('+','in')}</div>
 ${draw(flights.map(p=>p.routes.at(-1)?.points||[]),flights,true)}
 <div class="legend">🟢 On route　🔴 Off route　⚪ Signal lost　▧ Restricted area　┄ Approved route</div>`)}
 ${card(`<h2>Telemetry simulator</h2><small>Use simulated reports to try the alert workflow. Signal loss takes 10 seconds.</small>
 ${flights.map(p=>`<div class="feed"><b>${esc(p.callsign)} · FP-${p.id}</b>　<small>${date(p.report?.at)}</small><div class="controls">${button('On route','NORMAL',p.id)}${button('Off route','OFF',p.id)}${button('Stop signal','SILENT',p.id)}</div></div>`).join('')||'<p>Launch a cleared plan to see telemetry.</p>'}
 ${state.plans.filter(p=>p.status==='APPROVED').map(p=>button('Launch '+esc(p.callsign)+' #'+p.id,'NORMAL',p.id)).join(' ')} ${button('New plan','form')}`)}</div>
 <aside>${card(`<h2>Alerts · ${active.length} active</h2><div class="controls">${button('Open','open','',all?'':'dark')}${button('All alerts','all','',all?'dark':'')}</div><div class="alertbox">${alerts.map(x=>button(esc(x.callsign)+'<br><small>'+fmt(x)+'</small>','select',x.id,'choice '+(x===a?'chosen':''))).join('')||'<p>No active alerts.</p>'}</div>${detail}`)}</aside></div>`;
}
async function run(act,id,values={}){
 if(busy)return;busy=true;
 try{
 if(act==='submit'){let p=await api('submit',values);state=await api('state');details(p)}
 else if(act==='revise')form(await api('revise',{id}));
 else if(act==='form')form();
 else if(act==='list'){state=await api('state');plans()}
 else if(act==='details')details(state.plans.find(p=>p.id===id));
 else if(act==='land'){
   $('question').textContent='This will close the simulated flight, resolve alert ALT-'+id+' and create an incident.';
   $('confirm').onclose=()=>{if($('confirm').returnValue==='land')run('confirm',id);$('confirm').returnValue=''};
   $('confirm').showModal();return;
 }else{
   switch(act){
    case 'confirm':{let x=await api('land',{id});note('Landing ordered. Incident #'+x.incidentId+' recorded.');break}
    case 'ack':await api('ack',{id});note('Alert acknowledged.');break;
    case 'resolve':await api('resolve',{id});note('Alert resolved.');break;
    case 'select':selected=(await api('select',{id})).id;break;
    case 'NORMAL':case 'OFF':case 'SILENT':await api('feed',{id,mode:act});all=false;paused=false;note(act==='SILENT'?'Signal stopped. Alert after 10 seconds.':'Simulator updated.');break;
    case 'open':case 'all':all=act==='all';break;
    case 'pause':paused=!paused;break;
    case 'locate':focusId=id;zoom=2;selected=state.open.find(a=>a.plan===id)?.id;break;
    case 'fit':focusId=null;zoom=1;break;
    case 'in':zoom=Math.min(5,zoom*1.25);break;
    case 'out':zoom=Math.max(.5,zoom/1.25);break;
    case 'zones':showZones=!showZones;break;
    case 'routes':showRoutes=!showRoutes;break;
   }
   if(!paused||act==='map')state=await api('state');
   map();
 }
 if(['form','submit','details','revise','list','map','NORMAL','ack','confirm','resolve','OFF','SILENT'].includes(act))window.scrollTo(0,0);
 }catch(e){note(e.message,true);window.scrollTo(0,0)}finally{busy=false}
}
document.addEventListener('click',e=>{let t=e.target.closest('[data-act]');if(t)run(t.dataset.act,Number(t.dataset.id))});
$('role').onchange=e=>run(e.target.value==='operator'?'list':'map');
async function boot(){
 catalog=await api('catalog');state=await api('state');form();
 setInterval(async()=>{
 if(busy||paused||$('confirm').open||document.hidden)return;
 const page=screen;
 try{
 let next=await api('state');
 if(busy||paused||page!==screen)return;
 if(next.open.length>state.open.length&&page!=='map')note('New safety alert for '+next.open[0].callsign+'. Open the supervisor map.');
 state=next;
 if(screen==='map'&&!$('screen').contains(document.activeElement)){
    let scroll=document.querySelector('.alertbox')?.scrollTop;map();document.querySelector('.alertbox').scrollTop=scroll||0;
 }
 }catch(e){note(e.message,true)}
 },2000)
}
boot().catch(e=>note(e.message,true));

