window.SS={lang:localStorage.getItem("skillswap-lang")||"en",carIndex:0,carTimer:null,
t(k){return window.I18N[this.lang][k]||k},
pick(pair){return pair[this.lang==="bn"?1:0]},
toast(msg){const el=document.getElementById("toast");el.textContent=msg;el.classList.add("show");clearTimeout(this._tt);this._tt=setTimeout(()=>el.classList.remove("show"),3600)},
render(){
 const L=this.lang,t=k=>this.t(k),p=pair=>this.pick(pair);
 document.documentElement.lang=L==="bn"?"bn":"en";
 document.querySelectorAll("[data-i18n]").forEach(el=>el.textContent=t(el.dataset.i18n));
 document.querySelectorAll("[data-i18n-ph]").forEach(el=>el.placeholder=t(el.dataset.i18nPh));
 ["langEn","langEn2"].forEach(id=>document.getElementById(id).classList.toggle("on",L==="en"));
 ["langBn","langBn2"].forEach(id=>document.getElementById(id).classList.toggle("on",L==="bn"));
 document.getElementById("popularChips").innerHTML=window.DATA.popular.map(s=>`<button type="button" data-q="${s[0]}">${p(s)}</button>`).join("");
 document.getElementById("catGrid").innerHTML=window.DATA.categories.map((c,i)=>`
  <button type="button" class="cat-card reveal in" style="--c:${c.c}" data-search="${c.n[0]} ${c.n[1]} ${c.d[0]}" data-cat="${i}">
   <span class="cat-icon">${c.icon}</span><h3>${p(c.n)}</h3><p>${p(c.d)}</p>
   <span class="cat-count">${c.count} ${t("skillsUnit")}</span></button>`).join("");
 document.getElementById("steps").innerHTML=window.DATA.steps.map((s,i)=>`
  <article class="step reveal in"><span class="step-num">0${i+1}</span><div class="step-icon">${s.icon}</div><h3>${p(s.t)}</h3><p>${p(s.d)}</p></article>`).join("");
 document.getElementById("partnerGrid").innerHTML=window.DATA.partners.map(u=>`
  <article class="partner reveal in" data-search="${u.name} ${u.country[0]} ${u.teach.join(" ")} ${u.want.join(" ")}">
   <span class="match-pill">${u.match}%</span>
   <span class="ava" style="background:${u.c}">${u.init}</span>
   <h3>${u.name}</h3><p class="country">📍 ${p(u.country)} · ${t("sample")}</p>
   <div class="skill-row"><small>${t("teaches")}</small>${u.teach.map(s=>`<span class="skill-tag">${s}</span>`).join("")}</div>
   <div class="skill-row"><small>${t("wants")}</small>${u.want.map(s=>`<span class="skill-tag want">${s}</span>`).join("")}</div>
   <div class="meta"><span>🗣️ ${p(u.lang)}</span><span>🕐 ${p(u.avail)}</span></div>
   <button class="btn primary soon">${t("viewProfile")}</button></article>`).join("");
 document.getElementById("featGrid").innerHTML=window.DATA.features.map(f=>`
  <article class="feat reveal in"><div class="feat-icon">${f.icon}</div><h3>${p(f.t)}</h3><p>${p(f.d)}</p></article>`).join("");
 document.getElementById("stats").innerHTML=window.DATA.stats.map(s=>`<div class="stat"><b>${s[0]}</b><span>${p(s[1])}</span></div>`).join("");
 this.renderCarousel();this.bindDynamic();
},
renderCarousel(){
 const p=pair=>this.pick(pair),items=window.DATA.testimonials,u=items[this.carIndex];
 document.getElementById("carTrack").innerHTML=`<figure class="testi"><span class="ava">${u.init}</span>
  <div class="stars" aria-label="${u.stars} stars">${"★".repeat(u.stars)}</div>
  <blockquote>“${p(u.text)}”</blockquote><figcaption>${u.name} · ${p(u.country)} · ${this.t("sample")}</figcaption></figure>`;
 document.getElementById("carDots").innerHTML=items.map((_,i)=>`<button aria-label="Testimonial ${i+1}" class="${i===this.carIndex?"on":""}" data-car="${i}"></button>`).join("");
 document.querySelectorAll("[data-car]").forEach(b=>b.onclick=()=>{this.carIndex=+b.dataset.car;this.renderCarousel();this.autoCar()});
},
autoCar(){clearInterval(this.carTimer);this.carTimer=setInterval(()=>{this.carIndex=(this.carIndex+1)%window.DATA.testimonials.length;this.renderCarousel()},6000)},
setLang(l){this.lang=l;localStorage.setItem("skillswap-lang",l);this.render();document.dispatchEvent(new CustomEvent("skillswap-lang"));const q=document.getElementById("searchInput").value.trim();if(q)this.doSearch(q,false)},
doSearch(q,scroll=true){
 const query=q.trim().toLowerCase(),res=document.getElementById("searchResult");
 document.getElementById("suggestions").hidden=true;
 if(!query){document.querySelectorAll("[data-search]").forEach(el=>el.classList.remove("hidden-card"));res.textContent=this.t("showingAll");return}
 let found=0;
 document.querySelectorAll("[data-search]").forEach(el=>{
  const hit=el.dataset.search.toLowerCase().includes(query)||query.split(/\s+/).some(w=>w.length>2&&el.dataset.search.toLowerCase().includes(w));
  el.classList.toggle("hidden-card",!hit);if(hit)found++});
 res.textContent=found?`${found} ${this.t("found")} “${q.trim()}”`:`${this.t("noFound")} “${q.trim()}” — ${this.t("tryPopular")}`;
 if(scroll)document.getElementById("categories").scrollIntoView({behavior:"smooth"});
},
bindDynamic(){
 document.querySelectorAll(".soon").forEach(b=>b.onclick=()=>this.toast(this.t("soon")));
 document.querySelectorAll("#popularChips button").forEach(b=>b.onclick=()=>{document.getElementById("searchInput").value=b.dataset.q;this.doSearch(b.dataset.q)});
 document.querySelectorAll(".cat-card").forEach(c=>c.onclick=()=>{
  document.querySelectorAll(".cat-card").forEach(x=>x.classList.remove("selected"));c.classList.add("selected");
  const name=window.DATA.categories[+c.dataset.cat].n[0];
  document.getElementById("searchInput").value=name;this.doSearch(name,false);
  document.getElementById("partners").scrollIntoView({behavior:"smooth"})});
}};
