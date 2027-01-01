"""Generates item/block textures and models, sounds-independent data: loot, recipes, tags, worldgen, structures."""
import json, os, random, math, gzip, struct, shutil
from PIL import Image
ROOT=os.environ.get("MODROOT",os.path.dirname(os.path.dirname(os.path.abspath(__file__)))); RES=f"{ROOT}/src/main/resources"
AS=f"{RES}/assets/voidguillotine"; DA=f"{RES}/data/voidguillotine"; MC=f"{RES}/data/minecraft"; M="voidguillotine:"
def J(path,obj):
    os.makedirs(os.path.dirname(path),exist_ok=True); json.dump(obj,open(path,"w"),indent=2)
def save(img,path):
    os.makedirs(os.path.dirname(path),exist_ok=True); img.save(path)
def hexc(h): return tuple(int(h[i:i+2],16) for i in (0,2,4))+(255,)
PAL={".":(0,0,0,0),"k":hexc("120c1e"),"d":hexc("2a1e44"),"m":hexc("5a3a92"),"p":hexc("a257f0"),"l":hexc("dcaeff"),"w":hexc("f8ecff"),"b":hexc("b8aecb"),"g":hexc("726688")}
def pix(rows,path):
    assert len(rows)==16 and all(len(r)==16 for r in rows),path
    im=Image.new("RGBA",(16,16)); [im.putpixel((x,y),PAL[c]) for y,r in enumerate(rows) for x,c in enumerate(r)]
    save(im,path)

# ---------------- flat material icons, drawn from shape functions with dark outlines
def icon(name, inside, shade):
    im=Image.new("RGBA",(16,16))
    for y in range(16):
        for x in range(16):
            if inside(x,y):
                edge=not all(inside(x+a,y+b) for a,b in ((1,0),(-1,0),(0,1),(0,-1)))
                im.putpixel((x,y),PAL["k"] if edge else PAL[shade(x,y)])
    save(im,f"{AS}/textures/item/{name}.png")
    J(f"{AS}/models/item/{name}.json",{"parent":"minecraft:item/generated","textures":{"layer0":M+"item/"+name}})
    J(f"{AS}/items/{name}.json",{"model":{"type":"minecraft:model","model":M+"item/"+name}})
rng=random.Random(3)
blob=lambda x,y: ((x-6)**2+(y-9)**2<=20) or ((x-10)**2+(y-6)**2<=14)
icon("raw_void",blob,lambda x,y: "p" if (x*7+y*3)%11<3 else ("l" if (x,y) in ((9,5),(5,8)) else "d"))
crys=lambda x,y: abs((x-y*0)-8)*1.0+abs(y-8)*0.55<=4.9 or abs(x-4)+abs(y-11)*0.7<=2.6
icon("void_crystal",crys,lambda x,y: "w" if (x,y) in ((7,5),(7,6)) else ("l" if x<8 else "p"))
ingot=lambda x,y: 5<=y<=12 and 2+(12-y)//2<=x<=13-(y-8)//3+0
icon("void_alloy_ingot",ingot,lambda x,y: "l" if y==6 else ("p" if (x+y)%9==0 else ("m" if y<9 else "d")))
core=lambda x,y: (x-7.5)**2+(y-7.5)**2<=36
icon("warden_core",core,lambda x,y: "l" if (x-7.5)**2+(y-7.5)**2<=5 else ("b" if x in (7,8) or y in (7,8) else "g"))
icon("executioner_core",core,lambda x,y: "w" if (x-7.5)**2+(y-7.5)**2<=4 else ("l" if abs(x-y)<2 or abs(x+y-15)<2 else ("p" if (x-7.5)**2+(y-7.5)**2<=14 else "d")))

# ---------------- 3D weapon models sharing one palette texture (4 material tiles)
im=Image.new("RGBA",(16,16))
for (ox,oy,a,b) in ((0,0,"d","k"),(8,0,"m","d"),(0,8,"p","l"),(8,8,"b","g")):
    for y in range(8):
        for x in range(8):
            c=PAL[a] if rng.random()>.22 else PAL[b]
            if a=="p" and rng.random()<.08: c=PAL["w"]
            im.putpixel((ox+x,oy+y),c)
save(im,f"{AS}/textures/item/weapon.png")
UV={"dark":(0,0),"mid":(8,0),"glow":(0,8),"bone":(8,8)}
def el(x1,y1,z1,x2,y2,z2,mat):
    u,v=UV[mat]; e={"from":[x1,y1,z1],"to":[x2,y2,z2],"faces":{}}
    for f,(w,h) in dict(north=(x2-x1,y2-y1),south=(x2-x1,y2-y1),east=(z2-z1,y2-y1),west=(z2-z1,y2-y1),up=(x2-x1,z2-z1),down=(x2-x1,z2-z1)).items():
        e["faces"][f]={"uv":[u,v,u+min(8,max(1,w)),v+min(8,max(1,h))],"texture":"#w"}
    if mat=="glow": e["light_emission"]=15
    return e
