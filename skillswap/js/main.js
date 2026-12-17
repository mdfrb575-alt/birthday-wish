(function(){
 const SS=window.SS;const _l=new URLSearchParams(location.search).get("lang");if(_l==="bn"||_l==="en")SS.lang=_l;SS.render();SS.autoCar();
 ["langEn","langEn2"].forEach(id=>document.getElementById(id).onclick=()=>SS.setLang("en"));
 ["langBn","langBn2"].forEach(id=>document.getElementById(id).onclick=()=>SS.setLang("bn"));
 const burger=document.getElementById("burger"),links=document.getElementById("navLinks");
 burger.onclick=()=>{const open=links.classList.toggle("open");burger.setAttribute("aria-expanded",open)};
 links.querySelectorAll("a").forEach(a=>a.onclick=()=>{links.classList.remove("open");
  links.querySelectorAll("a").forEach(x=>x.classList.remove("active"));a.classList.add("active")});
 const input=document.getElementById("searchInput"),sug=document.getElementById("suggestions");
 const allSkills=[...window.DATA.popular.map(s=>s[0]),
  ...window.DATA.categories.map(c=>c.n[0]),
  ...window.DATA.partners.flatMap(u=>[...u.teach,...u.want])];
 const uniq=[...new Set(allSkills)];
 input.addEventListener("input",()=>{
  const q=input.value.trim().toLowerCase();
  if(!q){sug.hidden=true;SS.doSearch("",false);document.getElementById("searchResult").textContent="";return}
  const hits=uniq.filter(s=>s.toLowerCase().includes(q)).slice(0,6);
  sug.innerHTML=hits.map(s=>`<button type="button">${s}</button>`).join("");
  sug.hidden=!hits.length;
  sug.querySelectorAll("button").forEach(b=>b.onclick=()=>{input.value=b.textContent;SS.doSearch(b.textContent)});
 });
 document.addEventListener("click",e=>{if(!e.target.closest(".search"))sug.hidden=true});
 document.getElementById("searchForm").onsubmit=e=>{e.preventDefault();SS.doSearch(input.value)};
 document.getElementById("carPrev").onclick=()=>{SS.carIndex=(SS.carIndex-1+window.DATA.testimonials.length)%window.DATA.testimonials.length;SS.renderCarousel();SS.autoCar()};
 document.getElementById("carNext").onclick=()=>{SS.carIndex=(SS.carIndex+1)%window.DATA.testimonials.length;SS.renderCarousel();SS.autoCar()};
 const io=new IntersectionObserver(es=>es.forEach(e=>{if(e.isIntersecting){e.target.classList.add("in");io.unobserve(e.target)}}),{threshold:0,rootMargin:"140px 0px"});
 document.querySelectorAll(".reveal").forEach(el=>io.observe(el));document.querySelectorAll(".hero .reveal").forEach(el=>el.classList.add("in"));
 if("serviceWorker" in navigator){navigator.serviceWorker.register("sw.js").catch(()=>{})}
 let deferred=null;const ib=document.getElementById("installBtn");
 window.addEventListener("beforeinstallprompt",e=>{e.preventDefault();deferred=e;ib.hidden=false});
 ib.onclick=async()=>{if(!deferred)return;deferred.prompt();await deferred.userChoice;deferred=null;ib.hidden=true};
 const q=new URLSearchParams(location.search).get("q");
 if(q){input.value=q;SS.doSearch(q,false)}
})();
