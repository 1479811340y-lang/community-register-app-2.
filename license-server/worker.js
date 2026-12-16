// Cloudflare Worker + KV license API
// Bind a KV namespace named LICENSES. Set secret ADMIN_KEY before deployment.
const json=(data,status=200)=>new Response(JSON.stringify(data),{status,headers:{"content-type":"application/json; charset=utf-8","access-control-allow-origin":"*","access-control-allow-headers":"content-type,x-admin-key","access-control-allow-methods":"GET,POST,OPTIONS"}});
const id=()=>crypto.randomUUID().replace(/-/g,"").slice(0,20).toUpperCase();
export default {
 async fetch(req,env){
  const url=new URL(req.url);
  if(req.method==="OPTIONS") return new Response(null,{headers:{"access-control-allow-origin":"*","access-control-allow-headers":"content-type,x-admin-key","access-control-allow-methods":"GET,POST,OPTIONS"}});
  if(!env.LICENSES) return json({ok:false,error:"KV 未绑定"},500);
  if(url.pathname==="/api/activate" && req.method==="POST"){
   let body; try{body=await req.json()}catch{return json({ok:false,error:"请求格式错误"},400)}
   const code=String(body.code||"").trim().toUpperCase(), device=String(body.deviceId||"").trim();
   if(!code||!device||device.length>128) return json({ok:false,error:"缺少授权码或设备标识"},400);
   const raw=await env.LICENSES.get("license:"+code);
   if(!raw) return json({ok:false,error:"授权码不存在"},403);
   const lic=JSON.parse(raw), now=Date.now();
   if(lic.revoked) return json({ok:false,error:"授权码已停用"},403);
   if(lic.expiresAt && now>=lic.expiresAt) return json({ok:false,error:"授权码已过期"},403);
   if(lic.deviceId && lic.deviceId!==device) return json({ok:false,error:"授权码已绑定其他设备"},403);
   if(!lic.deviceId) lic.deviceId=device;
   lic.lastSeen=now; await env.LICENSES.put("license:"+code,JSON.stringify(lic));
   const token=crypto.randomUUID();
   await env.LICENSES.put("session:"+token,JSON.stringify({code,device,expiresAt:now+86400000}),{expirationTtl:86400});
   return json({ok:true,token,expiresAt:lic.expiresAt||null,message:"授权成功"});
  }
  if(url.pathname==="/api/validate" && req.method==="POST"){
   let b;try{b=await req.json()}catch{return json({ok:false,error:"请求格式错误"},400)}
   const token=String(b.token||""),device=String(b.deviceId||"");
   if(!token||!device)return json({ok:false,error:"缺少会话信息"},400);
   const raw=await env.LICENSES.get("session:"+token);
   if(!raw)return json({ok:false,error:"登录已失效，请重新激活"},403);
   const s=JSON.parse(raw), licRaw=await env.LICENSES.get("license:"+s.code);
   if(s.device!==device||!licRaw)return json({ok:false,error:"设备或授权信息无效"},403);
   const lic=JSON.parse(licRaw),now=Date.now();
   if(lic.revoked)return json({ok:false,error:"授权码已停用"},403);
   if(lic.expiresAt&&now>=lic.expiresAt)return json({ok:false,error:"授权码已过期"},403);
   if(lic.deviceId!==device||s.expiresAt<=now)return json({ok:false,error:"登录已失效，请重新激活"},403);
   return json({ok:true,expiresAt:lic.expiresAt||null,message:"授权有效"});
  }
  if(url.pathname==="/api/admin/create" && req.method==="POST"){
   if(!env.ADMIN_KEY || req.headers.get("x-admin-key")!==env.ADMIN_KEY) return json({ok:false,error:"管理员密钥错误"},401);
   let b; try{b=await req.json()}catch{return json({ok:false,error:"请求格式错误"},400)}
   const count=Math.max(1,Math.min(50,Number(b.count)||1)), days=Math.max(1,Math.min(3650,Number(b.days)||30)), codes=[];
   for(let i=0;i<count;i++){let code="LK-"+id().slice(0,6)+"-"+id().slice(0,6);const lic={createdAt:Date.now(),expiresAt:Date.now()+days*86400000,deviceId:null,revoked:false};await env.LICENSES.put("license:"+code,JSON.stringify(lic));codes.push(code)}
   return json({ok:true,codes,days});
  }
  if(url.pathname==="/api/admin/revoke" && req.method==="POST"){
   if(!env.ADMIN_KEY || req.headers.get("x-admin-key")!==env.ADMIN_KEY) return json({ok:false,error:"管理员密钥错误"},401);
   let b; try{b=await req.json()}catch{return json({ok:false,error:"请求格式错误"},400)}
   const code=String(b.code||"").trim().toUpperCase(),raw=await env.LICENSES.get("license:"+code);
   if(!raw)return json({ok:false,error:"授权码不存在"},404);
   const lic=JSON.parse(raw);lic.revoked=true;await env.LICENSES.put("license:"+code,JSON.stringify(lic));return json({ok:true,message:"已停用"});
  }
  return json({ok:false,error:"Not Found"},404);
 }
};
