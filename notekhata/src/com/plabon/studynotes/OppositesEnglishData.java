package com.plabon.studynotes;

// v11.9.0: Opposites / Adjectives English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class OppositesEnglishData {
  static String[][] data(){return new String[][]{
{"আকার ও পরিমাণ","big ↔ small — বড়","An elephant is a very ____ animal.","big","An elephant is a very big animal.","হাতি খুব বড় প্রাণী।","big-এর বিপরীত small। বড় শহর/জনসংখ্যায় large-ও চলে: a large city।","small","short","light"},
{"আকার ও পরিমাণ","small ↔ big — ছোট","An ant is a very ____ insect.","small","An ant is a very small insect.","পিঁপড়া খুব ছোট পোকা।","small-এর বিপরীত big/large। little-ও ছোট, তবে স্নেহের সুর থাকে: a little baby।","big","tall","heavy"},
{"আকার ও পরিমাণ","tall ↔ short — লম্বা (উচ্চতায়)","My elder brother is ____; he can touch the ceiling fan.","tall","My elder brother is tall; he can touch the ceiling fan.","আমার বড় ভাই লম্বা; সে সিলিং ফ্যান ছুঁতে পারে।","মানুষ/গাছ/ভবনের উচ্চতায় tall, দৈর্ঘ্যে long: a tall man, a long road।","short","wide","slow"},
{"আকার ও পরিমাণ","short ↔ tall/long — খাটো/ছোট (দৈর্ঘ্যে)","He is ____, so he stands in the front row.","short","He is short, so he stands in the front row.","সে খাটো, তাই সামনের সারিতে দাঁড়ায়।","short উচ্চতায় tall-এর, দৈর্ঘ্য/সময়ে long-এর বিপরীত: a short man, a short story, a short time।","tall","long","wide"},
{"আকার ও পরিমাণ","long ↔ short — লম্বা (দৈর্ঘ্যে)","The Jamuna is a very ____ river.","long","The Jamuna is a very long river.","যমুনা খুব লম্বা নদী।","নদী/রাস্তা/চুলের দৈর্ঘ্যে long, মানুষের উচ্চতায় tall। long time মানে অনেকক্ষণ।","short","tall","small"},
{"আকার ও পরিমাণ","wide ↔ narrow — চওড়া","This road is ____, so two buses can pass together.","wide","This road is wide, so two buses can pass together.","এই রাস্তা চওড়া, তাই দুটো বাস একসঙ্গে যেতে পারে।","wide-এর বিপরীত narrow (সরু): a wide road, a narrow lane।","narrow","heavy","cold"},
{"আকার ও পরিমাণ","heavy ↔ light — ভারী","This bag is too ____; I cannot lift it alone.","heavy","This bag is too heavy; I cannot lift it alone.","এই ব্যাগটা খুব ভারী; একা তুলতে পারছি না।","ওজনে heavy-এর বিপরীত light। heavy rain মানে প্রবল বৃষ্টি, ভারী বৃষ্টি নয়।","light","soft","easy"},
{"আকার ও পরিমাণ","light ↔ heavy/dark — হালকা","This plastic chair is ____; a child can carry it.","light","This plastic chair is light; a child can carry it.","এই প্লাস্টিকের চেয়ারটা হালকা; বাচ্চাও বইতে পারে।","light ওজনে heavy-র, রঙে dark-এর বিপরীত: a light bag, light blue। light নাম হিসেবে আলোও।","heavy","hot","hard"},
{"গতি, তাপ ও কঠিনতা","fast ↔ slow — দ্রুত","A cheetah is a very ____ animal.","fast","A cheetah is a very fast animal.","চিতা খুব দ্রুতগতির প্রাণী।","fast বিশেষণ ও ক্রিয়া-বিশেষণ দুটোই: a fast car, run fast। fastly বলা হয় না।","slow","soft","poor"},
{"গতি, তাপ ও কঠিনতা","slow ↔ fast — ধীর","A tortoise moves very ____.","slowly","A tortoise moves very slowly.","কচ্ছপ খুব ধীরে চলে।","ক্রিয়ার পরে slowly: move slowly। slow বিশেষণ: a slow train। কুইজে moves-এর পরে slowly-ই ঠিক রূপ।","fast","quickly","hard"},
{"গতি, তাপ ও কঠিনতা","hot ↔ cold — গরম","Do not touch the pan; it is very ____.","hot","Do not touch the pan; it is very hot.","কড়াইটা ছুঁয়ো না; ওটা খুব গরম।","hot-এর বিপরীত cold, মাঝামাঝি warm (উষ্ণ)। খাবার ঝাল হলেও hot: hot chilli।","cold","soft","new"},
{"গতি, তাপ ও কঠিনতা","cold ↔ hot — ঠান্ডা","In January the water feels very ____.","cold","In January the water feels very cold.","জানুয়ারিতে পানি খুব ঠান্ডা লাগে।","cold বিশেষণ ঠান্ডা, নাম হিসেবে সর্দি: catch a cold (সর্দি লাগা)।","hot","soft","easy"},
{"গতি, তাপ ও কঠিনতা","hard ↔ soft/easy — শক্ত/কঠিন","Diamond is a very ____ stone.","hard","Diamond is a very hard stone.","হীরা খুব শক্ত পাথর।","hard শক্ত হলে বিপরীত soft, কঠিন হলে বিপরীত easy: a hard stone, a hard question।","soft","easy","light"},
{"গতি, তাপ ও কঠিনতা","soft ↔ hard — নরম","A pillow should be ____ and comfortable.","soft","A pillow should be soft and comfortable.","বালিশ নরম আর আরামদায়ক হওয়া উচিত।","soft-এর বিপরীত hard। soft voice মানে নিচু/কোমল গলা, soft drink মানে কোমল পানীয়।","hard","hot","far"},
{"গতি, তাপ ও কঠিনতা","easy ↔ difficult — সহজ","This sum is ____; everyone can do it.","easy","This sum is easy; everyone can do it.","এই অঙ্কটা সহজ; সবাই করতে পারে।","easy-এর বিপরীত difficult/hard। easy to do, difficult to understand — পরে to + verb।","difficult","hard","wrong"},
{"গতি, তাপ ও কঠিনতা","difficult ↔ easy — কঠিন","Higher mathematics is ____ for many students.","difficult","Higher mathematics is difficult for many students.","উচ্চতর গণিত অনেক শিক্ষার্থীর কাছে কঠিন।","difficult আর hard দুটোই কঠিন; difficult একটু আনুষ্ঠানিক। বিপরীত easy/simple।","easy","soft","right"},
{"অন্য দরকারি জোড়া","new ↔ old — নতুন","I bought a ____ phone yesterday.","new","I bought a new phone yesterday.","গতকাল আমি নতুন ফোন কিনেছি।","new-এর বিপরীত old (জিনিসে)। খবরে news, কিন্তু নতুন বোঝাতে new-ই।","old","young","poor"},
{"অন্য দরকারি জোড়া","old ↔ new/young — পুরোনো/বৃদ্ধ","My grandfather is ____ and walks slowly.","old","My grandfather is old and walks slowly.","আমার দাদা বৃদ্ধ আর ধীরে হাঁটেন।","old জিনিসে new-এর, বয়সে young-এর বিপরীত: an old house, an old man। বয়স বলতে ten years old।","new","young","rich"},
{"অন্য দরকারি জোড়া","young ↔ old — তরুণ/ছোট বয়সের","She is too ____ to go to school alone.","young","She is too young to go to school alone.","সে এতই ছোট যে একা স্কুলে যেতে পারে না।","young-এর বিপরীত old। young people মানে তরুণরা।","old","new","far"},
{"অন্য দরকারি জোড়া","rich ↔ poor — ধনী","He became ____ by starting a big business.","rich","He became rich by starting a big business.","বড় ব্যবসা শুরু করে সে ধনী হলো।","rich-এর বিপরীত poor। rich in মানে সমৃদ্ধ: rich in history।","poor","wrong","cold"},
{"অন্য দরকারি জোড়া","poor ↔ rich — গরিব","Many ____ families need help in winter.","poor","Many poor families need help in winter.","শীতে অনেক গরিব পরিবারের সাহায্য দরকার।","poor ধনীর বিপরীত গরিব, আবার মান খারাপও: poor quality। poor thing মানে বেচারা।","rich","new","easy"},
{"অন্য দরকারি জোড়া","near ↔ far — কাছে","Our school is ____ my house; I walk there.","near","Our school is near my house; I walk there.","আমাদের স্কুল বাড়ির কাছে; আমি হেঁটে যাই।","near-এর বিপরীত far। near-এর পরে সরাসরি জায়গা: near my house (near to নয় সাধারণত)।","far","wide","old"},
{"অন্য দরকারি জোড়া","far ↔ near — দূরে","Netrokona is not very ____ from Mymensingh.","far","Netrokona is not very far from Mymensingh.","নেত্রকোনা ময়মনসিংহ থেকে খুব দূরে নয়।","far from + জায়গা। প্রশ্নে How far...? মানে কত দূর?","near","short","soft"},
{"অন্য দরকারি জোড়া","right ↔ wrong/left — ঠিক/ডান","Your answer is ____; well done!","right","Your answer is right; well done!","তোমার উত্তর ঠিক; খুব ভালো!","right ঠিক হলে বিপরীত wrong, ডান হলে বিপরীত left: the right answer, the right hand।","wrong","left","poor"}
}; }
  // v11.9.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; ↔️ ‘Opposites / Adjectives English’-এ (শব্দভাণ্ডার/টুলস থেকে) বিপরীত শব্দ ও বিশেষণের ইংরেজি — আকার ও পরিমাণ (big, small, tall, short, long, wide, heavy, light), গতি, তাপ ও কঠিনতা (fast, slow, hot, cold, hard, soft, easy, difficult) ও অন্য দরকারি জোড়া (new, old, young, rich, poor, near, far, right) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক বিশেষণটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; উচ্চতায় tall কিন্তু দৈর্ঘ্যে long, short দুটোরই বিপরীত হতে পারে, light ওজনে heavy-র আর রঙে dark-এর বিপরীত, hard শক্ত হলে soft-এর আর কঠিন হলে easy-র বিপরীত, old জিনিসে new-এর আর বয়সে young-এর বিপরীত, right ঠিক হলে wrong-এর আর ডান হলে left-এর বিপরীত, fastly বলা হয় না আর ক্রিয়ার পরে slowly লাগে — এটা সবচেয়ে দরকারি ২৪টাই, সব বিশেষণ নয়)\n"+DirectionsEnglishData.t(0), // v11.10.0: Directions তথ্য chain
