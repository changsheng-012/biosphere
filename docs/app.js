'use strict';
const $ = id => document.getElementById(id);
const contexts = ['left','right'].map(id => $(id).getContext('2d'));
const reduced = matchMedia('(prefers-reduced-motion: reduce)');
let run, position = 0, playing = false, previous = 0, raf, seed, food;

function dot(ctx,x,y,r,colour) {
  ctx.fillStyle = colour;
  ctx.beginPath();
  ctx.arc(x,y,r,0,Math.PI*2);
  ctx.fill();
}
function draw(ctx,side,t,between) {
  const frame = run.frames[t][side], next = run.frames[Math.min(t+1,180)][side];
  ctx.setTransform(2,0,0,2,0,0);
  ctx.clearRect(0,0,540,330);
  const bg = ctx.createRadialGradient(245,165,10,245,165,340);
  bg.addColorStop(0,side ? '#112e41' : '#103139');
  bg.addColorStop(1,'#081924');
  ctx.fillStyle = bg;
  ctx.fillRect(0,0,540,330);
  for (let x=10;x<540;x+=17) {
    for(let y=10;y<330;y+=17) dot(ctx,x,y,.8,'#739ba83e');
  }
  for(const [x,y] of frame.pellets) {
    dot(ctx,x,y,4,'#ffd68816');
    dot(ctx,x,y,1.9,'#ffd27f');
  }
  frame.coords.forEach(([x,y,hp],i) => {
    if (!hp) return;
    const [nx,ny] = next.coords[i];
    x += between*(nx-x);
    y += between*(ny-y);
    if ($('trails').checked) {
      ctx.lineWidth = 2;
      ctx.lineCap = 'round';
      ctx.strokeStyle = i<24 ? '#82ffcc38' : '#be9cff52';
      ctx.beginPath();
      for (let j=Math.max(0,t-8);j<=t;j++) {
        const [px,py]=run.frames[j][side].coords[i];
        ctx.lineTo(px,py);
      }
      ctx.lineTo(x,y);
      ctx.stroke();
    }
    if(i<24) {
      const r=5+hp/25;
      dot(ctx,x,y,r+4,'#42dfa215');
      dot(ctx,x,y,r,'#1c5550');
      ctx.lineWidth=1.5;
      ctx.strokeStyle='#7becbb';
      ctx.stroke();
      dot(ctx,x-1,y-.5,2.7,'#96facd');
      dot(ctx,x+3,y+3,1.2,'#55b69d');
    } else {
      ctx.save();
      ctx.translate(x,y);
      ctx.rotate(Math.PI/4);
      ctx.fillStyle='#be9cff';
      ctx.fillRect(-6,-6,12,12);
      ctx.fillStyle='#593e87';
      ctx.fillRect(-2,-2,4,4);
      ctx.restore();
    }
  });
  const key = side ? 'b' : 'a';
  $(key+'Active').textContent = frame.active+' active';
  $(key+'Points').textContent = frame.points.toLocaleString('en-GB');
  $(key+'Food').textContent = frame.pellets.length;
}
function render() {
  const tick=Math.floor(position);
  contexts.forEach((ctx,i)=>draw(ctx,i,tick,reduced.matches ? 0 : position-tick));
  $('seek').value=tick;
  $('time').textContent=`Step ${tick} / 180`;
  $('cursor').setAttribute('d',`M${tick*1000/180} 0v65`);
  const diff=run.frames[tick][0].active-run.frames[tick][1].active;
  $('difference').textContent=diff===0 ? 'A and B are level' :
    `${diff>0?'A':'B'} has ${Math.abs(diff)} more active ${Math.abs(diff)===1?'circle':'circles'}`;
  $('step').disabled = tick === 180;
  $('play').textContent=playing ? 'Ⅱ  Pause' : tick===180 ? '▶  Replay' : '▶  Play';
}
function stop() {
  playing=false;
  cancelAnimationFrame(raf);
}
function advance(now) {
  if(!playing) return;
  position=Math.min(180,position + Math.min(now-previous,200)*Number($('speed').value)/115);
  previous=now;
  if(position===180) stop();
  render();
  if(playing) raf=requestAnimationFrame(advance);
}
function setup() {
  stop();
  seed=Number($('seed').value);
  food=Number($('food').value);
  run=experiment(seed,food);
  $('scenario').textContent=`Seed ${seed} · ${food} pellets per world`;
  ['lineA','lineB'].forEach((key,side) => {
    const path=run.frames.map((pair,i)=>
      `${i===0?'M':'L'}${i*1000/180} ${60-pair[side].active*55/24}`).join(' ');
    $(key).setAttribute('d',path);
  });
  position=0;
  render();
}
$('settings').onsubmit=e=>{ e.preventDefault(); setup(); };
$('shuffle').onclick=()=>{
  $('seed').value=Math.floor(Math.random()*1000000);
  $('settings').requestSubmit();
};
$('play').onclick=()=>{
  if(playing) stop();
  else {
    if(position===180) position=0;
    previous=performance.now();
    playing=true;
    raf=requestAnimationFrame(advance);
  }
  render();
};
$('reset').onclick=()=>{ stop(); position=0; render(); };
$('step').onclick=()=>{ stop(); position=Math.min(180,Math.floor(position)+1); render(); };
$('seek').oninput=e=>{ stop(); position=Number(e.target.value); render(); };
$('trails').onchange=render;
$('help').onclick=()=>{ stop(); render(); $('guide').showModal(); };
$('dismiss').onclick=()=>$('guide').close();
$('download').onclick=()=>{
  const link=document.createElement('a');
  link.href=URL.createObjectURL(new Blob([run.csv],{type:'text/csv'}));
  link.download=`biosphere-${seed}-${food}.csv`;
  link.click();
  setTimeout(()=>URL.revokeObjectURL(link.href),30000);
};
setup();
