#!/usr/bin/env python3
"""Generate original, transparent animated WebP sticker assets for StickerVerse."""
from PIL import Image, ImageDraw, ImageFont
import math, os, subprocess
ROOT="app/src/main/assets/animated"
os.makedirs(ROOT,exist_ok=True)
try: font=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",76)
except: font=ImageFont.load_default()
stickers=[
 ("a1","LOL",(255,75,130)),("a2","NO CAP",(92,91,245)),("a3","SLAY",(246,74,180)),
 ("a4","BRUH",(55,165,245)),("a5","MOOD",(125,91,245)),("a6","LOVE U",(255,75,115)),
 ("a7","PERIOD",(255,143,50)),("a8","VIBE",(35,185,160)),("a9","YIKES",(240,85,90)),
 ("a10","ATE",(150,85,235)),("a11","ICONIC",(245,80,155)),("a12","SUS",(80,155,220))
]
for ident,word,color in stickers:
    frames=[]
    for f in range(16):
        im=Image.new("RGBA",(512,512),(0,0,0,0)); d=ImageDraw.Draw(im)
        pulse=1+0.035*math.sin(2*math.pi*f/16)
        w,h=int(430*pulse),int(230*pulse); x=(512-w)//2; y=(512-h)//2
        d.rounded_rectangle((x,y,x+w,y+h),radius=78,fill=color+(255,),outline=(255,255,255,255),width=14)
        for a in (f*math.pi/8, f*math.pi/8+math.pi):
            cx=256+int(220*math.cos(a)); cy=256+int(160*math.sin(a)); r=11+int(3*math.sin(f))
            d.ellipse((cx-r,cy-r,cx+r,cy+r),fill=(255,255,255,255))
        bb=d.textbbox((0,0),word,font=font); tw=bb[2]-bb[0]; th=bb[3]-bb[1]
        size=font
        if tw>380:
            size=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",58)
            bb=d.textbbox((0,0),word,font=size); tw=bb[2]-bb[0]; th=bb[3]-bb[1]
        d.text(((512-tw)//2,(512-th)//2-7),word,font=size,fill="white",stroke_width=2,stroke_fill=(40,25,70,255))
        frames.append(im)
    tmp=os.path.join(ROOT,ident)
    for i,im in enumerate(frames): im.save(f"{tmp}_{i:02d}.png")
    out=os.path.join(ROOT,ident+".webp")
    subprocess.run(["ffmpeg","-loglevel","error","-y","-framerate","12","-i",tmp+"_%02d.png","-loop","0","-c:v","libwebp_anim","-lossless","0","-q:v","58","-preset","picture",out],check=True)
    for i in range(len(frames)): os.remove(f"{tmp}_{i:02d}.png")
    size=os.path.getsize(out)
    if size>500*1024: raise SystemExit(f"{out} exceeds WhatsApp 500KB limit: {size}")
print("Generated 12 animated WebP stickers")
