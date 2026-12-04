# Host-only differential harness. No network, real telemetry or runtime attachment.
import ctypes as c, pathlib, subprocess as s, tempfile, random, datetime
root=pathlib.Path(__file__).resolve().parent
with tempfile.TemporaryDirectory() as tmp:
 p=pathlib.Path(tmp)
 def run(*a): return s.check_output(a,cwd=p,text=True)
 run('cc','-std=c11','-O2','-Wall','-Wextra','-Werror','-ffreestanding','-fno-builtin','-c',str(root/'shield.c'),'-o','shield.o')
 assert not run('nm','-u','shield.o').strip()
 run('cc','-shared','-fPIC','-O2','-ffreestanding','-fno-builtin',str(root/'shield.c'),'-o','shield.so')
 lib=c.CDLL(str(p/'shield.so'))
 class Arena(c.Structure): _fields_=[('slab',c.c_ubyte*4096),('head',c.c_uint32),('count',c.c_uint32),('dropped',c.c_uint64)]
 B=c.c_ubyte*64; a=Arena();lib.rts_init(c.byref(a));rng=random.Random(42)
 # Shared Java fixture protocol uses hex lines and prints status + queue outcomes.
 (p/'Probe.java').write_text('''import java.io.*; public class Probe { public static void main(String[] x)throws Exception { Shield q=new Shield(); BufferedReader r=new BufferedReader(new InputStreamReader(System.in)); String l; while((l=r.readLine())!=null){ if(l.equals("P")){byte[] b=new byte[64];int k=q.pop(b);System.out.print(k);for(byte v:b)System.out.printf("%02x",v&255);System.out.println();}else if(l.startsWith("D ")){String[] z=l.split(" ");System.out.println(Shield.epochDay(Integer.parseInt(z[1]),Integer.parseInt(z[2]),Integer.parseInt(z[3])));}else{byte[] b=new byte[64];for(int i=0;i<64;i++)b[i]=(byte)Integer.parseInt(l.substring(2*i,2*i+2),16);System.out.println(q.push(b));}}System.out.println(q.count()+" "+q.dropped());}}''')
 run('javac','-d',str(p),str(root/'Shield.java'),'Probe.java')
 commands=[];expected=[];queue=[];drops=0;valid_count=0;invalid_count=0;pop_count=0
 for i in range(12000):
  if i%5==0:
   commands.append('P');b=B();k=lib.rts_pop(c.byref(a),b,64);want=queue.pop(0) if queue else None;assert k==(0 if want is not None else 1);assert bytes(b)==(want or bytes(64));expected.append(str(k)+bytes(b).hex());pop_count+=1;continue
  b=bytearray(64);b[:4]=b'RTS1';b[4]=i%5;b[8:16]=i.to_bytes(8,'little');b[16:24]=i.to_bytes(8,'little')
  if b[4]==1:b[5]=1;b[24:32]=(100).to_bytes(8,'little');b[32:40]=(50).to_bytes(8,'little');b[40:48]=(200).to_bytes(8,'little')
  bad=i%3==0
  if bad:b[48+rng.randrange(16)]=1
  raw=bytes(b);commands.append(raw.hex());k=lib.rts_push(c.byref(a),B.from_buffer_copy(raw),64)
  if bad:assert k==-1;invalid_count+=1
  elif len(queue)==63:assert k==1;drops+=1;valid_count+=1
  else:assert k==0;queue.append(raw);valid_count+=1
  expected.append(str(k))
 for y,m,d in [(1,1,1),(1900,2,29),(2000,2,29),(1970,1,1),(1969,12,31),(9999,12,31)]+[(rng.randrange(1,10000),rng.randrange(1,13),rng.randrange(1,32)) for _ in range(4000)]:
  commands.append(f'D {y} {m} {d}')
  try: day=(datetime.date(y,m,d)-datetime.date(1970,1,1)).days
  except ValueError:day=-(2**63)
  expected.append(str(day))
 assert a.count==len(queue) and a.dropped==drops
 expected.append(f'{len(queue)} {drops}')
 output=s.check_output(['java','-cp',str(p),'Probe'],input='\n'.join(commands)+'\n',text=True).splitlines()
 assert output==expected
 print(f'PASS_SCOPED operations=12000 valid={valid_count} invalid={invalid_count} pops={pop_count} drops={drops} calendar=4006 undefined_symbols=0 arena_native_bytes={c.sizeof(Arena)}')
