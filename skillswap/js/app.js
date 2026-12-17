/* SkillSwap platform app — auth, profiles, catalog, matching, requests,
   messaging, sessions, credits, trust, passport, notifications.
   Storage: Plabon's Firebase RTDB (secret-hangout) using the same
   rules-compliant pattern as Birthday Wish short links:
   topic = sh-<16hex(sha256(seed))>, key = <13digits>-<hex>, value {m:JSON}.
   Honest limit: this is a working prototype backend, NOT production auth.
   Records sit at predictable paths; passwords are PBKDF2-hashed (never
   stored plain) but anyone who knows an email could read the hash or
   overwrite a record. Production needs Firebase Auth + security rules
   (or Supabase) before real public launch. */
(function(){
"use strict";
const FB="https://secret-hangout-default-rtdb.firebaseio.com";
const FIXED_KEY="0000000000001-aaaaaaaa";
const $=id=>document.getElementById(id);
const esc=s=>String(s==null?"":s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const lang=()=>window.SS?window.SS.lang:"en";
const T={
en:{login:"Log In",join:"Join SkillSwap",joinShort:"Join",logout:"Log Out",myDash:"My Dashboard",welcome:"Welcome back",createAccount:"Create your account",
name:"Your name",email:"Email",password:"Password",country:"Country",languages:"Languages you speak",availability:"Availability",
bio:"Short bio",teach:"I can teach",learn:"I want to learn",pickTeach:"Pick skills you can teach",pickLearn:"Pick skills you want to learn",
signupBtn:"Create Account — It's Free",loginBtn:"Log In",haveAccount:"Already have an account?",noAccount:"New to SkillSwap?",
errFill:"Please fill name, email and a password of 6+ characters.",errEmail:"Please enter a valid email address.",
errExists:"An account with this email already exists. Please log in.",errNoUser:"No account found for this email. Please sign up first.",
errPass:"Wrong password. Please try again.",errNet:"Network problem — check your internet and try again.",
security:"Prototype security note: your password is stored only as a strong hash, never as plain text. Still, do not reuse an important password here — full production security (Firebase Auth) comes before public launch.",
catalogKicker:"Skill Catalog",catalogTitle:"Every skill you can exchange",catalogLead:"Search the full catalog. Tap Teach or Learn to add a skill to your profile.",
catalogSearch:"Search skills… e.g. guitar, IELTS, design",allCats:"All",example:"Example:",teachBtn:"✋ I can teach",learnBtn:"🎓 I want to learn",
addedTeach:"Added to skills you teach",addedLearn:"Added to skills you want to learn",removed:"Removed from your profile",
loginFirst:"Create a free account to save this to your profile.",level:{Beginner:"Beginner",Intermediate:"Intermediate",Advanced:"Advanced"},
exploreKicker:"Real Members",exploreTitle:"Explore real SkillSwap members",exploreLead:"Real profiles created on SkillSwap — matched against your skills when you are logged in.",
noUsers:"No real members yet — be the first! Create your account and your profile will appear here.",
match:"match",sendRequest:"Send Swap Request",message:"Message",viewProfile:"View Profile",
reqSent:"Swap request sent!",reqMsg:"Hi! I would love to exchange skills with you on SkillSwap.",
credits:"Skill Credits",trust:"Trust Score",sessionsDone:"Sessions Done",passport:"Learning Passport",
tabOverview:"Overview",tabRequests:"Requests",tabMessages:"Messages",tabSessions:"Sessions",tabNotifs:"Notifications",tabProfile:"Edit Profile",
incoming:"Incoming requests",outgoing:"Sent requests",accept:"Accept",decline:"Decline",accepted:"Accepted",declined:"Declined",pending:"Pending",
noRequests:"No requests yet. Explore members and send your first swap request!",
noMessages:"No messages yet. Accept a request or message a member to start.",
noSessions:"No sessions yet. Accepted requests become sessions you can schedule.",
noNotifs:"No notifications yet.",noPassport:"Your passport is empty — complete a session to earn your first stamp!",
schedule:"Schedule session",sessionWhen:"Date & time",sessionTopic:"Session topic",saveSession:"Save Session",
completeSession:"Mark Completed",completed:"Completed",review:"Leave review",rating:"Rating (1–5)",reviewText:"How was the session?",
submitReview:"Submit Review",thanksReview:"Thanks! Your review was sent.",
creditNote:"Complete a learning session: 10 credits go to your teacher. Teach a session: earn 10 credits.",
welcomeCredits:"Welcome bonus",sessionCredit:"Session credit",saveProfile:"Save Profile",profileSaved:"Profile saved!",
typeMsg:"Type a message…",send:"Send",back:"← Back",close:"Close",you:"You",memberSince:"Member since",
notifRequest:"sent you a swap request",notifAccept:"accepted your swap request",notifDecline:"declined your swap request",
notifMsg:"sent you a message",notifSession:"scheduled a session with you",notifComplete:"marked a session completed",
notifReview:"left you a review",notifCredit:"You earned 10 skill credits!",loggedInAs:"Logged in as",
startSwap:"Start Swapping — It's Free",dashTitle:"Your SkillSwap Dashboard",editHint:"Keep your teach/learn skills updated for better matches.",
showcaseKicker:"Skill Showcase",showcaseTitle:"Skills people are exchanging",showcaseLead:"Real examples from the catalog — tap a skill to see the full catalog.",viewCatalog:"View full catalog →",
catalogPageKicker:"Skill Catalog",catalogPageTitle:"Every skill you can exchange",explorePageKicker:"Explore",explorePageTitle:"Find your skill partner",howPageKicker:"How It Works",howPageTitle:"Exchange skills, step by step",
myProfile:"My Profile",editProfileBtn:"✏️ Edit Profile",shareProfile:"🔗 Copy Profile Link",linkCopied:"Profile link copied!",about:"About",skillShowcase:"Skill Showcase — I can teach",wantsLearn:"Wants to learn",
portfolio:"Portfolio & Work",portfolioEmpty:"No portfolio added yet — edit your profile to showcase your work.",reviews:"Reviews",noReviews:"No reviews yet — complete a session to earn your first review.",
headline:"Headline",headlinePh:"e.g. Graphic designer teaching Canva & branding",portfolioPh:"One work per line: Title | link | short description",
showcaseNote:"Your showcase note",showcaseNotePh:"What exactly will you teach? e.g. Logo design in Canva, step by step",skillLevel:"Your level",
sampleProfile:"Sample profile",backExplore:"← Back to Explore",profileNotFound:"Profile not found — it may have been removed.",findInCatalog:"Find in catalog",
availOpts:["Flexible","Weekdays","Weekends","Evenings","Mornings"],countryPh:"e.g. Bangladesh",langPh:"e.g. Bangla, English",bioPh:"Tell people about yourself…",
topicPh:"e.g. English speaking practice",reqFor:"Swap request",sessionWith:"Session with",teacher:"Teacher",learner:"Learner"},
bn:{login:"লগ ইন",join:"SkillSwap-এ যোগ দিন",joinShort:"যোগ দিন",logout:"লগ আউট",myDash:"আমার ড্যাশবোর্ড",welcome:"আবার স্বাগতম",createAccount:"তোমার অ্যাকাউন্ট তৈরি করো",
name:"তোমার নাম",email:"ইমেইল",password:"পাসওয়ার্ড",country:"দেশ",languages:"তুমি যেসব ভাষা বলো",availability:"কখন সময় পাও",
bio:"সংক্ষিপ্ত পরিচিতি",teach:"আমি শেখাতে পারি",learn:"আমি শিখতে চাই",pickTeach:"তুমি যেসব দক্ষতা শেখাতে পারো বেছে নাও",pickLearn:"তুমি যেসব দক্ষতা শিখতে চাও বেছে নাও",
signupBtn:"অ্যাকাউন্ট তৈরি করো — সম্পূর্ণ ফ্রি",loginBtn:"লগ ইন করো",haveAccount:"ইতিমধ্যে অ্যাকাউন্ট আছে?",noAccount:"SkillSwap-এ নতুন?",
errFill:"নাম, ইমেইল ও কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড দাও।",errEmail:"সঠিক ইমেইল ঠিকানা দাও।",
errExists:"এই ইমেইলে ইতিমধ্যে অ্যাকাউন্ট আছে। লগ ইন করো।",errNoUser:"এই ইমেইলে কোনো অ্যাকাউন্ট নেই। আগে সাইন আপ করো।",
errPass:"ভুল পাসওয়ার্ড। আবার চেষ্টা করো।",errNet:"নেটওয়ার্ক সমস্যা — ইন্টারনেট দেখে আবার চেষ্টা করো।",
security:"প্রোটোটাইপ নিরাপত্তা নোট: তোমার পাসওয়ার্ড শুধু শক্তিশালী হ্যাশ হিসেবে রাখা হয়, কখনোই সরাসরি লেখা থাকে না। তবু এখানে গুরুত্বপূর্ণ পাসওয়ার্ড আবার ব্যবহার কোরো না — পাবলিক লঞ্চের আগে পূর্ণ নিরাপত্তা (Firebase Auth) আসবে।",
catalogKicker:"দক্ষতার তালিকা",catalogTitle:"বিনিময় করা যায় এমন সব দক্ষতা",catalogLead:"পুরো তালিকা খুঁজুন। শেখাতে পারি বা শিখতে চাই চাপ দিলে দক্ষতা তোমার প্রোফাইলে যোগ হবে।",
catalogSearch:"দক্ষতা খুঁজুন… যেমন গিটার, IELTS, ডিজাইন",allCats:"সব",example:"উদাহরণ:",teachBtn:"✋ শেখাতে পারি",learnBtn:"🎓 শিখতে চাই",
addedTeach:"শেখানোর দক্ষতায় যোগ হয়েছে",addedLearn:"শেখার দক্ষতায় যোগ হয়েছে",removed:"প্রোফাইল থেকে সরানো হয়েছে",
loginFirst:"প্রোফাইলে রাখতে ফ্রি অ্যাকাউন্ট তৈরি করো।",level:{Beginner:"শুরুর স্তর",Intermediate:"মাঝারি স্তর",Advanced:"উন্নত স্তর"},
exploreKicker:"আসল সদস্য",exploreTitle:"আসল SkillSwap সদস্যদের দেখুন",exploreLead:"SkillSwap-এ তৈরি আসল প্রোফাইল — লগ ইন থাকলে তোমার দক্ষতার সঙ্গে মিল দেখানো হয়।",
noUsers:"এখনো কোনো আসল সদস্য নেই — প্রথম হও! অ্যাকাউন্ট তৈরি করলেই তোমার প্রোফাইল এখানে আসবে।",
match:"মিল",sendRequest:"বিনিময়ের অনুরোধ পাঠাও",message:"মেসেজ",viewProfile:"প্রোফাইল দেখুন",
reqSent:"বিনিময়ের অনুরোধ পাঠানো হয়েছে!",reqMsg:"হাই! SkillSwap-এ তোমার সঙ্গে দক্ষতা বিনিময় করতে চাই।",
credits:"স্কিল ক্রেডিট",trust:"বিশ্বাস স্কোর",sessionsDone:"সম্পন্ন সেশন",passport:"লার্নিং পাসপোর্ট",
tabOverview:"সারসংক্ষেপ",tabRequests:"অনুরোধ",tabMessages:"মেসেজ",tabSessions:"সেশন",tabNotifs:"নোটিফিকেশন",tabProfile:"প্রোফাইল বদলাও",
incoming:"আসা অনুরোধ",outgoing:"পাঠানো অনুরোধ",accept:"গ্রহণ করো",decline:"ফিরিয়ে দাও",accepted:"গৃহীত",declined:"প্রত্যাখ্যাত",pending:"অপেক্ষমাণ",
noRequests:"এখনো কোনো অনুরোধ নেই। সদস্যদের দেখে প্রথম অনুরোধ পাঠাও!",
noMessages:"এখনো কোনো মেসেজ নেই। অনুরোধ গ্রহণ করো বা সদস্যকে মেসেজ পাঠাও।",
noSessions:"এখনো কোনো সেশন নেই। গৃহীত অনুরোধ থেকে সেশন তৈরি হয়।",
noNotifs:"এখনো কোনো নোটিফিকেশন নেই।",noPassport:"তোমার পাসপোর্ট খালি — সেশন সম্পন্ন করে প্রথম স্ট্যাম্প অর্জন করো!",
schedule:"সেশন ঠিক করো",sessionWhen:"তারিখ ও সময়",sessionTopic:"সেশনের বিষয়",saveSession:"সেশন রাখো",
completeSession:"সম্পন্ন হিসেবে চিহ্ন দাও",completed:"সম্পন্ন",review:"মতামত দাও",rating:"রেটিং (১–৫)",reviewText:"সেশনটা কেমন ছিল?",
submitReview:"মতামত পাঠাও",thanksReview:"ধন্যবাদ! তোমার মতামত পাঠানো হয়েছে।",
creditNote:"শেখার সেশন সম্পন্ন হলে শিক্ষক পান ১০ ক্রেডিট। শেখালে তুমি পাও ১০ ক্রেডিট।",
welcomeCredits:"স্বাগত বোনাস",sessionCredit:"সেশনের ক্রেডিট",saveProfile:"প্রোফাইল রাখো",profileSaved:"প্রোফাইল রাখা হয়েছে!",
typeMsg:"মেসেজ লেখো…",send:"পাঠাও",back:"← ফিরে যাও",close:"বন্ধ করো",you:"তুমি",memberSince:"সদস্য হয়েছেন",
notifRequest:"তোমাকে বিনিময়ের অনুরোধ পাঠিয়েছেন",notifAccept:"তোমার অনুরোধ গ্রহণ করেছেন",notifDecline:"তোমার অনুরোধ ফিরিয়ে দিয়েছেন",
notifMsg:"তোমাকে মেসেজ পাঠিয়েছেন",notifSession:"তোমার সঙ্গে সেশন ঠিক করেছেন",notifComplete:"একটি সেশন সম্পন্ন হিসেবে চিহ্ন দিয়েছেন",
notifReview:"তোমাকে মতামত দিয়েছেন",notifCredit:"তুমি ১০ স্কিল ক্রেডিট পেয়েছ!",loggedInAs:"লগ ইন করা আছে",
startSwap:"বিনিময় শুরু করো — সম্পূর্ণ ফ্রি",dashTitle:"তোমার SkillSwap ড্যাশবোর্ড",editHint:"ভালো মিলের জন্য শেখানো/শেখার দক্ষতা হালনাগাদ রাখো।",
showcaseKicker:"দক্ষতার প্রদর্শনী",showcaseTitle:"মানুষ যেসব দক্ষতা বিনিময় করছে",showcaseLead:"তালিকা থেকে আসল উদাহরণ — পুরো তালিকা দেখতে দক্ষতায় ট্যাপ করো।",viewCatalog:"পুরো তালিকা দেখুন →",
catalogPageKicker:"দক্ষতার তালিকা",catalogPageTitle:"বিনিময় করা যায় এমন সব দক্ষতা",explorePageKicker:"খুঁজে দেখুন",explorePageTitle:"তোমার দক্ষতা-সঙ্গী খুঁজুন",howPageKicker:"কীভাবে কাজ করে",howPageTitle:"ধাপে ধাপে দক্ষতা বিনিময়",
myProfile:"আমার প্রোফাইল",editProfileBtn:"✏️ প্রোফাইল বদলাও",shareProfile:"🔗 প্রোফাইলের লিংক কপি",linkCopied:"প্রোফাইলের লিংক কপি হয়েছে!",about:"পরিচিতি",skillShowcase:"দক্ষতার প্রদর্শনী — আমি শেখাতে পারি",wantsLearn:"শিখতে চায়",
portfolio:"পোর্টফোলিও ও কাজ",portfolioEmpty:"এখনো পোর্টফোলিও যোগ করা হয়নি — কাজ দেখাতে প্রোফাইল বদলাও।",reviews:"মতামত",noReviews:"এখনো কোনো মতামত নেই — সেশন সম্পন্ন করে প্রথম মতামত অর্জন করো।",
headline:"শিরোনাম (Headline)",headlinePh:"যেমন গ্রাফিক ডিজাইনার — Canva ও ব্র্যান্ডিং শেখাই",portfolioPh:"প্রতি লাইনে একটি কাজ: শিরোনাম | লিংক | সংক্ষিপ্ত বিবরণ",
showcaseNote:"তোমার প্রদর্শনীর নোট",showcaseNotePh:"ঠিক কী শেখাবে? যেমন ধাপে ধাপে Canva-তে লোগো ডিজাইন",skillLevel:"তোমার স্তর",
sampleProfile:"নমুনা প্রোফাইল",backExplore:"← Explore-এ ফিরে যাও",profileNotFound:"প্রোফাইল পাওয়া যায়নি — হয়তো সরিয়ে ফেলা হয়েছে।",findInCatalog:"তালিকায় খুঁজুন",
availOpts:["নমনীয় সময়","কর্মদিবসে","সপ্তাহান্তে","সন্ধ্যায়","সকালে"],countryPh:"যেমন বাংলাদেশ",langPh:"যেমন বাংলা, ইংরেজি",bioPh:"নিজের সম্পর্কে বলো…",
topicPh:"যেমন ইংরেজি বলা অনুশীলন",reqFor:"বিনিময়ের অনুরোধ",sessionWith:"সেশন কার সঙ্গে",teacher:"শিক্ষক",learner:"শিক্ষার্থী"}};
const t=k=>T[lang()][k]||T.en[k]||k;
const skillName=id=>{const s=window.CATALOG_BY_ID[id];return s?s[lang()==="bn"?3:2]:id};
const initials=n=>n.trim().split(/\s+/).slice(0,2).map(w=>w[0]||"").join("").toUpperCase()||"S";
const AVA_COLORS=["#7C3AED","#2563EB","#DB2777","#059669","#EA580C","#0891B2"];
const avaColor=uid=>AVA_COLORS[[...uid].reduce((a,c)=>a+c.charCodeAt(0),0)%AVA_COLORS.length];

/* ---------- Firebase RTDB helpers ---------- */
async function shaHex(str){const b=await crypto.subtle.digest("SHA-256",new TextEncoder().encode(str));
 return [...new Uint8Array(b)].map(x=>x.toString(16).padStart(2,"0")).join("")}
const topic=async seed=>"sh-"+(await shaHex(seed)).slice(0,16);
async function fbGet(path){const r=await fetch(FB+path+".json");if(!r.ok)throw new Error("fb "+r.status);return r.json()}
async function fbPut(path,obj){const r=await fetch(FB+path+".json",{method:"PUT",headers:{"Content-Type":"application/json"},
 body:JSON.stringify({m:JSON.stringify(obj)})});if(!r.ok)throw new Error("fb "+r.status);return r.json()}
const parseRec=rec=>{try{return rec&&rec.m?JSON.parse(rec.m):null}catch(e){return null}};
const userPath=async email=>"/"+await topic("skillswap:user:"+email)+"/"+FIXED_KEY;
const inboxTopic=async uid=>await topic("skillswap:inbox:"+uid);
const uidOf=async email=>(await shaHex("skillswap:uid:"+email)).slice(0,20);
async function pushInbox(uid,event){
 const key=Date.now()+"-"+[...crypto.getRandomValues(new Uint8Array(5))].map(x=>x.toString(16).padStart(2,"0")).join("");
 event.id=key;event.at=Date.now();
 await fbPut("/"+await inboxTopic(uid)+"/"+key,event);return event}
async function readInbox(uid){
 const all=await fbGet("/"+await inboxTopic(uid));if(!all)return[];
 return Object.values(all).map(parseRec).filter(Boolean).sort((a,b)=>(a.at||0)-(b.at||0))}
/* directory: 8 shards so explore can list real users */
const SHARDS=8;
const shardOf=uid=>parseInt(uid.slice(0,2),16)%SHARDS;
const dirPath=async shard=>"/"+await topic("skillswap:directory:"+shard)+"/"+FIXED_KEY;
async function publishProfile(acct){
 const shard=shardOf(acct.uid),path=await dirPath(shard);
 const cur=parseRec(await fbGet(path))||{users:{}};
 cur.users[acct.uid]=publicProfile(acct);
 await fbPut(path,cur)}
function publicProfile(a){return{uid:a.uid,name:a.name,country:a.profile.country||"",languages:a.profile.languages||"",
 availability:a.profile.availability||"",bio:a.profile.bio||"",headline:a.profile.headline||"",portfolio:a.profile.portfolio||"",
 skillDetails:a.profile.skillDetails||{},teach:a.profile.teach||[],learn:a.profile.learn||[],
 reviewsList:(a.passport||[]).filter(p=>p.kind==="review").map(p=>({from:p.from||"",rating:p.rating||5,text:p.text||"",at:p.at})),
 credits:a.credits,trust:a.trust,reviews:a.reviews,sessionsDone:a.sessionsDone,created:a.created}}
function normalizeAcct(a){if(!a)return a;a.profile=a.profile||{};
 a.profile.teach=a.profile.teach||[];a.profile.learn=a.profile.learn||[];
 a.profile.headline=a.profile.headline||"";a.profile.portfolio=a.profile.portfolio||"";
 a.profile.skillDetails=a.profile.skillDetails||{};a.passport=a.passport||[];return a}
async function fetchDirectory(){
 const paths=await Promise.all([...Array(SHARDS).keys()].map(dirPath));
 const recs=await Promise.all(paths.map(p=>fbGet(p).catch(()=>null)));
 const users={};recs.forEach(r=>{const d=parseRec(r);if(d&&d.users)Object.assign(users,d.users)});
 return Object.values(users)}

/* ---------- password hashing (PBKDF2) ---------- */
const b64=buf=>btoa(String.fromCharCode(...new Uint8Array(buf)));
async function hashPass(pass,saltB64,iter){
 const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(pass),"PBKDF2",false,["deriveBits"]);
 const bits=await crypto.subtle.deriveBits({name:"PBKDF2",salt:Uint8Array.from(atob(saltB64),c=>c.charCodeAt(0)),
  iterations:iter,hash:"SHA-256"},key,256);return b64(bits)}

/* ---------- state ---------- */
let me=null;           // account object when logged in
let inbox=[];          // events addressed to me
let directory=[];      // real users
let pendingSkill=null; // {id,mode} chosen before signup
const sessionKey="skillswap-session";
function saveSession(){if(me)localStorage.setItem(sessionKey,JSON.stringify({email:me.email}));
 else localStorage.removeItem(sessionKey)}
async function saveAccount(){await fbPut(await userPath(me.email),me);await publishProfile(me)}
function toast(msg){if(window.SS)window.SS.toast(msg)}

/* ---------- derived data from inbox ---------- */
function myRequests(){
 const reqs={},out=JSON.parse(localStorage.getItem("skillswap-outgoing")||"[]");
 inbox.forEach(e=>{
  if(e.type==="request")reqs[e.reqId]={...e,dir:"in",status:"pending"};
  if(e.type==="request-status"&&reqs[e.reqId])reqs[e.reqId].status=e.status;
 });
 out.forEach(r=>{if(!reqs[r.reqId])reqs[r.reqId]={...r,dir:"out",status:r.status||"pending"}});
 const localStatus=JSON.parse(localStorage.getItem("skillswap-req-status")||"{}");
 Object.entries(localStatus).forEach(([id,st])=>{if(reqs[id])reqs[id].status=st});
 inbox.forEach(e=>{if(e.type==="request-status"&&reqs[e.reqId]&&reqs[e.reqId].dir==="out")reqs[e.reqId].status=e.status});
 return Object.values(reqs).sort((a,b)=>(b.at||0)-(a.at||0))}
function mySessions(){
 const map={};
 const local=JSON.parse(localStorage.getItem("skillswap-sessions")||"[]");
 local.forEach(s=>map[s.sessionId]=s);
 inbox.forEach(e=>{
  if(e.type==="session")map[e.sessionId]={...e};
  if(e.type==="session-complete"&&map[e.sessionId]){map[e.sessionId].completedBy=map[e.sessionId].completedBy||[];
   if(!map[e.sessionId].completedBy.includes(e.fromUid))map[e.sessionId].completedBy.push(e.fromUid)}
 });
 return Object.values(map).sort((a,b)=>(b.at||0)-(a.at||0))}
function conversations(){
 const map={};
 const local=JSON.parse(localStorage.getItem("skillswap-sent-msgs")||"[]");
 local.forEach(m=>{(map[m.toUid]=map[m.toUid]||{uid:m.toUid,name:m.toName,msgs:[]}).msgs.push({...m,mine:true})});
 inbox.filter(e=>e.type==="msg").forEach(m=>{
  (map[m.fromUid]=map[m.fromUid]||{uid:m.fromUid,name:m.fromName,msgs:[]}).msgs.push(m)});
 Object.values(map).forEach(c=>c.msgs.sort((a,b)=>(a.at||0)-(b.at||0)));
 return Object.values(map).sort((a,b)=>((b.msgs[b.msgs.length-1]||{}).at||0)-((a.msgs[a.msgs.length-1]||{}).at||0))}
function unreadCount(){
 const seen=+(localStorage.getItem("skillswap-seen-at")||0);
 return inbox.filter(e=>(e.at||0)>seen&&e.type!=="msg").length+
        inbox.filter(e=>e.type==="msg"&&(e.at||0)>seen).length}
async function syncInboxEffects(){
 /* apply reviews & credits addressed to me, once each */
 if(!me)return;let changed=false;me.applied=me.applied||{};
 for(const e of inbox){
  if(me.applied[e.id])continue;
  if(e.type==="review"){me.reviews=(me.reviews||0)+1;
   me.trust=Math.round((((me.trust||5)*(me.reviews-1))+e.rating)/me.reviews*10)/10;
   me.passport=me.passport||[];me.passport.push({kind:"review",from:e.fromName,rating:e.rating,text:e.text||"",at:e.at});
   me.applied[e.id]=1;changed=true}
  if(e.type==="credit"){me.credits=(me.credits||0)+10;me.applied[e.id]=1;changed=true;
   toast(t("notifCredit"))}
 }
 if(changed)await saveAccount().catch(()=>{})}

/* ---------- modal shell ---------- */
function openModal(html,wide){
 let back=$("appModal");
 if(!back){back=document.createElement("div");back.id="appModal";back.className="modal-back";
  back.innerHTML='<div class="modal" role="dialog" aria-modal="true"></div>';document.body.appendChild(back);
  back.addEventListener("click",e=>{if(e.target===back)closeModal()});
  document.addEventListener("keydown",e=>{if(e.key==="Escape")closeModal()})}
 const m=back.querySelector(".modal");m.className="modal"+(wide?" wide":"");
 m.innerHTML='<button class="modal-close" aria-label="'+esc(t("close"))+'">✕</button>'+html;
 m.querySelector(".modal-close").onclick=closeModal;
 back.classList.add("open");document.body.style.overflow="hidden";
 const f=m.querySelector("input,textarea,select");if(f)setTimeout(()=>f.focus({preventScroll:true}),60);back.scrollTop=0;
 return m}
function closeModal(){const b=$("appModal");if(b)b.classList.remove("open");document.body.style.overflow=""}

/* ---------- auth ---------- */
function skillChips(selected,cls){
 return '<div class="chip-pick '+cls+'">'+window.CATALOG.map(s=>
  '<button type="button" data-skill="'+s[0]+'" class="'+(selected.includes(s[0])?"on":"")+'">'+esc(s[lang()==="bn"?3:2])+"</button>").join("")+"</div>"}
function bindChips(m,cls,set){
 m.querySelectorAll("."+cls+" button").forEach(b=>b.onclick=()=>{
  const id=b.dataset.skill;
  if(set.has(id)){set.delete(id);b.classList.remove("on")}else{set.add(id);b.classList.add("on")}});
}
function openAuth(mode){
 mode=mode||"signup";
 const teach=new Set(),learn=new Set();
 if(pendingSkill){(pendingSkill.mode==="teach"?teach:learn).add(pendingSkill.id)}
 const m=openModal(
  '<h2>'+esc(mode==="signup"?t("createAccount"):t("welcome"))+'</h2>'+
  '<p class="sub">SkillSwap — '+esc(t("loginFirst"))+'</p>'+
  '<div class="auth-tabs"><button data-mode="login" class="'+(mode==="login"?"on":"")+'">'+esc(t("login"))+'</button>'+
  '<button data-mode="signup" class="'+(mode==="signup"?"on":"")+'">'+esc(t("join"))+'</button></div>'+
  '<div class="form-err" id="authErr"></div>'+
  '<form id="authForm">'+
  (mode==="signup"?'<div class="field"><label>'+esc(t("name"))+'</label><input id="aName" autocomplete="name" required></div>':"")+
  '<div class="field"><label>'+esc(t("email"))+'</label><input id="aEmail" type="email" autocomplete="email" required></div>'+
  '<div class="field"><label>'+esc(t("password"))+'</label><input id="aPass" type="password" autocomplete="'+(mode==="signup"?"new-password":"current-password")+'" required></div>'+
  (mode==="signup"?
   '<div class="field-row"><div class="field"><label>'+esc(t("country"))+'</label><input id="aCountry" placeholder="'+esc(t("countryPh"))+'"></div>'+
   '<div class="field"><label>'+esc(t("languages"))+'</label><input id="aLangs" placeholder="'+esc(t("langPh"))+'"></div></div>'+
   '<div class="field"><label>'+esc(t("pickTeach"))+'</label>'+skillChips([...teach],"chips-teach")+'</div>'+
   '<div class="field"><label>'+esc(t("pickLearn"))+'</label>'+skillChips([...learn],"chips-learn")+'</div>':"")+
  '<button class="btn primary full" id="authSubmit" type="submit">'+esc(mode==="signup"?t("signupBtn"):t("loginBtn"))+'</button></form>'+
  '<p class="security-note">🔒 '+esc(t("security"))+'</p>');
 m.querySelectorAll(".auth-tabs button").forEach(b=>b.onclick=()=>openAuth(b.dataset.mode));
 if(mode==="signup"){bindChips(m,"chips-teach",teach);bindChips(m,"chips-learn",learn)}
 m.querySelector("#authForm").onsubmit=async e=>{
  e.preventDefault();
  const err=m.querySelector("#authErr"),btn=m.querySelector("#authSubmit");
  const email=m.querySelector("#aEmail").value.trim().toLowerCase();
  const pass=m.querySelector("#aPass").value;
  const fail=msg=>{err.textContent=msg;err.classList.add("show");btn.disabled=false};
  err.classList.remove("show");btn.disabled=true;
  if(!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email))return fail(t("errEmail"));
  if(pass.length<6)return fail(t("errFill"));
  try{
   const path=await userPath(email);
   const existing=parseRec(await fbGet(path));
   if(mode==="signup"){
    const name=m.querySelector("#aName").value.trim();
    if(!name)return fail(t("errFill"));
    if(existing)return fail(t("errExists"));
    const salt=b64(crypto.getRandomValues(new Uint8Array(16)));
    const acct={v:1,uid:await uidOf(email),name,email,salt,iter:120000,
     hash:await hashPass(pass,salt,120000),created:Date.now(),
     credits:50,trust:5,reviews:0,sessionsDone:0,applied:{},
     passport:[{kind:"welcome",at:Date.now()}],
     profile:{country:m.querySelector("#aCountry").value.trim(),
      languages:m.querySelector("#aLangs").value.trim(),availability:"",bio:"",headline:"",portfolio:"",skillDetails:{},
      teach:[...teach],learn:[...learn]}};
    me=acct;await saveAccount();
   }else{
    if(!existing)return fail(t("errNoUser"));
    const h=await hashPass(pass,existing.salt,existing.iter||120000);
    if(h!==existing.hash)return fail(t("errPass"));
    me=normalizeAcct(existing);
   }
   pendingSkill=null;saveSession();closeModal();
   await afterLogin();
   toast("🎉 "+t("welcome")+", "+me.name.split(" ")[0]+"!");
   openDashboard("overview");
  }catch(ex){console.error("SkillSwap auth",ex);fail(t("errNet"))}
 };
}
async function afterLogin(){
 renderNav();await refreshInbox();await loadDirectory();renderCatalog();renderExplore()}
async function refreshInbox(){if(!me)return;inbox=await readInbox(me.uid).catch(()=>inbox);
 await syncInboxEffects();renderNav()}
function logout(){me=null;inbox=[];saveSession();renderNav();renderCatalog();renderExplore();closeModal();navigate("home")}

/* ---------- nav ---------- */
function renderNav(){
 const actions=document.querySelector(".nav-actions");if(!actions)return;
 let slot=$("navAuthSlot");
 if(!slot){slot=document.createElement("span");slot.id="navAuthSlot";slot.className="nav-user";
  const burger=$("burger");actions.insertBefore(slot,burger)}
 /* hide legacy soon buttons */
 actions.querySelectorAll(".btn.soon,[data-i18n=login],[data-i18n=join]").forEach(b=>b.style.display="none");
 if(me){
  const un=unreadCount();
  slot.innerHTML='<button class="btn ghost small" id="navDash">'+esc(t("myDash"))+'</button>'+
   '<button class="nav-ava" id="navAva" aria-label="'+esc(t("myDash"))+'" style="background:'+avaColor(me.uid)+'">'+esc(initials(me.name))+
   (un?'<span class="bell-badge">'+un+"</span>":"")+"</button>"+
   '<button class="btn ghost small" id="navLogout">'+esc(t("logout"))+"</button>";
  $("navDash").onclick=()=>openDashboard("overview");
  $("navAva").onclick=()=>navigate("profile/me");$("navAva").title=t("myProfile");
  $("navLogout").onclick=logout;
 }else{
  slot.innerHTML='<button class="btn ghost" id="navLogin">'+esc(t("login"))+'</button>'+
   '<button class="btn primary" id="navJoin">'+esc(innerWidth<=640?t("joinShort"):t("join"))+"</button>";
  $("navLogin").onclick=()=>openAuth("login");
  $("navJoin").onclick=()=>openAuth("signup");
 }
}

/* ---------- catalog ---------- */
let catFilter=-1,catQuery="";
function renderCatalog(){
 const grid=$("catalogGrid");if(!grid)return;
 $("catalogCats").innerHTML='<button data-cat="-1" class="'+(catFilter===-1?"on":"")+'">'+esc(t("allCats"))+"</button>"+
  window.DATA.categories.map((c,i)=>'<button data-cat="'+i+'" class="'+(catFilter===i?"on":"")+'">'+c.icon+" "+
   esc(c.n[lang()==="bn"?1:0])+"</button>").join("");
 $("catalogCats").querySelectorAll("button").forEach(b=>b.onclick=()=>{catFilter=+b.dataset.cat;renderCatalog()});
 const q=catQuery.trim().toLowerCase();
 const items=window.CATALOG.filter(s=>(catFilter===-1||s[1]===catFilter)&&
  (!q||(s[2]+" "+s[3]+" "+s[4]+" "+s[5]).toLowerCase().includes(q)));
 grid.innerHTML=items.map(s=>{
  const inTeach=me&&me.profile.teach.includes(s[0]),inLearn=me&&me.profile.learn.includes(s[0]);
  return '<article class="skill-card"><span class="sc-cat">'+esc(window.DATA.categories[s[1]].n[lang()==="bn"?1:0])+"</span>"+
   "<h3>"+esc(s[lang()==="bn"?3:2])+"</h3><p><b>"+esc(t("example"))+"</b> "+esc(s[lang()==="bn"?5:4])+"</p>"+
   '<span class="level">'+esc(t("level")[s[6]]||s[6])+'</span><div class="sc-actions">'+
   '<button class="teach-btn '+(inTeach?"on":"")+'" data-skill="'+s[0]+'" data-mode="teach">'+esc(t("teachBtn"))+"</button>"+
   '<button class="learn-btn '+(inLearn?"on":"")+'" data-skill="'+s[0]+'" data-mode="learn">'+esc(t("learnBtn"))+"</button></div></article>"}).join("")||
  '<div class="empty-state">'+esc(t("noUsers"))+"</div>";
 grid.querySelectorAll(".sc-actions button").forEach(b=>b.onclick=()=>toggleSkill(b.dataset.skill,b.dataset.mode));
}
async function toggleSkill(id,mode){
 if(!me){pendingSkill={id,mode};openAuth("signup");return}
 const list=me.profile[mode],other=me.profile[mode==="teach"?"learn":"teach"];
 const i=list.indexOf(id);
 if(i>=0){list.splice(i,1);toast(t("removed"))}
 else{list.push(id);const j=other.indexOf(id);if(j>=0)other.splice(j,1);
  toast(mode==="teach"?t("addedTeach"):t("addedLearn"))}
 renderCatalog();
 try{await saveAccount()}catch(e){toast(t("errNet"))}
}

/* ---------- explore real users + matching ---------- */
function matchScore(u){
 if(!me)return null;
 const myTeach=new Set(me.profile.teach),myLearn=new Set(me.profile.learn);
 const a=(u.teach||[]).filter(s=>myLearn.has(s)).length;
 const b=(u.learn||[]).filter(s=>myTeach.has(s)).length;
 if(!a&&!b)return 40;
 return Math.min(98,55+a*18+b*18)}
async function loadDirectory(){directory=await fetchDirectory().catch(()=>directory)}
function userCard(u){
 const score=matchScore(u);
 return '<article class="user-card">'+(score!==null?'<span class="match-pill">'+score+"% "+esc(t("match"))+"</span>":"")+
  '<span class="ava" style="background:'+avaColor(u.uid)+'">'+esc(initials(u.name))+"</span>"+
  "<h3>"+esc(u.name)+'</h3><p class="country">📍 '+esc(u.country||"—")+" · ⭐ "+(u.trust||5)+
  " ("+(u.reviews||0)+") · 🪙 "+(u.credits||0)+"</p>"+
  '<div class="skill-row"><small>'+esc(t("teach"))+"</small>"+
  (u.teach||[]).map(s=>'<span class="skill-tag">'+esc(skillName(s))+"</span>").join("")+"</div>"+
  '<div class="skill-row"><small>'+esc(t("learn"))+"</small>"+
  (u.learn||[]).map(s=>'<span class="skill-tag want">'+esc(skillName(s))+"</span>").join("")+"</div>"+
  '<div class="meta"><span>🗣️ '+esc(u.languages||"—")+"</span><span>🕐 "+esc(u.availability||"—")+"</span></div>"+
  '<div class="item-actions"><button class="btn primary small" data-profile="'+u.uid+'">'+esc(t("viewProfile"))+"</button>"+
  '<button class="btn ghost small" data-req="'+u.uid+'">'+esc(t("sendRequest"))+"</button>"+
  '<button class="btn ghost small" data-msg="'+u.uid+'">'+esc(t("message"))+"</button></div></article>"}
function renderExplore(){
 const grid=$("exploreGrid");if(!grid)return;
 const users=directory.filter(u=>!me||u.uid!==me.uid)
  .sort((a,b)=>(matchScore(b)||0)-(matchScore(a)||0));
 grid.innerHTML=users.length?users.map(userCard).join(""):
  '<div class="empty-state">'+esc(t("noUsers"))+"</div>";
 grid.querySelectorAll("[data-req]").forEach(b=>b.onclick=()=>{
  const u=directory.find(x=>x.uid===b.dataset.req);if(u)sendRequest(u)});
 grid.querySelectorAll("[data-msg]").forEach(b=>b.onclick=()=>{
  const u=directory.find(x=>x.uid===b.dataset.msg);if(u)openChat(u.uid,u.name)});
 grid.querySelectorAll("[data-profile]").forEach(b=>b.onclick=()=>navigate("profile/"+b.dataset.profile));
}
async function sendRequest(u){
 if(!me){openAuth("signup");return}
 const reqId="req-"+Date.now().toString(36)+Math.random().toString(36).slice(2,7);
 const ev={type:"request",reqId,fromUid:me.uid,fromName:me.name,toUid:u.uid,toName:u.name,
  teach:me.profile.teach,learn:me.profile.learn,text:t("reqMsg")};
 try{
  await pushInbox(u.uid,ev);
  const out=JSON.parse(localStorage.getItem("skillswap-outgoing")||"[]");
  out.push({...ev,at:Date.now(),status:"pending"});
  localStorage.setItem("skillswap-outgoing",JSON.stringify(out));
  toast("🤝 "+t("reqSent"));
 }catch(e){toast(t("errNet"))}
}

/* ---------- dashboard ---------- */
let dashTab="overview",chatWith=null;
function notifText(e){
 const who="<b>"+esc(e.fromName||"SkillSwap")+"</b> ";
 switch(e.type){
  case "request":return who+esc(t("notifRequest"));
  case "request-status":return who+esc(e.status==="accepted"?t("notifAccept"):t("notifDecline"));
  case "msg":return who+esc(t("notifMsg"))+": “"+esc((e.text||"").slice(0,80))+"”";
  case "session":return who+esc(t("notifSession"))+" — "+esc(e.topic||"")+" · "+esc(e.when||"");
  case "session-complete":return who+esc(t("notifComplete"));
  case "review":return who+esc(t("notifReview"))+" ⭐"+e.rating;
  case "credit":return "🪙 "+esc(t("notifCredit"));
  default:return who+esc(e.type)}}
function openDashboard(tab){
 if(!me){openAuth("login");return}
 dashTab=tab||dashTab;chatWith=null;closeModal();
 navigate("dashboard/"+dashTab);
 refreshInbox().then(()=>{if(currentPage==="dashboard")drawDashboard()});
}
function drawDashboard(){
 const un=unreadCount();
 const tabs=[["overview",t("tabOverview")],["requests",t("tabRequests")],["messages",t("tabMessages")],
  ["sessions",t("tabSessions")],["notifs",t("tabNotifs")],["profile",t("tabProfile")]];
 let body="";
 if(dashTab==="overview"){
  body='<div class="dash-stats">'+
   '<div class="dash-stat"><b>🪙 '+(me.credits||0)+"</b><span>"+esc(t("credits"))+"</span></div>"+
   '<div class="dash-stat"><b>⭐ '+(me.trust||5)+"</b><span>"+esc(t("trust"))+" ("+(me.reviews||0)+")</span></div>"+
   '<div class="dash-stat"><b>'+(me.sessionsDone||0)+"</b><span>"+esc(t("sessionsDone"))+"</span></div>"+
   '<div class="dash-stat"><b>'+((me.passport||[]).length)+"</b><span>"+esc(t("passport"))+"</span></div></div>"+
   '<p class="sub">'+esc(t("creditNote"))+"</p>"+
   '<div class="skill-row"><small>'+esc(t("teach"))+"</small>"+
   (me.profile.teach.map(s=>'<span class="skill-tag">'+esc(skillName(s))+"</span>").join("")||"—")+"</div>"+
   '<div class="skill-row"><small>'+esc(t("learn"))+"</small>"+
   (me.profile.learn.map(s=>'<span class="skill-tag want">'+esc(skillName(s))+"</span>").join("")||"—")+"</div>"+
   "<h3 style='margin:22px 0 12px;color:var(--navy)'>📘 "+esc(t("passport"))+"</h3>"+
   ((me.passport||[]).length?[...me.passport].reverse().map(p=>
    '<div class="passport-item"><span class="stamp">'+(p.kind==="welcome"?"🎉":p.kind==="review"?"⭐":"🏅")+"</span><div><b>"+
    esc(p.kind==="welcome"?t("welcomeCredits"):p.kind==="review"?t("notifReview")+" — "+(p.from||""):t("completed"))+
    "</b><div class='when'>"+new Date(p.at).toLocaleDateString()+"</div>"+
    (p.text?"<p>"+esc(p.text)+"</p>":"")+"</div></div>").join("")
    :'<div class="empty-state">'+esc(t("noPassport"))+"</div>");
 }
 if(dashTab==="requests"){
  const reqs=myRequests();
  body=reqs.length?reqs.map(r=>
   '<div class="inbox-item"><b>'+esc(r.dir==="in"?r.fromName:r.toName)+"</b> · "+esc(t("reqFor"))+
   ' <span class="when">'+new Date(r.at).toLocaleString()+"</span><p>"+esc(r.text||"")+"</p>"+
   '<div class="skill-row"><small>'+esc(t("teach"))+"</small>"+(r.teach||[]).map(s=>'<span class="skill-tag">'+esc(skillName(s))+"</span>").join("")+"</div>"+
   '<div class="skill-row"><small>'+esc(t("learn"))+"</small>"+(r.learn||[]).map(s=>'<span class="skill-tag want">'+esc(skillName(s))+"</span>").join("")+"</div>"+
   '<div class="item-actions"><span class="level">'+esc(t(r.status)||r.status)+"</span>"+
   (r.dir==="in"&&r.status==="pending"?
    '<button class="btn green small" data-accept="'+r.reqId+'">'+esc(t("accept"))+"</button>"+
    '<button class="btn danger small" data-decline="'+r.reqId+'">'+esc(t("decline"))+"</button>":"")+
   (r.status==="accepted"?'<button class="btn primary small" data-sched="'+r.reqId+'">'+esc(t("schedule"))+"</button>":"")+
   "</div></div>").join("")
   :'<div class="empty-state">'+esc(t("noRequests"))+"</div>";
 }
 if(dashTab==="messages"){
  if(chatWith){
   const conv=conversations().find(c=>c.uid===chatWith.uid);
   const msgs=conv?conv.msgs:[];
   body='<button class="btn ghost small" id="chatBack">'+esc(t("back"))+"</button>"+
    "<h3 style='margin:10px 0;color:var(--navy)'>"+esc(chatWith.name)+"</h3>"+
    '<div class="msg-thread" id="msgThread">'+msgs.map(m=>
     '<div class="msg'+(m.mine?" me":"")+'">'+esc(m.text)+"<small>"+new Date(m.at).toLocaleTimeString([],{hour:"2-digit",minute:"2-digit"})+"</small></div>").join("")+"</div>"+
    '<form id="msgForm" style="display:flex;gap:9px"><input id="msgInput" placeholder="'+esc(t("typeMsg"))+
    '" style="flex:1;padding:13px 16px;border:2px solid #E2E8F0;border-radius:999px;font:inherit;outline:none">'+
    '<button class="btn primary" type="submit">'+esc(t("send"))+"</button></form>";
  }else{
   const convs=conversations();
   body=convs.length?'<div class="conv-list">'+convs.map(c=>{
     const last=c.msgs[c.msgs.length-1]||{};
     return '<button data-conv="'+c.uid+'" data-name="'+esc(c.name)+'"><span class="ava" style="background:'+avaColor(c.uid)+'">'+
      esc(initials(c.name))+"</span><span><b>"+esc(c.name)+"</b><br><small style='color:var(--muted)'>"+
      esc((last.text||"").slice(0,60))+"</small></span></button>"}).join("")+"</div>"
    :'<div class="empty-state">'+esc(t("noMessages"))+"</div>";
  }
 }
 if(dashTab==="sessions"){
  const ss=mySessions();
  body=ss.length?ss.map(s=>{
   const other=s.fromUid===me.uid?s.toName:s.fromName;
   const done=(s.completedBy||[]).includes(me.uid);
   return '<div class="inbox-item"><b>'+esc(t("sessionWith"))+" "+esc(other)+"</b>"+
    '<div class="when">'+esc(s.when||"")+"</div><p>"+esc(s.topic||"")+"</p>"+
    '<div class="item-actions">'+(done?'<span class="level">✅ '+esc(t("completed"))+"</span>":
     '<button class="btn green small" data-complete="'+s.sessionId+'">'+esc(t("completeSession"))+"</button>")+
    '<button class="btn ghost small" data-review="'+s.sessionId+'">⭐ '+esc(t("review"))+"</button></div></div>"}).join("")
   :'<div class="empty-state">'+esc(t("noSessions"))+"</div>";
 }
 if(dashTab==="notifs"){
  const items=[...inbox].reverse();
  body=items.length?items.map(e=>'<div class="inbox-item'+((e.at||0)>(+localStorage.getItem("skillswap-seen-at")||0)?" unread":"")+
   '"><p>'+notifText(e)+'</p><span class="when">'+new Date(e.at).toLocaleString()+"</span></div>").join("")
   :'<div class="empty-state">'+esc(t("noNotifs"))+"</div>";
  localStorage.setItem("skillswap-seen-at",String(Date.now()));
  setTimeout(renderNav,300);
 }
 if(dashTab==="profile"){
  body='<p class="sub">'+esc(t("editHint"))+"</p>"+
   '<div class="field"><label>'+esc(t("name"))+'</label><input id="pName" value="'+esc(me.name)+'"></div>'+
   '<div class="field-row"><div class="field"><label>'+esc(t("country"))+'</label><input id="pCountry" value="'+esc(me.profile.country||"")+'"></div>'+
   '<div class="field"><label>'+esc(t("languages"))+'</label><input id="pLangs" value="'+esc(me.profile.languages||"")+'"></div></div>'+
   '<div class="field"><label>'+esc(t("availability"))+'</label><select id="pAvail">'+
   ["",...t("availOpts")].map(o=>'<option '+(me.profile.availability===o?"selected":"")+">"+esc(o)+"</option>").join("")+"</select></div>"+
   '<div class="field"><label>'+esc(t("headline"))+'</label><input id="pHeadline" placeholder="'+esc(t("headlinePh"))+'" value="'+esc(me.profile.headline||"")+'"></div>'+
   '<div class="field"><label>'+esc(t("bio"))+'</label><textarea id="pBio" placeholder="'+esc(t("bioPh"))+'">'+esc(me.profile.bio||"")+"</textarea></div>"+
   '<div class="field"><label>'+esc(t("portfolio"))+'</label><textarea id="pPortfolio" placeholder="'+esc(t("portfolioPh"))+'">'+esc(me.profile.portfolio||"")+"</textarea></div>"+
   '<div class="field"><label>'+esc(t("pickTeach"))+"</label>"+skillChips(me.profile.teach,"chips-teach")+"</div>"+
   '<div class="field"><label>'+esc(t("pickLearn"))+"</label>"+skillChips(me.profile.learn,"chips-learn")+"</div>"+
   '<div id="skillDetailsBox"></div>'+
   '<button class="btn primary full" id="pSave">'+esc(t("saveProfile"))+"</button>";
 }
 const host=$("dashboardPage");if(!host||!me)return;
 host.innerHTML='<div class="dash-page"><div class="dash-card">'+
  '<div class="dash-head"><span class="ava" style="background:'+avaColor(me.uid)+'">'+esc(initials(me.name))+"</span>"+
  "<div><h2 style='margin:0'>"+esc(t("dashTitle"))+'</h2><p class="sub" style="margin:0">'+esc(me.name)+" · "+esc(me.email)+" · "+
  esc(t("memberSince"))+" "+new Date(me.created).toLocaleDateString()+'</p></div>'+
  '<span class="dash-actions"><button class="btn ghost small" id="dashViewProfile">'+esc(t("myProfile"))+'</button>'+
  '<button class="btn ghost small" id="dashLogout">'+esc(t("logout"))+"</button></span></div>"+
  '<div class="dash-tabs">'+tabs.map(([id,label])=>'<button data-tab="'+id+'" class="'+(dashTab===id?"on":"")+'">'+
   esc(label)+(id==="notifs"&&un?'<span class="cnt">'+un+"</span>":"")+"</button>").join("")+"</div>"+body+"</div></div>";
 const m=host;
 m.querySelector("#dashViewProfile").onclick=()=>navigate("profile/me");
 m.querySelector("#dashLogout").onclick=logout;
 m.querySelectorAll("[data-tab]").forEach(b=>b.onclick=()=>{dashTab=b.dataset.tab;chatWith=null;navigate("dashboard/"+dashTab);drawDashboard()});
 bindDashActions(m);
}
function bindDashActions(m){
 const reqs=myRequests();
 m.querySelectorAll("[data-accept],[data-decline]").forEach(b=>b.onclick=async()=>{
  const id=b.dataset.accept||b.dataset.decline,status=b.dataset.accept?"accepted":"declined";
  const r=reqs.find(x=>x.reqId===id);if(!r)return;
  try{await pushInbox(r.fromUid,{type:"request-status",reqId:id,status,fromUid:me.uid,fromName:me.name});
   const ls=JSON.parse(localStorage.getItem("skillswap-req-status")||"{}");ls[id]=status;
   localStorage.setItem("skillswap-req-status",JSON.stringify(ls));
   if(status==="accepted")openSchedule(r);else drawDashboard();
  }catch(e){toast(t("errNet"))}});
 m.querySelectorAll("[data-sched]").forEach(b=>b.onclick=()=>{
  const r=reqs.find(x=>x.reqId===b.dataset.sched);if(r)openSchedule(r)});
 m.querySelectorAll("[data-conv]").forEach(b=>b.onclick=()=>{chatWith={uid:b.dataset.conv,name:b.dataset.name};drawDashboard()});
 const back=m.querySelector("#chatBack");if(back)back.onclick=()=>{chatWith=null;drawDashboard()};
 const mf=m.querySelector("#msgForm");
 if(mf){const th=m.querySelector("#msgThread");th.scrollTop=th.scrollHeight;
  mf.onsubmit=async e=>{e.preventDefault();const inp=m.querySelector("#msgInput");
   const text=inp.value.trim();if(!text)return;inp.value="";
   try{await sendMessage(chatWith.uid,chatWith.name,text);drawDashboard()}catch(ex){toast(t("errNet"))}}}
 m.querySelectorAll("[data-complete]").forEach(b=>b.onclick=()=>completeSession(b.dataset.complete));
 m.querySelectorAll("[data-review]").forEach(b=>b.onclick=()=>openReview(b.dataset.review));
 if(dashTab==="profile"){
  const teach=new Set(me.profile.teach),learn=new Set(me.profile.learn);
  const drawDetails=()=>{
   const box=m.querySelector("#skillDetailsBox");if(!box)return;
   box.innerHTML=[...teach].map(id=>{const d=(me.profile.skillDetails||{})[id]||{};
    const lvl=d.level||(window.CATALOG_BY_ID[id]||[])[6]||"Beginner";
    return '<div class="skill-detail-row" data-detail="'+id+'"><b>✋ '+esc(skillName(id))+"</b>"+
     '<div class="field-row" style="margin-top:10px"><div class="field"><label>'+esc(t("skillLevel"))+'</label><select class="sd-level">'+
     ["Beginner","Intermediate","Advanced"].map(l=>'<option value="'+l+'" '+(lvl===l?"selected":"")+">"+esc(t("level")[l])+"</option>").join("")+"</select></div>"+
     '<div class="field"><label>'+esc(t("showcaseNote"))+'</label><input class="sd-note" placeholder="'+esc(t("showcaseNotePh"))+'" value="'+esc(d.note||"")+'"></div></div></div>'}).join("")};
  drawDetails();
  m.querySelectorAll(".chips-teach button").forEach(b=>b.addEventListener("click",()=>setTimeout(drawDetails,0)));
  bindChips(m,"chips-teach",teach);bindChips(m,"chips-learn",learn);
  m.querySelector("#pSave").onclick=async()=>{
   me.name=m.querySelector("#pName").value.trim()||me.name;
   me.profile.country=m.querySelector("#pCountry").value.trim();
   me.profile.languages=m.querySelector("#pLangs").value.trim();
   me.profile.availability=m.querySelector("#pAvail").value;
   me.profile.bio=m.querySelector("#pBio").value.trim();
   me.profile.headline=m.querySelector("#pHeadline").value.trim();
   me.profile.portfolio=m.querySelector("#pPortfolio").value.trim();
   me.profile.skillDetails=me.profile.skillDetails||{};
   m.querySelectorAll("[data-detail]").forEach(row=>{
    me.profile.skillDetails[row.dataset.detail]={level:row.querySelector(".sd-level").value,
     note:row.querySelector(".sd-note").value.trim()}});
   me.profile.teach=[...teach];me.profile.learn=[...learn];
   try{await saveAccount();await loadDirectory();renderExplore();renderCatalog();
    toast("✅ "+t("profileSaved"));drawDashboard()}catch(e){toast(t("errNet"))}};
 }
}
async function sendMessage(toUid,toName,text){
 const ev={type:"msg",fromUid:me.uid,fromName:me.name,toUid,toName,text};
 await pushInbox(toUid,ev);
 const sent=JSON.parse(localStorage.getItem("skillswap-sent-msgs")||"[]");
 sent.push({...ev,at:Date.now()});localStorage.setItem("skillswap-sent-msgs",JSON.stringify(sent))}
function openChat(uid,name){
 if(!me){openAuth("signup");return}
 dashTab="messages";chatWith={uid,name};navigate("dashboard/messages");drawDashboard();
 refreshInbox().then(()=>{const inp=document.getElementById("msgInput");
  if(chatWith&&chatWith.uid===uid&&(!inp||!inp.value))drawDashboard()})}
function openSchedule(r){
 const otherUid=r.dir==="in"?r.fromUid:r.toUid,otherName=r.dir==="in"?r.fromName:r.toName;
 const m=openModal("<h2>🗓️ "+esc(t("schedule"))+'</h2><p class="sub">'+esc(t("sessionWith"))+" <b>"+esc(otherName)+"</b></p>"+
  '<div class="field"><label>'+esc(t("sessionTopic"))+'</label><input id="sTopic" placeholder="'+esc(t("topicPh"))+'"></div>'+
  '<div class="field"><label>'+esc(t("sessionWhen"))+'</label><input id="sWhen" type="datetime-local"></div>'+
  '<button class="btn primary full" id="sSave">'+esc(t("saveSession"))+"</button>");
 m.querySelector("#sSave").onclick=async()=>{
  const topic=m.querySelector("#sTopic").value.trim()||t("reqFor");
  const when=m.querySelector("#sWhen").value?new Date(m.querySelector("#sWhen").value).toLocaleString():"";
  const sessionId="ses-"+Date.now().toString(36)+Math.random().toString(36).slice(2,7);
  const ev={type:"session",sessionId,reqId:r.reqId,fromUid:me.uid,fromName:me.name,
   toUid:otherUid,toName:otherName,topic,when,completedBy:[]};
  try{await pushInbox(otherUid,ev);
   const local=JSON.parse(localStorage.getItem("skillswap-sessions")||"[]");
   local.push({...ev,at:Date.now()});localStorage.setItem("skillswap-sessions",JSON.stringify(local));
   dashTab="sessions";closeModal();navigate("dashboard/sessions");drawDashboard()}catch(e){toast(t("errNet"))}};
}
async function completeSession(sessionId){
 const s=mySessions().find(x=>x.sessionId===sessionId);if(!s)return;
 const otherUid=s.fromUid===me.uid?s.toUid:s.fromUid;
 try{
  await pushInbox(otherUid,{type:"session-complete",sessionId,fromUid:me.uid,fromName:me.name});
  await pushInbox(otherUid,{type:"credit",sessionId,fromUid:me.uid,fromName:me.name});
  me.credits=Math.max(0,(me.credits||0)-10);
  me.sessionsDone=(me.sessionsDone||0)+1;
  me.passport=me.passport||[];me.passport.push({kind:"session",topic:s.topic,at:Date.now()});
  await saveAccount();
  const localS=JSON.parse(localStorage.getItem("skillswap-sessions")||"[]");
  const found=localS.find(x=>x.sessionId===sessionId);
  if(found){found.completedBy=found.completedBy||[];if(!found.completedBy.includes(me.uid))found.completedBy.push(me.uid);
   localStorage.setItem("skillswap-sessions",JSON.stringify(localS))}
  else{localS.push({...s,completedBy:[me.uid]});localStorage.setItem("skillswap-sessions",JSON.stringify(localS))}
  toast("🏅 "+t("completed"));drawDashboard();
 }catch(e){toast(t("errNet"))}
}
function openReview(sessionId){
 const s=mySessions().find(x=>x.sessionId===sessionId);if(!s)return;
 const otherUid=s.fromUid===me.uid?s.toUid:s.fromUid,otherName=s.fromUid===me.uid?s.toName:s.fromName;
 const m=openModal("<h2>⭐ "+esc(t("review"))+'</h2><p class="sub">'+esc(otherName)+"</p>"+
  '<div class="field"><label>'+esc(t("rating"))+'</label><select id="rRating">'+
  [5,4,3,2,1].map(n=>"<option>"+n+"</option>").join("")+"</select></div>"+
  '<div class="field"><label>'+esc(t("reviewText"))+'</label><textarea id="rText"></textarea></div>'+
  '<button class="btn primary full" id="rSave">'+esc(t("submitReview"))+"</button>");
 m.querySelector("#rSave").onclick=async()=>{
  try{await pushInbox(otherUid,{type:"review",sessionId,fromUid:me.uid,fromName:me.name,
    rating:+m.querySelector("#rRating").value,text:m.querySelector("#rText").value.trim()});
   toast("⭐ "+t("thanksReview"));dashTab="sessions";closeModal();navigate("dashboard/sessions");drawDashboard()}
  catch(e){toast(t("errNet"))}};
}

/* ---------- multi-page router + professional profile + showcase ---------- */
let currentPage="home",profileUid=null;
function navigate(route){
 const target="#/"+route;
 if(location.hash===target)showPage(route);else location.hash=target}
function parseRoute(){
 let h=(location.hash||"").replace(/^#\/?/,"");
 const legacy={top:"home",explore:"explore",catalog:"catalog",members:"explore",how:"how",about:"how",categories:"home",partners:"explore"};
 if(legacy[h])h=legacy[h];
 return h||"home"}
function showPage(route){
 const parts=route.split("/"),page=parts[0]||"home";
 const known=["home","explore","catalog","how","dashboard","profile"];
 const pg=known.includes(page)?page:"home";
 if(pg==="dashboard"&&!me){openAuth("login");if(currentPage!=="home")navigate("home");return}
 currentPage=pg;
 document.querySelectorAll("[data-page]").forEach(el=>el.hidden=el.dataset.page!==pg);
 document.querySelectorAll("[data-route-link]").forEach(a=>a.classList.toggle("active",a.dataset.routeLink===pg));
 const links=$("navLinks");if(links)links.classList.remove("open");
 window.scrollTo({top:0,behavior:"instant"});
 if(pg==="home")renderShowcase();
 if(pg==="catalog")renderCatalog();
 if(pg==="explore"){renderExplore();loadDirectory().then(renderExplore)}
 if(pg==="dashboard"){dashTab=parts[1]||dashTab||"overview";drawDashboard()}
 if(pg==="profile"){profileUid=parts[1]||"me";renderProfile()}
}
function renderShowcase(){
 const grid=$("showcaseGrid");if(!grid)return;
 const picks=["graphic-design","english-speaking","web-dev","guitar","video-editing","ielts"];
 const icons=["🎨","🗣️","💻","🎸","🎬","🎓"];
 grid.innerHTML=picks.map((id,i)=>{const s=window.CATALOG_BY_ID[id];if(!s)return"";
  return '<button class="showcase-card" data-show="'+id+'"><span class="sc-ico">'+icons[i]+"</span><h3>"+
   esc(s[lang()==="bn"?3:2])+"</h3><p><b>"+esc(t("example"))+"</b> "+esc(s[lang()==="bn"?5:4])+"</p>"+
   '<span class="sc-meta"><span class="level" style="margin:0">'+esc(t("level")[s[6]]||s[6])+"</span>"+
   '<span class="skill-tag">'+esc(window.DATA.categories[s[1]].n[lang()==="bn"?1:0])+"</span></span></button>"}).join("");
 grid.querySelectorAll("[data-show]").forEach(b=>b.onclick=()=>{
  catQuery=skillName(b.dataset.show);const cs=$("catalogSearch");if(cs)cs.value=catQuery;navigate("catalog")});
}
function levelPct(l){return l==="Advanced"?92:l==="Intermediate"?65:35}
function skillShowCard(id,u){
 const s=window.CATALOG_BY_ID[id];
 const name=s?s[lang()==="bn"?3:2]:id;
 const example=s?s[lang()==="bn"?5:4]:"";
 const d=((u&&u.skillDetails)||{})[id]||{};
 const lvl=d.level||(s?s[6]:"Beginner");
 return '<article class="skill-show"><span class="sc-cat" style="font-size:.75rem;font-weight:900;letter-spacing:.08em;text-transform:uppercase;color:var(--purple)">'+
  esc(s?window.DATA.categories[s[1]].n[lang()==="bn"?1:0]:"")+"</span><h3>✋ "+esc(name)+"</h3>"+
  (example?"<p><b>"+esc(t("example"))+"</b> "+esc(example)+"</p>":"")+
  '<div class="level-bar"><i style="width:'+levelPct(lvl)+'%"></i></div>'+
  '<span class="level">'+esc(t("level")[lvl]||lvl)+"</span>"+
  (d.note?'<div class="note">💡 '+esc(d.note)+"</div>":"")+"</article>"}
function portfolioItems(text){
 return String(text||"").split(/\n+/).map(l=>l.trim()).filter(Boolean).map(l=>{
  const parts=l.split("|").map(x=>x.trim());
  return{title:parts[0]||l,url:parts[1]&&/^https?:\/\//.test(parts[1])?parts[1]:"",desc:parts.slice(parts[1]&&/^https?:\/\//.test(parts[1])?2:1).join(" | ")}})}
async function renderProfile(){
 const host=$("profilePage");if(!host)return;
 let u=null,isMe=false,isSample=false;
 if(profileUid==="me"||(me&&profileUid===me.uid)){if(me){u=publicProfile(me);isMe=true}}
 else if(String(profileUid).startsWith("sample-")){
  const i=+String(profileUid).slice(7),p=(window.DATA.partners||[])[i];
  if(p){isSample=true;u={uid:profileUid,name:p.name,country:p.country[lang()==="bn"?1:0],
   languages:p.lang[lang()==="bn"?1:0],availability:p.avail[lang()==="bn"?1:0],bio:"",
   headline:p.teach.join(" · "),teachNames:p.teach,learnNames:p.want,teach:[],learn:[],
   credits:0,trust:5,reviews:0,sessionsDone:0,created:null,reviewsList:[],portfolio:"",skillDetails:{}}}}
 else{
  u=directory.find(x=>x.uid===profileUid);
  if(!u){host.innerHTML='<div class="profile-wrap"><div class="empty-state">'+esc(t("profileNotFound"))+
    '<br><br><a class="btn primary" href="#/explore">'+esc(t("backExplore"))+"</a></div></div>";
   await loadDirectory();if(currentPage==="profile"&&directory.find(x=>x.uid===profileUid))renderProfile();return}}
 if(!u){openAuth("login");navigate("home");return}
 const teachCards=(u.teach||[]).length?(u.teach||[]).map(id=>skillShowCard(id,u)).join(""):
  (u.teachNames||[]).map(n=>'<article class="skill-show"><h3>✋ '+esc(n)+'</h3><div class="level-bar"><i style="width:65%"></i></div><span class="level">'+esc(t("level").Intermediate)+"</span></article>").join("");
 const learnTags=(u.learn||[]).length?(u.learn||[]).map(id=>'<span class="skill-tag want">🎓 '+esc(skillName(id))+"</span>").join(""):
  (u.learnNames||[]).map(n=>'<span class="skill-tag want">🎓 '+esc(n)+"</span>").join("");
 const pf=portfolioItems(u.portfolio);
 const revs=u.reviewsList||[];
 const score=isMe||isSample?null:matchScore(u);
 host.innerHTML='<div class="profile-wrap"><a class="btn ghost small" href="#/explore">'+esc(t("backExplore"))+"</a>"+
  '<div class="profile-cover" style="margin-top:14px"></div><div class="profile-card">'+
  '<div class="profile-top"><span class="profile-ava" style="background:'+avaColor(u.uid)+'">'+esc(initials(u.name))+"</span>"+
  '<div class="profile-id"><h1>'+esc(u.name)+(isSample?'<span class="sample-flag">'+esc(t("sampleProfile"))+"</span>":"")+
  (score!==null?' <span class="match-pill" style="position:static">'+score+"% "+esc(t("match"))+"</span>":"")+"</h1>"+
  (u.headline?'<p class="profile-headline">'+esc(u.headline)+"</p>":"")+
  '<p class="profile-meta"><span>📍 '+esc(u.country||"—")+"</span><span>🗣️ "+esc(u.languages||"—")+"</span>"+
  (u.created?"<span>📅 "+esc(t("memberSince"))+" "+new Date(u.created).toLocaleDateString()+"</span>":"")+"</p>"+
  (u.availability?'<p style="margin-top:10px"><span class="avail-pill">🕐 '+esc(u.availability)+"</span></p>":"")+"</div>"+
  '<div class="profile-actions">'+
  (isMe?'<button class="btn primary" id="pfEdit">'+esc(t("editProfileBtn"))+'</button><button class="btn ghost" id="pfShare">'+esc(t("shareProfile"))+"</button>"
   :isSample?'<button class="btn primary" id="pfJoin">'+esc(t("join"))+"</button>"
   :'<button class="btn primary" id="pfReq">'+esc(t("sendRequest"))+'</button><button class="btn ghost" id="pfMsg">'+esc(t("message"))+"</button>")+
  "</div></div>"+
  '<div class="profile-stats">'+
  '<div class="dash-stat"><b>⭐ '+(u.trust||5)+"</b><span>"+esc(t("trust"))+" ("+(u.reviews||0)+")</span></div>"+
  '<div class="dash-stat"><b>🪙 '+(u.credits||0)+"</b><span>"+esc(t("credits"))+"</span></div>"+
  '<div class="dash-stat"><b>'+(u.sessionsDone||0)+"</b><span>"+esc(t("sessionsDone"))+"</span></div>"+
  '<div class="dash-stat"><b>'+(((u.teach||[]).length||(u.teachNames||[]).length))+"</b><span>"+esc(t("teach"))+"</span></div></div>"+
  (u.bio?'<section class="profile-sec"><h2>👤 '+esc(t("about"))+'</h2><p class="profile-bio">'+esc(u.bio)+"</p></section>":"")+
  '<section class="profile-sec"><h2>🏆 '+esc(t("skillShowcase"))+'</h2><div class="skill-show-grid">'+
  (teachCards||'<div class="empty-state">'+esc(t("portfolioEmpty"))+"</div>")+"</div></section>"+
  '<section class="profile-sec"><h2>🎓 '+esc(t("wantsLearn"))+"</h2><div>"+(learnTags||"—")+"</div></section>"+
  '<section class="profile-sec"><h2>🎨 '+esc(t("portfolio"))+"</h2>"+
  (pf.length?'<div class="portfolio-grid">'+pf.map(it=>'<article class="portfolio-item"><h3>'+esc(it.title)+"</h3>"+
    (it.desc?"<p>"+esc(it.desc)+"</p>":"")+(it.url?'<p style="margin-top:8px"><a href="'+esc(it.url)+'" target="_blank" rel="noopener">↗ '+esc(it.url)+"</a></p>":"")+"</article>").join("")+"</div>"
   :'<div class="empty-state">'+esc(t("portfolioEmpty"))+"</div>")+"</section>"+
  '<section class="profile-sec"><h2>⭐ '+esc(t("reviews"))+"</h2>"+
  (revs.length?[...revs].reverse().map(r=>'<div class="review-item"><div class="stars">'+"★".repeat(Math.max(1,Math.min(5,r.rating||5)))+
    "</div><p>"+esc(r.text||"")+'</p><span class="when" style="color:var(--muted);font-size:.85rem;font-weight:700">— '+esc(r.from||"")+
    (r.at?" · "+new Date(r.at).toLocaleDateString():"")+"</span></div>").join("")
   :'<div class="empty-state">'+esc(t("noReviews"))+"</div>")+"</section>"+
  "</div></div>";
 const q=id=>host.querySelector("#"+id);
 if(q("pfEdit"))q("pfEdit").onclick=()=>openDashboard("profile");
 if(q("pfShare"))q("pfShare").onclick=async()=>{
  const url=location.origin+location.pathname+"#/profile/"+me.uid;
  try{await navigator.clipboard.writeText(url);toast(t("linkCopied"))}catch(e){toast(url)}};
 if(q("pfJoin"))q("pfJoin").onclick=()=>{if(me)navigate("explore");else openAuth("signup")};
 if(q("pfReq"))q("pfReq").onclick=()=>sendRequest(u);
 if(q("pfMsg"))q("pfMsg").onclick=()=>openChat(u.uid,u.name);
}

/* ---------- wire existing page buttons ---------- */
function wirePage(){
 document.querySelectorAll(".soon").forEach(b=>{
  const key=b.dataset.i18n;
  if(key==="login"){b.style.display="none"}
  else if(key==="join"||key==="ctaJoin"||key==="ctaStart"||key==="footCommunity"){
   b.classList.remove("soon");
   b.onclick=()=>{if(me)openDashboard("overview");else openAuth("signup")}}
 });
 const le=$("langEn3"),lb=$("langBn3");
 if(le)le.onclick=()=>window.SS&&window.SS.setLang("en");
 if(lb)lb.onclick=()=>window.SS&&window.SS.setLang("bn");
 const cs=$("catalogSearch");
 if(cs)cs.addEventListener("input",()=>{catQuery=cs.value;renderCatalog()});
}
function applyStaticText(){
 const set=(id,txt)=>{const e=$(id);if(e)e.textContent=txt};
 set("catalogKicker",t("catalogKicker"));set("catalogTitle",t("catalogTitle"));set("catalogLead",t("catalogLead"));
 set("exploreKicker",t("exploreKicker"));set("exploreTitle",t("exploreTitle"));set("exploreLead",t("exploreLead"));
 const le=$("langEn3"),lb=$("langBn3");
 if(le)le.onclick=()=>window.SS&&window.SS.setLang("en");
 if(lb)lb.onclick=()=>window.SS&&window.SS.setLang("bn");
 const cs=$("catalogSearch");if(cs)cs.placeholder=t("catalogSearch");
 set("showcaseKicker",t("showcaseKicker"));set("showcaseTitle",t("showcaseTitle"));set("showcaseLead",t("showcaseLead"));
 set("showcaseAll",t("viewCatalog"));set("catalogPageKicker",t("catalogPageKicker"));set("catalogPageTitle",t("catalogPageTitle"));
 set("explorePageKicker",t("explorePageKicker"));set("explorePageTitle",t("explorePageTitle"));
 set("howPageKicker",t("howPageKicker"));set("howPageTitle",t("howPageTitle"));
}

/* ---------- init (lazy: catalog/explore render when near viewport) ---------- */
async function init(){
 wirePage();applyStaticText();renderNav();
 renderShowcase();renderCatalog();
 const q0=new URLSearchParams(location.search).get("q");
 if(q0){catQuery=q0;const cs=$("catalogSearch");if(cs)cs.value=q0;renderCatalog();
  if(!location.hash)history.replaceState(null,"","#/catalog")}
 showPage(parseRoute());
 addEventListener("hashchange",()=>showPage(parseRoute()));
 /* restore session */
 try{
  const s=JSON.parse(localStorage.getItem(sessionKey)||"null");
  if(s&&s.email){
   const acct=parseRec(await fbGet(await userPath(s.email)));
   if(acct){me=normalizeAcct(acct);await afterLogin();showPage(parseRoute())}
  }
 }catch(e){/* offline: stay logged out view */}
 /* poll inbox lightly for notifications */
 setInterval(()=>{if(me&&!document.hidden)refreshInbox()},60000);
}
document.addEventListener("skillswap-lang",()=>{applyStaticText();renderNav();renderCatalog();renderExplore();renderShowcase();wirePage();if(currentPage==="dashboard"&&me)drawDashboard();if(currentPage==="profile")renderProfile()});
if(document.readyState==="loading")document.addEventListener("DOMContentLoaded",init);else init();
window.SkillSwapApp={openAuth,openDashboard,logout,renderCatalog,renderExplore,navigate,renderProfile,
 setCatalogQuery(q){catQuery=q||"";catFilter=-1;const cs=$("catalogSearch");if(cs)cs.value=catQuery;renderCatalog()},
 setCatFilter(i){catFilter=i;catQuery="";const cs=$("catalogSearch");if(cs)cs.value="";renderCatalog()},
 get me(){return me}};
})();
