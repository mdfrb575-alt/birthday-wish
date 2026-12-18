package com.plabon.studynotes;

// v11.15.0: Frequency Adverbs English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class FrequencyAdverbsData {
  static String[][] data(){return new String[][]{
{"বেশি ঘন ঘন","always — সবসময় (১০০%)","100% of days: I ____ brush my teeth before bed.","always","I always brush my teeth before bed.","আমি সবসময় ঘুমানোর আগে দাঁত মাজি।","always মূল verb-এর আগে বসে (I always brush), কিন্তু be-verb-এর পরে (She is always late)। ১০০% মানে একদিনও বাদ নয়।","sometimes","rarely","never"},
{"বেশি ঘন ঘন","almost always — প্রায় সবসময়","About 95% of days, with a rare exception: He ____ walks to school.","almost always","He almost always walks to school.","সে প্রায় সবসময় হেঁটে স্কুলে যায়।","almost always মানে প্রায় সবসময় — always-এর চেয়ে একটু কম, মাঝে মাঝে ব্যতিক্রম আছে।","never","hardly ever","occasionally"},
{"বেশি ঘন ঘন","usually — সাধারণত, বেশিরভাগ সময়","Most days, about 90%: We ____ have rice for lunch.","usually","We usually have rice for lunch.","আমরা সাধারণত দুপুরে ভাত খাই।","usually মানে বেশিরভাগ সময়। বাক্যের শুরুতে Usually, ...-ও বসতে পারে।","rarely","never","sometimes"},
{"বেশি ঘন ঘন","normally — স্বাভাবিক অবস্থায়","Under normal conditions, the shop ____ opens at nine.","normally","Under normal conditions, the shop normally opens at nine.","স্বাভাবিক অবস্থায় দোকানটা সাধারণত নয়টায় খোলে।","normally স্বাভাবিক নিয়ম/অবস্থা বোঝায়; ছুটি বা বিশেষ দিনে বদলাতে পারে।","never","seldom","hardly ever"},
{"বেশি ঘন ঘন","generally — সাধারণভাবে, অধিকাংশ ক্ষেত্রে","In general, people ____ prefer fresh food.","generally","In general, people generally prefer fresh food.","সাধারণভাবে মানুষ টাটকা খাবার পছন্দ করে।","generally মানে সাধারণভাবে/অধিকাংশ ক্ষেত্রে — সবার ক্ষেত্রে সত্য নাও হতে পারে।","never","rarely","occasionally"},
{"বেশি ঘন ঘন","frequently — ঘন ঘন","Many times, again and again: She ____ checks her phone.","frequently","She frequently checks her phone.","সে ঘন ঘন ফোন দেখে।","frequently মানে ঘন ঘন, often-এর চেয়ে একটু formal। frequency শব্দটাও এখান থেকে।","seldom","never","hardly ever"},
{"বেশি ঘন ঘন","often — প্রায়ই","About 70% of the time: They ____ play cricket after school.","often","They often play cricket after school.","তারা প্রায়ই স্কুলের পরে ক্রিকেট খেলে।","often উচ্চারণে t শোনা যায় না — অফেন। How often? মানে কত ঘন ঘন?","rarely","never","almost never"},
{"বেশি ঘন ঘন","regularly — নিয়মিতভাবে","On a fixed routine, every week without missing: I ____ revise my lessons.","regularly","I regularly revise my lessons.","আমি নিয়মিত পাঠ ঝালাই করি।","regularly মানে নিয়ম মেনে নির্দিষ্ট ব্যবধানে — শুধু ঘন ঘন নয়, রুটিনসহ।","never","seldom","occasionally"},
{"মাঝে মাঝে","sometimes — মাঝে মাঝে","About 50% of the time: We ____ watch a film on Friday.","sometimes","We sometimes watch a film on Friday.","আমরা মাঝে মাঝে শুক্রবারে সিনেমা দেখি।","sometimes বাক্যের শুরু, মাঝে বা শেষে বসতে পারে। some time আলাদা লিখলে মানে কিছুটা সময়।","always","never","almost always"},
{"মাঝে মাঝে","occasionally — মাঝেমধ্যে, কদাচিৎ নয়","Now and then, but not often: He ____ drinks tea.","occasionally","He occasionally drinks tea.","সে মাঝেমধ্যে চা খায়।","occasionally মানে মাঝেমধ্যে — sometimes-এর চেয়ে কম ঘন ঘন। বানানে double c, double l খেয়াল করো।","always","usually","frequently"},
{"মাঝে মাঝে","now and then — মাঝে মাঝে","____, we visit our village home. (not every week, only sometimes)","Now and then","Now and then, we visit our village home.","মাঝে মাঝে আমরা গ্রামের বাড়িতে যাই।","now and then মানে মাঝে মাঝে — every now and then-ও একই অর্থে চলে।","Always","Never","Every day"},
{"মাঝে মাঝে","from time to time — সময়ে সময়ে","____, she writes poems. (sometimes, not regularly)","From time to time","From time to time, she writes poems.","সময়ে সময়ে সে কবিতা লেখে।","from time to time মানে মাঝে মাঝে, নিয়মিত নয়। বাক্যের শুরুতে comma দিয়ে বসে।","Always","Every morning","Never"},
{"মাঝে মাঝে","every other day — একদিন পরপর","Monday, Wednesday, Friday: I exercise ____.","every other day","I exercise every other day.","আমি একদিন পরপর ব্যায়াম করি।","every other day মানে একদিন বাদ দিয়ে পরের দিন। every day মানে প্রতিদিন — ফারাকটা খেয়াল করো।","every day","never","always"},
{"মাঝে মাঝে","once a week — সপ্তাহে একবার","Only on Friday: We have a test ____.","once a week","We have a test once a week.","আমাদের সপ্তাহে একবার পরীক্ষা হয়।","once = একবার, twice = দুবার, তারপর three times। once a week বাক্যের শেষে বসে।","twice a week","every day","never"},
{"মাঝে মাঝে","twice a month — মাসে দুবার","On the 1st and 15th: He visits the library ____.","twice a month","He visits the library twice a month.","সে মাসে দুবার লাইব্রেরিতে যায়।","twice a month মানে মাসে দুবার। two times a month সাধারণত বলা হয় না।","once a month","every day","always"},
{"মাঝে মাঝে","on weekdays — সপ্তাহের কাজের দিনগুলোতে","Monday to Friday: I get up early ____.","on weekdays","I get up early on weekdays.","আমি সপ্তাহের কাজের দিনগুলোতে ভোরে উঠি।","weekday মানে সোম–শুক্র কাজের দিন; weekend শনি–রবি। বাংলাদেশে সাপ্তাহিক ছুটি শুক্র–শনি, তাই প্রসঙ্গ বুঝে ব্যবহার করো।","on weekends","never","once a year"},
{"কম / কখনো নয়","rarely — কদাচিৎ, খুব কম","Only about 5% of the time: She ____ eats outside.","rarely","She rarely eats outside.","সে কদাচিৎ বাইরে খায়।","rarely মানে খুব কম, প্রায় হয় না বললেই চলে। rarely-র পরে verb সাধারণ রূপে থাকে।","usually","always","often"},
{"কম / কখনো নয়","seldom — কদাচিৎ, খুব কম","Very rarely, almost not: We ____ see snow in Netrokona.","seldom","We seldom see snow in Netrokona.","নেত্রকোনায় আমরা কদাচিৎ বরফ দেখি।","seldom আর rarely প্রায় একই অর্থ — seldom একটু পুরনো/formal শোনায়।","frequently","always","usually"},
{"কম / কখনো নয়","hardly ever — প্রায় কখনোই না","Almost never, maybe once in years: He ____ misses class.","hardly ever","He hardly ever misses class.","সে প্রায় কখনোই ক্লাস বাদ দেয় না।","hardly ever মানে প্রায় কখনোই না — বাক্য positive গঠনে থাকে, not লাগে না। hardly মানে কষ্টে/প্রায় না, hard মানে কঠিন/জোরে।","always","often","usually"},
{"কম / কখনো নয়","almost never — প্রায় কখনোই নয়","About 1% of the time: They ____ arrive late.","almost never","They almost never arrive late.","তারা প্রায় কখনোই দেরি করে আসে না।","almost never মানে প্রায় কখনোই নয়, কিন্তু একেবারে শূন্য নয় — never-এর চেয়ে এক ধাপ নরম।","almost always","usually","frequently"},
{"কম / কখনো নয়","never — কখনোই না (০%)","0% of the time: I ____ smoke.","never","I never smoke.","আমি কখনোই ধূমপান করি না।","never নিজেই নেতিবাচক, তাই I don't never হয় না। be-verb-এর পরে: He is never late।","always","often","sometimes"},
{"কম / কখনো নয়","not very often — খুব একটা প্রায়ই নয়","Only a little, not frequently: We do ____ eat out.","not very often","We do not very often eat out.","আমরা খুব একটা প্রায়ই বাইরে খাই না।","not very often নরমভাবে কম বোঝায়। শেষে বসালে: We don't eat out very often — এটাই বেশি প্রচলিত।","very often","always","every day"},
{"কম / কখনো নয়","once a year — বছরে একবার","Only at Eid: We buy new clothes ____.","once a year","We buy new clothes once a year.","আমরা বছরে একবার নতুন কাপড় কিনি।","once a year মানে বছরে মাত্র একবার। yearly-ও বলা যায়: a yearly exam।","every week","twice a month","always"},
{"কম / কখনো নয়","at no time — কোনো সময়েই না","____ did he tell a lie. (never, formal)","At no time","At no time did he tell a lie.","সে কোনো সময়েই মিথ্যা বলেনি।","at no time formal লেখায় বসে এবং বাক্যের শুরুতে এলে verb উল্টে যায়: At no time did he... সাধারণ কথায় never-ই যথেষ্ট।","Always","Often","Sometimes"}
}; }
  // v11.15.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📊 ‘Frequency Adverbs English’-এ (শব্দভাণ্ডার/টুলস থেকে) কত ঘন ঘন হয় তা ইংরেজিতে বলা — বেশি ঘন ঘন (always ১০০%, almost always, usually, normally, generally, frequently, often, regularly), মাঝে মাঝে (sometimes, occasionally, now and then, from time to time, every other day, once a week, twice a month, on weekdays) ও কম / কখনো নয় (rarely, seldom, hardly ever, almost never, never ০%, not very often, once a year, at no time) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে শতাংশ/প্রসঙ্গ দেখে ঠিক frequency শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; always মূল verb-এর আগে কিন্তু be-verb-এর পরে, never নিজেই নেতিবাচক বলে don't never হয় না, hardly ever-এও not লাগে না, sometimes শুরু-মাঝ-শেষ তিন জায়গাতেই বসে, every other day একদিন পরপর কিন্তু every day প্রতিদিন, once/twice-এর পরে a week/a month, শতাংশগুলো আনুমানিক ধারণা মাত্র — usually আর normally-র মতো কাছাকাছি শব্দ প্রসঙ্গভেদে বদলাতে পারে, এটা সবচেয়ে দরকারি ২৪টাই, সব frequency শব্দ নয়)\n"+ExamEnglishData.t(0), // v11.16.0: Exam English তথ্য chain
