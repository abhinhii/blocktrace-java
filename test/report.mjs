import { readFileSync } from 'node:fs';
import { strict as assert } from 'node:assert';
import { webcrypto } from 'node:crypto';
import { runInNewContext } from 'node:vm';

const html = readFileSync('report.html','utf8');
const script = html.split('<script>')[1].split('</script>')[0];
const logic = script.slice(0,script.indexOf('const get =')) +
  script.slice(script.indexOf('async function verify'),script.indexOf('let revision'));
const {blocks,verify} = runInNewContext(logic + '\n({blocks,verify})', {crypto:webcrypto,TextEncoder});
assert.equal(JSON.stringify(blocks),JSON.stringify(JSON.parse(readFileSync('chain.json','utf8'))));
for (const [i,b] of blocks.entries()) {
  assert.equal((await verify(b,i,b.data)).error,'');
  assert.equal((await verify(b,i,b.data+'!')).error,'Hash mismatch');
}
console.log('PASS report hashes and tamper detection for '+blocks.length+' blocks');
