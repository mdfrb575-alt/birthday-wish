package com.plabon.studynotes;

// v11.41.0: Tools & Workshop English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// battery ও magnet Physics-এ, lock/key/knife/stairs Home-এ, paintbrush Art-এ, gloves Clothes ও Science Lab-এ, wireless ICT-তে আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি; saw (করাত) see-এর অতীত রূপের সঙ্গে গুলিয়ে যাওয়ার ঝুঁকিতে রাখা হয়নি।
final class ToolsWorkshopEnglishData {
  static String[][] data(){return new String[][]{
{"হাতের যন্ত্র","hammer — হাতুড়ি","Use a ___ to drive the nail into the wood.","hammer","Use a hammer to drive the nail into the wood.","কাঠে পেরেক ঢোকাতে হাতুড়ি ব্যবহার করো।","hammer দিয়ে পেরেক ঠোকা হয়; অনেক হাতুড়ির পেছনের বাঁকানো অংশ (claw) দিয়ে পেরেক তোলাও যায়।","screwdriver","wrench","pliers"},
{"হাতের যন্ত্র","screwdriver — স্ক্রুড্রাইভার","Turn the screw with a ___.","screwdriver","Turn the screw with a screwdriver.","স্ক্রুড্রাইভার দিয়ে স্ক্রুটা ঘোরাও।","screwdriver স্ক্রু ঘোরায়; মাথা চ্যাপ্টা (flat) বা ক্রস-আকারের (Phillips) হতে পারে, স্ক্রুর মাথা দেখে বাছতে হয়।","hammer","wrench","drill"},
{"হাতের যন্ত্র","wrench — রেঞ্চ, পানা","Tighten the nut with a ___.","wrench","Tighten the nut with a wrench.","রেঞ্চ দিয়ে নাটটা শক্ত করো।","wrench নাট-বোল্ট ঘোরায়; ব্রিটিশ ইংরেজিতে একই যন্ত্রকে spanner-ও বলে।","pliers","hammer","screwdriver"},
{"হাতের যন্ত্র","pliers — প্লায়ার্স, সাঁড়াশি","Hold the wire firmly with ___.","pliers","Hold the wire firmly with pliers.","প্লায়ার্স দিয়ে তারটা শক্ত করে ধরো।","pliers সবসময় বহুবচন রূপে থাকে, একটা হলেও a pair of pliers; তার ধরা, বাঁকানো ও কাটায় কাজে লাগে।","wrench","scissors","hammer"},
{"হাতের যন্ত্র","drill — ড্রিল, ছিদ্র করার যন্ত্র","Make a hole in the wall with a ___.","drill","Make a hole in the wall with a drill.","ড্রিল দিয়ে দেয়ালে ছিদ্র করো।","drill যন্ত্রের নাম, আবার ছিদ্র করা অর্থে ক্রিয়াও; দেয়ালে ছিদ্রের আগে ভেতরে বৈদ্যুতিক তার আছে কিনা সাবধান থাকতে হয়।","hammer","ladder","toolbox"},
{"হাতের যন্ত্র","axe — কুড়াল","He cut the log with an ___.","axe","He cut the log with an axe.","সে কুড়াল দিয়ে কাঠের গুঁড়িটা কাটল।","axe কাঠ কাটার কুড়াল (আমেরিকান বানান ax-ও চলে); ধারালো বলে পায়ের কাছ থেকে দূরে চালাতে হয়।","shovel","hammer","scissors"},
{"হাতের যন্ত্র","shovel — বেলচা","Dig the soil with a ___.","shovel","Dig the soil with a shovel.","বেলচা দিয়ে মাটি খোঁড়ো।","shovel মাটি খোঁড়া ও তোলার বেলচা; spade-ও কাছাকাছি অর্থের, তবে shovel দিয়ে মাটি-বালি তোলা বেশি বোঝায়।","axe","ladder","rope"},
{"হাতের যন্ত্র","scissors — কাঁচি","Cut the paper with ___.","scissors","Cut the paper with scissors.","কাঁচি দিয়ে কাগজটা কাটো।","scissors-ও pliers-এর মতো বহুবচন রূপে থাকে, a pair of scissors; কাগজ-কাপড় কাটায় লাগে।","pliers","axe","wrench"},
{"জোড়া ও বাঁধা","nail — পেরেক","Hit the ___ with the hammer.","nail","Hit the nail with the hammer.","হাতুড়ি দিয়ে পেরেকটায় বাড়ি দাও।","nail পেরেক, আবার আঙুলের নখও nail; পেরেক হাতুড়ি দিয়ে ঠুকে ঢোকানো হয়।","screw","bolt","nut"},
{"জোড়া ও বাঁধা","screw — স্ক্রু","Turn the ___ clockwise to tighten it.","screw","Turn the screw clockwise to tighten it.","শক্ত করতে স্ক্রুটা ঘড়ির কাঁটার দিকে ঘোরাও।","screw ঘুরিয়ে ঢোকে, screwdriver দিয়ে ঘোরাতে হয়; nail কিন্তু ঠুকে ঢোকে — এই ফারাকটাই মনে রাখো।","nail","bolt","hinge"},
{"জোড়া ও বাঁধা","bolt — বোল্ট","The ___ passes through the hole and the nut holds it.","bolt","The bolt passes through the hole and the nut holds it.","বোল্টটা ছিদ্র দিয়ে যায় আর নাট সেটাকে ধরে রাখে।","bolt মোটা প্যাঁচওয়ালা দণ্ড; ছিদ্র দিয়ে ঢুকিয়ে ওপাশে nut লাগিয়ে আটকানো হয়।","screw","nail","rope"},
{"জোড়া ও বাঁধা","nut — নাট","Tighten the ___ on the bolt with a wrench.","nut","Tighten the nut on the bolt with a wrench.","রেঞ্চ দিয়ে বোল্টের নাটটা শক্ত করো।","nut ধাতব নাট, আবার খাবারের বাদামও nut; বোল্টের গায়ে প্যাঁচে ঘুরে আটকায়, wrench দিয়ে ঘোরাতে হয়।","bolt","screw","hinge"},
{"জোড়া ও বাঁধা","hinge — কবজা","The door swings on a ___.","hinge","The door swings on a hinge.","দরজাটা কবজার ওপর ঘোরে।","hinge দরজা বা ঢাকনার কবজা, যার ওপর ভর করে দরজা খোলে-বন্ধ হয়; কবজা ঢিলে হলে দরজা ঝুলে যায়।","bolt","chain","glue"},
{"জোড়া ও বাঁধা","rope — দড়ি","Tie the boat with a strong ___.","rope","Tie the boat with a strong rope.","শক্ত দড়ি দিয়ে নৌকাটা বাঁধো।","rope মোটা দড়ি; সেলাইয়ের পাতলা সুতো thread, আর ধাতব তার wire।","wire","chain","glue"},
{"জোড়া ও বাঁধা","chain — শিকল","The gate is held shut with a ___ and a lock.","chain","The gate is held shut with a chain and a lock.","শিকল আর তালা দিয়ে গেটটা বন্ধ রাখা হয়েছে।","chain ধাতব শিকল, আবার একটার পর একটা ঘটনার ধারাও chain; lock (তালা) Home মডিউলে আছে।","rope","wire","hinge"},
{"জোড়া ও বাঁধা","glue — আঠা","Stick the paper with ___.","glue","Stick the paper with glue.","আঠা দিয়ে কাগজটা লাগাও।","glue আঠা, নাম ও ক্রিয়া দুটোই; লাগানোর পর শুকাতে একটু সময় দিতে হয়।","rope","chain","nail"},
{"কর্মশালা ও বৈদ্যুতিক","ladder — মই","Climb the ___ to reach the roof.","ladder","Climb the ladder to reach the roof.","ছাদে পৌঁছাতে মই বেয়ে ওঠো।","ladder সরানো যায় এমন মই; বাড়ির স্থায়ী সিঁড়ি stairs (Home মডিউলে আছে)। মই শক্ত করে বসিয়ে ওঠো।","toolbox","rope","hinge"},
{"কর্মশালা ও বৈদ্যুতিক","toolbox — যন্ত্রের বাক্স","Keep the hammer and pliers in the ___.","toolbox","Keep the hammer and pliers in the toolbox.","হাতুড়ি আর প্লায়ার্স যন্ত্রের বাক্সে রাখো।","toolbox = tool (যন্ত্র) + box (বাক্স); যন্ত্রপাতি গুছিয়ে এক জায়গায় রাখার বাক্স।","ladder","socket","bulb"},
{"কর্মশালা ও বৈদ্যুতিক","wire — তার","The copper ___ carries electricity to the bulb.","wire","The copper wire carries electricity to the bulb.","তামার তার বাল্বে বিদ্যুৎ পৌঁছে দেয়।","wire ধাতব তার; wireless মানে তারহীন (ICT মডিউলে আছে)। খোলা বা ছেঁড়া তারে কখনো হাত দিও না।","rope","chain","fuse"},
{"কর্মশালা ও বৈদ্যুতিক","bulb — বাল্ব","Change the ___; the room is dark.","bulb","Change the bulb; the room is dark.","বাল্বটা বদলাও; ঘর অন্ধকার।","bulb বৈদ্যুতিক বাল্ব, আবার গাছের কন্দও bulb; বদলানোর আগে switch বন্ধ করে নাও।","fuse","socket","plug"},
{"কর্মশালা ও বৈদ্যুতিক","plug — প্লাগ","Put the ___ into the socket.","plug","Put the plug into the socket.","সকেটে প্লাগটা ঢোকাও।","plug প্লাগ, socket-এ ঢুকে বিদ্যুৎ নেয়; ভেজা হাতে প্লাগ ধরো না।","socket","switch","bulb"},
{"কর্মশালা ও বৈদ্যুতিক","socket — সকেট","The plug fits into the wall ___.","socket","The plug fits into the wall socket.","প্লাগটা দেয়ালের সকেটে লাগে।","socket দেয়ালের ছিদ্রওয়ালা অংশ, plug তাতে ঢোকে — plug আর socket উল্টে ফেলো না।","plug","switch","fuse"},
{"কর্মশালা ও বৈদ্যুতিক","switch — সুইচ","Turn off the ___ before changing the bulb.","switch","Turn off the switch before changing the bulb.","বাল্ব বদলানোর আগে সুইচ বন্ধ করো।","switch দিয়ে চালু-বন্ধ হয়, switch on / switch off; বৈদ্যুতিক কাজের আগে বন্ধ করা নিরাপদ।","plug","fuse","wire"},
{"কর্মশালা ও বৈদ্যুতিক","fuse — ফিউজ","The ___ melted and cut off the current.","fuse","The fuse melted and cut off the current.","ফিউজ গলে গিয়ে বিদ্যুৎপ্রবাহ কেটে দিল।","fuse বেশি current গেলে গলে লাইন কেটে দেয়, এটাই নিরাপত্তা; বারবার পুড়লে নিজে না খুলে electrician ডাকো।","bulb","wire","switch"}
}; }
  // v11.41.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🛠️ ‘Tools & Workshop English’-এ (শব্দভাণ্ডার/টুলস থেকে) যন্ত্রপাতি ও কর্মশালার ইংরেজি শব্দ — হাতের যন্ত্র (hammer, screwdriver, wrench, pliers, drill, axe, shovel, scissors), জোড়া ও বাঁধা (nail, screw, bolt, nut, hinge, rope, chain, glue) ও কর্মশালা ও বৈদ্যুতিক (ladder, toolbox, wire, bulb, plug, socket, switch, fuse) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; hammer পেরেক ঠোকে, screwdriver স্ক্রু ঘোরায়, wrench নাট-বোল্ট ঘোরায় আর ব্রিটিশে spanner, pliers ও scissors বহুবচন রূপে a pair of দিয়ে, drill যন্ত্রও আবার ছিদ্র করাও, axe কুড়াল, shovel বেলচা, nail পেরেক কিন্তু আঙুলের নখও nail, screw ঘুরিয়ে ঢোকে কিন্তু nail ঠুকে ঢোকে, bolt ছিদ্র দিয়ে গিয়ে nut দিয়ে আটকায় কিন্তু nut খাবারের বাদামও, hinge দরজার কবজা, rope মোটা দড়ি কিন্তু thread পাতলা সুতো আর wire ধাতব তার, chain শিকল, glue আঠা, ladder মই কিন্তু stairs স্থায়ী সিঁড়ি, toolbox যন্ত্রের বাক্স, bulb বাল্ব কিন্তু গাছের কন্দও, plug socket-এ ঢোকে উল্টোটা নয়, switch on/off, fuse বেশি current-এ গলে লাইন কাটে; ⚠️ নিরাপত্তা: খোলা তারে হাত দিও না, ভেজা হাতে plug ধরো না, bulb বদলানোর আগে switch বন্ধ করো, fuse বারবার পুড়লে electrician ডাকো — এটা শব্দ শেখার কার্ড, বৈদ্যুতিক কাজ শেখার গাইড নয়; battery ও magnet Physics-এ, lock/key/knife/stairs Home-এ, paintbrush Art-এ, gloves Clothes ও Science Lab-এ, wireless ICT-তে আগেই আছে বলে এখানে আবার রাখা হয়নি, আর saw (করাত) see-এর অতীত রূপের সঙ্গে গুলিয়ে যাওয়ার ঝুঁকিতে রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সব যন্ত্রের নাম নয়)\\n"+FestivalsCelebrationEnglishData.t(0), // v11.42.0: Festivals & Celebration English তথ্য chain
"যন্ত্রপাতির ইংরেজি তিন দলে শেখো: হাতের যন্ত্র (hammer, screwdriver, wrench, pliers, drill, axe, shovel, scissors), জোড়া ও বাঁধা (nail, screw, bolt, nut, hinge, rope, chain, glue) আর কর্মশালা ও বৈদ্যুতিক (ladder, toolbox, wire, bulb, plug, socket, switch, fuse)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: nail ঠুকে, screw ঘুরিয়ে ঢোকে; plug socket-এ ঢোকে; pliers ও scissors বহুবচন রূপে। ⚠️ খোলা তারে হাত দিও না, ভেজা হাতে plug ধরো না, bulb বদলানোর আগে switch বন্ধ করো — এটা শব্দ শেখার কার্ড, বৈদ্যুতিক কাজের গাইড নয়। battery, lock, paintbrush, gloves অন্য মডিউলে আছে। এটা সবচেয়ে দরকারি ২৪টাই, সব যন্ত্রের নাম নয়।",
"🎉 সবগুলো ঠিক! যন্ত্রপাতির নাম ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: hammer পেরেক ঠোকে, screwdriver স্ক্রু ঘোরায়, wrench নাট ঘোরায়; nail ঠুকে কিন্তু screw ঘুরিয়ে ঢোকে; bolt-কে nut ধরে; plug socket-এ ঢোকে; fuse গলে লাইন কাটে।",
"হাতের যন্ত্র",
"জোড়া ও বাঁধা",
"কর্মশালা ও বৈদ্যুতিক",
"toolsWorkshopEnglishQuizBest",
"toolsWorkshopEnglishQuery",
"toolsWorkshopEnglishFilter",
"hammer, nail, ladder, bulb + কুইজ",
"🛠️ Tools & Workshop English — যন্ত্রপাতির ইংরেজি শেখো",
"Tools and Workshop English শেখো ও কুইজ খেলো",
"🛠️ Tools & Workshop English শেখো",
"🛠️ Tools & Workshop English শেখো ও কুইজ খেলো",
"🛠️ Tools & Workshop English কুইজ — ফল ",
"  🛠️ Tools & Workshop English",
"🛠️ যন্ত্রের নাম বাছো কুইজ — ৫ প্রশ্ন",
"Tools and Workshop English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: hammer, nail, bulb",
"খোঁজা ও filter ছেড়ে সব Tools & Workshop English কার্ড দেখাও",
"দেখানো Tools & Workshop English কার্ডের তালিকা কপি করো",
"🛠️ Tools & Workshop English — ",
"Tools & Workshop English (",
"Tools & Workshop English: ",
"Tools & Workshop English",
"নোটে সেভ হয়েছে 🛠️",
"tools-workshop-english-list",
"tools-workshop-english",
"english,vocabulary,tools,workshop,hammer,study"
  }[i];}
}
