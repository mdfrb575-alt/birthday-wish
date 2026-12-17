# নোটখাতা (NoteKhata) — Study Notes App

বাংলাদেশি ছাত্রদের জন্য পড়াশোনার নোটের Android অ্যাপ।

## যা আছে
- বই › বিষয় › টপিক অনুযায়ী সাজানো নোট
- টাইপ করে, ছবি তুলে (scan) বা গ্যালারি থেকে নোট রাখা
- নোট ফোনেই সেভ থাকে (internet ছাড়াও পড়া যায়)
- শেয়ার লিংক: নোট compress করে ফ্রি cloud (Firebase RTDB)-এ ওঠে, ৬ অক্ষরের কোডসহ লিংক তৈরি হয়
- কোড দিয়ে অন্যের নোট নিজের খাতায় আনা
- Google Drive-এ share করে রাখা (নিজের 15 GB ফ্রি storage)
- ছবি PDF-এর মতো খোলা: full zoom, লেখা স্পষ্ট, crop/rotate/brightness/contrast, আঙুল দিয়ে আঁকা
- আঁকার বোর্ড (universal, zoom in/out, রং/মোটা-চিকন/eraser/undo/redo)
- PDF export করে পাঠানো, Trash থেকে ফেরানো, sort, লেখার আকার A−/A＋, storage হিসাব, pin, duplicate, backup/restore
- **Multi-page নোট (v1.2.0):** এক নোটে অনেক পৃষ্ঠা — ক্যামেরা/গ্যালারি/বোর্ড দিয়ে পৃষ্ঠা যোগ, আগে-পরে সাজানো, পৃষ্ঠা মোছা; শেয়ার লিংক, PDF, backup — সব জায়গায় সব পৃষ্ঠা যায় (পুরোনো এক-ছবির নোটও চলবে)
- **Dark mode (v1.2.0):** হোমে 🌙/☀️ toggle, পছন্দ মনে থাকে; শেয়ার viewer পেজেও dark mode
- **Subject filter (v1.2.0):** বইয়ের পাশাপাশি বিষয় অনুযায়ী chip filter
- **Revision reminder (v1.2.0):** কাল/৩/৭/৩০ দিন বা নিজের তারিখ-সময়; notification আসে, হোমে Revision তালিকা, ফোন restart হলেও reminder ফিরে আসে (notification permission লাগবে)

- **Tags + Favorites + Study stats (v1.3.0):** নোটে 🏷️ tag (কমা দিয়ে), tag chip filter, ⭐ প্রিয় নোট filter; 📊 পড়ার হিসাব — মোট নোট/পৃষ্ঠা/প্রিয়, নোট খোলা, revision শেষ, আজকের revision, গত ৭ দিনের bar chart, বিষয় অনুযায়ী হিসাব
- **OCR assist (v1.3.0):** নোট থেকে 🔤 ছবি Google Lens/Drive-এ পাঠিয়ে লেখা কপি করে নোটে বসানো যায়; OCR লেখা search/share/backup-এ থাকে। সৎ সীমা: বাংলা on-device OCR এই build-এ নেই (ML Kit-এ বাংলা নেই)

- **Flashcard + Quiz + Streak + Widget (v1.4.0):** 🃏 নোট থেকে auto flashcard + নিজের card, চাপ দিলে উত্তর, জানি/জানি না হিসাব; ❓ নোট থেকে MCQ quiz (বিষয়/টপিক), score; 🔥 প্রতিদিনের streak (সেরা streak-সহ, হোম ও stats-এ); home screen widget — streak, নোট সংখ্যা, আজকের revision, চাপ দিলে অ্যাপ খোলে

- **Focus timer + পড়ার plan + Exam countdown (v1.5.0):** ⏱️ 15/25/50/90 মিনিট Pomodoro timer (শেষে vibration + শব্দ, আজ/মোট focus হিসাব); 🗓️ আজকের কাজের তালিকা (যোগ/হয়ে গেছে/মোছা); 🎯 পরীক্ষার নাম+তারিখ দিলে হোমে কত দিন বাকি countdown

- **Viewer পৃষ্ঠা বদল + বোর্ড টুল + শেখা-অবস্থা (v1.6.0):** ছবি দেখার সময় ‹ আগের / পরের › দিয়ে পৃষ্ঠা বদল (edit auto-save), পৃষ্ঠা সংখ্যা দেখায়; বোর্ড/viewer-এ 🖍️ হাইলাইটার, 📏 সোজা লাইন, 🔤 লেখা বসানো (চাপ দিয়ে জায়গা বেছে); হোমে ▶️ যেখানে ছেড়েছিলে কার্ড; নোটে 🎓 শিখছি / ✅ শেখা হয়ে গেছে অবস্থা; শেয়ার viewer পেজেও আগের/পরের পৃষ্ঠা, Fit আর keyboard arrow

