package com.plabon.studynotes;

// v11.42.0: Festivals & Celebration English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// wedding ও guest MainActivity-র পুরনো কার্ডে, Happy birthday ও Congratulations Greetings-এ, costume Film & Theatre-এ, present MainActivity-তে আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি।
final class FestivalsCelebrationEnglishData {
  static String[][] data(){return new String[][]{
{"উৎসব ও দিন","festival — উৎসব","Pohela Boishakh is a colourful ___ in Bangladesh.","festival","Pohela Boishakh is a colourful festival in Bangladesh.","পহেলা বৈশাখ বাংলাদেশের একটি রঙিন উৎসব।","festival নির্দিষ্ট দিনের উৎসব; celebrate মানে উদ্‌যাপন করা (ক্রিয়া), celebration উদ্‌যাপন (বিশেষ্য)।","ceremony","holiday","custom"},
{"উৎসব ও দিন","celebration — উদ্‌যাপন","The whole family joined the Eid ___.","celebration","The whole family joined the Eid celebration.","পুরো পরিবার ঈদের উদ্‌যাপনে যোগ দিল।","celebration উদ্‌যাপন, ক্রিয়া celebrate; festival দিনটার নাম, celebration সেই আনন্দ-আয়োজনটা।","invitation","tradition","decoration"},
{"উৎসব ও দিন","Eid — ঈদ","Families greet each other and share sweets on ___.","Eid","Families greet each other and share sweets on Eid.","ঈদে পরিবারের সবাই একে অপরকে শুভেচ্ছা জানায় আর মিষ্টি ভাগ করে খায়।","Eid বড় হাতের E দিয়ে লিখতে হয়; Eid-ul-Fitr রোজার মাসের পরের ঈদ, Eid-ul-Adha কোরবানির ঈদ — দুটোই মুসলিমদের প্রধান ধর্মীয় উৎসব, শুভেচ্ছায় Eid Mubarak বলা হয়।","Pohela Boishakh","anniversary","reunion"},
{"উৎসব ও দিন","Pohela Boishakh — পহেলা বৈশাখ","We welcome ___, the Bengali New Year, with colourful processions.","Pohela Boishakh","We welcome Pohela Boishakh, the Bengali New Year, with colourful processions.","আমরা রঙিন শোভাযাত্রা দিয়ে বাংলা নববর্ষ পহেলা বৈশাখকে স্বাগত জানাই।","Pohela Boishakh বাংলা বছরের প্রথম দিন, বাংলাদেশে সাধারণত ১৪ এপ্রিল; শুভেচ্ছায় Shubho Noboborsho (শুভ নববর্ষ) বলা হয়।","Eid","festival","ceremony"},
{"উৎসব ও দিন","holiday — ছুটির দিন","Schools remain closed on the public ___.","holiday","Schools remain closed on the public holiday.","সরকারি ছুটির দিনে স্কুল বন্ধ থাকে।","holiday ছুটির দিন; public holiday সরকারি ছুটি। ব্রিটিশ ইংরেজিতে holiday মানে ছুটিতে বেড়াতে যাওয়াও, আমেরিকানে সেটা vacation।","festival","party","feast"},
{"উৎসব ও দিন","tradition — ঐতিহ্য","Sharing food with neighbours is a warm family ___.","tradition","Sharing food with neighbours is a warm family tradition.","প্রতিবেশীদের সঙ্গে খাবার ভাগ করা একটি আন্তরিক পারিবারিক ঐতিহ্য।","tradition প্রজন্ম ধরে চলে আসা ঐতিহ্য; বিশেষণ traditional, যেমন traditional dress।","custom","ceremony","gathering"},
{"উৎসব ও দিন","custom — রীতি, প্রথা","It is a ___ to greet elders first on Eid morning.","custom","It is a custom to greet elders first on Eid morning.","ঈদের সকালে আগে বড়দের শুভেচ্ছা জানানো একটি রীতি।","custom সমাজের রীতি-প্রথা; customs (বহুবচনে) মানে বিমানবন্দর-সীমান্তের শুল্ক বিভাগও — প্রসঙ্গ দেখে বুঝতে হয়।","tradition","blessing","invitation"},
{"উৎসব ও দিন","ceremony — অনুষ্ঠান","The prize-giving ___ began with a welcome speech.","ceremony","The prize-giving ceremony began with a welcome speech.","স্বাগত বক্তব্য দিয়ে পুরস্কার বিতরণ অনুষ্ঠান শুরু হলো।","ceremony নিয়মমাফিক আনুষ্ঠানিক অনুষ্ঠান, যেমন opening ceremony; party তার চেয়ে ঘরোয়া আনন্দ-আয়োজন।","festival","feast","reunion"},
{"দাওয়াত ও জমায়েত","invitation — আমন্ত্রণ, দাওয়াত","I received an ___ to my cousin's wedding.","invitation","I received an invitation to my cousin's wedding.","আমি আমার কাজিনের বিয়ের দাওয়াত পেয়েছি।","invitation আমন্ত্রণ (বিশেষ্য), invite আমন্ত্রণ জানানো (ক্রিয়া); wedding (বিয়ে) MainActivity-র পুরনো কার্ডে আছে।","gift","greeting card","blessing"},
{"দাওয়াত ও জমায়েত","invite — আমন্ত্রণ জানানো","Please ___ your friends to the celebration.","invite","Please invite your friends to the celebration.","অনুগ্রহ করে তোমার বন্ধুদের উদ্‌যাপনে আমন্ত্রণ জানাও।","invite ক্রিয়া: invite someone to a place/event; আমন্ত্রণপত্র বা দাওয়াতটা invitation।","host","gather","decorate"},
{"দাওয়াত ও জমায়েত","host — আয়োজক, মেজবান","Our ___ welcomed everyone at the door.","host","Our host welcomed everyone at the door.","আমাদের আয়োজক দরজায় সবাইকে স্বাগত জানালেন।","host যিনি দাওয়াত দিয়ে আপ্যায়ন করেন; guest অতিথি (MainActivity-র পুরনো কার্ডে আছে) — host আর guest উল্টে ফেলো না।","guest","friend","neighbour"},
{"দাওয়াত ও জমায়েত","gathering — জমায়েত, আড্ডা","A small family ___ was held in the evening.","gathering","A small family gathering was held in the evening.","সন্ধ্যায় ছোট একটি পারিবারিক জমায়েত হলো।","gathering মানুষের জড়ো হওয়া; ক্রিয়া gather। বড় আনুষ্ঠানিক হলে ceremony, ঘরোয়া হলে gathering।","ceremony","parade","feast"},
{"দাওয়াত ও জমায়েত","party — আনন্দ-আয়োজন, পার্টি","We arranged a small ___ for her success.","party","We arranged a small party for her success.","তার সাফল্যের জন্য আমরা ছোট একটি আনন্দ-আয়োজন করলাম।","party আনন্দ-আয়োজন, আবার রাজনৈতিক দলও party — প্রসঙ্গ দেখে অর্থ বুঝতে হয়। Happy birthday বলা Greetings মডিউলে আছে।","festival","holiday","custom"},
{"দাওয়াত ও জমায়েত","feast — ভোজ","A grand ___ was prepared for the guests.","feast","A grand feast was prepared for the guests.","অতিথিদের জন্য জমকালো ভোজের আয়োজন করা হলো।","feast বড় ভোজ, অনেক খাবারের আয়োজন; রোজকার খাবার meal, ভোজ তার চেয়ে বড় ও বিশেষ।","party","gathering","decoration"},
{"দাওয়াত ও জমায়েত","reunion — পুনর্মিলনী","Old classmates met again at the school ___.","reunion","Old classmates met again at the school reunion.","স্কুলের পুনর্মিলনীতে পুরনো সহপাঠীরা আবার দেখা করল।","reunion অনেক দিন পর আবার মিলন; re- (আবার) + union (মিলন) — শব্দটা ভাঙলেই অর্থ মনে থাকে।","anniversary","ceremony","invitation"},
{"দাওয়াত ও জমায়েত","anniversary — বার্ষিকী","They celebrated their tenth wedding ___.","anniversary","They celebrated their tenth wedding anniversary.","তারা তাদের দশম বিবাহবার্ষিকী উদ্‌যাপন করলেন।","anniversary প্রতি বছর ফিরে আসা বিশেষ দিনের বার্ষিকী; জন্মদিনের শুভেচ্ছা Happy birthday Greetings মডিউলে আছে।","birthday","reunion","holiday"},
{"সাজ ও উপহার","gift — উপহার","She gave me a book as a birthday ___.","gift","She gave me a book as a birthday gift.","সে আমাকে জন্মদিনের উপহার হিসেবে একটি বই দিল।","gift উপহার; present-ও একই অর্থে চলে (MainActivity-তে কার্ড আছে), তবে present মানে উপস্থিতও হয়।","invitation","greeting card","balloon"},
{"সাজ ও উপহার","decoration — সাজসজ্জা","Colourful ___ made the hall look festive.","decoration","Colourful decoration made the hall look festive.","রঙিন সাজসজ্জায় হলঘরটা উৎসবমুখর দেখাচ্ছিল।","decoration সাজসজ্জা, ক্রিয়া decorate; festive মানে উৎসবমুখর — festival থেকে এসেছে।","lantern","candle","ribbon"},
{"সাজ ও উপহার","lantern — লণ্ঠন, ফানুস","A paper ___ glowed softly in the evening.","lantern","A paper lantern glowed softly in the evening.","সন্ধ্যায় একটি কাগজের লণ্ঠন মৃদু আলো ছড়াচ্ছিল।","lantern ঢাকা বাতি বা কাগজের ফানুস; খোলা শিখার মোমবাতি candle, lantern-এ আলোটা ঢাকা থাকে।","candle","balloon","fireworks"},
{"সাজ ও উপহার","balloon — বেলুন","The child held a red ___ in her hand.","balloon","The child held a red balloon in her hand.","শিশুটি হাতে একটি লাল বেলুন ধরে ছিল।","balloon বেলুন; বানানে double l আর double o — ba-ll-oo-n। ফোলানো blow up, ফাটানো pop।","lantern","gift","decoration"},
{"সাজ ও উপহার","candle — মোমবাতি","She lit a ___ when the power went out.","candle","She lit a candle when the power went out.","বিদ্যুৎ চলে গেলে সে একটি মোমবাতি জ্বালাল।","candle মোমবাতি; ⚠️ জ্বলন্ত মোমবাতি কাপড়-কাগজ থেকে দূরে রাখো, ঘর ছাড়ার আগে নিভিয়ে দাও।","lantern","fireworks","balloon"},
{"সাজ ও উপহার","fireworks — আতশবাজি","Colourful ___ lit up the night sky.","fireworks","Colourful fireworks lit up the night sky.","রঙিন আতশবাজি রাতের আকাশ আলোকিত করল।","fireworks আতশবাজি, সাধারণত বহুবচন রূপে; ⚠️ নিজে ফোটানো বিপজ্জনক ও অনেক জায়গায় নিষেধ — দূর থেকে দেখাই নিরাপদ, শব্দে শিশু-বয়স্ক ও পশুপাখির কষ্ট হয়।","lantern","candle","decoration"},
{"সাজ ও উপহার","greeting card — শুভেচ্ছা কার্ড","I sent a ___ with my Eid wishes.","greeting card","I sent a greeting card with my Eid wishes.","আমি ঈদের শুভেচ্ছাসহ একটি শুভেচ্ছা কার্ড পাঠালাম।","greeting card শুভেচ্ছা কার্ড; greet মানে শুভেচ্ছা জানানো, greeting শুভেচ্ছা। Congratulations বলা Greetings মডিউলে আছে।","invitation","gift","blessing"},
{"সাজ ও উপহার","blessing — দোয়া, আশীর্বাদ","Grandmother's ___ meant a lot to us.","blessing","Grandmother's blessing meant a lot to us.","দাদির দোয়া আমাদের কাছে অনেক বড় ছিল।","blessing দোয়া বা আশীর্বাদ; ক্রিয়া bless। বড়দের দোয়া চাইতে বলা যায়: Please keep me in your prayers।","custom","tradition","greeting card"}
}; }
  // v11.42.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🎉 ‘Festivals & Celebration English’-এ (শব্দভাণ্ডার/টুলস থেকে) উৎসব ও উদ্‌যাপনের ইংরেজি শব্দ — উৎসব ও দিন (festival, celebration, Eid, Pohela Boishakh, holiday, tradition, custom, ceremony), দাওয়াত ও জমায়েত (invitation, invite, host, gathering, party, feast, reunion, anniversary) ও সাজ ও উপহার (gift, decoration, lantern, balloon, candle, fireworks, greeting card, blessing) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; festival উৎসবের দিন কিন্তু celebration উদ্‌যাপন আর celebrate ক্রিয়া, Eid বড় হাতের E দিয়ে, Eid-ul-Fitr রোজার পরের ঈদ আর Eid-ul-Adha কোরবানির ঈদ, শুভেচ্ছায় Eid Mubarak, Pohela Boishakh বাংলা নববর্ষ সাধারণত ১৪ এপ্রিল আর শুভেচ্ছা Shubho Noboborsho, holiday ছুটির দিন কিন্তু ব্রিটিশে ছুটিতে বেড়ানোও, tradition প্রজন্মের ঐতিহ্য কিন্তু custom সমাজের রীতি আর customs শুল্ক বিভাগও, ceremony আনুষ্ঠানিক অনুষ্ঠান কিন্তু party ঘরোয়া আয়োজন আবার রাজনৈতিক দলও, invitation দাওয়াত কিন্তু invite ক্রিয়া, host আয়োজক কিন্তু guest অতিথি, gathering জমায়েত, feast বড় ভোজ কিন্তু meal রোজকার খাবার, reunion পুনর্মিলনী, anniversary বার্ষিকী, gift উপহার আর present-ও একই অর্থে কিন্তু উপস্থিতও, decoration সাজসজ্জা ও decorate ক্রিয়া, lantern ঢাকা বাতি কিন্তু candle খোলা শিখার মোমবাতি, balloon বানানে double l double o, fireworks বহুবচন রূপে; ⚠️ জ্বলন্ত candle কাপড়-কাগজ থেকে দূরে রেখে নিভিয়ে ঘর ছাড়ো, fireworks নিজে ফোটানো বিপজ্জনক ও অনেক জায়গায় নিষেধ — দূর থেকে দেখো; wedding ও guest MainActivity-র পুরনো কার্ডে, Happy birthday ও Congratulations Greetings-এ, costume Film & Theatre-এ, present MainActivity-তে আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সব উৎসবের নাম নয়)\\n"+OceanRiverWaterEnglishData.t(0), // v11.43.0: Ocean, River & Water English তথ্য chain
"উৎসবের ইংরেজি তিন দলে শেখো: উৎসব ও দিন (festival, celebration, Eid, Pohela Boishakh, holiday, tradition, custom, ceremony), দাওয়াত ও জমায়েত (invitation, invite, host, gathering, party, feast, reunion, anniversary) আর সাজ ও উপহার (gift, decoration, lantern, balloon, candle, fireworks, greeting card, blessing)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: festival দিন, celebration উদ্‌যাপন; invitation দাওয়াত, invite ক্রিয়া; host আয়োজক, guest অতিথি। ⚠️ candle নিভিয়ে ঘর ছাড়ো, fireworks দূর থেকে দেখো। wedding, Happy birthday, Congratulations অন্য জায়গায় আছে। এটা সবচেয়ে দরকারি ২৪টাই, সব উৎসবের নাম নয়।",
"🎉 সবগুলো ঠিক! উৎসবের কথা ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: festival উৎসবের দিন, celebration উদ্‌যাপন; invitation দাওয়াত কিন্তু invite ক্রিয়া; host আয়োজক, guest অতিথি; tradition ঐতিহ্য, custom রীতি; lantern ঢাকা বাতি, candle মোমবাতি।",
"উৎসব ও দিন",
"দাওয়াত ও জমায়েত",
"সাজ ও উপহার",
"festivalsCelebrationEnglishQuizBest",
"festivalsCelebrationEnglishQuery",
"festivalsCelebrationEnglishFilter",
"festival, Eid, gift, fireworks + কুইজ",
"🎉 Festivals & Celebration English — উৎসবের ইংরেজি শেখো",
"Festivals and Celebration English শেখো ও কুইজ খেলো",
"🎉 Festivals & Celebration English শেখো",
"🎉 Festivals & Celebration English শেখো ও কুইজ খেলো",
"🎉 Festivals & Celebration English কুইজ — ফল ",
"  🎉 Festivals & Celebration English",
"🎉 উৎসবের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Festivals and Celebration English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: festival, Eid, gift",
"খোঁজা ও filter ছেড়ে সব Festivals & Celebration English কার্ড দেখাও",
"দেখানো Festivals & Celebration English কার্ডের তালিকা কপি করো",
"🎉 Festivals & Celebration English — ",
"Festivals & Celebration English (",
"Festivals & Celebration English: ",
"Festivals & Celebration English",
"নোটে সেভ হয়েছে 🎉",
"festivals-celebration-english-list",
"festivals-celebration-english",
"english,vocabulary,festivals,celebration,eid,study"
  }[i];}
}
