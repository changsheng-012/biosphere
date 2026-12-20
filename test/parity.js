const assert = require('node:assert/strict');
const {execFileSync} = require('node:child_process');
const experiment = require('../docs/engine.js');
for (const [seed,food] of [[42,144],[0,0],[999999,400],[152,60],[376,200],[33,1]]) {
  const csv = execFileSync('java',['-cp',process.argv[2]||'out','com.biosphere.core.BioSphereApp','--csv',seed,food].map(String),{encoding:'utf8'});
  assert.equal(experiment(seed,food).csv,csv);
  console.log('181 rows match Java for seed',seed,'with',food,'pellets');
}
assert.throws(()=>experiment(-1,20),RangeError);
assert.throws(()=>experiment(5,401),RangeError);
