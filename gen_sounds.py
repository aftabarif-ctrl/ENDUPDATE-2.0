"""Synthesises the new sound effects and the two boss music loops."""
import numpy as np, subprocess, json, os
ROOT=os.environ.get("MODROOT",os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); AS=f"{ROOT}/src/main/resources/assets/voidguillotine"
SR=32000; rng=np.random.default_rng(5)
def t(d): return np.arange(int(d*SR))/SR
def sweep(f0,f1,d): f=np.geomspace(f0,f1,int(d*SR)); return np.sin(2*np.pi*np.cumsum(f)/SR)
def noise(d,smooth=1):
    n=rng.uniform(-1,1,int(d*SR))
    return np.convolve(n,np.ones(smooth)/smooth,"same")*np.sqrt(smooth) if smooth>1 else n
def env(x,a=0.005,rel=None):
    n=len(x); e=np.ones(n); na=max(1,int(a*SR)); e[:na]=np.linspace(0,1,na)
    e*=np.exp(-np.linspace(0,rel or 5,n)); e[-200:]*=np.linspace(1,0,200); return x*e
def save(name,x,ch=1):
    x=x/max(1e-9,np.abs(x).max())*0.85
    p=subprocess.run(["ffmpeg","-y","-loglevel","error","-f","f32le","-ar",str(SR),"-ac",str(ch),"-i","-","-c:a","libvorbis","-q:a","3",f"{AS}/sounds/{name}.ogg"],input=x.astype(np.float32).tobytes(),check=True)
save("dash",env(noise(.35,6)*np.sin(np.pi*t(.35)/.35)+0.5*sweep(900,200,.35),.02,3))
save("rupture",env(sweep(1400,60,.6)+noise(.6,3)*0.7+0.5*sweep(2800,700,.6)))
save("sweep",env(noise(.4,10)*np.sin(np.pi*t(.4)/.4)**2+0.3*sweep(500,150,.4),.01,2))
save("orb",env(sweep(320,900,.4)*(1+0.5*np.sin(2*np.pi*30*t(.4))),.03,3))
save("block_shard",env(sum(np.sin(2*np.pi*f*t(.4)) for f in (1760,2637,3520))+noise(.4)*0.4,.001,8))
save("regen",env(sweep(600,1200,.5)+0.4*sweep(900,1800,.5),.15,3))
r=t(2.2); save("roar",env((sum(np.sin(2*np.pi*f*r+3*np.sin(2*np.pi*7*r))/(i+1) for i,f in enumerate((55,82,110,165)))+noise(2.2,14)*0.8)*np.minimum(1,r*5),.1,3))
save("teleport",env(sweep(2000,90,.45)*(1+np.sin(2*np.pi*55*t(.45)))+noise(.45,4)*.3,.01,3))
save("spike",env(noise(.3,2)*0.8+sweep(180,60,.3)+0.4*sweep(2200,1400,.3),.001,6))
s=t(1.0); save("singularity",env(np.sin(2*np.pi*48*s)+np.sin(2*np.pi*51*s)+0.4*noise(1.0,40)+0.2*sweep(200,600,1.0),.2,2))
save("slam",env(sweep(140,28,1.1)*1.4+noise(1.1,25)*0.9,.002,5))
d=t(5.5); save("death",env(sweep(220,30,5.5)*(1+.6*np.sin(2*np.pi*(3+d*3)*d))+0.5*sweep(880,55,5.5)+noise(5.5,20)*(d/5.5),.05,2))