"বিপরীত শব্দে সবচেয়ে বেশি গুলায় এক শব্দের দুই বিপরীত: short উচ্চতায় tall-এর কিন্তু দৈর্ঘ্যে long-এর বিপরীত; light ওজনে heavy-র কিন্তু রঙে dark-এর; hard শক্ত হলে soft-এর কিন্তু কঠিন হলে easy-র; old জিনিসে new-এর কিন্তু বয়সে young-এর; right ঠিক হলে wrong-এর কিন্তু ডান হলে left-এর বিপরীত। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: আকার ও পরিমাণ (big, small, tall, short, long, wide, heavy, light), গতি, তাপ ও কঠিনতা (fast, slow, hot, cold, hard, soft, easy, difficult) আর অন্য দরকারি জোড়া (new, old, young, rich, poor, near, far, right)। কুইজে প্রসঙ্গ পড়ে ঠিক বিশেষণটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: মানুষের উচ্চতায় tall, নদী-রাস্তার দৈর্ঘ্যে long; wide-এর বিপরীত narrow; fastly বলা হয় না — run fast; ক্রিয়ার পরে slowly: move slowly; hot-এর মাঝামাঝি warm; near my house, far from Mymensingh। এটা সবচেয়ে দরকারি ২৪টাই — সব বিশেষণ এখানে নেই।",
"🎉 সবগুলো ঠিক! বিপরীত শব্দ এখন প্রসঙ্গ দেখে বাছতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: উচ্চতায় tall, দৈর্ঘ্যে long, short দুটোরই বিপরীত; light ওজনে heavy-র, রঙে dark-এর বিপরীত; hard শক্ত হলে soft-এর, কঠিন হলে easy-র বিপরীত; old জিনিসে new-এর, বয়সে young-এর বিপরীত; right ঠিক হলে wrong-এর, ডান হলে left-এর বিপরীত; fastly হয় না, ক্রিয়ার পরে slowly।",
"আকার ও পরিমাণ",
"গতি, তাপ ও কঠিনতা",
"অন্য দরকারি জোড়া",
"oppositesEnglishQuizBest",
"oppositesEnglishQuery",
"oppositesEnglishFilter",
"big, tall, fast, easy + কুইজ",
"↔️ Opposites English — big, tall, fast শেখো",
"Opposites and Adjectives English শেখো ও কুইজ খেলো",
"↔️ Opposites শেখো",
"↔️ Opposites English শেখো ও কুইজ খেলো",
"↔️ Opposites কুইজ — ফল ",
"  ↔️ Opposites / Adjectives",
"↔️ প্রসঙ্গ দেখে বিশেষণ বাছো কুইজ — ৫ প্রশ্ন",
"Opposites কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: big, tall, fast, easy",
"খোঁজা ও filter ছেড়ে সব Opposites কার্ড দেখাও",
"দেখানো Opposites কার্ডের তালিকা কপি করো",
"↔️ Opposites / Adjectives English — ",
"Opposites English (",
"Opposites: ",
"Opposites English",
"নোটে সেভ হয়েছে ↔️",
"opposites-english-list",
"opposites-english",
"english,vocabulary,opposites,adjectives"
  }[i];}
}
