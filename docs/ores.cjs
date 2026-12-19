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

const ores=`tin Estanho 0x77d9c1 -32 80 7 8
aluminum Alumínio 0xb5d4ed -16 112 8 8
lead Chumbo 0x8664bd -56 48 6 7
silver Prata 0xe1e9fd -52 36 5 6
bismuth Bismuto 0xf182c8 -48 32 4 6
mercury Mercúrio 0x56cbf9 -60 8 4 5
titanium Titânio 0xb599fb -60 16 4 5
tungsten Tungstênio 0x71968a -60 8 3 5
platinum Platina 0xfcd998 -60 0 3 4`.split('\n')
function data(path,obj){
 let dest='src/main/resources/data/'+path+'.json'
 fs.mkdirSync(require('node:path').dirname(dest),{recursive:true})
 fs.writeFileSync(dest,JSON.stringify(obj,null,2)+'\n')
}
const ns='arcanemetallurgy:',am='arcanemetallurgy/',features=[],blocks=[]
const tag=(path,values)=>data(path,{replace:false,values})
const langs=['pt_br','en_us'].map(k=>JSON.parse(fs.readFileSync(root+'lang/'+k+'.json')))
for(let [index,row] of ores.entries()){
 let [metal,pt,rgb,min,max,count,size]=row.split(' '),c=Number(rgb)
 const en=metal[0].toUpperCase()+metal.slice(1),raw='raw_'+metal,ore=metal+'_ore'
 const names=[ore,'deepslate_'+ore]
 const targets=[]
 features.push(ns+ore)
 for(let [j,id] of names.entries()){
  blocks.push(ns+id)
  targets.push({target:{predicate_type:'minecraft:tag_match',tag:'minecraft:'+(j?'deepslate':'stone')+'_ore_replaceables'},state:{Name:ns+id}})
  fs.writeFileSync(root+'blockstates/'+id+'.json',JSON.stringify({variants:{'':{model:ns+'block/'+id}}}))
  json('block/'+id,{parent:'minecraft:block/cube_all',textures:{all:ns+'block/'+id}})
  json('item/'+id,{parent:ns+'block/'+id})
  start()
  for(let y=0;y<16;y++)for(let x=0;x<16;x++){
   let k=(Math.floor(x/3)*13+Math.floor(y/2)*23+x*y%6+index)%29
   dot(x,y,shade(j?0x45434c:0x828284,k-14-(j&&y%4===3?18:0)))
  }
  for(let [x,y] of [[2,2],[9,1],[5,6],[12,7],[1,11],[8,12]]){
   x+=(index+y)%3-1
   rect(x,y+1,4,2,shade(c,-92));rect(x+1,y,2,3,shade(c,-46))
   rect(x+1,y,2,2,c);dot(x,y+1,shade(c,22));dot(x+1,y,shade(c,64))
  }
  save('block/'+id)
  langs[0]['block.arcanemetallurgy.'+id]='Minério de '+pt.toLowerCase()+(j?' de ardósia profunda':'')
  langs[1]['block.arcanemetallurgy.'+id]=(j?'Deepslate ':'')+en+' Ore'
  data(am+'loot_tables/blocks/'+id,{type:'minecraft:block',pools:[{rolls:1,entries:[{type:'minecraft:alternatives',children:[
   {type:'minecraft:item',name:ns+id,conditions:[{condition:'minecraft:match_tool',predicate:{enchantments:[{enchantment:'minecraft:silk_touch',levels:{min:1}}]}}]},
   {type:'minecraft:item',name:ns+raw,functions:[{function:'minecraft:apply_bonus',enchantment:'minecraft:fortune',formula:'minecraft:ore_drops'},{function:'minecraft:explosion_decay'}]}
  ]}]}]})
 }
 start()
 for(let [x,y,w,h] of [[1,6,8,7],[6,2,7,9],[8,8,7,6]]){
  frame(x,y,w,h,shade(c,-52),ink);rect(x+1,y+1,w-3,h-3,c);rect(x+2,y+1,2,1,shade(c,69));dot(x+1,y+2,shade(c,43))
 }
 save('item/'+raw)
 json('item/'+raw,{parent:'minecraft:item/generated',textures:{layer0:ns+'item/'+raw}})
 langs[0]['item.arcanemetallurgy.'+raw]=pt+(['silver','platinum'].includes(metal)?' bruta':' bruto')
 langs[1]['item.arcanemetallurgy.'+raw]='Raw '+en
 tag('forge/tags/items/raw_materials/'+metal,[ns+raw])
 for(let kind of ['items','blocks'])tag('forge/tags/'+kind+'/ores/'+metal,names.map(n=>ns+n))
 data(am+'worldgen/configured_feature/'+ore,{type:'minecraft:ore',config:{size:+size,discard_chance_on_air_exposure:0,targets}})
 data(am+'worldgen/placed_feature/'+ore,{feature:ns+ore,placement:[{type:'minecraft:count',count:+count},{type:'minecraft:in_square'},{type:'minecraft:height_range',height:{type:'minecraft:uniform',min_inclusive:{absolute:+min},max_inclusive:{absolute:+max}}},{type:'minecraft:biome'}]})
 for(let method of ['smelting','blasting'])data(am+'recipes/'+method+'_'+raw,{type:'minecraft:'+method,ingredient:[raw,...names].map(id=>({item:ns+id})),result:ns+metal+'_ingot',experience:0.7,cookingtime:method==='smelting'?200:100})
}
data(am+'forge/biome_modifier/overworld_ores',{type:'forge:add_features',biomes:'#minecraft:is_overworld',features,step:'underground_ores'})
tag('minecraft/tags/blocks/needs_iron_tool',blocks)
const mine='minecraft/tags/blocks/mineable/pickaxe'
tag(mine,[...new Set([...JSON.parse(fs.readFileSync('src/main/resources/data/'+mine+'.json')).values,...blocks])])
for(let kind of ['blocks','items']){
 tag('forge/tags/'+kind+'/ores',blocks)
 for(let [j,name] of ['stone','deepslate'].entries())tag('forge/tags/'+kind+'/ores_in_ground/'+name,blocks.filter((v,i)=>i%2===j))
}
tag('forge/tags/items/raw_materials',ores.map(row=>ns+'raw_'+row.split(' ')[0]))
;['pt_br','en_us'].forEach((k,i)=>fs.writeFileSync(root+'lang/'+k+'.json',JSON.stringify(langs[i],null,2)+'\n'))
