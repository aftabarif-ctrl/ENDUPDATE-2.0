"""Single source of truth for entity models: emits Java, textures and preview renders."""
import math, random, os, json
import numpy as np
from PIL import Image

ROOT = os.environ.get("MODROOT", os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TEX = f"{ROOT}/src/main/resources/assets/voidguillotine/textures/entity"

# material: (base, light, dark, style)
MATS = {
  "plate":  ((34,26,52),(74,58,108),(14,10,24),"plate"),
  "trim":   ((92,62,140),(170,128,228),(46,28,76),"plate"),
  "bone":   ((168,158,188),(226,218,240),(96,86,120),"noise"),
  "cloth":  ((30,12,46),(58,26,86),(12,4,20),"cloth"),
  "under":  ((18,14,28),(34,28,50),(8,6,14),"noise"),
  "blade":  ((44,34,70),(128,96,190),(16,10,30),"blade"),
  "core":   ((190,90,255),(250,220,255),(104,30,190),"glow"),
  "eye":    ((214,120,255),(255,240,255),(150,60,230),"glow"),
  "edge":   ((170,80,250),(240,196,255),(96,34,180),"glow"),
  "stone":  ((48,38,66),(86,72,112),(22,16,34),"rock"),
}

def P(name, pivot=(0,0,0), cubes=(), rot=(0,0,0), children=()):
    return dict(name=name, pivot=pivot, cubes=list(cubes), rot=rot, children=list(children))
def C(x,y,z,w,h,d,mat): return (x,y,z,w,h,d,mat)

def executioner():
    # y grows downward, ground is y=24. About 3.6 blocks tall.
    def leg(side):
        s = 1 if side=="left" else -1
        return P(f"{side}_leg",(5*s,-2,0),[C(-3,-1,-3,6,13,6,"plate"),C(-3.5,3,-3.5,7,3,7,"trim")],children=[
            P(f"{side}_shin",(0,12,0),[C(-2.5,0,-2.5,5,12,5,"under"),C(-3,3,-3.5,6,9,3,"plate"),
              C(-3.5,11,-5,7,3,8,"plate"),C(-1,0,-4,2,4,1,"edge")])])
    def arm(side):
        s = 1 if side=="left" else -1
        cubes=[C(-3,-2,-3,6,12,6,"under"),C(-5+1*s,-6,-5,10,7,10,"plate"),C(-4+2*s,-8,-4,8,2,8,"trim"),
               C(-1+4*s,-14,-1,2,6,2,"bone"),C(-1+6*s,-11,-1,2,4,2,"bone")]
        hand=[C(-3,0,-3,6,11,6,"plate"),C(-3.5,2,-3.5,7,3,7,"trim"),C(-2.5,11,-2.5,5,4,5,"under")]
        kids=[]
        if side=="right":
            kids=[P("blade",(0,13,0),rot=(30,0,0),cubes=[C(-1,-1,-6,2,2,12,"under"),C(-1.5,-1.5,5,3,3,3,"core"),
                C(-1.5,-4,-9,3,8,3,"trim"),C(-0.5,-4,-34,1,8,25,"blade"),C(-1,-1,-32,2,2,23,"edge"),
                C(-0.5,-7,-34,1,3,6,"blade"),C(-0.5,-2,-40,1,4,6,"blade"),C(-0.5,4,-22,1,2,13,"edge")])]
        return P(f"{side}_arm",(12*s,-25,0),cubes,rot=(0,0,-8*s),children=[P(f"{side}_forearm",(0,10,0),hand,children=kids)])
    head = P("head",(0,-29,-1),[C(-5,-10,-5,10,10,10,"under"),C(-5.5,-11,-5.5,11,4,11,"plate"),
        C(-4,-6,-5.5,8,6,1,"bone"),C(-3.5,-5,-6,3,2,1,"eye"),C(0.5,-5,-6,3,2,1,"eye"),
        C(-6,-7,-4,1,7,8,"trim"),C(5,-7,-4,1,7,8,"trim")],children=[
        P("horn_left",(5,-9,0),[C(0,-2,-1.5,6,3,3,"bone"),C(4,-9,-1,3,8,2,"bone"),C(5,-13,-0.5,1,4,1,"edge")],rot=(0,0,-10)),
        P("horn_right",(-5,-9,0),[C(-6,-2,-1.5,6,3,3,"bone"),C(-7,-9,-1,3,8,2,"bone"),C(-6,-13,-0.5,1,4,1,"edge")],rot=(0,0,10)),
        P("crown",(0,-14,0),[C(-1,-5,-1,2,5,2,"core"),C(-6,-2,-1,2,3,2,"core"),C(4,-2,-1,2,3,2,"core")])])
    torso = P("torso",(0,-4,0),[C(-6,-9,-4,12,10,8,"under"),C(-7,-2,-4.5,14,3,9,"trim"),
        C(-10,-24,-6,20,15,12,"plate"),C(-11,-24,-6.5,8,7,13,"plate"),C(3,-24,-6.5,8,7,13,"plate"),
        C(-3,-20,-7,6,6,1,"core"),C(-5,-18,-6.6,2,2,1,"edge"),C(3,-18,-6.6,2,2,1,"edge"),
        C(-1,-14,-6.6,2,5,1,"edge"),C(-8,-27,-3,16,3,9,"trim"),C(-1.5,-22,6,3,12,2,"core")],children=[
        head, arm("left"), arm("right"),
        P("cape",(0,-25,7),[C(-10,0,0,20,14,1,"cloth")],rot=(8,0,0),children=[
            P("cape_mid",(0,14,0),[C(-9,0,0,18,12,1,"cloth")],rot=(6,0,0),children=[
                P("cape_end",(0,12,0),[C(-8,0,0,4,11,1,"cloth"),C(-2,0,0,4,14,1,"cloth"),C(4,0,0,4,9,1,"cloth")],rot=(5,0,0))])]),
        P("halo",(0,-30,11),[],children=[
            P(f"halo_{i}",(round(math.cos(a)*18,1),round(math.sin(a)*15,1),0),
              [C(-1.5,-5,-1,3,10,2,"blade"),C(-0.5,-7,-0.5,1,14,1,"edge")], rot=(0,0,round(math.degrees(a)+90)))
            for i,a in enumerate(math.radians(d) for d in (180,222,262,278,318,360))])])
    return P("root",(0,0,0),children=[P("body",(0,0,0),children=[torso, P("hips",(0,-3,0),[C(-7,0,-4.5,14,5,9,"plate"),C(-3,4,-5,6,9,1,"cloth")]), leg("left"), leg("right")])])

def warden():
    def fist(side):
        s = 1 if side=="left" else -1
        return P(f"{side}_fist",(17*s,2,-2),[C(-5,-2,-5,10,10,10,"stone"),C(-6,1,-6,12,3,12,"trim"),
            C(-4,8,-4,3,4,3,"stone"),C(1,8,-4,3,4,3,"stone"),C(-4,8,1,3,4,3,"stone"),C(1,8,1,3,4,3,"stone"),
            C(-1.5,-6,-1.5,3,4,3,"core")])
    return P("root",(0,0,0),children=[P("body",(0,0,0),[C(-9,-10,-6,18,14,12,"stone"),C(-10,-11,-7,20,4,14,"trim"),
        C(-3,-5,-7,6,6,1,"core"),C(-7,4,-4,14,4,8,"stone"),C(-4,8,-3,8,4,6,"stone"),C(-2,12,-2,4,4,4,"edge"),
        C(-9,-16,2,4,6,4,"core"),C(5,-18,1,3,8,3,"core"),C(-2,-14,4,3,4,3,"core")],children=[
        P("head",(0,-11,-2),[C(-6,-8,-5,12,8,10,"stone"),C(-4,-5,-5.5,8,2,1,"eye"),C(-7,-9,-6,14,2,12,"trim"),
           C(-8,-13,-1,2,7,2,"bone"),C(6,-13,-1,2,7,2,"bone")]),
        fist("left"), fist("right"),
        P("ring",(0,-2,0),[],children=[P(f"plate_{i}",(0,0,0),[C(-3,-2,-15,6,7,2,"trim"),C(-1,0,-15.5,2,2,1,"core")],rot=(0,i*90+45,0)) for i in range(4)])])])

def shard():
    return P("root",children=[P("shard",(0,0,0),[C(-1.5,-5,-1.5,3,10,3,"blade"),C(-0.5,-8,-0.5,1,3,1,"edge"),
        C(-0.5,5,-0.5,1,3,1,"edge"),C(-2,-1,-2,4,2,4,"core")])])
def spike():
    return P("root",children=[P("spike",(0,24,0),[C(-4,-10,-4,8,10,8,"blade"),C(-3,-18,-3,6,8,6,"blade"),
        C(-2,-25,-2,4,7,4,"trim"),C(-1,-31,-1,2,6,2,"edge"),C(4,-9,-2,3,9,3,"blade"),C(-7,-7,0,3,7,3,"blade")])])
def singularity():
    return P("root",children=[
        P("core",(0,0,0),[C(-6,-6,-6,12,12,12,"under"),C(-7,-2,-2,14,4,4,"core"),C(-2,-7,-2,4,14,4,"core"),C(-2,-2,-7,4,4,14,"core")]),
        P("ring_a",(0,0,0),[C(-2,-1,-18,4,1,6,"edge"),C(-2,-1,12,4,1,6,"edge"),C(-18,-1,-2,6,1,4,"edge"),C(12,-1,-2,6,1,4,"edge"),
                            C(-12,-1,-12,3,1,3,"core"),C(9,-1,9,3,1,3,"core"),C(-12,-1,9,3,1,3,"core"),C(9,-1,-12,3,1,3,"core")]),
        P("ring_b",(0,0,0),[C(-1,-13,-1,2,3,2,"edge"),C(-1,10,-1,2,3,2,"edge"),C(-13,-1,-1,3,2,2,"edge"),C(10,-1,-1,3,2,2,"edge")],rot=(40,0,30))])
def bolt():
    return P("root",children=[P("bolt",(0,0,0),[C(-3,-3,-3,6,6,6,"core"),C(-4,-1,-1,8,2,2,"edge"),C(-1,-4,-1,2,8,2,"edge"),C(-1,-1,-4,2,2,8,"edge")])])

MODELS = dict(executioner=(executioner,256,256), warden=(warden,256,128), shard=(shard,64,32),
              spike=(spike,128,64), singularity=(singularity,128,64), bolt=(bolt,64,32))

def walk(p):
    yield p
    for c in p["children"]: yield from walk(c)

def pack(tree, W, H):
    cubes=[]
    for p in walk(tree):
        for i,c in enumerate(p["cubes"]):
            w,h,d=(int(math.ceil(v)) for v in c[3:6])
            cubes.append([(p["name"],i), 2*(w+d), d+h, c])
    cubes.sort(key=lambda c:(-c[2],-c[1]))
    uv={}; used=np.zeros((H,W),bool)
    for key,rw,rh,c in cubes:
        found=False
        for y in range(H-rh+1):
            for x in range(W-rw+1):
                if not used[y:y+rh,x:x+rw].any():
                    used[y:y+rh,x:x+rw]=True; uv[key]=(x,y); found=True; break
            if found: break
        if not found: raise SystemExit(f"atlas too small {W}x{H} {key}")
    return uv

def faces_uv(u,v,w,h,d):
    return dict(up=(u+d,v,w,d), down=(u+d+w,v,w,d), west=(u,v+d,d,h), north=(u+d,v+d,w,h),
                east=(u+d+w,v+d,d,h), south=(u+2*d+w,v+d,w,h))

def paint(img, glow, rect, mat, rng, face):
    x0,y0,w,h = rect
    base,light,dark,style = MATS[mat]
    for j in range(h):
        for i in range(w):
            n = rng.uniform(-9,9); col=np.array(base,float)+n
            border = i==0 or j==0 or i==w-1 or j==h-1
            if style=="plate":
                col += (0.5-j/max(1,h-1))*16
                if j==0 or i==0: col=np.array(light,float)+n*.5
                elif j==h-1 or i==w-1: col=np.array(dark,float)+n*.4
                elif w>4 and h>4 and (i in (1,w-2)) and (j in (1,h-2)): col=np.array(light,float)
                elif rng.random()<0.05: col=np.array(dark,float)
            elif style=="cloth":
                col += math.sin(i*1.6)*7 - j*0.5
                if j>h-3 and rng.random()<0.35: col=np.array(dark,float)
            elif style=="blade":
                t = abs(i-(w-1)/2)/max(1,w/2)
                col = np.array(base,float)*(0.7+0.3*t)+n
                if border: col=np.array(light,float)+n
            elif style=="glow":
                cx,cy=(w-1)/2,(h-1)/2
                t=1-min(1,math.hypot((i-cx)/max(1,w/2),(j-cy)/max(1,h/2)))
                col=np.array(base,float)*(1-t)+np.array(light,float)*t+n
            elif style=="rock":
                col += rng.choice([-10,0,0,8])
                if border and rng.random()<.6: col=np.array(dark,float)+n
            rgb=tuple(int(max(0,min(255,c))) for c in col)
            img.putpixel((x0+i,y0+j), rgb+(255,))
            if style=="glow": glow.putpixel((x0+i,y0+j), rgb+(255,))
    # glowing circuit veins on armour and stone
    if style in ("plate","rock") and w>=5 and h>=6 and mat in ("plate","stone") and face in ("north","south","west","east") and rng.random()<0.55:
        i=rng.randrange(1,w-1)
        for j in range(1,h-1):
            if rng.random()<0.35: i=max(1,min(w-2,i+rng.choice([-1,1])))
            col=(168,88,244,255) if rng.random()<.8 else (232,190,255,255)
            img.putpixel((x0+i,y0+j),col); glow.putpixel((x0+i,y0+j),col)

def textures(name):
    fn,W,H = MODELS[name]; tree=fn(); uv=pack(tree,W,H); rng=random.Random(name)
    img=Image.new("RGBA",(W,H)); glow=Image.new("RGBA",(W,H))
    for p in walk(tree):
        for i,c in enumerate(p["cubes"]):
            u,v=uv[(p["name"],i)]; w,h,d=(int(math.ceil(a)) for a in c[3:6])
            for face,rect in faces_uv(u,v,w,h,d).items():
                paint(img,glow,rect,c[6],rng,face)
    os.makedirs(TEX,exist_ok=True)
    img.save(f"{TEX}/{name}.png"); glow.save(f"{TEX}/{name}_glow.png")
    return tree,uv,img,glow

def java(name):
    fn,W,H=MODELS[name]; tree=fn(); uv=pack(tree,W,H)
    f=lambda v: f"{float(v)}F"
    out=[]; n=[0]
    def emit(p,parent):
        n[0]+=1; var=f"p{n[0]}"
        cb="CubeListBuilder.create()"
        for i,c in enumerate(p["cubes"]):
            u,v=uv[(p["name"],i)]
            cb+=f"\n\t\t\t\t.texOffs({u}, {v}).addBox({', '.join(f(a) for a in c[:6])})"
        px,py,pz=p["pivot"]; rx,ry,rz=(math.radians(a) for a in p["rot"])
        pose=f"PartPose.offsetAndRotation({f(px)}, {f(py)}, {f(pz)}, {rx:.4f}F, {ry:.4f}F, {rz:.4f}F)"
        out.append(f'\t\tPartDefinition {var} = {parent}.addOrReplaceChild("{p["name"]}", {cb},\n\t\t\t\t{pose});')
        for ch in p["children"]: emit(ch,var)
    for ch in tree["children"]: emit(ch,"root")
    body="\n".join(out)
    return f"""\tpublic static LayerDefinition {name}() {{
\t\tMeshDefinition mesh = new MeshDefinition();
\t\tPartDefinition root = mesh.getRoot();
{body}
\t\treturn LayerDefinition.create(mesh, {W}, {H});
\t}}
"""

def rotm(rx,ry,rz):
    cx,sx,cy,sy,cz,sz=math.cos(rx),math.sin(rx),math.cos(ry),math.sin(ry),math.cos(rz),math.sin(rz)
    X=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]]); Y=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]]); Z=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return Z@Y@X

