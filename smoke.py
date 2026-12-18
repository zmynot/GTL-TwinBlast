import json,shutil,subprocess,os,sys
from pathlib import Path
g=Path.cwd(); main=g.parent.parent
r=Path(__file__).resolve().parent
d=r/'test-v12'; (d/'mods').mkdir(parents=True,exist_ok=True)
a=json.loads(next(g.glob('GTL*.json')).read_text('utf-8-sig'))
for f in [*g.glob('mods/*jei-1.20.1-forge*.jar'),*g.glob('mods/gtceu*.jar'),*g.glob('mods/ldlib*.jar'),*r.glob('dist/twinblast-1.2.0.jar')]:shutil.copyfile(f,d/'mods'/f.name)
libs=main/'libraries'
cp={}
for l in a['libraries']:
 v=l['name'].split(':')
 if 'natives-' in l['name'] and not l['name'].endswith('natives-windows'):continue
 f=libs/v[0].replace('.','/')/v[1]/v[2]/('-'.join(v[1:])+'.jar')
 if f.exists():cp[(v[1],*v[3:])]=f
shutil.copyfile(next(g.glob('GTL*.jar')),d/'client.jar')
args=['-Xmx3G','-Djava.io.tmpdir='+str(r/'build'),'-Dforge.logging.console.level=info']
for x in a['arguments']['jvm'][-16:]:args.append(x.replace('$'+'{library_directory}',libs.as_posix()).replace('$'+'{version_name}','client').replace('$'+'{classpath_separator}',';'))
args+=['-cp',';'.join(map(str,[*cp.values(),d/'client.jar'])),a['mainClass'],'--username','TwinTest','--version','client','--gameDir',str(d),'--assetsDir',str(main/'assets'),'--assetIndex','5','--uuid','00000000000000000000000000000001','--accessToken','0','--userType','legacy','--width','854','--height','480',*a['arguments']['game'][-10:]]
with (d/'run.log').open('w') as out:
 p=subprocess.Popen([r'C:\Program Files\Java\jdk-17\bin\java.exe',*args],cwd=d,stdout=out,stderr=out,creationflags=subprocess.CREATE_NO_WINDOW)
 (d/'pid').write_text(str(p.pid))
 p.wait()
