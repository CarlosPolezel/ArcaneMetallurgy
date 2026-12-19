// Run with Node from project root. Original 16x16 pixel sprites and sculpted housings.
const fs=require('node:fs'),z=require('node:zlib')
const root='src/main/resources/assets/arcanemetallurgy/'
const json=(name,obj)=>fs.writeFileSync(root+'models/'+name+'.json',JSON.stringify(obj,null,2)+'\n')
function word(n){let b=Buffer.alloc(4);b.writeUInt32BE(n>>>0);return b}
function chunk(name,b){
 const data=Buffer.concat([Buffer.from(name),b])
 let crc=-1
 for(let v of data){crc^=v;for(let i=0;i<8;i++)crc=(crc>>>1)^(-(crc&1)&0xedb88320)}
 return Buffer.concat([word(b.length),data,word(~crc)])
}
let img
const start=()=>img=Buffer.alloc(16*65)
function save(k){
 const png=Buffer.concat([Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',Buffer.concat([word(16),word(16),Buffer.from([8,6,0,0,0])])),chunk('IDAT',z.deflateSync(img)),chunk('IEND',Buffer.alloc(0))])
 fs.writeFileSync(root+'textures/'+k+'.png',png)
}
function dot(x,y,c){if(x>=0&&x<16&&y>=0&&y<16)img.writeUInt32BE((c*256+255)>>>0,y*65+1+x*4)}
function rect(x,y,w,h,c){for(let i=0;i<w;i++)for(let j=0;j<h;j++)dot(x+i,y+j,c)}
function shade(c,n){return [16,8,0].reduce((s,b)=>s+(Math.min(255,Math.max(0,((c>>b)&255)+n))<<b),0)}
function frame(x,y,w,h,bg,edge){
 rect(x,y,w,h,shade(edge,-38));rect(x,y,w-1,h-1,edge);rect(x+1,y+1,w-2,h-2,bg)
}
const ink=0x101421,dark=0x1d283c,brass=0xc68b50,gilt=0xffdc8c,steel=0x5f748a
function gem(x,y,c){
 rect(x-1,y-2,3,5,ink);rect(x-2,y-1,5,3,ink)
 rect(x-1,y-1,3,3,shade(c,-35));dot(x,y-1,shade(c,44));dot(x,y,c);dot(x-1,y,c);dot(x-1,y-1,0xfff8eb);dot(x,y+1,shade(c,-48))
}
const metals='gold mercury copper titanium silver iron tin lead aluminum bismuth platinum tungsten'.split(' ')
const colors=[0xffbb35,0x67d2ff,0xef7838,0xb399fc,0xe7efff,0xe84450,0x3ddec0,0x805ce1,0x96c5e8,0xec75c5,0xffe4ad,0x70b593]
for(let i=0;i<12;i++){
 const name=metals[i]+'_relic',c=colors[i],overrides=[]
 for(let f=0;f<5;f++){
  start()
  if(f===0){
   for(let y=1;y<15;y++)for(let x=1;x<15;x++){
    const d=Math.abs(x-7)+Math.abs(y-8)
    if(d<=7)dot(x,y,[ink,dark,dark,ink,shade(c,-64),y<8?gilt:brass,ink,ink][d])
   }
   rect(6,0,3,2,brass);rect(6,14,3,1,gilt)
   for(let j=0;j<4;j++)if((i+1)&(1<<j))dot([4,10,4,10][j],[5,5,11,11][j],c)
   gem(7,8,c)
  }
  if(f===1){
   for(let y=2;y<16;y++)for(let x=1;x<15;x++){
    const d=(x-7.5)**2+(y-9)**2
    if(d<=38&&d>=8)dot(x,y,d>30||d<14?ink:x<7?gilt:brass)
   }
   rect(5,2,6,4,brass);gem(7,3,c)
  }
  if(f===2){
   for(let j=0;j<8;j++){let a=1+Math.floor(j*.65);for(let x of [a,14-a]){rect(x,j+1,2,2,ink);dot(x,j+1,j%2?brass:gilt)}}
   frame(4,8,7,6,dark,brass);gem(7,10,c);dot(7,14,gilt);dot(7,15,c)
  }
  if(f===3){
   frame(1,3,14,10,dark,ink);frame(2,4,12,8,shade(c,-68),brass)
   for(let x of [2,12]){rect(x,3,2,10,brass);rect(x,3,1,9,gilt)}
   rect(4,6,8,4,dark);gem(7,8,c)
  }
  if(f===4){
   for(let j=0;j<13;j++){let x=j+2;rect(x-1,13-j,3,3,ink)}
   for(let j=0;j<13;j++){let x=j+2;dot(x,14-j,j<4?brass:c);if(j>4){dot(x,13-j,shade(c,60));dot(x,15-j,shade(c,-68))}}
   for(let j=0;j<7;j++)dot(3+j,7+j,gilt);gem(6,10,c);dot(2,14,gilt)
  }
  const key='item/'+name+(f?'_'+f:'')
  save(key)
  if(f){
   json(key,{parent:'minecraft:item/'+(f===4?'handheld':'generated'),textures:{layer0:'arcanemetallurgy:'+key}})
   overrides.push({predicate:{'arcanemetallurgy:form':f},model:'arcanemetallurgy:'+key})
  }
 }
 json('item/'+name,{parent:'minecraft:item/generated',textures:{layer0:'arcanemetallurgy:item/'+name},overrides})
}
const machines='crusher separator refiner extractor mixer purifier activation altar'.split(' ')
const channels=[0xffab46,0x4bbafc,0x44e4b0,0xca8cff,0xf97572,0x7aedde,0xaa95ff,0xffdd79]
const dirs=['up','down','east','west','north','south']
for(let i=0;i<machines.length;i++){
 let id=machines[i],c=channels[i]
 for(let face of ['front','active','side','top','bottom']){
  start()
  const glow=face==='active'?shade(c,65):c
  frame(0,0,16,16,dark,ink)
  frame(1,1,14,14,0x29394d,steel)
  for(let a=2;a<14;a++)for(let b=2;b<14;b++)dot(a,b,shade(0x29384a,(a*31+b*17)%11-5))
  for(let x of [0,13])for(let y of [0,13]){
   frame(x,y,3,3,brass,ink);dot(x+1,y+1,gilt)
  }
  rect(3,1,10,1,brass);rect(4,1,8,1,gilt);rect(3,14,10,1,0x815736)
  if(face==='front'||face==='active'){
   frame(2,3,12,10,ink,brass)
   rect(4,4,8,1,shade(c,-73));rect(4,11,8,1,shade(c,-85))
   if(i===0){
    for(let j=0;j<5;j++){
     let x=3+j*2
     rect(x,5,2,2,steel);dot(x,5,0xbdc6cf);dot(x,7,brass)
     rect(x,9,2,2,steel);dot(x+1,8,glow);dot(x+1,9,0x8bacc8)
    }
   }else if(i===1||i===4){
    for(let y=4;y<12;y++)for(let x=4;x<12;x++){
     let r=(x-7.5)**2+(y-7.5)**2
     if(r<16)dot(x,y,r>10?steel:r>6?ink:shade(c,-70))
    }
    if(i===1)for(let j=-2;j<3;j++){
     dot(7+j,7+(j<0?-1:1),glow);dot(7+(j<0?1:-1),7+j,glow)
    }
    else{rect(5,8,6,2,glow);rect(6,10,4,1,c);dot(6,6,gilt);dot(9,7,gilt)}
   }else if(i===2||i===5){
    for(let x of [4,7,10]){
     rect(x,4,2,8,steel);rect(x,5,2,6,shade(c,-60));rect(x,6+(x%3),1,4,glow);dot(x+1,5,gilt)
    }
   }else{
    for(let j=0;j<5;j++){dot(7-j,3+j,brass);dot(7+j,3+j,brass);dot(7-j,11-j,brass);dot(7+j,11-j,brass)}
    gem(7,7,glow)
    if(i===7)rect(4,11,8,1,gilt)
   }
   rect(5,13,6,1,ink);rect(6,13,4,1,face==='active'?0xf6ffce:glow)
  }else if(face==='side'){
   for(let x of [3,11]){rect(x,2,2,12,0x754833);rect(x,3,1,10,brass)}
   for(let y of [4,6,8,10]){rect(5,y,6,2,ink);rect(6,y,4,1,y===6?c:steel)}
   for(let y of [3,11]){rect(2,y,3,2,steel);rect(11,y,3,2,steel)}
  }else{
   frame(3,3,10,10,ink,brass)
   for(let y=4;y<12;y++)for(let x=4;x<12;x++){
    let u=x-7,v=y-7
    let mark=[(x%3===1),(u===v||u===-v),y%3===1,Math.abs(u)+Math.abs(v)===3,u*u+v*v<8,
      Math.abs(u)===2||v===2,u===0||v===0,Math.abs(u)+Math.abs(v)<=3][i]
    if(mark)dot(x,y,face==='bottom'?steel:c)
   }
   if(i>=5)gem(7,7,c)
  }
  save('block/'+id+'_'+face)
 }
 for(let on of [false,true]){
  let base='arcanemetallurgy:block/'+id+'_'
  let textures={up:base+'top',down:base+'bottom',east:base+'side',west:base+'side',south:base+'side',north:base+(on?'active':'front'),particle:base+'side'}
  let elements=[]
  function box(from,to,skin){
   let faces={}
   for(let d of dirs)faces[d]={texture:'#'+(skin||d)}
   elements.push({from,to,faces})
  }
  if(i<5){
   box([0,0,1],[16,16,16])
   for(let x of [0,14])box([x,0,0],[x+2,16,1])
   for(let y of [0,14])box([2,y,0],[14,y+2,1])
   for(let x of [2,12])box([x,2,0.5],[x+2,4,1])
  }else{
   box([0,0,0],[16,3,16])
   box([2,3,2],[14,12,14])
   box([0,12,0],[16,14,16])
   if(i===5)box([2,14,2],[14,15,14])
   if(i===6)box([4,14,4],[12,16,12])
   for(let x of [0,13])for(let z of [0,13])box([x,3,z],[x+3,i===7?16:12,z+3])
  }
  json('block/'+id+(on?'_on':''),{parent:'minecraft:block/block',textures,elements})
 }
}
