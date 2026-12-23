const $=s=>document.querySelector(s), live=location.pathname.startsWith('/api/');
const keys=['products','customers','invoices'], names=['Productos','Clientes','Facturas'];
const money=v=>Number(v).toLocaleString('es-ES',{style:'currency',currency:'EUR'});
const esc=v=>String(v??'').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;');
let tab=0, token='', role='', db={
 products:['Filtro de aceite','Pastillas de freno','Aceite 5W-30','Bombilla H7','Escobillas'].map((name,i)=>({id:i+1,name,code:'REC-00'+(i+1),stock:[21,3,14,2,10][i],minStock:4,price:[12,45,34,8,18][i]})),
 customers:['Motor Sur','Rutas del Valle','Auto Norte'].map((name,i)=>({name,id:i+1,documentNumber:'DEMO-'+i,email:'taller'+i+'@example.com'})),
 invoices:[{id:1,invoiceNumber:'F-001',customerName:'Motor Sur',total:121,status:'PAID'},{id:2,invoiceNumber:'F-002',customerName:'Auto Norte',total:242,status:'PENDING'}]
};
const modal=$('dialog'), search=$('[type=search]'), statusLine=$('[role=status]');
async function api(path,body,method=body?'POST':'GET'){
 const r=await fetch('/api/'+path,{method,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:JSON.stringify(body)});
 if(!r.ok)throw Error('Petición rechazada ('+r.status+'). Revisa los datos y los permisos.');
 return r.status===204?null:r.json();
}
async function refresh(){
 if(live){
 const data=await Promise.all(keys.map(k=>api(k)));
 db=Object.fromEntries(keys.map((k,i)=>[k,data[i]]));
 }
 render();
}
function render(){
 const write=!live||['ADMIN','MANAGER'].includes(role);
 $('#add').hidden=!write;
 $('nav').innerHTML=names.map((n,i)=>'<button data-tab="'+i+'" class="'+(tab===i?'active':'')+'">'+n+'</button>').join('');
 $('h1').textContent=names[tab];
 const sum=s=>money(db.invoices.filter(x=>x.status===s).reduce((a,x)=>a+Number(x.total),0));
 $('#metrics').innerHTML=[['Cobrado',sum('PAID')],['Pendiente',sum('PENDING')],['Stock bajo',db.products.filter(p=>p.stock<=p.minStock).length]].map(([k,v])=>'<article>'+k+'<span>'+v+'</span></article>').join('');
 const cols=[['Producto','Código','Precio','Unidades','Stock'],['Cliente','Documento','Correo'],['Factura','Cliente','Total','Estado','']][tab];
 const rows=db[keys[tab]].map(x=>{
 const low=x.stock<=x.minStock;
 const cells=tab===0?[x.name,x.code,money(x.price),x.stock,low?'Bajo':'Disponible']:tab===1?[x.name,x.documentNumber,x.email]:[x.invoiceNumber,x.customerName,money(x.total),({PENDING:'Pendiente',PAID:'Pagada',CANCELLED:'Cancelada',OVERDUE:'Vencida',DRAFT:'Borrador'})[x.status]||x.status];
 if(!cells.join(' ').toLowerCase().includes(search.value.trim().toLowerCase()))return '';
 return '<tr>'+cells.map((v,i)=>'<td>'+((tab===0&&i===4)||(tab===2&&i===3)?'<em class="'+(low||tab===2&&x.status!=='PAID'?'warn':'')+'">'+esc(v)+'</em>':esc(v))+'</td>').join('')+(tab===2?'<td>'+(write&&x.status==='PENDING'?'<button data-pay="'+Number(x.id)+'">Marcar pagada</button>':'')+'</td>':'')+'</tr>';
 }).join('');
 $('table').innerHTML='<thead><tr>'+cols.map(c=>'<th>'+c+'</th>').join('')+'</tr></thead><tbody>'+(rows||'<tr><td colspan="'+cols.length+'">Sin resultados</td></tr>')+'</tbody>';
}
$('nav').onclick=e=>{if(e.target.dataset.tab){tab=+e.target.dataset.tab;search.value='';render()}};
search.oninput=render;
$('#account').onclick=()=>location.reload();
$('#close').onclick=()=>modal.close();
function show(login=false){
 const fields=login?[['username','Usuario'],['password','Contraseña','password']]:[
 [['name','Producto'],['code','Código'],['price','Precio sin IVA','number'],['stock','Unidades','number'],['minStock','Stock mínimo','number']],
 [['name','Nombre'],['documentNumber','DNI'],['email','Correo','email']],
 [['customerId','Cliente',db.customers],['productId','Producto',db.products],['quantity','Unidades','number']]
 ][tab];
 $('h2').textContent=login?'Iniciar sesión':['Nuevo producto','Nuevo cliente','Nueva factura'][tab];
 $('#fields').innerHTML=fields.map(([id,label,type])=>'<label>'+label+(Array.isArray(type)?'<select required name="'+id+'">'+type.map(x=>'<option value="'+Number(x.id)+'">'+esc(x.name)+'</option>').join('')+'</select>':'<input required name="'+id+'" type="'+(type||'text')+'" '+(type==='number'?(id==='price'?'min=".01" step=".01"':'min="'+(id==='quantity'?1:0)+'"'):'')+'>')+'</label>').join('');
 $('[role=alert]').textContent='';
 $('#close').hidden=login;
 $('form button').textContent=login?'Entrar':'Guardar';
 modal.showModal();
}
$('#add').onclick=()=>show();
modal.oncancel=e=>{if(live&&!token)e.preventDefault()};
$('form').onsubmit=async e=>{
 e.preventDefault();
 const data=Object.fromEntries(new FormData(e.target)), save=$('form button');
 save.disabled=true;
 try{
 for(const k in data)if(!data[k].trim())throw Error('Completa todos los campos.');
 if(live&&!token){
 const u=await api('auth/login',data);
 token=u.token;role=u.role;
 try{await refresh()}catch(err){token='';throw err}
 $('#mode').textContent=u.username+' · '+role;
 e.target.reset();modal.close();return;
 }
 const list=db[keys[tab]];
 for(const k of ['price','stock','minStock','quantity','productId','customerId'])if(k in data)data[k]=Number(data[k]);
 let body=data;
 if(tab===2){
 const p=db.products.find(x=>x.id===data.productId);
 if(data.quantity>p.stock)throw Error('Solo quedan '+p.stock+' unidades.');
 body={customerId:data.customerId,issueDate:new Date().toISOString().slice(0,10),items:[{productId:p.id,quantity:data.quantity}]};
 if(!live){
 p.stock-=data.quantity;
 Object.assign(body,{invoiceNumber:'F-'+String(list.length+1).padStart(3,'0'),customerName:db.customers.find(x=>x.id===data.customerId).name,total:Math.round(p.price*data.quantity*121)/100,status:'PENDING'});
 }
 }
 if(live)await api(keys[tab],body);
 else{
 if(tab!==2&&list.some(x=>tab===0?x.code===data.code:x.documentNumber===data.documentNumber))throw Error('Ese registro ya existe.');
 list.push({...body,id:list.length+1});
 }
 modal.close();search.value='';await refresh();
 }catch(err){(modal.open?$('[role=alert]'):statusLine).textContent=err.message}
 finally{save.disabled=false}
};
$('table').onclick=async e=>{
 const id=+e.target.dataset.pay;if(!id)return;
 e.target.disabled=true;
 try{if(live)await api('invoices/'+id+'/mark-paid',undefined,'PATCH');
 else db.invoices.find(x=>x.id===id).status='PAID';
 await refresh()}catch(err){statusLine.textContent=err.message;e.target.disabled=false}
};
if(live){$('#mode').textContent='Acceso al ERP';$('#account').textContent='Salir';show(true)}
else{statusLine.textContent='Los cambios de la demo se borran al recargar la página.';render()}
