const $ = s => document.querySelector(s)
const main=$('main'), modal=$('dialog'), demo=document.documentElement.dataset.demo==='true'
const names=['Resumen','Facturas','Clientes','Productos'], keys=['','invoices','customers','products']
const paths=[
'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
'M5 3h10l4 4v14H5z M9 10h6M9 14h6M9 18h3',
'M16 21v-2a6 5 0 0 0-13 0v2M13 7a4 4 0 1 1-8 0 4 4 0 1 1 8 0M17 4q6 4 0 7m1 4q4 1 3 6',
'M12 2 2 7v10l10 5 10-5V7z M2 7l10 5 10-5M12 12v10M7 5l10 5',
'M12 5v14M5 12h14','M3 19V5M3 19h18M6 14l5-5 4 3 6-7',
'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M8 12l3 3 5-6',
'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M12 7v5l3 2']
const icon=i=>`<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="${paths[i]}"/></svg>`
const esc=v=>String(v??'').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const euro=n=>n.toLocaleString('es-ES',{style:'currency',currency:'EUR',useGrouping:'always'})
const iso=d=>[d.getFullYear(),... [d.getMonth()+1,d.getDate()].map(n=>String(n).padStart(2,'0'))].join('-')
const today=()=>iso(new Date()), date=s=>s?.split('-').reverse().join('/')||'—'
const sum=a=>a.reduce((n,x)=>n+Math.round(x.total*100),0)/100
const labels={PAID:'Pagada',PENDING:'Pendiente',OVERDUE:'Vencida',CANCELLED:'Anulada',DRAFT:'Borrador'}
const state=x=>x.status==='PENDING'&&x.dueDate&&x.dueDate<today()?'OVERDUE':x.status
const openBill=x=>['PENDING','OVERDUE'].includes(state(x))
const key='businesshub-demo-v1'
let data,page=0,months=6,user,timeout
function createDemo(){
 const customers=['Estudio Nube','Lima Interiorismo','Grupo Atlas','Clara Vega','Taller Norte','Casa Oliva','Dalia Studio','Marta Ruiz'].map((name,i)=>({id:i+1,name,documentNumber:'DEMO-0'+i,email:'hola'+i+'@example.com',city:['Sevilla','Madrid','Cádiz'][i%3]}))
 const products=['Mesa de roble','Silla de oficina','Lámpara de mesa','Estantería','Mesa auxiliar','Sillón modular'].map((name,i)=>({id:i+1,name,code:'PR-10'+i,price:[350,145,65,215,120,420][i],stock:[18,42,3,14,20,7][i],minStock:5}))
 const invoices=[],now=new Date()
 ;[4,6,5,8,7,9,7,10,8,12,10,14].forEach((count,m)=>{
  for(let i=0;i<count;i++){
   const id=invoices.length+1,p=products[(i+2*m)%6],c=customers[id%8],quantity=1+(i%4)
   const d=new Date(now.getFullYear(),now.getMonth()+m-11,1+Math.floor(i*(m===11?now.getDate():28)/count))
   const issueDate=iso(d)
   d.setDate(d.getDate()+30)
   const status=(m===11?i%3===0:m>=7&&i%5===0)?'PENDING':'PAID'
   invoices.push({id,issueDate,dueDate:iso(d),invoiceNumber:'FAC-'+issueDate.slice(0,4)+'-'+String(id).padStart(4,'0'),customerName:c.name,customerId:c.id,status,items:[{productId:p.id,productName:p.name,quantity,unitPrice:p.price}],total:p.price*quantity*1.21})
  }
 })
 return {customers,products,invoices}
}
async function api(path,method='GET',body){
 const headers={'Content-Type':'application/json'}
 if(user)headers.Authorization='Bearer '+user.token
 const r=await fetch('./'+path,{method,headers,body:JSON.stringify(body)})
 if(!r.ok){
  if(user&&[401,403].includes(r.status)){user=null;login()}
  throw Error(path==='auth/login'?'Comprueba tu usuario y contraseña.':r.status===403?'Acceso denegado. Vuelve a iniciar sesión.':'No se pudo completar la operación. Revisa los datos y las existencias.')
 }
 return r.json()
}
function toast(msg){
 clearTimeout(timeout);$('#toast').textContent=msg;$('#toast').hidden=false
 timeout=setTimeout(()=>$('#toast').hidden=true,3200)
}
const editable=()=>demo||['ADMIN','MANAGER'].includes(user?.role)
function render(n=page){
 page=n
 $('nav').innerHTML=names.map((name,i)=>`<button class="${i===n?'on':''}" onclick="render(${i})">${icon(i)}${name}</button>`).join('')
 $('#account').innerHTML=demo?'Modo demo <b>MM</b>':esc(user.username)+' <button onclick="location.reload()">Salir</button>'
 const heading=['Panel general',...names.slice(1)][n]
 main.innerHTML=`<div class="row title"><div><h1>${heading}</h1><p>${['Toda la actividad de tu negocio de un vistazo.','Consulta tus ventas y gestiona los cobros.','Directorio de clientes.','Catálogo y existencias.'][n]}</p></div>${editable()?`<button class="primary" onclick="edit()">${icon(4)}${['Nueva factura','Nueva factura','Nuevo cliente','Nuevo producto'][n]}</button>`:''}</div>
 ${!n?dashboard():''}
 <section class="table"><div class="row">${!n?'<h2>Últimas facturas</h2><button class="link" onclick="render(1)">Ver todas →</button>':'<input type="search" placeholder="Buscar…" aria-label="Buscar" oninput="rows()">'+(n===1?'<select id="filter" aria-label="Estado" onchange="rows()"><option value="">Todos los estados</option>'+Object.entries(labels).map(([v,l])=>`<option value="${v}">${l}</option>`).join('')+'</select>':'')+'<small id="count"></small>'}</div><div class="scroll"></div></section>
 <footer>${demo?'Datos de ejemplo · Guardados en este navegador<button class="link" onclick="resetDemo()">Reiniciar demo</button>':'BusinessHub ERP'}</footer>`
 rows()
 if(!page)chart()
}
function resetDemo(){
 if(confirm('¿Restaurar los datos de ejemplo y descartar tus cambios locales?')){localStorage.removeItem(key);location.reload()}
}
function dashboard(){
 const bills=data.invoices.filter(x=>openBill(x)||x.status==='PAID'),paid=bills.filter(x=>x.status==='PAID'),pending=bills.filter(openBill)
 const stats=[['Facturación',euro(sum(bills)),5,bills.length+' facturas emitidas'],['Cobrado',euro(sum(paid)),6,paid.length+' facturas pagadas'],['Por cobrar',euro(sum(pending)),7,pending.length+' sin cobrar'],['Clientes',data.customers.length,2,data.products.length+' productos en catálogo']]
 const cats=['PAID','PENDING','OVERDUE'],colors=['#6247ec','#f5b54a','#f47182']
 let start=0,legend=''
 const stops=cats.map((s,i)=>{
  const count=bills.filter(x=>state(x)===s).length,end=start+count*100/(bills.length||1)
  legend+=`<div class="legend"><i style="background:${colors[i]}"></i>${labels[s]}s<b>${count}</b></div>`
  const stop=colors[i]+' '+start+'% '+end+'%';start=end;return stop
 })
 return `<div class="stats">${stats.map(([l,v,i,t])=>`<article><div class="row"><span class="icon">${icon(i)}</span>${l}</div><div class="value">${v}</div><small>${t}</small></article>`).join('')}</div>
 <div class="grid"><section><div class="row"><h2>Evolución de ventas</h2><select aria-label="Período" onchange="months=+this.value;chart()">${[3,6,12].map(m=>`<option value="${m}" ${months===m?'selected':''}>Últimos ${m} meses</option>`).join('')}</select></div><div id="graph"></div></section>
 <section><h2>Estado de facturas</h2><div class="ring" style="background:${bills.length?'conic-gradient('+stops.join(',')+')':'#eee'}"><div><b>${bills.length}</b><small>Facturas</small></div></div>${legend}</section></div>`
}
function chart(){
 const now=new Date(),w=innerWidth<600?350:680
 const values=Array.from({length:months},(_,i)=>{
  const d=new Date(now.getFullYear(),now.getMonth()+1-months+i,1)
  return [d.toLocaleString('es',{month:'short'}),sum(data.invoices.filter(x=>x.issueDate.startsWith(iso(d).slice(0,7))&&(openBill(x)||x.status==='PAID')))]
 })
 const step=Math.ceil(Math.max(1,...values.map(x=>x[1]))/4)
 let svg='',line='',dots=''
 for(let i=0;i<=4;i++){
  const y=202-i*46
  svg+=`<path d="M56 ${y}H${w-18}" stroke="#e1e3ee" stroke-dasharray="4 4"/><text x="49" y="${y+4}" text-anchor="end">${(i*step).toLocaleString('es',{notation:'compact'})} €</text>`
 }
 let prev
 values.forEach(([label,v],i)=>{
  const x=56+i*(w-74)/(months-1),y=202-v/step*46
  if(i){const mid=(prev.x+x)/2;line+=` C${mid} ${prev.y} ${mid} ${y} ${x} ${y}`}else line='M'+x+' '+y
  prev={x,y}
  dots+=`<circle cx="${x}" cy="${y}" r="4.5" fill="white" stroke="#6247ec" stroke-width="3"><title>${label} · ${euro(v)}</title></circle><text x="${x}" y="229" text-anchor="middle">${w<400&&months===12?label[0]:label}</text>`
 })
 $('#graph').innerHTML=`<svg class="chart" viewBox="0 0 ${w} 242" fill="#70758c" font-size="12" role="img" aria-label="${values.map(([l,v])=>l+' '+euro(v)).join(', ')}"><defs><linearGradient id="fade" x2="0" y2="1"><stop stop-color="#846aff" stop-opacity=".33"/><stop offset="1" stop-color="#846aff" stop-opacity=".02"/></linearGradient></defs>${svg}<path d="${line}V202H56Z" fill="url(#fade)"/><path d="${line}" stroke="#6247ec" stroke-width="3.5" fill="none"/>${dots}</svg>`
}
window.onresize=()=>{if($('#graph'))chart()}
function rows(){
 const n=page||1,q=$('input[type=search]')?.value.toLowerCase().trim()||'',f=$('#filter')?.value
 const list=data[keys[n]].filter(x=>(!f||state(x)===f)&&[x.name,x.code,x.category,x.documentNumber,x.email,x.city,x.invoiceNumber,x.customerName].join(' ').toLowerCase().includes(q)).sort((a,b)=>(b.issueDate||'').localeCompare(a.issueDate||'')||b.id-a.id)
 if(page)$('#count').textContent=list.length+' registros'
 const head=[[],['Factura','Cliente','Emisión','Estado','Total'],['Nombre','Documento','Correo','Ciudad'],['Producto','Código','Categoría','Precio','Stock']][n]
 $('.scroll').innerHTML=!list.length?'<p style="padding:22px">Sin resultados.</p>':`<table><thead><tr>${head.map(h=>'<th>'+h+'</th>').join('')}</tr></thead><tbody>${list.slice(0,page?list.length:5).map(x=>{
  const s=state(x)
  const cells=n===1?[esc(x.invoiceNumber),esc(x.customerName),date(x.issueDate),`<span class="tag ${esc(s)}">${esc(labels[s])}</span>`,euro(x.total)]:n===2?[x.name,x.documentNumber,x.email,x.city].map(esc):[esc(x.name),esc(x.code),esc(x.category),euro(x.price),`<span class="tag ${x.stock<=x.minStock?'PENDING':''}">${x.stock} uds.</span>`]
  return `<tr data-id="${x.id}" tabindex="0" onkeydown="if(event.key==='Enter')this.click()" onclick="detail(${x.id})">${cells.map(c=>'<td>'+(c||'—')+'</td>').join('')}</tr>`
 }).join('')}</tbody></table>`
}
function form(title,html,submit,action){
 modal.innerHTML=`<form><div class="row"><h2>${esc(title)}</h2>${user||demo?'<button type="button" aria-label="Cerrar" onclick="modal.close()">×</button>':''}</div><div class="fields">${html}</div><div id="error" role="alert"></div>${submit?'<button class="primary" style="width:100%">'+submit+'</button>':''}</form>`
 modal.showModal()
 modal.querySelector('form').onsubmit=async e=>{
  e.preventDefault()
  const b=e.submitter
  if(!action||!b||b.disabled)return
  b.disabled=true
  try{await action(Object.fromEntries(new FormData(e.target)),b.value);modal.close()}
  catch(err){$('#error').textContent=err.message}
  finally{b.disabled=false}
 }
}
function field(name,title,value='',type='text',attrs='required'){
 return `<label>${title}<input name="${name}" type="${type}" value="${esc(value)}" ${attrs}></label>`
}
function line(){
 return `<div class="row"><select required aria-label="Producto" style="flex:1">${data.products.filter(p=>p.active!==false&&p.stock>0).map(p=>`<option value="${p.id}">${esc(p.name)} · ${euro(p.price)} (${p.stock})</option>`).join('')}</select><input aria-label="Cantidad" style="width:72px" required type="number" min="1" value="1"><button type="button" aria-label="Quitar" onclick="this.parentNode.remove();quote()">×</button></div>`
}
function quote(){
 const items=[...document.querySelectorAll('#lines .row')].map(r=>({productId:+r.children[0].value,quantity:+r.children[1].value}))
 const cents=items.reduce((n,i)=>n+Math.round(data.products.find(p=>p.id===i.productId)?.price*100||0)*i.quantity,0)
 const total=Math.round(cents*121/100)/100
 $('#price').textContent='Total con IVA (21 %) · '+euro(total)
 return {items,total}
}
function edit(x={}){
 const n=page||1
 if(n===1&&(!data.customers.some(c=>c.active!==false)||!data.products.some(p=>p.active!==false&&p.stock>0)))return toast('Necesitas un cliente y un producto con existencias.')
 const fields=n===1?`<label class="wide">Cliente<select name="customerId" required>${data.customers.filter(c=>c.active!==false).map(c=>`<option value="${c.id}">${esc(c.name)}</option>`).join('')}</select></label>`+field('issueDate','Emisión',today(),'date')+field('dueDate','Vencimiento','','date','')+`<small class="wide">Si lo dejas vacío, vence a los 30 días.</small><div class="wide" id="lines" oninput="quote()">${line()}</div><button class="link wide" type="button" onclick="$('#lines').insertAdjacentHTML('beforeend',line());quote()">+ Añadir producto</button><b class="wide" id="price"></b>`:
 field('name','Nombre',x.name)+(n===2?field('documentNumber','Documento',x.documentNumber)+field('email','Correo',x.email,'email','')+field('city','Ciudad',x.city,'text','')+`<label>Tipo de documento<select name="documentType">${['DNI','NIE','CIF','NIF','PASSPORT'].map(t=>`<option ${t===x.documentType?'selected':''}>${t}</option>`).join('')}</select></label>`:
 field('code','Código',x.code)+field('category','Categoría',x.category,'text','')+field('price','Precio sin IVA',x.price,'number','min="0.01" required step="0.01"')+field('stock','Stock',x.stock??0,'number','min="0" required')+field('minStock','Stock mínimo',x.minStock??0,'number','min="0" required'))
 form(n===1?'Nueva factura':(x.id?'Editar ':'Crear ')+(n===2?'cliente':'producto'),fields,'Guardar',async values=>{
  const k=keys[n],copy=structuredClone(data),list=copy[k],id=x.id||Math.max(0,...list.map(a=>a.id))+1
  let body={...x,...values}
  if(n===1){
   const {items,total}=quote()
   if(!items.length)throw Error('Añade un producto.')
   const d=new Date(values.issueDate+'T12:00:00')
   d.setDate(d.getDate()+30)
   body={...values,dueDate:values.dueDate||iso(d),customerId:+values.customerId,items}
   if(body.dueDate<body.issueDate)throw Error('Revisa el vencimiento.')
   const details=items.map(i=>{
    const p=copy.products.find(p=>p.id===i.productId)
    if(!p||p.stock<i.quantity)throw Error('Stock insuficiente.')
    p.stock-=i.quantity
    return {...i,productName:p.name,unitPrice:p.price}
   })
   list.push({...body,id,items:details,status:'PENDING',total,customerName:copy.customers.find(c=>c.id===body.customerId).name,invoiceNumber:'FAC-'+values.issueDate.slice(0,4)+'-'+String(id).padStart(4,'0')})
  }else{
   const unique=n===2?'documentNumber':'code'
   if(!body.name.trim()||!body[unique].trim())throw Error('Completa los campos obligatorios.')
   if(list.some(a=>a.id!==id&&a[unique]===body[unique]))throw Error('Ese identificador ya existe.')
   if(n===3)for(const prop of ['price','stock','minStock'])body[prop]=+body[prop]
   if(n===2&&!body.email)body.email=null
   if(x.id)Object.assign(list.find(a=>a.id===id),body)
   else list.push({...body,id})
  }
  await save(copy,k+(x.id?'/'+id:''),x.id?'PUT':'POST',body)
 })
 if(n===1)quote()
}
function detail(id){
 const x=data[keys[page||1]].find(a=>a.id===id)
 if(page>1)return editable()?edit(x):form(x.name,'<div class="wide">'+esc(x.email||x.code||x.documentNumber)+'</div>')
 form(x.invoiceNumber,`<b>${esc(x.customerName)}</b><span>${labels[state(x)]}</span><small>Emisión · ${date(x.issueDate)}</small><small>Vence · ${date(x.dueDate)}</small>
 ${x.items.map(i=>`<div class="row wide">${esc(i.productName)}<span>${i.quantity} × ${euro(i.unitPrice)}</span></div>`).join('')}
 <h2 class="wide">Total · ${euro(x.total)}</h2><button type="button" onclick="window.print()">Imprimir</button>
 ${editable()&&openBill(x)?'<button class="primary" value="mark-paid">Marcar pagada</button>':''}
 ${(demo||user.role==='ADMIN')&&x.status!=='CANCELLED'?'<button class="wide" value="cancel">Anular factura</button>':''}`,null,async(_,op)=>{
  if(op==='cancel'&&!confirm('¿Anular esta factura y devolver el stock?'))throw Error('No se han aplicado cambios.')
  const copy=structuredClone(data)
  copy.invoices.find(a=>a.id===id).status=op==='cancel'?'CANCELLED':'PAID'
  if(op==='cancel')for(const i of x.items)copy.products.find(p=>p.id===i.productId).stock+=i.quantity
  await save(copy,'invoices/'+id+'/'+op,'PATCH')
 })
}
async function refresh(){
 const [invoices,customers,products]=await Promise.all(keys.slice(1).map(k=>api(k)))
 data={invoices,customers,products}
 render()
}
async function save(copy,path,method,body){
 if(demo){localStorage.setItem(key,JSON.stringify(copy));data=copy;render()}
 else{
  await api(path,method,body)
  try{await refresh()}catch{location.reload();return}
 }
 toast('Cambios guardados')
}
function login(){
 main.innerHTML=$('nav').innerHTML=$('#account').innerHTML=''
 modal.oncancel=e=>{if(!user)e.preventDefault()}
 form('Acceder a BusinessHub',field('username','Usuario')+field('password','Contraseña','','password'),'Entrar',async values=>{
  user=await api('auth/login','POST',values)
  await refresh()
 })
}
if(demo){
 data=JSON.parse(localStorage.getItem(key))||createDemo()
 render()
}else login()
