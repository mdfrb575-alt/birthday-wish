(function(){
 const reduced=matchMedia("(prefers-reduced-motion: reduce)").matches;
 const fine=matchMedia("(pointer: fine)").matches;
 /* --- particle network in hero --- */
 const hero=document.querySelector(".hero"),cv=document.getElementById("particles");
 if(cv&&!reduced){
  const ctx=cv.getContext("2d");let W,H,pts=[],run=true;
  function size(){W=cv.width=hero.offsetWidth;H=cv.height=hero.offsetHeight;
   const n=Math.min(90,Math.max(26,Math.floor(W/16)));
   pts=Array.from({length:n},()=>({x:Math.random()*W,y:Math.random()*H,vx:(Math.random()-.5)*.35,vy:(Math.random()-.5)*.35,r:Math.random()*1.9+.7}));}
  size();addEventListener("resize",size,{passive:true});
  new IntersectionObserver(e=>run=e[0].isIntersecting).observe(hero);
  (function loop(){requestAnimationFrame(loop);if(!run)return;ctx.clearRect(0,0,W,H);
   for(const p of pts){p.x+=p.vx;p.y+=p.vy;if(p.x<0||p.x>W)p.vx*=-1;if(p.y<0||p.y>H)p.vy*=-1;
    ctx.beginPath();ctx.arc(p.x,p.y,p.r,0,7);ctx.fillStyle="rgba(221,214,254,.85)";ctx.fill();}
   for(let i=0;i<pts.length;i++)for(let j=i+1;j<pts.length;j++){
    const a=pts[i],b=pts[j],dx=a.x-b.x,dy=a.y-b.y,d=dx*dx+dy*dy;
    if(d<130*130){ctx.beginPath();ctx.moveTo(a.x,a.y);ctx.lineTo(b.x,b.y);
     ctx.strokeStyle=`rgba(167,139,250,${.34*(1-d/16900)})`;ctx.lineWidth=1;ctx.stroke();}}
  })();
 }
 /* --- hero parallax --- */
 if(fine&&!reduced){
  const layers=[[".hero-visual",14],[".hero-glow.a",-26],[".hero-glow.b",20],[".orb.o1",-34],[".orb.o3",26]];
  hero.addEventListener("pointermove",e=>{
   const x=e.clientX/innerWidth-.5,y=e.clientY/innerHeight-.5;
   layers.forEach(([sel,f])=>{const el=document.querySelector(sel);
    if(el)el.style.translate=`${x*f}px ${y*f}px`;});
  },{passive:true});
 }
 /* --- magnetic buttons --- */
 if(fine&&!reduced)document.querySelectorAll(".btn.primary,.btn.white").forEach(b=>{
  b.addEventListener("pointermove",e=>{const r=b.getBoundingClientRect();
   b.style.transform=`translate(${(e.clientX-r.left-r.width/2)*.18}px,${(e.clientY-r.top-r.height/2)*.28}px)`;});
  b.addEventListener("pointerleave",()=>b.style.transform="");
 });
 /* --- tilt cards + spotlight --- */
 function tiltify(){
  if(!fine||reduced)return;
  document.querySelectorAll(".cat-card,.partner,.feat,.step").forEach(card=>{
   if(card.dataset.tilt)return;card.dataset.tilt=1;
   card.addEventListener("pointermove",e=>{const r=card.getBoundingClientRect();
    const x=(e.clientX-r.left)/r.width,y=(e.clientY-r.top)/r.height;
    card.style.setProperty("--mx",(x*100)+"%");card.style.setProperty("--my",(y*100)+"%");
    card.style.transform=`perspective(900px) rotateX(${(0.5-y)*7}deg) rotateY(${(x-0.5)*9}deg) translateY(-5px)`;});
   card.addEventListener("pointerleave",()=>card.style.transform="");
  });
 }
 tiltify();new MutationObserver(tiltify).observe(document.body,{childList:true,subtree:true});
 /* --- animated counters --- */
 function counters(){
  document.querySelectorAll(".stat b").forEach(el=>{
   if(el.dataset.counted)return;el.dataset.counted=1;
   const raw=el.textContent,target=parseInt(raw.replace(/[^0-9]/g,""),10),suffix=raw.replace(/[0-9,]/g,"");
   if(reduced||!target)return;
   const io=new IntersectionObserver(es=>{if(!es[0].isIntersecting)return;io.disconnect();
    const t0=performance.now(),dur=1700;
    (function tick(t){const p=Math.min(1,(t-t0)/dur),ease=1-Math.pow(1-p,4);
     el.textContent=Math.round(target*ease).toLocaleString("en-US")+suffix;
     if(p<1)requestAnimationFrame(tick);})(t0);
   },{threshold:.5});io.observe(el);
  });
 }
 counters();new MutationObserver(counters).observe(document.getElementById("stats"),{childList:true});
 /* --- GSAP entrance + ScrollTrigger --- */
 if(window.gsap&&!reduced){
  gsap.registerPlugin(ScrollTrigger);
  gsap.from(".hero-copy > *",{y:44,opacity:0,duration:1,stagger:.13,ease:"power3.out",delay:.1});
  gsap.from(".float-card,.match-card,.swap-badge",{y:60,opacity:0,scale:.92,duration:1.1,stagger:.16,ease:"back.out(1.5)",delay:.45,clearProps:"opacity,scale"});
  gsap.utils.toArray(".section-head,.cta-inner").forEach(el=>{
   gsap.from(el,{y:52,opacity:0,duration:1,ease:"power3.out",
    scrollTrigger:{trigger:el,start:"top 86%"}});});
  [".cat-grid",".steps",".partner-grid",".feat-grid"].forEach(sel=>{
   const grid=document.querySelector(sel);if(!grid)return;
   gsap.from(grid.children,{y:56,opacity:0,duration:.9,stagger:.09,ease:"power3.out",
    scrollTrigger:{trigger:grid,start:"top 88%"},clearProps:"transform,opacity"});});
  gsap.to(".orb.o1",{y:90,scrollTrigger:{trigger:".hero",start:"top top",end:"bottom top",scrub:1.2}});
  gsap.to(".hero-visual",{y:-46,scrollTrigger:{trigger:".hero",start:"top top",end:"bottom top",scrub:1.2}});
 }
})();
