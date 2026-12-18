"""Check the evidence from the isolated Forge world against the release JAR."""
from pathlib import Path
from hashlib import sha256
import zipfile,re
p=Path(__file__).resolve().parent
jar=p/'dist/twinblast-1.2.0.jar'
client=p/'test-v12'
assert jar.read_bytes()==(client/'mods'/jar.name).read_bytes()
with zipfile.ZipFile(jar) as z:
 assert z.testzip() is None
 assert not any('check' in n.lower() or 'Tests' in n for n in z.namelist())
log=(client/'run.log').read_text('utf8',errors='replace')
checks=['recipe Optional[net.minecraft.world.item.crafting.ShapedRecipe','auto=true','formed=true check=true err=null','low temp=9000 result=null','oxygen=0 result=1200 ticks 2 lanes 264 EU/t','oxygen=299 result=1200 ticks 2 lanes 264 EU/t','oxygen=300 result=600 ticks 2 lanes 264 EU/t','remaining=0','io=true true output=2 gold_ingot']
for layout in ['standard','dual']:
 section=log.split('CHECK layout='+layout)[1].split('CHECK layout=')[0]
 for line in checks[1:]:assert 'CHECK '+line in section,(layout,line)
assert 'CHECK '+checks[0] in log
assert 'CHECK reject' not in log and 'CHECK mismatch' not in log
previews=[line for line in log.splitlines() if line.startswith("CHECK preview=")]
assert len(previews)>=2
for line in previews:
 assert sum(map(int,re.findall(r"}=(\d+)",line)))==60,line
 assert "coil_block}=26" in line and "mv_energy_input_hatch}=2" in line and "mv_muffler_hatch}=2" in line
evidence=[x.split(' {com.')[0] for x in log.splitlines() if x.startswith('CHECK ') and 'direct=' not in x]
(p/'test-results.txt').write_text('SHA256 '+sha256(jar.read_bytes()).hexdigest()+'\n'+'\n'.join(evidence)+'\n','utf8')
print('Verified',jar)