- **সুরক্ষিত সেভ + দ্রুত কাজ (v1.7.0):** নোট সেভ atomic — হঠাৎ ফোন বন্ধ/ক্র্যাশ হলেও আগের ভালো কপি (notes.json.bak) থেকে নোট ফিরে আসে; নোট কার্ডে long-press দিলে Pin/প্রিয়/বদলাও/কপি/Trash quick action; তালিকা ও নোট পেজে ছোট thumbnail decode আর গ্যালারির বড় ছবি sampled decode — কম RAM-এর ফোনে ধীর/ক্র্যাশ কম (viewer/edit-এ full ছবিই থাকে, মান কমে না); হোমের 🌙/ⓘ বোতাম বড় touch target + accessibility label

- **হারানো-রোধ + খোঁজ (v1.8.0):** নোট বদলানোর সময় সেভ না করে বের হতে চাইলে সতর্কবার্তা (সেভ/বের হও/থাকো); এডিটর থেকে বোর্ডে আঁকলে বা ছবি বড় করে দেখলে ফিরে এলে লেখা ও পৃষ্ঠা ঠিক থাকে (নতুন নোটের বোর্ড আলাদা নোট হয় না); হোমে নোটের সংখ্যা + এক চাপে সব filter মুছো; একাধিক শব্দ দিয়ে খোঁজা যায়; কপি নোটে পুরোনো হিসাব (views/reminder) থাকে না; বোতাম/chip বড় touch target + accessibility label

- **নিরাপত্তা + ঠিকঠাক (v1.9.0):** ShareProvider/ReminderReceiver বাইরের অ্যাপের জন্য বন্ধ (নোটের ফাইল অন্য অ্যাপ পড়তে পারবে না), শেয়ারযোগ্য ফাইলের whitelist; হোমে double-back দিয়ে বের হওয়া; লম্বা নোটের PDF সব পৃষ্ঠায় যায়; Drive-এ multi-page নোট পুরো PDF হয়ে যায়; backup-এ Trash-এর নোটও থাকে

- **Archive + পড়ার মোড (v2.0.0):** 🗄️ পুরোনো নোট Archive-এ আলাদা রাখা (হোম পরিষ্কার, long-press থেকেও), Archive থেকে খোলা/ফেরানো; 📖 পড়ার মোড — কাগজের/রাতের রং, A−/A＋ লেখার আকার, পড়ার সময় screen জেগে থাকে; নোটে শব্দ সংখ্যা + পড়ার সময়, এক চাপে লেখা কপি; শেয়ার viewer-এ 🖨️ print/PDF

- **Template + শুনে পড়া (v2.1.0):** 🧩 নোট বানানোর সময় তৈরি ছক বসানো — সূত্র, সংজ্ঞা, MCQ ভুলের খাতা, অধ্যায় সারাংশ, অঙ্কের ধাপ, English vocabulary (tag নিজে যোগ হয়, পুরোনো লেখা মুছে যায় না); 🔊 নোট/পড়ার মোড থেকে লেখা শুনে পড়া (বাংলা voice, লম্বা নোট ভাগ করে পড়ে, আবার চাপ দিলে থামে; ফোনে বাংলা voice না থাকলে অ্যাপ জানিয়ে দেয়)

- **লেখা ফাইল আনা/পাঠানো + সাপ্তাহিক report (v2.2.0):** 📥 .txt/.md ফাইল বেছে নিলেই নোট হয়ে যায় (প্রথম লাইন/heading = শিরোনাম, বড় ফাইলে প্রথম ২ লক্ষ অক্ষর); 📤 সব নোট এক লেখা ফাইলে (বই›বিষয়›টপিক, tag, লেখা, OCR — ছবি থাকে না, ছবিসহ Backup আলাদা) পাঠানো যায়; 📊 পড়ার হিসাব থেকে সাপ্তাহিক report (streak, নোট খোলা, revision, নতুন নোট, শেখা) share করা যায়

## সৎ সীমাবদ্ধতা
- শুধু ফোনের storage দিয়ে লিংক হয় না — লিংকের জন্য cloud লাগেই
- ফ্রি cloud storage সীমিত (প্রায় 1 GB ≈ compress করা ৫,০০০ ছবি)
- সরাসরি Drive auto-save-এর জন্য Google OAuth সেটআপ লাগবে (এখনো করা হয়নি)

## Build
`bash build.sh` — JDK 17 + Android build-tools 34 লাগবে। APK তৈরি হয় `../notekhata-2.2.0.apk`।
Launcher icon build-এর সময় `res/mipmap-xxxhdpi/ic_launcher.png`-এ রাখতে হয়।

Package: `com.plabon.studynotes` · minSdk 24 · targetSdk 34
