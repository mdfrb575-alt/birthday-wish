package com.plabon.studynotes;

// v11.2.0: Clothes English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ClothesEnglishData {
  static String[][] data(){return new String[][]{
{"দৈনন্দিন পোশাক","shirt — শার্ট","He buttoned his white ___ and tucked it into his trousers.","shirt","He buttoned his white shirt and tucked it into his trousers.","সে সাদা শার্টের বোতাম লাগিয়ে প্যান্টের ভেতরে গুঁজল।","বোতামসহ কলারওয়ালা ওপরের পোশাক shirt; গেঞ্জি ধরনেরটা T-shirt।","jacket","sweater","uniform"},
{"দৈনন্দিন পোশাক","T-shirt — টি-শার্ট","In summer he wears a cotton ___ with short sleeves and no collar.","T-shirt","In summer he wears a cotton T-shirt with short sleeves and no collar.","গ্রীষ্মে সে ছোট হাতা ও কলারছাড়া সুতির টি-শার্ট পরে।","T-shirt-এর T বড় হাতের ও মাঝে hyphen; সংক্ষেপে tee-ও শোনা যায়।","shirt","jacket","coat"},
{"দৈনন্দিন পোশাক","trousers — প্যান্ট, পায়জামা জাতীয় লম্বা পোশাক","These formal ___ are too long, so the tailor shortened them.","trousers","These formal trousers are too long, so the tailor shortened them.","এই ফরমাল প্যান্টটা বেশি লম্বা, তাই দর্জি তা ছোট করে দিল।","trousers বহুবচন — these trousers are; আমেরিকায় pants, কিন্তু ব্রিটিশে pants মানে অন্তর্বাসও হতে পারে।","jeans","skirt","dress"},
{"দৈনন্দিন পোশাক","jeans — জিনস","She bought a pair of blue denim ___ from the market.","jeans","She bought a pair of blue denim jeans from the market.","সে বাজার থেকে একটা নীল জিনস কিনল।","jeans বহুবচন রূপে থাকে — a pair of jeans, my jeans are; কাপড়টা denim।","shorts","skirt","dress"},
{"দৈনন্দিন পোশাক","dress — পোশাক, মেয়েদের ফ্রক জাতীয় পোশাক","My sister wore a long red ___ that covered her shoulders and knees.","dress","My sister wore a long red dress that covered her shoulders and knees.","আমার বোন কাঁধ ও হাঁটু ঢাকা লম্বা লাল পোশাক পরেছিল।","dress নাম হলে নির্দিষ্ট পোশাক, ক্রিয়া হলে পোশাক পরা; get dressed মানে তৈরি হওয়া।","skirt","shirt","uniform"},
{"দৈনন্দিন পোশাক","skirt — স্কার্ট","With her white blouse, the school ___ reaches below her knees.","skirt","With her white blouse, the school skirt reaches below her knees.","সাদা ব্লাউজের সঙ্গে স্কুলের স্কার্টটা তার হাঁটুর নিচ পর্যন্ত নামে।","skirt শুধু কোমর থেকে নিচের অংশ; ওপরসহ একটানা হলে dress।","dress","trousers","jeans"},
{"দৈনন্দিন পোশাক","jacket — জ্যাকেট","Zip up your ___; the wind is cold outside.","jacket","Zip up your jacket; the wind is cold outside.","জ্যাকেটের চেইনটা লাগাও; বাইরে ঠান্ডা বাতাস।","jacket সাধারণত কোমর পর্যন্ত হালকা-মাঝারি ওপরের পোশাক; লম্বা ভারীটা coat।","sweater","shirt","uniform"},
{"দৈনন্দিন পোশাক","sweater — সোয়েটার","Grandmother knitted a warm ___ with long sleeves to wear over a shirt.","sweater","Grandmother knitted a warm sweater with long sleeves to wear over a shirt.","দাদি শার্টের ওপর পরার জন্য লম্বা হাতার গরম সোয়েটার বুনলেন।","ব্রিটিশে বোনা সোয়েটারকে jumper-ও বলে; knit মানে বোনা।","jacket","shirt","dress"},
{"জুতা ও আনুষঙ্গিক","shoes — জুতা","Polish your black ___ and tie the laces before the interview.","shoes","Polish your black shoes and tie the laces before the interview.","সাক্ষাৎকারের আগে কালো জুতাজোড়া পালিশ করে ফিতা বাঁধো।","এক জোড়া a pair of shoes; খেলার জুতা trainers (ব্রিটিশ) / sneakers (আমেরিকান)।","sandals","socks","gloves"},
{"জুতা ও আনুষঙ্গিক","sandals — স্যান্ডেল","He wore open ___ so the water could drain out.","sandals","He wore open sandals so the water could drain out.","পানি বেরিয়ে যেতে পারে বলে সে খোলা স্যান্ডেল পরল।","খোলা জুতা sandals; ঘরে পরার নরমটা slippers, হাওয়াই চপ্পল flip-flops।","shoes","socks","gloves"},
{"জুতা ও আনুষঙ্গিক","socks — মোজা","Change your wet ___ or your feet will smell.","socks","Change your wet socks or your feet will smell.","ভেজা মোজা বদলাও, নাহলে পায়ে গন্ধ হবে।","একটা sock, জোড়া a pair of socks; হাঁটু পর্যন্ত লম্বা মোজা stockings।","shoes","sandals","gloves"},
{"জুতা ও আনুষঙ্গিক","hat — টুপি, চওড়া কিনারার টুপি","The farmer wore a straw ___ against the sun.","hat","The farmer wore a straw hat against the sun.","কৃষক রোদ থেকে বাঁচতে খড়ের টুপি পরলেন।","চওড়া কিনারাসহ টুপি hat; সামনে ছোট ছাউনিওয়ালা cap।","cap","scarf","belt"},
{"জুতা ও আনুষঙ্গিক","cap — ক্যাপ, সামনে ছাউনিওয়ালা টুপি","The cricketer wore his ___ with the peak at the back.","cap","The cricketer wore his cap with the peak at the back.","ক্রিকেটার ক্যাপের ছাউনিটা পেছনে দিয়ে পরল।","cap বোতলের ঢাকনাও হতে পারে — প্রসঙ্গ দেখো; টুপি খোলা take off your cap।","hat","scarf","belt"},
{"জুতা ও আনুষঙ্গিক","belt — বেল্ট, কোমরবন্ধ","His trousers were loose, so he tightened his ___.","belt","His trousers were loose, so he tightened his belt.","প্যান্টটা ঢিলা ছিল, তাই সে বেল্টটা টাইট করল।","belt মানে অঞ্চলও (a belt of trees) — প্রসঙ্গ দেখো; গাড়ির seat belt।","scarf","tie","cap"},
{"জুতা ও আনুষঙ্গিক","scarf — স্কার্ফ, গলায় জড়ানো কাপড়","Wrap a ___ around your neck in the cold wind.","scarf","Wrap a scarf around your neck in the cold wind.","ঠান্ডা বাতাসে গলায় স্কার্ফ জড়াও।","scarf-এর বহুবচন scarves/scarfs দুটোই চলে; মাথায় জড়ানো ওড়নাও scarf হতে পারে।","belt","tie","gloves"},
{"জুতা ও আনুষঙ্গিক","gloves — দস্তানা, হাতমোজা","Wear ___ while riding the motorbike in winter.","gloves","Wear gloves while riding the motorbike in winter.","শীতে মোটরসাইকেল চালানোর সময় দস্তানা পরো।","আঙুলসহটা gloves; আঙুল আলাদা নয় এমনটা mittens। একটা glove, জোড়া a pair of gloves।","socks","sandals","shoes"},
{"পরা, মাপ ও যত্ন","wear — পরে থাকা","Students ___ a uniform at our school.","wear","Students wear a uniform at our school.","আমাদের স্কুলে ছাত্রছাত্রীরা ইউনিফর্ম পরে।","wear মানে পরে থাকা অবস্থা; অতীত wore, past participle worn। পরার কাজটা put on।","take off","try on","fit"},
{"পরা, মাপ ও যত্ন","put on — পরা (কাজটা)","___ your shoes quickly; the bus is coming.","put on","Put on your shoes quickly; the bus is coming.","তাড়াতাড়ি জুতা পরো; বাস আসছে।","put on পরার মুহূর্তের কাজ, wear পরে থাকা; বিপরীত take off।","take off","try on","fit"},
{"পরা, মাপ ও যত্ন","take off — খুলে ফেলা (পোশাক)","Please ___ your cap inside the classroom.","take off","Please take off your cap inside the classroom.","শ্রেণিকক্ষের ভেতরে দয়া করে ক্যাপটা খোলো।","take off বিমান ওড়াও বোঝায় — প্রসঙ্গ দেখো; পোশাকের বিপরীত put on।","put on","wear","try on"},
{"পরা, মাপ ও যত্ন","try on — পরে দেখা","___ the jacket in the changing room to check the size before you buy it.","try on","Try on the jacket in the changing room to check the size before you buy it.","কেনার আগে চেঞ্জিং রুমে জ্যাকেটটা পরে মাপ দেখো।","try on মানে মাপ দেখতে পরে দেখা; try alone মানে চেষ্টা করা।","take off","fit","size"},
{"পরা, মাপ ও যত্ন","fit — মাপে ঠিক হওয়া","These shoes do not ___ my feet; they are two sizes too small.","fit","These shoes do not fit my feet; they are two sizes too small.","এই জুতাজোড়া পায়ের মাপে হচ্ছে না; দুই সাইজ ছোট।","fit মাপে মেলা; suit মানে দেখতে মানানো — রঙটা suit করে, মাপটা fit করে।","suit","match","wear"},
{"পরা, মাপ ও যত্ন","size — মাপ, সাইজ","What ___ shoes do you wear, eight or nine?","size","What size shoes do you wear, eight or nine?","তুমি কত সাইজের জুতা পরো, আট না নয়?","size মাপ; small/medium/large সংক্ষেপে S/M/L — দেশভেদে নম্বর বদলাতে পারে।","fit","tight","loose"},
{"পরা, মাপ ও যত্ন","tight — টাইট, আঁটসাঁট","This shirt is too ___ around the neck.","tight","This shirt is too tight around the neck.","এই শার্টটা গলার কাছে বেশি টাইট।","tight-এর বিপরীত loose; tighten মানে টাইট করা।","loose","fit","size"},
{"পরা, মাপ ও যত্ন","loose — ঢিলা","His ___ trousers slipped down without a belt.","loose","His loose trousers slipped down without a belt.","বেল্ট ছাড়া তার ঢিলা প্যান্টটা নেমে যাচ্ছিল।","loose (ঢিলা) আর lose (হারা) গুলিয়ো না — বানান ও উচ্চারণ আলাদা।","tight","fit","size"}
};}
  // v11.2.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 👕 ‘Clothes English’-এ (শব্দভাণ্ডার/টুলস থেকে) পোশাকের ইংরেজি — দৈনন্দিন পোশাক (shirt, T-shirt, trousers, jeans, dress, skirt, jacket, sweater), জুতা ও আনুষঙ্গিক (shoes, sandals, socks, hat, cap, belt, scarf, gloves) ও পরা, মাপ ও যত্নের (wear, put on, take off, try on, fit, size, tight, loose) ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; trousers/jeans বহুবচন, আমেরিকায় pants কিন্তু ব্রিটিশে pants অন্তর্বাসও হতে পারে, wear পরে থাকা আর put on পরার কাজ, fit মাপে মেলা আর suit দেখতে মানানো, loose ঢিলা আর lose হারা আলাদা — এটা সবচেয়ে দরকারি ২৪টাই, পোশাকের সব শব্দ নয়)\n",
