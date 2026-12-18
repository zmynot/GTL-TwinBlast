from pathlib import Path
import subprocess,zipfile,os
os.chdir(Path(__file__).resolve().parent)
cp=Path('build/cp.txt').read_text('utf8').split('"')[1]
p=subprocess.run([r'C:\Program Files\Java\jdk-17\bin\javac.exe','-proc:none','-classpath',cp,'-d','build/check','Check.java'])
if p.returncode:exit(p.returncode)
with zipfile.ZipFile('test-v12/mods/check.jar','w') as z:
 z.write('resources/pack.mcmeta','pack.mcmeta')
 z.writestr('META-INF/mods.toml','modLoader="javafml"\nloaderVersion="[47,)"\nlicense="MIT"\n[[mods]]\nmodId="twincheck"\nversion="1"\n')
 for f in Path('build/check').rglob('*.class'):z.write(f,f.relative_to('build/check'))