def music(name,bpm,intense):
    beat=60/bpm; bars=16; total=int(bars*4*beat*SR); mix=np.zeros((total,2))
    def put(x,at,gain,pan=0.0):
        i=int(at*SR); idx=(np.arange(len(x))+i)%total   # wrap tails so the loop is seamless
        np.add.at(mix[:,0],idx,x*gain*(1-pan)); np.add.at(mix[:,1],idx,x*gain*(1+pan))
    f=lambda n: 440*2**((n-69)/12)
    def saw(fr,d): x=t(d); return sum(np.sin(2*np.pi*fr*k*x)/k for k in range(1,9))
    def choir(fr,d):
        x=t(d); v=0.006*np.sin(2*np.pi*5.2*x)
        y=sum(np.sin(2*np.pi*fr*det*k*x+k*fr*v)/k**1.6 for det in (0.996,1.0,1.005) for k in (1,2,3,4))
        a=int(.25*SR); e=np.ones(len(x)); e[:a]=np.linspace(0,1,a); e[-a:]=np.linspace(1,0,a); return y*e
    chords=[(38,[62,65,69]),(34,[58,62,65]),(31,[55,58,62]),(33,[57,61,64])]  # Dm Bb Gm A
    motif=[74,77,76,74,81,79,77,76, 74,72,74,77,76,73,74,69]
    for bar in range(bars):
        root,tri=chords[(bar//2)%4]; at=bar*4*beat
        for n_ in tri: put(choir(f(n_),4*beat),at,0.035 if bar<4 and not intense else 0.05,(n_%3-1)*0.4)
        for i in range(8):
            put(env(saw(f(root+(12 if i%4==3 else 0)),beat*.48),.005,2.5),at+i*beat/2,0.13)
        for b in range(4):
            if b in (0,2) or intense: put(env(sweep(130,42,.3),.001,6),at+b*beat,0.55)
            if b in (1,3): put(env(noise(.22,2)+sweep(220,160,.22),.001,7),at+b*beat,0.22)
            for h in range(4 if intense else 2): put(env(noise(.05),.001,8),at+b*beat+h*beat/(4 if intense else 2),0.06,0.5)
        if bar%4==3:
            for i in range(6): put(env(sweep(180-i*18,50,.25),.001,5),at+2.5*beat+i*beat/4,0.35,(i-3)/5)
        if bar>=4 or intense:
            for i in range(2):
                n_=motif[(bar*2+i)%16]
                put(env(saw(f(n_),beat*1.9),.03,2),at+i*2*beat,0.07,-0.25)
                if bar>=8: put(env(saw(f(n_+12),beat*1.9),.05,2),at+i*2*beat+beat/2,0.03,0.5)
        if intense:
            for i in range(16): put(env(saw(f(tri[i%3]+12),beat/4),.002,4),at+i*beat/4,0.05,0.6 if i%2 else -0.6)
    save(name,np.tanh(mix*1.1).reshape(-1),2)
music("music_boss",112,False); music("music_enraged",140,True)

p=f"{AS}/sounds.json"; s=json.load(open(p))
for n_,sub in (("dash","Phase Step"),("rupture","Void ruptures"),("sweep","Blade sweeps"),("orb","Void orb fires"),("block_shard","Shard blocks"),("regen","Shard reforms"),
               ("roar","Executioner roars"),("teleport","Something blinks"),("spike","Void spike erupts"),("singularity","Singularity pulls"),("slam","Ground shatters"),("death","Executioner falls")):
    s[n_]={"subtitle":f"subtitles.voidguillotine.{n_}","sounds":[f"voidguillotine:{n_}"]}
for n_ in ("music_boss","music_enraged"): s[n_]={"sounds":[{"name":f"voidguillotine:{n_}","stream":True}]}
json.dump(s,open(p,"w"),indent=1)
p=f"{AS}/lang/en_us.json"; lang=json.load(open(p))
for n_,v in s.items():
    if "subtitle" in v and n_ in ("dash","rupture","sweep","orb","block_shard","regen","roar","teleport","spike","singularity","slam","death"):
        lang[v["subtitle"]]={"dash":"Phase Step","rupture":"Void ruptures","sweep":"Blade sweeps","orb":"Void orb fires","block_shard":"Shard blocks","regen":"Shard reforms","roar":"Executioner roars","teleport":"Something blinks","spike":"Void spike erupts","singularity":"Singularity pulls","slam":"Ground shatters","death":"Executioner falls"}[n_]
json.dump(lang,open(p,"w"),indent=2)