def disp(tp=0.9, gui=0.62, gy=0):
    return {"thirdperson_righthand":{"rotation":[0,-90,0],"translation":[0,4,0.5],"scale":[tp]*3},
            "thirdperson_lefthand":{"rotation":[0,90,0],"translation":[0,4,0.5],"scale":[tp]*3},
            "firstperson_righthand":{"rotation":[0,-90,12],"translation":[1.1,3.2,1.1],"scale":[0.68]*3},
            "firstperson_lefthand":{"rotation":[0,90,-12],"translation":[1.1,3.2,1.1],"scale":[0.68]*3},
            "gui":{"rotation":[0,0,-45],"translation":[gy,gy,0],"scale":[gui]*3},
            "ground":{"translation":[0,2,0],"scale":[0.5]*3},"fixed":{"rotation":[0,0,-45],"scale":[gui]*3}}
def weapon(name, elements, display):
    J(f"{AS}/models/item/{name}.json",{"textures":{"w":M+"item/weapon","particle":M+"item/weapon"},"elements":elements,"display":display,"gui_light":"front"})
    J(f"{AS}/items/{name}.json",{"model":{"type":"minecraft:model","model":M+"item/"+name},"oversized_in_gui":False})
weapon("void_blade",[el(7,-3,7,9,4,9,"dark"),el(6.5,-5,6.5,9.5,-3,9.5,"glow"),el(3,4,6.5,13,6,9.5,"mid"),el(2,5,7,3,9,9,"bone"),el(13,5,7,14,9,9,"bone"),
    el(6,6,7.5,10,21,8.5,"dark"),el(7.25,7,7.3,8.75,20,8.7,"glow"),el(5.5,6,7.4,6,19,8.6,"mid"),el(10,6,7.4,10.5,19,8.6,"mid"),el(6.5,21,7.5,9.5,23,8.5,"mid"),el(7.25,23,7.5,8.75,25,8.5,"glow")],disp(0.85,0.52,0))
weapon("rift_scythe",[el(7,-9,7,9,23,9,"dark"),el(6.5,-10,6.5,9.5,-8,9.5,"glow"),el(6.5,2,6.5,9.5,7,9.5,"mid"),el(6,19,6,10,25,10,"mid"),el(7,25,7,9,28,9,"bone"),
    el(9,20,7.25,17,25,8.75,"dark"),el(17,18,7.25,21,23,8.75,"dark"),el(21,15,7.4,23,20,8.6,"dark"),el(23,11,7.5,24,17,8.5,"glow"),
    el(9,19,7.4,17,20,8.6,"glow"),el(17,17,7.4,21,18,8.6,"glow"),el(21,14,7.4,23,15,8.6,"glow"),el(4,21,7.25,6,23,8.75,"bone"),el(2,20,7.5,4,22,8.5,"glow")],
    disp(0.85,0.40,-2))
weapon("singularity_staff",[el(7,-8,7,9,17,9,"dark"),el(6.5,-9,6.5,9.5,-7,9.5,"mid"),el(6.5,2,6.5,9.5,6,9.5,"mid"),el(5.5,17,6.5,10.5,19,9.5,"bone"),
    el(3,19,7,5,27,9,"mid"),el(11,19,7,13,27,9,"mid"),el(4,26,7,6,29,9,"bone"),el(10,26,7,12,29,9,"bone"),
    el(6,21,6,10,25,10,"glow"),el(7,27,7,9,29,9,"glow"),el(1.5,22,7.5,2.5,24,8.5,"glow"),el(13.5,22,7.5,14.5,24,8.5,"glow")],disp(0.85,0.44,-1.5))
orb=[el(5.5,5.5,5.5,10.5,10.5,10.5,"glow"),el(5,7,5,11,9,11,"mid")]
for i in range(6):
    a=math.radians(i*60+30); x=round(8+7*math.cos(a),1); y=round(8+7*math.sin(a),1)
    orb+=[el(x-1,y-2,7,x+1,y+2,9,"dark"),el(x-.5,y-3,7.5,x+.5,y+3,8.5,"glow")]