"পোশাক আমরা রোজ পরি, কিন্তু trousers কেন বহুবচন, wear আর put on-এর ফারাক, fit আর suit কোনটা কোথায়, আর loose আর lose-এর গুলিয়ে যাওয়া — এগুলোতেই আটকায়। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: দৈনন্দিন পোশাক (shirt, T-shirt, trousers, jeans, dress, skirt, jacket, sweater), জুতা ও আনুষঙ্গিক (shoes, sandals, socks, hat, cap, belt, scarf, gloves) আর পরা, মাপ ও যত্ন (wear, put on, take off, try on, fit, size, tight, loose)। কুইজে শূন্যস্থানসহ বাক্যে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: trousers/jeans বহুবচন — a pair of jeans; আমেরিকায় pants, ব্রিটিশে pants অন্তর্বাসও হতে পারে; wear পরে থাকা, put on পরার কাজ, take off খোলা, try on পরে মাপ দেখা; fit মাপে মেলা, suit দেখতে মানানো; loose (ঢিলা) আর lose (হারা) আলাদা; hat চওড়া কিনারার, cap ছাউনিওয়ালা। এটা সবচেয়ে দরকারি ২৪টাই — পোশাকের সব শব্দ এখানে নেই। কুইজের বিকল্পগুলোর মধ্যে ঠিকটা একটাই।",
"🎉 সবগুলো ঠিক! পোশাকের শব্দগুলো প্রসঙ্গ দেখে চিনতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: trousers আর jeans বহুবচন (these trousers are, a pair of jeans); আমেরিকায় pants, ব্রিটিশে pants অন্তর্বাসও হতে পারে; wear পরে থাকা, put on পরার কাজ, take off খোলা; fit মাপে মেলা, suit দেখতে মানানো; loose ঢিলা আর lose হারা আলাদা; চওড়া কিনারার টুপি hat, ছাউনিওয়ালা cap।",
"দৈনন্দিন পোশাক",
"জুতা ও আনুষঙ্গিক",
"পরা, মাপ ও যত্ন",
"clothesEnglishQuizBest",
"clothesEnglishQuery",
"clothesEnglishFilter",
"shirt, trousers, wear, fit + কুইজ",
"👕 Clothes English — shirt, trousers, wear, fit শেখো",
"Clothes English শেখো ও কুইজ খেলো",
"👕 Clothes English শেখো",
"👕 Clothes English শেখো ও কুইজ খেলো",
"👕 Clothes কুইজ — ফল ",
"  👕 Clothes English",
"👕 প্রসঙ্গ দেখে পোশাকের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Clothes English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: shirt, trousers, wear, fit",
"খোঁজা ও filter ছেড়ে সব Clothes কার্ড দেখাও",
"দেখানো Clothes কার্ডের তালিকা কপি করো",
"👕 Clothes English — ",
"Clothes English (",
"Clothes: ",
"Clothes English",
"নোটে সেভ হয়েছে 👕",
"clothes-english-list",
"clothes-english",
"english,vocabulary,clothes,fashion"
  }[i];}
}
