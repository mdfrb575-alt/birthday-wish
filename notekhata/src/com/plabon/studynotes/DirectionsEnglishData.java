package com.plabon.studynotes;

// v11.10.0: Directions / Places English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class DirectionsEnglishData {
  static String[][] data(){return new String[][]{
{"দিক ও পথ বলা","turn left — বাঁয়ে ঘোরা","At the corner, ____ into the small lane on your left.","turn left","At the corner, turn left into the small lane on your left.","কোণে এসে বাঁদিকের ছোট গলিটায় বাঁয়ে ঘোরো।","turn left/right-এর পরে জায়গা বলতে into: turn left into the lane; মোড়ে at the corner।","turn right","go straight","turn back"},
{"দিক ও পথ বলা","turn right — ডানে ঘোরা","____ into the lane on your right; the shop is there.","Turn right","Turn right into the lane on your right; the shop is there.","ডানদিকের গলিটায় ডানে ঘোরো; দোকানটা ওখানেই।","বাক্যের শুরুতে বড় হাতের Turn right। ডান হাতের দিক right, বাঁ হাতের দিক left।","Turn left","Go straight","Come back"},
{"দিক ও পথ বলা","go straight — সোজা যাওয়া","Do not turn here; ____ along this road to the market.","go straight","Do not turn here; go straight along this road to the market.","এখানে ঘুরো না; এই রাস্তা ধরে সোজা বাজারের দিকে যাও।","go straight মানে সোজা যাও; ব্রিটিশ ইংরেজিতে go straight on-ও বলে। straight বানানে gh নীরব।","turn left","turn right","come back"},
{"দিক ও পথ বলা","cross the road — রাস্তা পার হওয়া","Look both ways before you ____.","cross the road","Look both ways before you cross the road.","রাস্তা পার হওয়ার আগে দুদিকে তাকাও।","cross ক্রিয়া মানে পার হওয়া; across মানে ওপারে/জুড়ে: across the road। দুটো গুলিয়ো না।","open the door","sit down","wash your hands"},
{"দিক ও পথ বলা","at the corner — মোড়ে/কোণে","The tea stall is ____ of the road, where the two roads meet.","at the corner","The tea stall is at the corner of the road, where the two roads meet.","চায়ের দোকানটা রাস্তার মোড়ে, যেখানে দুটো রাস্তা মিশেছে।","মোড়ে at the corner; ঘরের কোণে in the corner — at আর in গুলিয়ো না।","in the middle","under the bridge","behind the tree"},
{"দিক ও পথ বলা","on your left — তোমার বাঁদিকে","Walk a little; the bank will be ____, not on your right.","on your left","Walk a little; the bank will be on your left, not on your right.","একটু হাঁটো; ব্যাংকটা তোমার বাঁদিকে পড়বে, ডানদিকে নয়।","পথ বলার সময় on your left/right; নিজের বাঁয়ে on the left-ও চলে।","on your right","behind you","far away"},
{"দিক ও পথ বলা","on your right — তোমার ডানদিকে","The school gate is ____, on the opposite side from your left.","on your right","The school gate is on your right, on the opposite side from your left.","স্কুলের গেট তোমার ডানদিকে, বাঁদিকের উল্টো পাশে।","right মানে ডান, আবার ঠিক-ও: the right side, the right answer — প্রসঙ্গ দেখো।","on your left","in front of you","next to you"},
{"দিক ও পথ বলা","traffic light — ট্রাফিক বাতি","Stop when the ____ is red.","traffic light","Stop when the traffic light is red.","ট্রাফিক বাতি লাল হলে থামো।","লাল-হলুদ-সবুজ সংকেত traffic light; রাস্তার সাধারণ বাতি street lamp।","lamp post","shop sign","house gate"},
{"জায়গা খোঁজা ও অবস্থান","Where is ...? — ... কোথায়?","Excuse me, ____ the railway station?","where is","Excuse me, where is the railway station?","মাফ করবেন, রেলস্টেশনটা কোথায়?","একটা জায়গা হলে Where is, অনেকগুলো হলে Where are: Where are the toilets?","where are","what is","when is"},
{"জায়গা খোঁজা ও অবস্থান","Is there ... near here? — কাছাকাছি ... আছে কি?","Excuse me, ____ a pharmacy near here?","is there","Excuse me, is there a pharmacy near here?","মাফ করবেন, কাছাকাছি কি কোনো ফার্মেসি আছে?","একটা হলে Is there a...?, অনেক হলে Are there any...?: Are there any shops near here?","are there","do there","has there"},
{"জায়গা খোঁজা ও অবস্থান","How far is it? — কত দূর?","____ from here to the hospital — one kilometre or two?","How far is it","How far is it from here to the hospital — one kilometre or two?","এখান থেকে হাসপাতাল কত দূর — এক কিলোমিটার না দুই?","দূরত্ব জানতে How far; সময় জানতে How long: How long does it take?","How old is it","How many is it","How much is it"},
{"জায়গা খোঁজা ও অবস্থান","next to — পাশে","The pharmacy is ____ the hospital, just beside it.","next to","The pharmacy is next to the hospital, just beside it.","ফার্মেসিটা হাসপাতালের পাশে, ঠিক গা ঘেঁষে।","next to আর beside দুটোই পাশে; next to-র পরে সরাসরি জায়গা বসে।","far from","across from","inside"},
{"জায়গা খোঁজা ও অবস্থান","opposite — উল্টোদিকে/সামনাসামনি","The bank is ____ the market, across the road from it.","opposite","The bank is opposite the market, across the road from it.","ব্যাংকটা বাজারের উল্টোদিকে, রাস্তার ওপারে।","opposite মানে মুখোমুখি ওপারে; পাশে হলে next to — দুটো উল্টো অর্থ, গুলিয়ো না।","next to","behind","inside"},
{"জায়গা খোঁজা ও অবস্থান","between — দুটোর মাঝে","The post office is ____ the bank and the library.","between","The post office is between the bank and the library.","ডাকঘরটা ব্যাংক আর লাইব্রেরির মাঝে।","দুটোর মাঝে between, অনেকের মাঝে among: among the trees।","among","over","under"},
{"জায়গা খোঁজা ও অবস্থান","behind — পেছনে","The garden is ____ the school; you cannot see it from the front gate.","behind","The garden is behind the school; you cannot see it from the front gate.","বাগানটা স্কুলের পেছনে; সামনের গেট থেকে দেখা যায় না।","behind-এর বিপরীত in front of। পেছনে থাকা জিনিস সামনে থেকে দেখা যায় না।","in front of","above","inside"},
{"জায়গা খোঁজা ও অবস্থান","in front of — সামনে","A big tree stands ____ our house, facing the road.","in front of","A big tree stands in front of our house, facing the road.","আমাদের বাড়ির সামনে রাস্তার দিকে মুখ করে একটা বড় গাছ আছে।","in front of তিন শব্দ একসঙ্গে; শুধু front বললে সামনের অংশ বোঝায়: the front gate।","behind","under","between"},
{"শহরের জায়গা","bus stop — বাসস্টপ","Wait at the ____; the bus will come here.","bus stop","Wait at the bus stop; the bus will come here.","বাসস্টপে অপেক্ষা করো; বাস এখানেই আসবে।","বাস থামার জায়গা bus stop, বড় টার্মিনাল bus station/terminal। অপেক্ষায় wait at।","railway station","airport","harbour"},
{"শহরের জায়গা","railway station — রেলস্টেশন","Trains arrive at and leave from the ____.","railway station","Trains arrive at and leave from the railway station.","ট্রেন রেলস্টেশনে আসে আর সেখান থেকে ছাড়ে।","আমেরিকান ইংরেজিতে শুধু train station-ও বলে; পৌঁছানো arrive at, ছাড়া leave from।","bus stop","airport","market"},
{"শহরের জায়গা","hospital — হাসপাতাল","He was taken to the ____ because he was very ill.","hospital","He was taken to the hospital because he was very ill.","সে খুব অসুস্থ বলে তাকে হাসপাতালে নেওয়া হলো।","রোগী হিসেবে ভর্তি হলে ব্রিটিশ রীতিতে go to hospital (the ছাড়া), দেখতে গেলে go to the hospital।","school","market","library"},
{"শহরের জায়গা","pharmacy — ফার্মেসি/ওষুধের দোকান","Buy the medicine from the ____.","pharmacy","Buy the medicine from the pharmacy.","ওষুধটা ফার্মেসি থেকে কেনো।","ব্রিটিশ ইংরেজিতে chemist's, আমেরিকান ইংরেজিতে drugstore-ও বলে; ওষুধ medicine।","bakery","bookshop","bank"},
{"শহরের জায়গা","market — বাজার","We buy vegetables and fish at the ____.","market","We buy vegetables and fish at the market.","আমরা বাজার থেকে শাকসবজি আর মাছ কিনি।","খোলা বাজার market; বড় বন্ধ দোকানপাট shopping mall। at the market, go to market দুটোই চলে।","library","hospital","station"},
{"শহরের জায়গা","bank — ব্যাংক","Keep your money safely in a ____.","bank","Keep your money safely in a bank.","টাকাটা ব্যাংকে নিরাপদে রাখো।","bank মানে ব্যাংক, আবার নদীর পাড়ও: the bank of the river — প্রসঙ্গ দেখো।","bag","box","drawer"},
{"শহরের জায়গা","post office — ডাকঘর","Send this letter from the ____.","post office","Send this letter from the post office.","চিঠিটা ডাকঘর থেকে পাঠাও।","চিঠি-পার্সেল post office; থানা police station, দমকল fire station — station দেখে গুলিয়ো না।","police station","fire station","bus station"},
{"শহরের জায়গা","library — লাইব্রেরি/পাঠাগার","Borrow books from the ____ and return them in two weeks.","library","Borrow books from the library and return them in two weeks.","লাইব্রেরি থেকে বই ধার নাও আর দুই সপ্তাহে ফেরত দাও।","লাইব্রেরিতে বই ধার (borrow) নেওয়া হয়, কেনা হয় bookshop থেকে; ধার নেওয়া borrow, ধার দেওয়া lend।","bookshop","market","school"}
}; }
  // v11.10.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🗺️ ‘Directions / Places English’-এ (শব্দভাণ্ডার/টুলস থেকে) পথ বলা, জায়গা খোঁজা ও শহরের জায়গার ইংরেজি — দিক ও পথ বলা (turn left, turn right, go straight, cross the road, at the corner, on your left, on your right, traffic light), জায়গা খোঁজা ও অবস্থান (Where is...?, Is there... near here?, How far is it?, next to, opposite, between, behind, in front of) ও শহরের জায়গা (bus stop, railway station, hospital, pharmacy, market, bank, post office, library) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে পরিস্থিতি দেখে ঠিক দিক/জায়গার শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; মোড়ে at the corner কিন্তু ঘরের কোণে in the corner, cross ক্রিয়া পার হওয়া কিন্তু across ওপারে, একটা জায়গায় Where is/Is there a কিন্তু অনেকগুলোয় Where are/Are there any, দূরত্বে How far কিন্তু সময়ে How long, পাশে next to কিন্তু রাস্তার ওপারে opposite, দুটোর মাঝে between কিন্তু অনেকের মাঝে among, behind-এর বিপরীত in front of, রোগী হিসেবে go to hospital কিন্তু দেখতে go to the hospital, লাইব্রেরিতে borrow কিন্তু bookshop-এ কেনা — এটা সবচেয়ে দরকারি ২৪টাই, পথ ও জায়গার সব শব্দ নয়)\n"+ActionVerbsData.t(0), // v11.11.0: Action Verbs তথ্য chain