d=disp(0.6,0.9); d["gui"]={"rotation":[10,25,0],"scale":[0.9]*3}; d["firstperson_righthand"]={"rotation":[0,20,0],"translation":[0,3,0],"scale":[0.45]*3}
d["thirdperson_righthand"]={"translation":[0,3,1],"scale":[0.45]*3}
weapon("void_orbit",orb,d)
# the thrown crescent keeps the original 24-frame spin models
old=f"{AS}/items/void_blade.json.crescent"
if not os.path.exists(f"{AS}/items/guillotine_crescent.json"):
    raise SystemExit("move items/void_blade.json to items/guillotine_crescent.json first")

# ---------------- particles
for name,n in (("void_spark",4),("void_rune",1)):
    tex=[]
    for f in range(n):
        im=Image.new("RGBA",(8,8))
        for y in range(8):
            for x in range(8):
                d_=abs(x-3.5)+abs(y-3.5)
                if name=="void_spark" and d_<=4-f*0.8: im.putpixel((x,y),PAL["w" if d_<=1.5 else "l" if d_<=2.5 else "p"])
                if name=="void_rune" and (d_==3 or (x in(3,4) and 2<=y<=5)): im.putpixel((x,y),PAL["p" if d_==3 else "l"])
        save(im,f"{AS}/textures/particle/{name}_{f}.png"); tex.append(f"{M}{name}_{f}")
    J(f"{AS}/particles/{name}.json",{"textures":tex})

# ---------------- blocks
def tex(name,fn):
    r=random.Random(name); im=Image.new("RGBA",(16,16))
    for y in range(16):
        for x in range(16):
            c=fn(x,y,r)
            if c: im.putpixel((x,y),tuple(max(0,min(255,v)) for v in c[:3])+(255,))
    save(im,f"{AS}/textures/block/{name}.png")
def n(c,r,a=8):
    k=r.randint(-a,a); return (c[0]+k,c[1]+k,c[2]+k)
stone=(44,34,62); mortar=(18,13,28); hi=(70,56,96)
endst=(214,216,158)
def ore(x,y,r):
    for cx,cy in ((4,4),(11,3),(8,9),(3,12),(12,12)):
        d_=abs(x-cx)+abs(y-cy)
        if d_<=1: return PAL["l" if (x,y)==(cx,cy) else "p"]
        if d_==2 and r.random()<.7: return PAL["d"]
    return n(endst if (x*5+y*3)%13 else (184,184,132),r)
