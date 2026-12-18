from pathlib import Path
import hashlib,zipfile,re
p=Path(__file__).resolve().parent
d=p/"test-v13"
jar=p/"dist/twinblast-1.3.0.jar"
assert jar.read_bytes()==(d/"mods"/jar.name).read_bytes()
log=(d/"run.log").read_text("utf8",errors="replace")
lines=[l for l in log.splitlines() if l.startswith(("RUN ","UI "))]
for i,n in enumerate([2,8,8,16,32]):
 rows=[l for l in lines if l.startswith(f"RUN {i} ")]
 assert any("t=120 " in l and "IDLE" in l for l in rows),i
 if i:assert any("t=160 " in l and "IDLE" in l for l in rows),i
 assert any(f"out={n} aluminium_ingot" in l for l in rows),i
 assert any(f"x{n} EU=" in l for l in rows),i
for i,ticks in enumerate([442,296,74]):
 assert any(l.startswith(f"RUN {i} ") and f"/{ticks} " in l for l in lines)
report=p/"test-1.3.0.txt"
report.write_text("SHA256 "+hashlib.sha256(jar.read_bytes()).hexdigest()+chr(10)+chr(10).join(l for l in lines if "UI " in l or re.search(r"t=(120|160|200|280|360|480|600) ",l)),"utf8")
with zipfile.ZipFile(p/"TwinBlast-1.3.0.zip","w",zipfile.ZIP_DEFLATED) as z:
 for a in [jar,report,next(p.glob("*.md"))]:z.write(a,a.name)
print("Verified")
