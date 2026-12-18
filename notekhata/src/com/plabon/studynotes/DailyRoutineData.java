package com.plabon.studynotes;

// v11.14.0: Daily Routine English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class DailyRoutineData {
  static String[][] data(){return new String[][]{
{"সকালের কাজ","wake up — ঘুম ভাঙা","I ____ at six every morning.","wake up","I wake up at six every morning.","আমি প্রতিদিন সকাল ছয়টায় ঘুম থেকে জাগি।","wake up মানে ঘুম ভাঙা, get up মানে বিছানা ছেড়ে ওঠা — দুটো আলাদা মুহূর্ত। I-এর পরে wake, wakes নয়।","wakes up","woke up","waking up"},
{"সকালের কাজ","brush my teeth — দাঁত মাজা","I ____ my teeth after breakfast.","brush","I brush my teeth after breakfast.","আমি নাস্তার পরে দাঁত মাজি।","দাঁত মাজা brush your teeth; tooth একবচন, teeth বহুবচন — brush my tooths হয় না।","brushes","brushing","brushed"},
{"সকালের কাজ","wash my face — মুখ ধোয়া","She ____ her face with cold water every morning.","washes","She washes her face with cold water every morning.","সে প্রতিদিন সকালে ঠান্ডা পানিতে মুখ ধোয়।","she থাকায় verb-এ -es: washes। নিজের মুখ হলে her face, my face নয়।","wash","washing","washed"},
{"সকালের কাজ","have breakfast — সকালের নাস্তা করা","We ____ breakfast at seven every day.","have","We have breakfast at seven every day.","আমরা প্রতিদিন সাতটায় সকালের নাস্তা করি।","খাবার খাওয়া have breakfast/lunch/dinner — eat-ও চলে, কিন্তু take breakfast হয় না।","has","having","had"},
{"সকালের কাজ","get dressed — পোশাক পরা","He ____ dressed before leaving for school.","gets","He gets dressed before leaving for school.","সে স্কুলে যাওয়ার আগে পোশাক পরে।","পোশাক পরা get dressed; কাউকে পরানো dress someone — He dresses dressed হয় না।","get","getting","got"},
{"সকালের কাজ","pack my school bag — স্কুলের ব্যাগ গোছানো","I ____ my school bag before I leave home.","pack","I pack my school bag before I leave home.","আমি বাড়ি ছাড়ার আগে স্কুলের ব্যাগ গোছাই।","ব্যাগ গোছানো pack a bag, ব্যাগ খালি করা unpack — উল্টো কাজ।","packs","packing","packed"},
{"সকালের কাজ","leave home — বাড়ি থেকে বের হওয়া","They ____ home at eight every morning.","leave","They leave home at eight every morning.","তারা প্রতিদিন সকাল আটটায় বাড়ি থেকে বের হয়।","বাড়ি ছাড়া leave home — এখানে home-এর আগে from বসে না। they থাকায় leave, leaves নয়।","leaves","leaving","left"},
{"সকালের কাজ","go to school by bus — বাসে স্কুলে যাওয়া","Rafi ____ to school by bus every day.","goes","Rafi goes to school by bus every day.","রাফি প্রতিদিন বাসে স্কুলে যায়।","যানবাহনে by bus/car/train, কিন্তু হেঁটে on foot। Rafi একবচন বলে goes।","go","going","went"},
{"দিনের কাজ","attend classes — ক্লাসে যোগ দেওয়া","Students ____ classes from nine to four.","attend","Students attend classes from nine to four.","ছাত্ররা নয়টা থেকে চারটা পর্যন্ত ক্লাস করে।","ক্লাসে যোগ দেওয়া attend classes — attend-এর পরে to বসে না। উপস্থিত থাকা be present আলাদা।","attends","attending","attended"},
{"দিনের কাজ","take notes — নোট নেওয়া","I ____ notes during the lesson.","take","I take notes during the lesson.","আমি পাঠের সময় নোট নিই।","নোট নেওয়া take notes; পরীক্ষা দেওয়া take an exam — দুটোতেই take।","takes","taking","took"},
{"দিনের কাজ","have lunch — দুপুরের খাবার খাওয়া","She ____ lunch at one o'clock every day.","has","She has lunch at one o'clock every day.","সে প্রতিদিন একটায় দুপুরের খাবার খায়।","she থাকায় has, have নয়। have lunch মানে দুপুরের খাবার খাওয়া, lunch থাকা নয়।","have","having","had"},
{"দিনের কাজ","do homework — বাড়ির কাজ করা","He ____ his homework in the afternoon.","does","He does his homework in the afternoon.","সে বিকেলে তার বাড়ির কাজ করে।","বাড়ির কাজ do homework — make homework হয় না। he থাকায় does।","do","doing","did"},
{"দিনের কাজ","revise lessons — পাঠ ঝালাই করা","We ____ our lessons before the exam.","revise","We revise our lessons before the exam.","আমরা পরীক্ষার আগে পাঠগুলো ঝালাই করি।","আবার পড়ে ঝালাই করা revise; নতুন করে শেখা learn — revise মানে আগের পড়া ফিরে দেখা।","revises","revising","revised"},
{"দিনের কাজ","help my mother — মাকে সাহায্য করা","I ____ my mother with the cooking every evening.","help","I help my mother with the cooking every evening.","আমি প্রতিদিন সন্ধ্যায় রান্নায় মাকে সাহায্য করি।","কাউকে কোনো কাজে সাহায্য help someone with something — help to my mother হয় না।","helps","helping","helped"},
{"দিনের কাজ","play with friends — বন্ধুদের সঙ্গে খেলা","Children ____ with their friends after school.","play","Children play with their friends after school.","শিশুরা স্কুলের পরে বন্ধুদের সঙ্গে খেলে।","children বহুবচন বলে play, plays নয়। খেলায় play cricket, বাদ্যে play the guitar।","plays","playing","played"},
{"দিনের কাজ","take a shower — গোসল করা","He ____ a shower after playing football.","takes","He takes a shower after playing football.","সে ফুটবল খেলার পরে গোসল করে।","গোসল করা take a shower বা have a shower দুটোই চলে; he থাকায় takes।","take","taking","took"},
{"সন্ধ্যা ও রাত","have dinner — রাতের খাবার খাওয়া","Our family ____ dinner together at nine.","has","Our family has dinner together at nine.","আমাদের পরিবার নয়টায় একসঙ্গে রাতের খাবার খায়।","family-কে একটা দল ধরলে has; সদস্যদের আলাদা ভাবলে have-ও শোনা যায় — এখানে together থাকায় দল হিসেবে has।","have","having","had"},
{"সন্ধ্যা ও রাত","spend time with family — পরিবারের সঙ্গে সময় কাটানো","I ____ time with my family in the evening.","spend","I spend time with my family in the evening.","আমি সন্ধ্যায় পরিবারের সঙ্গে সময় কাটাই।","সময় কাটানো spend time with someone; টাকা খরচও spend — প্রসঙ্গ দেখে বুঝতে হয়।","spends","spending","spent"},
{"সন্ধ্যা ও রাত","watch TV — টিভি দেখা","They ____ TV for an hour after dinner.","watch","They watch TV for an hour after dinner.","তারা রাতের খাবারের পরে এক ঘণ্টা টিভি দেখে।","টিভি দেখা watch TV — the বসে না। সিনেমা/খেলা দেখাও watch, ছবির দিকে তাকানো look at।","watches","watching","watched"},
{"সন্ধ্যা ও রাত","read a story — গল্প পড়া","She ____ a story before bed every night.","reads","She reads a story before bed every night.","সে প্রতিদিন রাতে ঘুমানোর আগে গল্প পড়ে।","she থাকায় reads। read-এর অতীতও বানানে read কিন্তু উচ্চারণ red।","read","reading","will reads"},
{"সন্ধ্যা ও রাত","get ready for bed — ঘুমের জন্য তৈরি হওয়া","I ____ ready for bed at ten.","get","I get ready for bed at ten.","আমি দশটায় ঘুমের জন্য তৈরি হই।","তৈরি হওয়া get ready for something; তৈরি থাকা be ready — I am ready for bed মানে ইতিমধ্যে তৈরি।","gets","getting","got"},
{"সন্ধ্যা ও রাত","set an alarm — অ্যালার্ম দেওয়া","He ____ an alarm for six every night.","sets","He sets an alarm for six every night.","সে প্রতিদিন রাতে ছয়টার জন্য অ্যালার্ম দেয়।","অ্যালার্ম দেওয়া set an alarm; set-এর অতীতও set — setted হয় না। he থাকায় sets।","set","setting","setted"},
{"সন্ধ্যা ও রাত","go to bed — ঘুমাতে যাওয়া","We ____ to bed at ten every night.","go","We go to bed at ten every night.","আমরা প্রতিদিন রাতে দশটায় ঘুমাতে যাই।","বিছানায় যাওয়া go to bed, ঘুমিয়ে পড়া fall asleep — বিছানায় গেলেই ঘুম আসে না।","goes","going","went"},
{"সন্ধ্যা ও রাত","fall asleep — ঘুমিয়ে পড়া","I ____ asleep within ten minutes every night.","fall","I fall asleep within ten minutes every night.","আমি প্রতিদিন রাতে দশ মিনিটের মধ্যে ঘুমিয়ে পড়ি।","ঘুমিয়ে পড়া fall asleep (ঘটনা), ঘুমিয়ে থাকা be asleep (অবস্থা) — I am asleep মানে এখন ঘুমন্ত।","falls","falling","fell"}
}; }
  // v11.14.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🌅 ‘Daily Routine English’-এ (শব্দভাণ্ডার/টুলস থেকে) প্রতিদিনের রুটিন ইংরেজিতে বলা — সকালের কাজ (wake up, brush my teeth, wash my face, have breakfast, get dressed, pack my school bag, leave home, go to school by bus), দিনের কাজ (attend classes, take notes, have lunch, do homework, revise lessons, help my mother, play with friends, take a shower) ও সন্ধ্যা ও রাত (have dinner, spend time with family, watch TV, read a story, get ready for bed, set an alarm, go to bed, fall asleep) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে রুটিনের বাক্য দেখে ঠিক verb-রূপটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; wake up ঘুম ভাঙা কিন্তু get up বিছানা ছাড়া, have breakfast/lunch/dinner খাবার খাওয়া, get dressed পোশাক পরা, যানবাহনে by bus কিন্তু হেঁটে on foot, attend classes-এ to বসে না, do homework কিন্তু make homework নয়, watch TV-তে the বসে না, go to bed বিছানায় যাওয়া কিন্তু fall asleep ঘুমিয়ে পড়া, he/she থাকলে verb-এ s/es — এটা সবচেয়ে দরকারি ২৪টাই, সারাদিনের সব কাজ নয়)\n"+FrequencyAdverbsData.t(0), // v11.15.0: Frequency Adverbs তথ্য chain