def render(name, path, yaw=25, pitch=10, pose=None, scale=6, size=(520,520), center_y=-8):
    tree,uv,img,glow=textures(name); tex=np.array(img); gl=np.array(glow)
    W,H=size; zbuf=np.full((H,W),1e9); out=np.zeros((H,W,3),np.uint8); out[:]=(120,132,150)
    view=rotm(math.radians(pitch),0,0)@rotm(0,math.radians(yaw),0)
    pose=pose or {}
    def quad(pts, rect, shade):
        x0,y0,w,h=rect
        if w<=0 or h<=0: return
        o,du,dv=pts
        s=[view@(p-np.array([0,center_y,0])) for p in (o,o+du,o+dv)]
        a=np.array([s[0][0]*scale+W/2, s[0][1]*scale+H/2]); e1=np.array([(s[1]-s[0])[0],(s[1]-s[0])[1]])*scale; e2=np.array([(s[2]-s[0])[0],(s[2]-s[0])[1]])*scale
        M=np.column_stack([e1,e2]); det=np.linalg.det(M)
        if abs(det)<1e-6: return
        corners=np.array([a,a+e1,a+e2,a+e1+e2]); mn=np.maximum(np.floor(corners.min(0)),0).astype(int); mx=np.minimum(np.ceil(corners.max(0))+1,[W,H]).astype(int)
        if (mx<=mn).any(): return
        xs,ys=np.meshgrid(np.arange(mn[0],mx[0])+.5,np.arange(mn[1],mx[1])+.5)
        uvw=np.einsum('ij,jyx->iyx',np.linalg.inv(M),np.stack([xs-a[0],ys-a[1]]))
        s_,t_=uvw[0],uvw[1]; inside=(s_>=0)&(s_<1)&(t_>=0)&(t_<1)
        depth=s[0][2]+s_*(s[1]-s[0])[2]+t_*(s[2]-s[0])[2]
        iy=(ys-.5).astype(int); ix=(xs-.5).astype(int)
        vis=inside&(depth<zbuf[iy,ix])
        tx=(x0+s_*w).astype(int).clip(0,tex.shape[1]-1); ty=(y0+t_*h).astype(int).clip(0,tex.shape[0]-1)
        col=tex[ty,tx][...,:3]*shade; g=gl[ty,tx]
        col=np.where(g[...,3:4]>0,g[...,:3],col)
        zbuf[iy[vis],ix[vis]]=depth[vis]; out[iy[vis],ix[vis]]=col[vis]
    def draw(p, R, T):
        extra=pose.get(p["name"],(0,0,0))
        r=[math.radians(a+b) for a,b in zip(p["rot"],extra)]
        T2=T+R@np.array(p["pivot"],float); R2=R@rotm(*r)
        for i,c in enumerate(p["cubes"]):
            x,y,z,w,h,d,_=c; u,v=uv[(p["name"],i)]
            iw,ih,idp=(int(math.ceil(a)) for a in (w,h,d)); fc=faces_uv(u,v,iw,ih,idp)
            def q(o,du,dv,face,sh):
                quad((T2+R2@np.array(o,float), R2@np.array(du,float), R2@np.array(dv,float)), fc[face], sh)
            q((x,y,z),(w,0,0),(0,h,0),"north",0.85)
            q((x+w,y,z+d),(-w,0,0),(0,h,0),"south",0.8)
            q((x,y,z+d),(0,0,-d),(0,h,0),"west",0.68)
            q((x+w,y,z),(0,0,d),(0,h,0),"east",0.68)
            q((x,y,z+d),(w,0,0),(0,0,-d),"up",1.05)
            q((x,y+h,z),(w,0,0),(0,0,d),"down",0.5)
        for ch in p["children"]: draw(ch,R2,T2)
    draw(tree,np.eye(3),np.zeros(3))
    Image.fromarray(out).save(path)