tex("void_ore",ore)
tex("void_stone",lambda x,y,r: n(hi if r.random()<.08 else mortar if r.random()<.1 else stone,r,5))
def bricks(x,y,r):
    off=0 if (y//8)%2==0 else 8
    if y%8==7 or (x+off)%16==15: return mortar
    if y%8==0 or (x+off)%16==0: return n(hi,r,5)
    return n(stone,r,5)
tex("void_bricks",bricks)
def chis(x,y,r):
    d_=abs(x-7.5)+abs(y-7.5)
    if x in(0,15) or y in(0,15): return mortar
    if x in(1,14) or y in(1,14): return hi
    if d_<=2: return PAL["l"]
    if 4.5<d_<=6: return PAL["p"]
    return n(stone,r,5)
tex("chiseled_void_bricks",chis)
tex("void_pillar",lambda x,y,r: PAL["p"] if x in(7,8) and y%8 not in(0,1) else mortar if x%5==0 else n(hi if x%5==1 else stone,r,4))
tex("void_pillar_top",lambda x,y,r: mortar if max(abs(x-7.5),abs(y-7.5)) in(7.5,4.5) else PAL["p"] if max(abs(x-7.5),abs(y-7.5))<1 else n(stone,r,5))
tex("void_crystal_block",lambda x,y,r: n(PAL["w"] if (x+y)%7==0 and r.random()<.6 else PAL["l"] if (x-y)%5==0 else PAL["p"] if (x//4+y//4)%2 else PAL["m"],r,8))
tex("void_alloy_block",lambda x,y,r: PAL["k"] if x in(0,15) or y in(0,15) else PAL["p"] if x in(1,14) or y in(1,14) else PAL["l"] if x in(3,12) and y in(3,12) else n(PAL["m"] if (x+y)%8<2 else PAL["d"],r,4))
def cluster(x,y,r):
    for bx,top,w in ((7.5,1,2),(3.5,7,1.4),(12,5,1.4),(5.5,10,1),(10,9,1)):
        half=min(w,(y-top)*0.7+0.4)
        if y>=top and abs(x-bx)<=half: return PAL["w"] if x<bx-half+1 and y<top+4 else PAL["k"] if abs(x-bx)>half-0.6 else PAL["l" if x<bx else "p"]
tex("void_crystal_cluster",cluster)
tex("void_altar_top",lambda x,y,r: PAL["l"] if math.hypot(x-7.5,y-7.5)<2 else PAL["p"] if 4.6<math.hypot(x-7.5,y-7.5)<5.8 or (x in(7,8) or y in(7,8)) and 2<math.hypot(x-7.5,y-7.5)<5 else mortar if max(abs(x-7.5),abs(y-7.5))>6.5 else n(stone,r,5))
tex("void_altar_side",lambda x,y,r: hi if y<2 else PAL["p"] if y in(6,7) and x%4 in(1,2) else mortar if y>13 else n(stone,r,5))
def lantern(x,y,r):
    if (x,y)[0]<6 and 2<=y<9: return PAL["k"] if x in(0,5) or y in(2,8) else PAL["w" if (x,y) in((2,5),(3,5)) else "l" if 1<x<4 else "p"]
    return PAL["k" if (x+y)%3 else "d"]
tex("void_lantern",lantern)

def bm(name,obj): J(f"{AS}/models/block/{name}.json",obj)
def bs(name,obj): J(f"{AS}/blockstates/{name}.json",obj)
def bi(name,model=None): J(f"{AS}/items/{name}.json",{"model":{"type":"minecraft:model","model":model or M+"block/"+name}})
t=lambda n_: M+"block/"+n_
for name in ("void_ore","void_stone","void_bricks","chiseled_void_bricks","void_crystal_block","void_alloy_block"):
    bm(name,{"parent":"minecraft:block/cube_all","textures":{"all":t(name)}}); bs(name,{"variants":{"":{"model":t(name)}}}); bi(name)
bm("void_altar",{"parent":"minecraft:block/cube_bottom_top","textures":{"top":t("void_altar_top"),"side":t("void_altar_side"),"bottom":t("void_stone")}})
bs("void_altar",{"variants":{"":{"model":t("void_altar")}}}); bi("void_altar")
bm("void_pillar",{"parent":"minecraft:block/cube_column","textures":{"end":t("void_pillar_top"),"side":t("void_pillar")}})
bm("void_pillar_horizontal",{"parent":"minecraft:block/cube_column_horizontal","textures":{"end":t("void_pillar_top"),"side":t("void_pillar")}})
h=t("void_pillar_horizontal")
bs("void_pillar",{"variants":{"axis=y":{"model":t("void_pillar")},"axis=z":{"model":h,"x":90},"axis=x":{"model":h,"x":90,"y":90}}}); bi("void_pillar")
full={k:t("void_bricks") for k in ("bottom","top","side")}
for suffix,parent in (("stairs","stairs"),("stairs_inner","inner_stairs"),("stairs_outer","outer_stairs"),("slab","slab"),("slab_top","slab_top")):
    bm("void_brick_"+suffix,{"parent":"minecraft:block/"+parent,"textures":full})
for suffix,parent in (("post","template_wall_post"),("side","template_wall_side"),("side_tall","template_wall_side_tall"),("inventory","wall_inventory")):
    bm("void_brick_wall_"+suffix,{"parent":"minecraft:block/"+parent,"textures":{"wall":t("void_bricks")}})
V="/home/claude/ref/assets/assets/minecraft/blockstates"
def clone(src,dst,repl):
    p=f"{V}/{src}.json"
    if os.path.exists(p):
        s=open(p).read()
        for a,b in repl: s=s.replace(a,b)
        bs(dst,json.loads(s))
clone("stone_brick_stairs","void_brick_stairs",[("minecraft:block/stone_brick_","voidguillotine:block/void_brick_")])
clone("stone_brick_slab","void_brick_slab",[("minecraft:block/stone_bricks",t("void_bricks")),("minecraft:block/stone_brick_","voidguillotine:block/void_brick_")])
clone("stone_brick_wall","void_brick_wall",[("minecraft:block/stone_brick_","voidguillotine:block/void_brick_")])
bi("void_brick_stairs"); bi("void_brick_slab"); bi("void_brick_wall",t("void_brick_wall_inventory"))
bm("void_crystal_cluster",{"parent":"minecraft:block/cross","textures":{"cross":t("void_crystal_cluster")}})
s=open(f"{V}/amethyst_cluster.json").read().replace("minecraft:block/amethyst_cluster",t("void_crystal_cluster")) if os.path.exists(f"{V}/amethyst_cluster.json") else None
if s: bs("void_crystal_cluster",json.loads(s))
J(f"{AS}/models/item/void_crystal_cluster.json",{"parent":"minecraft:item/generated","textures":{"layer0":t("void_crystal_cluster")}})
bi("void_crystal_cluster",M+"item/void_crystal_cluster")
bm("void_lantern",{"parent":"minecraft:block/template_lantern","textures":{"lantern":t("void_lantern")}})
bm("void_lantern_hanging",{"parent":"minecraft:block/template_hanging_lantern","textures":{"lantern":t("void_lantern")}})
bs("void_lantern",{"variants":{"hanging=false":{"model":t("void_lantern")},"hanging=true":{"model":t("void_lantern_hanging")}}}); bi("void_lantern")

BLOCKS=["void_ore","void_crystal_cluster","void_crystal_block","void_alloy_block","void_stone","void_bricks","chiseled_void_bricks","void_pillar","void_brick_stairs","void_brick_slab","void_brick_wall","void_lantern","void_altar"]

# ---------------- loot
def item(name,lo=1,hi_=None,weight=None):
    e={"type":"minecraft:item","name":name}
    if hi_: e["modifier"]={"type":"minecraft:set_count","count":{"type":"minecraft:uniform","min":lo,"max":hi_}}
    if weight: e["weight"]=weight
    return e
def pool(entries,rolls=1): return {"rolls":rolls,"entries":entries}
def table(path,type_,pools): J(f"{DA}/loot_table/{path}.json",{"type":type_,"pools":pools,"random_sequence":M+path})
silk=lambda block,other: {"type":"minecraft:alternatives","children":[{"type":"minecraft:item","condition":"minecraft:tool/can_silk_touch","name":M+block},
    {"type":"minecraft:item","name":M+other,"modifier":[{"type":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:ore_drops"},{"type":"minecraft:explosion_decay"}]}]}
for b in BLOCKS:
    e=silk("void_ore","raw_void") if b=="void_ore" else silk("void_crystal_cluster","void_crystal") if b=="void_crystal_cluster" else item(M+b)
    table("blocks/"+b,"minecraft:block",[pool([e])])
table("entities/void_executioner","minecraft:entity",[pool([item(M+"void_guillotine")]),pool([item(M+"executioner_core")]),pool([item(M+"void_alloy_ingot",4,8)]),
    pool([item("minecraft:netherite_scrap",2,4)]),pool([item("minecraft:diamond",6,12)]),pool([item(M+"void_crystal",8,16)])])
table("entities/rift_warden","minecraft:entity",[pool([item(M+"warden_core")]),pool([item(M+"void_crystal",3,6)]),pool([item(M+"raw_void",2,5)]),pool([item("minecraft:ender_pearl",2,4)])])
common=[item(M+"void_crystal",2,6,10),item(M+"raw_void",2,5,10),item("minecraft:ender_pearl",1,4,6),item("minecraft:diamond",1,3,4),item(M+"void_alloy_ingot",1,2,3),item("minecraft:netherite_scrap",1,1,1)]
table("chests/shrine","minecraft:chest",[pool(common,{"type":"minecraft:uniform","min":3,"max":6})])
table("chests/arena","minecraft:chest",[pool(common,{"type":"minecraft:uniform","min":4,"max":7}),pool([item("minecraft:golden_apple",1,3)])])

# ---------------- recipes
def shaped(name,pattern,key,result=None,count=1):
    J(f"{DA}/recipe/{name}.json",{"type":"minecraft:crafting_shaped","category":"equipment","pattern":pattern,"key":key,"result":{"id":M+(result or name),"count":count}})
def shapeless(name,ing,result,count=1):
    J(f"{DA}/recipe/{name}.json",{"type":"minecraft:crafting_shapeless","ingredients":ing,"result":{"id":M+result,"count":count}})
C_,A_,R_=M+"void_crystal",M+"void_alloy_ingot",M+"raw_void"
shapeless("void_alloy_ingot",[R_,R_,C_,C_,"minecraft:netherite_scrap"],"void_alloy_ingot",2)
shaped("void_blade",["A","A","O"],{"A":A_,"O":"minecraft:crying_obsidian"})
shaped("rift_scythe",["AAW","  S"," S "],{"A":A_,"W":M+"warden_core","S":"minecraft:blaze_rod"})
shaped("singularity_staff",["CWC"," A "," S "],{"C":C_,"W":M+"warden_core","A":A_,"S":"minecraft:blaze_rod"})
shaped("void_orbit",["CAC","AEA","CAC"],{"C":C_,"A":A_,"E":M+"executioner_core"})
shaped("void_sigil",["OEO","ECE","OEO"],{"O":"minecraft:crying_obsidian","E":"minecraft:ender_eye","C":C_})
shaped("void_altar",["CEC","BBB","BBB"],{"C":C_,"E":"minecraft:ender_eye","B":M+"void_bricks"})
shaped("void_crystal_block",["CC","CC"],{"C":C_})
shaped("void_alloy_block",["AAA","AAA","AAA"],{"A":A_}); shapeless("alloy_from_block",[M+"void_alloy_block"],"void_alloy_ingot",9)
shaped("void_stone",["EE","EE"],{"E":"minecraft:end_stone"},count=4) if False else None
shaped("void_stone_from_end_stone",["EEE","ECE","EEE"],{"E":"minecraft:end_stone","C":C_},"void_stone",8)
shaped("void_bricks",["SS","SS"],{"S":M+"void_stone"},count=4)
shaped("chiseled_void_bricks",["S","S"],{"S":M+"void_brick_slab"})
shaped("void_pillar",["B","B"],{"B":M+"void_bricks"},count=2)
shaped("void_brick_stairs",["B  ","BB ","BBB"],{"B":M+"void_bricks"},count=4)
shaped("void_brick_slab",["BBB"],{"B":M+"void_bricks"},count=6)
shaped("void_brick_wall",["BBB","BBB"],{"B":M+"void_bricks"},count=6)
shaped("void_lantern",["III","ICI","III"],{"I":"minecraft:iron_nugget","C":C_})

# ---------------- tags, damage types, advancements
def tag(path,vals): J(path,{"values":vals})
tag(f"{MC}/tags/block/mineable/pickaxe.json",[M+b for b in BLOCKS])
tag(f"{MC}/tags/block/needs_diamond_tool.json",[M+"void_ore",M+"void_alloy_block",M+"void_altar"])
tag(f"{MC}/tags/block/walls.json",[M+"void_brick_wall"]); tag(f"{MC}/tags/block/stairs.json",[M+"void_brick_stairs"]); tag(f"{MC}/tags/block/slabs.json",[M+"void_brick_slab"])
tag(f"{MC}/tags/item/swords.json",[M+"void_blade",M+"rift_scythe"])
for d_ in ("void_bolt","void_spike","singularity","rupture"):
    J(f"{DA}/damage_type/{d_}.json",{"message_id":"voidguillotine."+d_,"scaling":"when_caused_by_living_non_player","exhaustion":0.1})
def adv(name,parent,icon_,has,frame="task"):
    o={"criteria":{"got":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":M+has}]}}},
       "display":{"icon":{"id":M+icon_},"title":{"translate":f"advancements.voidguillotine.{name}.title"},"description":{"translate":f"advancements.voidguillotine.{name}.description"},"frame":frame}}
    if parent: o["parent"]=M+parent
    else: o["display"]["background"]="minecraft:gui/advancements/backgrounds/end"
    J(f"{DA}/advancement/{name}.json",o)
adv("root",None,"void_crystal","void_crystal"); adv("alloy","root","void_alloy_ingot","void_alloy_ingot"); adv("warden","alloy","warden_core","warden_core","goal")
adv("sigil","warden","void_sigil","void_sigil"); adv("executioner","sigil","executioner_core","executioner_core","challenge"); adv("orbit","executioner","void_orbit","void_orbit","goal")

# ---------------- worldgen features
J(f"{DA}/worldgen/feature/void_ore.json",{"type":"minecraft:ore","discard_chance_on_air_exposure":0.0,"size":6,
    "targets":[{"state":M+"void_ore","target":{"predicate_type":"minecraft:block_match","block":"minecraft:end_stone"}}]})
J(f"{DA}/worldgen/placed_feature/void_ore.json",{"feature":M+"void_ore","placement":[{"type":"minecraft:count","count":10},{"type":"minecraft:in_square"},
    {"type":"minecraft:height_range","height":{"type":"minecraft:uniform","min_inclusive":{"absolute":5},"max_inclusive":{"absolute":70}}},{"type":"minecraft:biome"}]})
J(f"{DA}/worldgen/feature/void_crystals.json",{"type":"minecraft:simple_block","to_place":{"id":M+"void_crystal_cluster","properties":{"facing":"up","waterlogged":"false"}}})
J(f"{DA}/worldgen/placed_feature/void_crystals.json",{"feature":M+"void_crystals","placement":[{"type":"minecraft:rarity_filter","chance":3},{"type":"minecraft:count","count":6},
    {"type":"minecraft:in_square"},{"type":"minecraft:heightmap","heightmap":"MOTION_BLOCKING"},{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":[
        {"type":"minecraft:matching_blocks","blocks":"minecraft:air"},{"type":"minecraft:matching_blocks","offset":[0,-1,0],"blocks":"minecraft:end_stone"}]}},{"type":"minecraft:biome"}]})

# ---------------- structures (NBT templates written directly)
def nbt(v):
    if isinstance(v,bool): v=int(v)
    if isinstance(v,int): return 3,struct.pack(">i",v)
    if isinstance(v,float): return 6,struct.pack(">d",v)
    if isinstance(v,str): b=v.encode(); return 8,struct.pack(">H",len(b))+b
    if isinstance(v,list):
        items=[nbt(x) for x in v]; tid=items[0][0] if items else 0
        return 9,struct.pack(">bi",tid,len(items))+b"".join(p for _,p in items)
    out=b""
    for k,x in v.items():
        tid,p=nbt(x); out+=struct.pack(">bH",tid,len(k.encode()))+k.encode()+p
    return 10,out+b"\0"
class S:
    def __init__(s,w,h,d): s.size=[w,h,d]; s.b={}; s.entities=[]
    def set(s,x,y,z,name,props=None,nbt_=None): s.b[(x,y,z)]=(name if ":" in name else M+name,props or {},nbt_)
    def write(s,path):
        pal=[]; blocks=[]
        for pos,(name,props,extra) in sorted(s.b.items()):
            key={"Name":name,**({"Properties":props} if props else {})}
            if key not in pal: pal.append(key)
            e={"pos":list(pos),"state":pal.index(key)}
            if extra: e["nbt"]=extra
            blocks.append(e)
        root={"DataVersion":5023,"size":s.size,"palette":pal,"blocks":blocks,"entities":s.entities}
        os.makedirs(os.path.dirname(path),exist_ok=True)
        open(path,"wb").write(gzip.compress(b"\x0a\x00\x00"+nbt(root)[1],mtime=0))
def platform(s,c,radius,r):
    for x in range(s.size[0]):
        for z in range(s.size[2]):
            d_=math.hypot(x-c,z-c)
            if d_>radius+0.4: continue
            ring=int(d_)
            top="chiseled_void_bricks" if ring==int(radius*0.55) and (x+z)%3==0 else "void_bricks" if ring>radius-2 or ring==int(radius*0.55) or x==c or z==c else "void_stone"
            s.set(x,6,z,top)
            depth=int((1-(d_/(radius+1))**2)*6)
            for y in range(6-depth,6): s.set(x,y,z,"void_stone" if r.random()>.06 else "void_ore" if r.random()<.3 else "minecraft:end_stone")
def chest(s,x,y,z,table_): s.set(x,y,z,"minecraft:chest",{"facing":"south","type":"single","waterlogged":"false"},{"id":"minecraft:chest","LootTable":M+"chests/"+table_})
def column(s,x,z,height,r,broken=False):
    h_=r.randint(2,height-1) if broken else height
    for y in range(7,7+h_): s.set(x,y,z,"void_pillar",{"axis":"y"})
    if not broken: s.set(x,7+h_,z,"void_lantern",{"hanging":"false","waterlogged":"false"})
    else: s.set(x,7+h_,z,"void_crystal_cluster",{"facing":"up","waterlogged":"false"})
r=random.Random(11)
# arena: 41 wide, open air above, altar in the middle, twelve pillars around the rim
a=S(41,18,41); platform(a,20,20,r)
for x in range(41):
    for z in range(41):
        if math.hypot(x-20,z-20)<19:
            for y in range(7,18): a.set(x,y,z,"minecraft:air")
for i in range(12):
    ang=i*math.pi/6+math.pi/12; column(a,round(20+17.5*math.cos(ang)),round(20+17.5*math.sin(ang)),8,r,i%4==2)
for x in range(18,23):
    for z in range(18,23):
        if abs(x-20)==2 or abs(z-20)==2: a.set(x,7,z,"void_brick_slab",{"type":"bottom","waterlogged":"false"})
a.set(20,7,20,"void_altar")
for dx,dz in ((3,3),(-3,3),(3,-3),(-3,-3)): a.set(20+dx,7,20+dz,"void_crystal_block")
chest(a,20,7,3,"arena"); chest(a,20,7,37,"arena")
a.write(f"{DA}/structure/void_arena.nbt")
# shrine: a broken ring guarded by a Rift Warden
h_=S(17,16,17); platform(h_,8,8,r)
for x in range(17):
    for z in range(17):
        if math.hypot(x-8,z-8)<7:
            for y in range(7,14): h_.set(x,y,z,"minecraft:air")
for i in range(6):
    ang=i*math.pi/3; column(h_,round(8+6.5*math.cos(ang)),round(8+6.5*math.sin(ang)),6,r,i%2==1)
h_.set(8,7,8,"chiseled_void_bricks"); chest(h_,8,8,8,"shrine")
for x,z in ((6,8),(10,8),(8,6),(8,10),(7,7)): h_.set(x,7,z,"void_crystal_cluster",{"facing":"up","waterlogged":"false"})
h_.entities=[{"pos":[8.5,7.0,11.5],"blockPos":[8,7,11],"nbt":{"id":M+"rift_warden","PersistenceRequired":True}}]
h_.write(f"{DA}/structure/void_shrine.nbt")
for name,spacing,sep,salt,step in (("void_arena",40,18,781234511,"surface_structures"),("void_shrine",18,7,118234977,"surface_structures")):
    J(f"{DA}/worldgen/structure/{name}.json",{"type":"minecraft:jigsaw","biomes":f"#{M}has_structure/{name}","step":step,"spawn_overrides":{},"terrain_adaptation":"none",
        "start_pool":M+name,"size":1,"start_height":{"absolute":-6},"project_start_to_heightmap":"WORLD_SURFACE_WG","max_distance_from_center":80,"use_expansion_hack":False})
    J(f"{DA}/worldgen/template_pool/{name}.json",{"fallback":"minecraft:empty","elements":[{"weight":1,"element":{"element_type":"minecraft:single_pool_element","location":M+name,"processors":"minecraft:empty","projection":"rigid"}}]})
    J(f"{DA}/worldgen/structure_set/{name}.json",{"structures":[{"structure":M+name,"weight":1}],"placement":{"type":"minecraft:random_spread","spacing":spacing,"separation":sep,"salt":salt}})
    J(f"{DA}/tags/worldgen/biome/has_structure/{name}.json",{"values":["minecraft:end_highlands","minecraft:end_midlands"]})

# ---------------- language
lang=json.load(open(f"{AS}/lang/en_us.json")); lang.pop("item.voidguillotine.lore1",None); lang.pop("item.voidguillotine.lore2",None)
items={"void_blade":("Void Blade","Every third hit ruptures.","Use: Phase Step. Kills reset it."),
 "void_guillotine":("Void Guillotine","Attack: hurl the crescent. Executes the wounded.","Use: Overload (triple crescent)"),
 "void_orbit":("Void Orbit","Six shards block projectiles. Attack: launch one.","Use: volley. Sneak + use: nova."),
 "rift_scythe":("Rift Scythe","Swings cleave nearby foes and heal you.","Use: spike rift. Sneak + use: harvest."),
 "singularity_staff":("Singularity Staff","Use: triple void bolt.","Sneak + use: black hole."),
 "void_sigil":("Void Sigil","Calls the Executioner.","Use on a Void Altar in the End.")}
for k,(nm,l1,l2) in items.items(): lang[f"item.voidguillotine.{k}"]=nm; lang[f"item.voidguillotine.{k}.lore1"]=l1; lang[f"item.voidguillotine.{k}.lore2"]=l2
title=lambda s: s.replace("_"," ").title()
for k in ("raw_void","void_crystal","void_alloy_ingot","warden_core","executioner_core","guillotine_crescent"): lang[f"item.voidguillotine.{k}"]=title(k)
for b in BLOCKS: lang[f"block.voidguillotine.{b}"]=title(b)
lang.update({"itemGroup.voidguillotine":"Void Expansion","entity.voidguillotine.rift_warden":"Rift Warden",
 "entity.voidguillotine.void_executioner.phase2":"The Void Executioner, Unbound","entity.voidguillotine.void_executioner.phase3":"The Void Executioner, Enraged",
 "entity.voidguillotine.void_bolt":"Void Bolt","entity.voidguillotine.void_spike":"Void Spike","entity.voidguillotine.singularity":"Singularity","entity.voidguillotine.orbit":"Void Shards",
 "voidguillotine.sigil.exists":"The Executioner already walks here."})
for d_,msg in (("void_bolt","was pierced by a void bolt"),("void_spike","was impaled by a void spike"),("singularity","was crushed by a singularity"),("rupture","was ruptured by the void")):
    lang[f"death.attack.voidguillotine.{d_}"]="%1$s "+msg; lang[f"death.attack.voidguillotine.{d_}.player"]="%1$s "+msg+" while fighting %2$s"
for k,(ti,de) in {"root":("Echoes of the Void","Obtain a Void Crystal in the outer End"),"alloy":("Forged in Nothing","Make a Void Alloy Ingot"),
 "warden":("Shrine Breaker","Defeat a Rift Warden"),"sigil":("The Invitation","Craft a Void Sigil"),"executioner":("Executioner's Executioner","Defeat the Void Executioner"),"orbit":("Centre of Gravity","Claim the Void Orbit")}.items():
    lang[f"advancements.voidguillotine.{k}.title"]=ti; lang[f"advancements.voidguillotine.{k}.description"]=de
J(f"{AS}/lang/en_us.json",lang)
