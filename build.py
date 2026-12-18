from pathlib import Path
import os,sys,zipfile,json,subprocess
root=Path(__file__).resolve().parent
game=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else Path.cwd()
os.chdir(root)
jdk=Path(os.environ.get('TWIN_JDK',r'C:\Program Files\Java\jdk-17'))/'bin'
tmp=root/'build'
tmp.mkdir(exist_ok=True)
os.environ['TEMP']=os.environ['TMP']=str(tmp)
libs=list((game.parent.parent/'libraries').rglob('*.jar'))
mods=list((game/'mods').glob('*.jar'))
gt=next(f for f in mods if f.name=='gtceu-1.20.1-1.4.4.jar')
with zipfile.ZipFile(gt) as z:
 for n in z.namelist():
  if n.endswith('.jar'):
   dest=tmp/Path(n).name
   dest.write_bytes(z.read(n))
   libs.insert(0,dest)
cp=[gt]+[f for f in mods if f.name.startswith('ldlib')]+sorted(libs,key=lambda x:0 if x.name=='forge-1.20.1-47.3.7-client.jar' else 1)
cp=[f for f in cp if not f.name.endswith(('-slim.jar','-extra.jar'))]
(tmp/'cp.txt').write_text('-classpath "'+';'.join(f.as_posix() for f in cp)+'"',encoding='utf8')
def run(tool,*args):
 subprocess.run([jdk/(tool+'.exe'),*args],check=True)
run('javac','-proc:none','-encoding','UTF-8','--release','17','-classpath',';'.join(str(f) for f in cp),'-d','build/classes',*Path('src').glob('*.java'))
run('java','-ea','-cp','build/classes','twinblast.Tests')
jar=Path('dist/twinblast-1.3.0.jar')
with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as z:
 for folder in [Path('build/classes'),Path('resources')]:
  for f in folder.rglob('*'):
   if f.is_file() and not f.name.startswith('Tests'):
    if f.suffix in ['.json','.mcmeta']:json.loads(f.read_text('utf8'))
    z.write(f,f.relative_to(folder))
with zipfile.ZipFile(jar) as z:
 assert z.testzip() is None and 'META-INF/mods.toml' in z.namelist()
print(jar.resolve())