"পথ জিজ্ঞেস করা আর বলায় সবচেয়ে বেশি গুলায় কাছাকাছি জোড়াগুলো: মোড়ে at the corner কিন্তু ঘরের কোণে in the corner; cross মানে পার হওয়া (ক্রিয়া) কিন্তু across মানে ওপারে; পাশে next to কিন্তু রাস্তার ওপারে মুখোমুখি opposite; দুটোর মাঝে between কিন্তু অনেকের মাঝে among; behind-এর বিপরীত in front of। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: দিক ও পথ বলা (turn left, turn right, go straight, cross the road, at the corner, on your left, on your right, traffic light), জায়গা খোঁজা ও অবস্থান (Where is...?, Is there... near here?, How far is it?, next to, opposite, between, behind, in front of) আর শহরের জায়গা (bus stop, railway station, hospital, pharmacy, market, bank, post office, library)। কুইজে পরিস্থিতি পড়ে ঠিক শব্দটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: একটা জায়গায় Where is/Is there a, অনেকগুলোয় Where are/Are there any; দূরত্ব জানতে How far, সময় জানতে How long; রোগী হিসেবে go to hospital, দেখতে গেলে go to the hospital; লাইব্রেরিতে বই borrow, bookshop-এ কেনা। এটা সবচেয়ে দরকারি ২৪টাই — পথ ও জায়গার সব শব্দ এখানে নেই।",
"🎉 সবগুলো ঠিক! পথ বলা আর জায়গা খোঁজা এখন ইংরেজিতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: মোড়ে at the corner, ঘরের কোণে in the corner; cross পার হওয়া, across ওপারে; পাশে next to, ওপারে opposite; দুটোর মাঝে between, অনেকের মাঝে among; behind-এর বিপরীত in front of; দূরত্বে How far, সময়ে How long।",
"দিক ও পথ বলা",
"জায়গা খোঁজা ও অবস্থান",
"শহরের জায়গা",
"directionsEnglishQuizBest",
"directionsEnglishQuery",
"directionsEnglishFilter",
"turn left, go straight, where is + কুইজ",
"🗺️ Directions English — turn left, go straight শেখো",
"Directions and Places English শেখো ও কুইজ খেলো",
"🗺️ Directions শেখো",
"🗺️ Directions English শেখো ও কুইজ খেলো",
"🗺️ Directions কুইজ — ফল ",
"  🗺️ Directions / Places",
"🗺️ পরিস্থিতি দেখে দিক/জায়গা বাছো কুইজ — ৫ প্রশ্ন",
"Directions কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: turn left, where is, hospital",
"খোঁজা ও filter ছেড়ে সব Directions কার্ড দেখাও",
"দেখানো Directions কার্ডের তালিকা কপি করো",
"🗺️ Directions / Places English — ",
"Directions English (",
"Directions: ",
"Directions English",
"নোটে সেভ হয়েছে 🗺️",
"directions-english-list",
"directions-english",
"english,vocabulary,directions,places"
  }[i];}
}