"কত ঘন ঘন হয় তা তিন ধাপে শেখো: বেশি ঘন ঘন (always ১০০%, usually, often, regularly), মাঝে মাঝে (sometimes, occasionally, once a week, twice a month) আর কম / কখনো নয় (rarely, hardly ever, almost never, never ০%)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে শতাংশ বা প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: always মূল verb-এর আগে কিন্তু be-verb-এর পরে (She is always late), never-এর সঙ্গে don't বসে না, every other day মানে একদিন পরপর। শতাংশগুলো আনুমানিক — কাছাকাছি শব্দ প্রসঙ্গভেদে বদলাতে পারে। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! কত ঘন ঘন হয় তা ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: always ১০০%, usually বেশিরভাগ সময়, sometimes মাঝে মাঝে, rarely/hardly ever প্রায় কখনোই না, never ০%; always verb-এর আগে কিন্তু be-verb-এর পরে, never-এর সঙ্গে don't বসে না।",
"বেশি ঘন ঘন",
"মাঝে মাঝে",
"কম / কখনো নয়",
"frequencyAdverbsQuizBest",
"frequencyAdverbsQuery",
"frequencyAdverbsFilter",
"always, sometimes, never + কুইজ",
"📊 Frequency Adverbs — কত ঘন ঘন শেখো",
"Frequency Adverbs English শেখো ও কুইজ খেলো",
"📊 Frequency Adverbs English শেখো",
"📊 Frequency Adverbs English শেখো ও কুইজ খেলো",
"📊 Frequency Adverbs কুইজ — ফল ",
"  📊 Frequency Adverbs",
"📊 কত ঘন ঘন বাছো কুইজ — ৫ প্রশ্ন",
"Frequency Adverbs English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: always, sometimes, never",
"খোঁজা ও filter ছেড়ে সব Frequency Adverbs কার্ড দেখাও",
"দেখানো Frequency Adverbs কার্ডের তালিকা কপি করো",
"📊 Frequency Adverbs — ",
"Frequency Adverbs (",
"Frequency Adverbs: ",
"Frequency Adverbs",
"নোটে সেভ হয়েছে 📊",
"frequency-adverbs-list",
"frequency-adverbs",
"english,vocabulary,frequency,adverb"
  }[i];}
}
