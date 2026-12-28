from concurrent.futures import ThreadPoolExecutor
from urllib.request import urlopen
from urllib.parse import unquote,urlparse
from pathlib import Path
import subprocess as sp, hashlib,sys
def package(line):
    uri,name,n,sig=line.split()
    path=unquote(urlparse(uri.strip("'")).path)
    for host in ["mirrors.ustc.edu.cn", "mirrors.aliyun.com", "ports.ubuntu.com"]:
        try:
            with urlopen("https://"+host+path, timeout=30) as f: data=f.read()
            algo,digest=sig.split(":")
            if len(data)!=int(n) or hashlib.new(algo.lower(),data).hexdigest()!=digest: raise ValueError("bad checksum")
            print("verified",name,flush=True)
            return data
        except Exception as e: print(name,host,str(e),flush=True)
    return None
lines=sp.check_output(["apt-get","--print-uris","download"]+sys.argv[1:],text=True).strip().splitlines()
missing=[]
with ThreadPoolExecutor(5) as pool:
    for line,data in zip(lines,pool.map(package,lines)):
        if data is None: missing.append(line.split()[1]); continue
        sp.run(["dpkg-deb","-x","-","."],input=data,check=True)
if missing: sys.exit("missing: "+str(missing))
for link in Path("usr/lib/jvm").rglob("*"):
    if link.is_symlink() and str(link.readlink()).startswith("/etc/java-"):
        target=Path.cwd()/str(link.readlink())[1:]
        if target.exists(): link.unlink(); link.symlink_to(target)