"প্রতিদিনের রুটিন তিন ভাগে শেখো: সকালের কাজ (wake up, brush my teeth, have breakfast, get dressed), দিনের কাজ (attend classes, take notes, do homework, revise lessons) আর সন্ধ্যা ও রাত (have dinner, spend time with family, go to bed, fall asleep)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে রুটিনের বাক্য দেখে ঠিক verb-রূপটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: wake up ঘুম ভাঙা কিন্তু get up বিছানা ছাড়া, have breakfast খাবার খাওয়া, do homework, watch TV, go to bed কিন্তু fall asleep আলাদা, আর he/she থাকলে verb-এ s/es। এটা সবচেয়ে দরকারি ২৪টাই — সারাদিনের সব কাজ এখানে নেই।",
"🎉 সবগুলো ঠিক! প্রতিদিনের রুটিন ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: wake up ঘুম ভাঙা, have breakfast/lunch/dinner খাবার খাওয়া, do homework বাড়ির কাজ; watch TV, go to bed বিছানায় যাওয়া কিন্তু fall asleep ঘুমিয়ে পড়া; he/she থাকলে verb-এ s/es।",
"সকালের কাজ",
"দিনের কাজ",
"সন্ধ্যা ও রাত",
"dailyRoutineQuizBest",
"dailyRoutineQuery",
"dailyRoutineFilter",
"wake up, do homework, go to bed + কুইজ",
"🌅 Daily Routine English — প্রতিদিনের রুটিন শেখো",
"Daily Routine English শেখো ও কুইজ খেলো",
"🌅 Daily Routine English শেখো",
"🌅 Daily Routine English শেখো ও কুইজ খেলো",
"🌅 Daily Routine English কুইজ — ফল ",
"  🌅 Daily Routine English",
"🌅 রুটিনের বাক্যে verb বাছো কুইজ — ৫ প্রশ্ন",
"Daily Routine English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: wake up, homework, asleep",
"খোঁজা ও filter ছেড়ে সব Daily Routine English কার্ড দেখাও",
"দেখানো Daily Routine English কার্ডের তালিকা কপি করো",
"🌅 Daily Routine English — ",
"Daily Routine English (",
"Daily Routine English: ",
"Daily Routine English",
"নোটে সেভ হয়েছে 🌅",
"daily-routine-list",
"daily-routine",
"english,vocabulary,routine,daily"
  }[i];}
}
