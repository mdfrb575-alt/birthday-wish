package com.plabon.studynotes;

// v11.33.0: Media / News English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// social media/influencer/advertisement Marketing English-এ আগেই আছে, তাই এখানে আবার রাখা হয়নি।
final class MediaNewsEnglishData {
  static String[][] data(){return new String[][]{
{"খবর ও পত্রিকা","headline — শিরোনাম","The ___ says the bridge will open next month.","headline","The headline says the bridge will open next month.","শিরোনামে বলা হয়েছে সেতু আগামী মাসে খুলবে।","headline খবরের বড় শিরোনাম; পুরো খবরটা article-এ থাকে — শুধু headline পড়ে সিদ্ধান্ত নয়।","article","column","bulletin"},
{"খবর ও পত্রিকা","newspaper — সংবাদপত্র, খবরের কাগজ","Father reads the ___ with his morning tea.","newspaper","Father reads the newspaper with his morning tea.","বাবা সকালের চায়ের সঙ্গে সংবাদপত্র পড়েন।","newspaper ছাপা কাগজের পত্রিকা; অনলাইনে পড়লেও e-paper/newspaper website বলা হয়।","headline","channel","press"},
{"খবর ও পত্রিকা","article — প্রবন্ধ, খবরের লেখা","I read an ___ about river erosion yesterday.","article","I read an article about river erosion yesterday.","গতকাল নদীভাঙন নিয়ে একটা লেখা পড়লাম।","article পত্রিকা/ওয়েবসাইটের একটা লেখা; headline তার শিরোনাম মাত্র।","headline","edition","rumour"},
{"খবর ও পত্রিকা","editor — সম্পাদক","The ___ checked the report before printing.","editor","The editor checked the report before printing.","ছাপার আগে সম্পাদক প্রতিবেদনটা যাচাই করলেন।","editor লেখা বাছাই ও ঠিক করেন; reporter মাঠ থেকে খবর আনেন — দুজনের কাজ আলাদা।","reporter","anchor","viewer"},
{"খবর ও পত্রিকা","journalist — সাংবাদিক","A ___ asked the minister about the new road.","journalist","A journalist asked the minister about the new road.","একজন সাংবাদিক মন্ত্রীকে নতুন রাস্তা নিয়ে প্রশ্ন করলেন।","journalist সাধারণ নাম; reporter নির্দিষ্ট ঘটনার খবর সংগ্রহ করেন — সব reporter-ই journalist।","editor","listener","anchor"},
{"খবর ও পত্রিকা","reporter — প্রতিবেদক","Our ___ is now at the flood area.","reporter","Our reporter is now at the flood area.","আমাদের প্রতিবেদক এখন বন্যা এলাকায় আছেন।","reporter ঘটনাস্থল থেকে খবর পাঠান; studio-তে বসে পড়েন anchor/presenter।","journalist","editor","viewer"},
{"খবর ও পত্রিকা","column — নিয়মিত লেখার জায়গা, কলাম","She writes a weekly ___ on education.","column","She writes a weekly column on education.","তিনি শিক্ষা নিয়ে সাপ্তাহিক কলাম লেখেন।","column পত্রিকার নিয়মিত মতামত-লেখা; স্তম্ভ/খুঁটি অর্থেও column হয় — প্রসঙ্গ দেখো।","article","headline","channel"},
{"খবর ও পত্রিকা","press — সংবাদমাধ্যম, ছাপাখানা","The ___ was invited to the press conference.","press","The press was invited to the press conference.","সংবাদ সম্মেলনে সংবাদমাধ্যমকে আমন্ত্রণ জানানো হয়েছিল।","press মানে সব পত্রিকা-টিভি মাধ্যম একসঙ্গে, আবার ছাপার যন্ত্রও; press conference সংবাদ সম্মেলন।","newspaper","media","bulletin"},
{"টিভি, রেডিও ও সম্প্রচার","broadcast — সম্প্রচার করা","The match will be ___ live on television.","broadcast","The match will be broadcast live on television.","খেলাটা টেলিভিশনে সরাসরি সম্প্রচার করা হবে।","broadcast টিভি/রেডিওতে ছড়িয়ে দেওয়া; broadcast-এর past-ও broadcast-ই থাকে।","publish","verify","coverage"},
{"টিভি, রেডিও ও সম্প্রচার","channel — চ্যানেল","Which ___ shows the evening news?","channel","Which channel shows the evening news?","কোন চ্যানেলে সন্ধ্যার খবর দেখায়?","channel টিভির নির্দিষ্ট সম্প্রচার-ধারা; programme তার ভেতরের একটা অনুষ্ঠান।","programme","bulletin","column"},
{"টিভি, রেডিও ও সম্প্রচার","programme — অনুষ্ঠান","My favourite ___ starts at eight.","programme","My favourite programme starts at eight.","আমার প্রিয় অনুষ্ঠান আটটায় শুরু হয়।","programme ব্রিটিশ বানান অনুষ্ঠান অর্থে; computer program আমেরিকান বানানে program।","channel","article","edition"},
{"টিভি, রেডিও ও সম্প্রচার","bulletin — সংবাদ বুলেটিন","The weather ___ warned of heavy rain.","bulletin","The weather bulletin warned of heavy rain.","আবহাওয়া বুলেটিনে ভারী বৃষ্টির সতর্কতা দেওয়া হলো।","bulletin নির্দিষ্ট সময়ের সংক্ষিপ্ত খবর-ঘোষণা; headline শুধু শিরোনাম।","headline","column","rumour"},
{"টিভি, রেডিও ও সম্প্রচার","anchor — সংবাদ উপস্থাপক","The news ___ welcomed viewers to the show.","anchor","The news anchor welcomed viewers to the show.","সংবাদ উপস্থাপক দর্শকদের অনুষ্ঠানে স্বাগত জানালেন।","anchor studio থেকে খবর উপস্থাপন করেন; নোঙর অর্থেও anchor হয়। reporter মাঠে থাকেন।","reporter","editor","listener"},
{"টিভি, রেডিও ও সম্প্রচার","viewer — দর্শক","Every ___ could see the goal clearly.","viewer","Every viewer could see the goal clearly.","প্রত্যেক দর্শক গোলটা স্পষ্ট দেখতে পেলেন।","viewer টিভি/ভিডিও দেখেন; listener শোনেন — দেখা বনাম শোনা।","listener","anchor","journalist"},
{"টিভি, রেডিও ও সম্প্রচার","listener — শ্রোতা","A radio ___ can call the station now.","listener","A radio listener can call the station now.","একজন রেডিও শ্রোতা এখন স্টেশনে ফোন করতে পারেন।","listener রেডিও/অডিও শোনেন; viewer পর্দায় দেখেন।","viewer","reporter","editor"},
{"টিভি, রেডিও ও সম্প্রচার","live — সরাসরি সম্প্রচারিত","The concert is ___ from Dhaka tonight.","live","The concert is live from Dhaka tonight.","কনসার্টটা আজ রাতে ঢাকা থেকে সরাসরি সম্প্রচারিত হচ্ছে।","live এখানে উচ্চারণ ‘লাইভ’ — ঘটনার সঙ্গে সঙ্গে; বাঁচা অর্থে live উচ্চারণ ‘লিভ’।","broadcast","breaking news","coverage"},
{"তথ্য যাচাই ও মতামত","source — উৎস, তথ্যের সূত্র","Always check the ___ of a viral post.","source","Always check the source of a viral post.","ভাইরাল পোস্টের উৎস সবসময় যাচাই করো।","source তথ্য কোথা থেকে এল; উৎস না জানা খবর বিশ্বাস কোরো না।","rumour","opinion","headline"},
{"তথ্য যাচাই ও মতামত","fact — সত্য তথ্য, বাস্তব ঘটনা","It is a ___ that water boils at 100 degrees.","fact","It is a fact that water boils at 100 degrees.","পানি ১০০ ডিগ্রিতে ফোটে — এটা সত্য তথ্য।","fact প্রমাণ করা যায়; opinion কারো মত — দুটো গুলিয়ে ফেলো না।","opinion","rumour","column"},
{"তথ্য যাচাই ও মতামত","opinion — মতামত","In my ___, the new library is beautiful.","opinion","In my opinion, the new library is beautiful.","আমার মতে নতুন লাইব্রেরিটা সুন্দর।","opinion ব্যক্তিগত মত; in my opinion বলে শুরু করলে বোঝা যায় এটা মত, fact নয়।","fact","source","article"},
{"তথ্য যাচাই ও মতামত","rumour — গুজব","Do not spread a ___ without proof.","rumour","Do not spread a rumour without proof.","প্রমাণ ছাড়া গুজব ছড়িও না।","rumour ব্রিটিশ বানান, আমেরিকায় rumor; যাচাই না করা কথা — fact-এর উল্টো।","fact","bulletin","coverage"},
{"তথ্য যাচাই ও মতামত","coverage — খবর প্রচার, কভারেজ","The flood got wide ___ on national TV.","coverage","The flood got wide coverage on national TV.","বন্যা জাতীয় টিভিতে ব্যাপক প্রচার পেল।","coverage কোনো ঘটনা কতটা খবরে এল; মোবাইল network coverage-ও একই শব্দ।","broadcast","channel","press"},
{"তথ্য যাচাই ও মতামত","publish — প্রকাশ করা","The newspaper will ___ the results tomorrow.","publish","The newspaper will publish the results tomorrow.","পত্রিকা আগামীকাল ফলাফল প্রকাশ করবে।","publish ছাপা/অনলাইনে প্রকাশ করা; broadcast টিভি-রেডিওতে সম্প্রচার।","broadcast","verify","print"},
{"তথ্য যাচাই ও মতামত","verify — যাচাই করা","Editors must ___ facts before publishing.","verify","Editors must verify facts before publishing.","প্রকাশের আগে সম্পাদকদের তথ্য যাচাই করতে হয়।","verify সত্য কি না পরীক্ষা করা; source দেখে verify করলেই rumour ধরা পড়ে।","publish","spread","broadcast"},
{"তথ্য যাচাই ও মতামত","breaking news — সর্বশেষ জরুরি খবর","___: the train service has restarted.","breaking news","Breaking news: the train service has restarted.","সর্বশেষ খবর: ট্রেন চলাচল আবার শুরু হয়েছে।","breaking news এইমাত্র পাওয়া জরুরি খবর; সব খবরই breaking নয় — অতিরিক্ত ব্যবহারে গুরুত্ব কমে।","bulletin","headline","rumour"}
}; }
  // v11.33.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📰 ‘Media / News English’-এ (শব্দভাণ্ডার/টুলস থেকে) সংবাদ ও মাধ্যমের ইংরেজি শব্দ — খবর ও পত্রিকা (headline, newspaper, article, editor, journalist, reporter, column, press), টিভি, রেডিও ও সম্প্রচার (broadcast, channel, programme, bulletin, anchor, viewer, listener, live) ও তথ্য যাচাই ও মতামত (source, fact, opinion, rumour, coverage, publish, verify, breaking news) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; headline শিরোনাম কিন্তু article পুরো লেখা, editor লেখা ঠিক করেন কিন্তু reporter মাঠ থেকে খবর আনেন, journalist সাধারণ নাম কিন্তু reporter নির্দিষ্ট ঘটনার, column নিয়মিত মতামত-লেখা আবার স্তম্ভও, press সব সংবাদমাধ্যম একসঙ্গে আবার ছাপার যন্ত্রও, broadcast সম্প্রচার — past-ও broadcast, channel সম্প্রচার-ধারা কিন্তু programme তার ভেতরের অনুষ্ঠান (ব্রিটিশ বানান; computer program), bulletin সংক্ষিপ্ত খবর-ঘোষণা, anchor studio-র উপস্থাপক আবার নোঙরও, viewer দেখেন কিন্তু listener শোনেন, live সরাসরি অর্থে ‘লাইভ’ কিন্তু বাঁচা অর্থে ‘লিভ’, source তথ্যের উৎস যাচাই না করে বিশ্বাস নয়, fact প্রমাণযোগ্য কিন্তু opinion ব্যক্তিগত মত, rumour যাচাইহীন গুজব (আমেরিকায় rumor), coverage ঘটনা কতটা খবরে এল, publish প্রকাশ করা কিন্তু broadcast সম্প্রচার করা, verify সত্য পরীক্ষা করা, breaking news এইমাত্র পাওয়া জরুরি খবর; social media, influencer, advertisement ‘Marketing English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সংবাদমাধ্যমের সব শব্দ নয়)\\\\n"+LawEnglishData.t(0), // v11.34.0: Law English তথ্য chain
"সংবাদ ও মাধ্যমের ইংরেজি তিন দলে শেখো: খবর ও পত্রিকা (headline, newspaper, article, editor, journalist, reporter, column, press), টিভি, রেডিও ও সম্প্রচার (broadcast, channel, programme, bulletin, anchor, viewer, listener, live) আর তথ্য যাচাই ও মতামত (source, fact, opinion, rumour, coverage, publish, verify, breaking news)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। social media, influencer Marketing English-এ আছে — এটা খবর পড়া, দেখা আর যাচাইয়ের ইংরেজি। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: fact প্রমাণ করা যায়, opinion মত, rumour গুজব। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! সংবাদ ও মাধ্যমের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: headline শিরোনাম কিন্তু article পুরো লেখা, editor ঠিক করেন কিন্তু reporter মাঠে, channel ধারা কিন্তু programme অনুষ্ঠান, viewer দেখেন কিন্তু listener শোনেন, fact সত্য কিন্তু opinion মত আর rumour গুজব, publish প্রকাশ কিন্তু broadcast সম্প্রচার।",
"খবর ও পত্রিকা",
"টিভি, রেডিও ও সম্প্রচার",
"তথ্য যাচাই ও মতামত",
"mediaNewsEnglishQuizBest",
"mediaNewsEnglishQuery",
"mediaNewsEnglishFilter",
"headline, reporter, broadcast, fact + কুইজ",
"📰 Media / News English — সংবাদ ও মাধ্যমের ইংরেজি শেখো",
"Media and News English শেখো ও কুইজ খেলো",
"📰 Media / News English শেখো",
"📰 Media / News English শেখো ও কুইজ খেলো",
"📰 Media / News English কুইজ — ফল ",
"  📰 Media / News English",
"📰 খবরের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Media and News English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: headline, reporter, rumour",
"খোঁজা ও filter ছেড়ে সব Media / News English কার্ড দেখাও",
"দেখানো Media / News English কার্ডের তালিকা কপি করো",
"📰 Media / News English — ",
"Media / News English (",
"Media / News English: ",
"Media / News English",
"নোটে সেভ হয়েছে 📰",
"media-news-english-list",
"media-news-english",
"english,vocabulary,media,news,journalism,study"
  }[i];}
}
