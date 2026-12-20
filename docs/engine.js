/* Exact integer mirror of the Java scene. test/parity.js checks every CSV row. */
(function (root) {
  'use strict';
  function sequence(seed) {
    return n => {
      seed = Math.imul(1664525, seed) + 1013904223;
      return (seed >>> 8) % n;
    };
  }
  function world(seed, count, grouped) {
    const rng = sequence(seed);
    const pellets = Array.from({length:count}, (_,i) => {
      const x = 12 + rng(517), y = 12 + rng(307);
      return grouped ? [(i%2 ? 405 : 135) + Math.trunc((x-270)/3),
        (i%4 < 2 ? 85 : 245) + Math.trunc((y-165)/3)] : [x,y];
    });
    const agents = Array.from({length:28}, (_,i) => {
      const move = sequence(seed + (i+1)*7919);
      return { x:14+move(513), y:14+move(303), dx:(2+move(4))*(move(2)?1:-1),
        dy:(2+move(4))*(move(2)?1:-1), hp:i<24?100:50, circle:i<24, move };
    });
    function step() {
      for (const a of agents) {
        if (!a.hp) continue;
        const x = a.x+a.dx+a.move(7)-3, y = a.y+a.dy+a.move(7)-3;
        if (x<10 || x>530) a.dx *= -1;
        if (y<10 || y>320) a.dy *= -1;
        a.x = Math.min(530,Math.max(10,x));
        a.y = Math.min(320,Math.max(10,y));
        if (!a.circle) continue;
        const pos = pellets.findIndex(([px,py]) => (px-a.x)**2+(py-a.y)**2<=196);
        if (pos>=0) {
          pellets.splice(pos,1);
          a.hp = Math.min(100,a.hp+20);
        } else a.hp--;
      }
    }
    function frame() {
      const active = agents.filter(a=>a.circle && a.hp);
      return { coords:agents.map(a=>[a.x,a.y,a.hp]), pellets:pellets.slice(),
        active:active.length, points:active.reduce((sum,a)=>sum+a.hp,0) };
    }
    return {step,frame};
  }
  function experiment(seed, count) {
    if (!Number.isInteger(seed) || seed<0 || seed>999999 || !Number.isInteger(count) || count<0 || count>400)
      throw new RangeError('Choose seed 0–999999 and pellets 0–400.');
    const a=world(seed,count,false), b=world(seed,count,true);
    const frames=[], csv=['tick,scattered_active,clustered_active,scattered_points,clustered_points,scattered_food,clustered_food'];
    for(let i=0;i<=180;i++) {
      if(i) {a.step(); b.step();}
      const l=a.frame(), r=b.frame();
      frames.push([l,r]);
      csv.push([i,l.active,r.active,l.points,r.points,l.pellets.length,r.pellets.length].join(','));
    }
    return {frames, csv:csv.join('\n')+'\n'};
  }
  if (typeof module !== 'undefined') module.exports = experiment;
  else root.experiment = experiment;
})(globalThis);
