package com.plabon.studynotes;

// v11.18.0: History English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class HistoryEnglishData {
  static String[][] data(){return new String[][]{
{"যুগ ও সময়","ancient — প্রাচীন","The ____ city of Mahasthangarh is one of the oldest archaeological sites in Bangladesh.","ancient","The ancient city of Mahasthangarh is one of the oldest archaeological sites in Bangladesh.","মহাস্থানগড়ের প্রাচীন নগরী বাংলাদেশের সবচেয়ে পুরনো প্রত্নতাত্ত্বিক স্থানগুলোর একটি।","ancient মানে বহু পুরনো/প্রাচীন; শুধু old থেকে বয়স অনেক বেশি বোঝায়। বিপরীত modern।","medieval","modern","recent"},
{"যুগ ও সময়","medieval — মধ্যযুগীয়","Many ____ mosques in Bangladesh were built with terracotta designs.","medieval","Many medieval mosques in Bangladesh were built with terracotta designs.","বাংলাদেশের অনেক মধ্যযুগীয় মসজিদে পোড়ামাটির নকশা আছে।","medieval মধ্যযুগের (মোটামুটি ৫ম–১৫শ শতক, অঞ্চলভেদে সীমা বদলায়); ancient তার আগের, modern পরের।","ancient","prehistoric","colonial"},
{"যুগ ও সময়","prehistoric — প্রাগৈতিহাসিক","____ people painted pictures on the walls of caves.","Prehistoric","Prehistoric people painted pictures on the walls of caves.","প্রাগৈতিহাসিক মানুষ গুহার দেয়ালে ছবি আঁকত।","pre- মানে আগে, historic লিখিত ইতিহাসের — লিখিত বিবরণ শুরুর আগের যুগ prehistoric।","medieval","ancient","modern"},
{"যুগ ও সময়","century — শতাব্দী / শতক","Bangladesh became independent in the twentieth ____.","century","Bangladesh became independent in the twentieth century.","বাংলাদেশ বিংশ শতাব্দীতে স্বাধীন হয়।","century = ১০০ বছর। ১৯৭১ বিংশ শতাব্দীতে পড়ে — শতাব্দীর সংখ্যা বছরের প্রথম দুই অঙ্কের চেয়ে এক বেশি।","decade","era","age"},
{"যুগ ও সময়","decade — দশক","The 1970s were an important ____ in the history of Bangladesh.","decade","The 1970s were an important decade in the history of Bangladesh.","১৯৭০-এর দশক বাংলাদেশের ইতিহাসে একটি গুরুত্বপূর্ণ দশক ছিল।","decade = ১০ বছর; century = ১০০ বছর। deca মানে দশ — December একসময় দশম মাস ছিল।","century","era","timeline"},
{"যুগ ও সময়","era — যুগ","The Mughal ____ left many buildings in Dhaka.","era","The Mughal era left many buildings in Dhaka.","মুঘল যুগ ঢাকায় অনেক ভবন রেখে গেছে।","era নির্দিষ্ট বৈশিষ্ট্যের দীর্ঘ সময়কাল — Mughal era, colonial era। age-ও যুগ বোঝায়, যেমন Stone Age।","decade","century","treaty"},
{"যুগ ও সময়","timeline — সময়রেখা","Make a ____ to show the main events from 1947 to 1971 in order.","timeline","Make a timeline to show the main events from 1947 to 1971 in order.","১৯৪৭ থেকে ১৯৭১ পর্যন্ত প্রধান ঘটনাগুলো ক্রম অনুযায়ী দেখাতে একটি সময়রেখা তৈরি করো।","timeline-এ ঘটনা তারিখ অনুযায়ী সাজানো থাকে — ইতিহাস পড়ার সহজ উপায়। in chronological order মানেও কালানুক্রমে।","atlas","source","monument"},
{"যুগ ও সময়","BC and AD — খ্রিস্টপূর্ব ও খ্রিস্টাব্দ","Alexander the Great came to India in 326 ____.","BC","Alexander the Great came to India in 326 BC.","আলেকজান্ডার দ্য গ্রেট খ্রিস্টপূর্ব ৩২৬ সালে ভারতে এসেছিলেন।","BC (Before Christ) খ্রিস্টের জন্মের আগের বছর, সংখ্যা পেছনের দিকে বাড়ে; AD তার পরের। আজকাল BCE/CE-ও ব্যবহৃত হয়।","AD","century","era"},
{"শাসন ও যুদ্ধ","empire — সাম্রাজ্য","The Mughal ____ once covered most of the Indian subcontinent.","Empire","The Mughal Empire once covered most of the Indian subcontinent.","মুঘল সাম্রাজ্য একসময় ভারতীয় উপমহাদেশের বেশিরভাগ অংশ জুড়ে ছিল।","empire অনেক দেশ/অঞ্চল নিয়ে গড়া বড় শাসনব্যবস্থা; শাসক emperor (সম্রাট)। নামের সঙ্গে Empire বড় হাতের হয়।","kingdom","colony","republic"},
{"শাসন ও যুদ্ধ","kingdom — রাজ্য","The ____ of Bengal was ruled by independent sultans for a long time.","kingdom","The kingdom of Bengal was ruled by independent sultans for a long time.","বাংলার রাজ্য দীর্ঘদিন স্বাধীন সুলতানদের দ্বারা শাসিত হয়েছিল।","kingdom রাজা/রানির রাজ্য; empire সাধারণত তার চেয়ে বড় ও অনেক রাজ্য নিয়ে গড়া।","empire","treaty","colony"},
{"শাসন ও যুদ্ধ","colony — উপনিবেশ","Bangladesh was once part of British India, a ____ of Britain.","colony","Bangladesh was once part of British India, a colony of Britain.","বাংলাদেশ একসময় ব্রিটেনের উপনিবেশ ব্রিটিশ ভারতের অংশ ছিল।","colony অন্য দেশের শাসনাধীন অঞ্চল; শাসনব্যবস্থাকে বলে colonial rule।","kingdom","empire","republic"},
{"শাসন ও যুদ্ধ","independence — স্বাধীনতা","Bangladesh declared its ____ on 26 March 1971.","independence","Bangladesh declared its independence on 26 March 1971.","বাংলাদেশ ১৯৭১ সালের ২৬ মার্চ স্বাধীনতা ঘোষণা করে।","independence স্বাধীনতা, independent স্বাধীন (বিশেষণ)। declare independence নির্দিষ্ট জোড়া।","victory","treaty","revolution"},
{"শাসন ও যুদ্ধ","Liberation War — মুক্তিযুদ্ধ","The ____ of 1971 lasted about nine months.","Liberation War","The Liberation War of 1971 lasted about nine months.","১৯৭১ সালের মুক্তিযুদ্ধ প্রায় নয় মাস স্থায়ী হয়েছিল।","liberation মানে মুক্তি; মুক্তিযোদ্ধা freedom fighter। নাম হিসেবে Liberation War বড় হাতের অক্ষরে লেখা হয়।","revolution","treaty","election"},
{"শাসন ও যুদ্ধ","revolution — বিপ্লব","The French ____ of 1789 changed France forever.","Revolution","The French Revolution of 1789 changed France forever.","১৭৮৯ সালের ফরাসি বিপ্লব ফ্রান্সকে চিরতরে বদলে দেয়।","revolution হঠাৎ বড় রাজনৈতিক/সামাজিক পরিবর্তন; revolve মানে ঘোরা — পৃথিবীর আবর্তনও revolution হতে পারে প্রসঙ্গভেদে।","independence","treaty","colony"},
{"শাসন ও যুদ্ধ","treaty — চুক্তি (সন্ধি)","The two countries signed a peace ____ to end the war.","treaty","The two countries signed a peace treaty to end the war.","যুদ্ধ শেষ করতে দুই দেশ একটি শান্তিচুক্তি স্বাক্ষর করে।","treaty দেশগুলোর মধ্যে আনুষ্ঠানিক চুক্তি; sign a treaty নির্দিষ্ট জোড়া। সাধারণ চুক্তি agreement।","constitution","election","monument"},
{"শাসন ও যুদ্ধ","constitution — সংবিধান","The ____ of Bangladesh was adopted in 1972.","Constitution","The Constitution of Bangladesh was adopted in 1972.","বাংলাদেশের সংবিধান ১৯৭২ সালে গৃহীত হয়।","constitution দেশের সর্বোচ্চ আইন; নির্দিষ্ট দেশের সংবিধান বোঝাতে বড় হাতের Constitution। adopt মানে গ্রহণ করা।","treaty","heritage","source"},
{"ঘটনা ও প্রমাণ","historian — ইতিহাসবিদ","A ____ studies old documents to learn about the past.","historian","A historian studies old documents to learn about the past.","একজন ইতিহাসবিদ অতীত সম্পর্কে জানতে পুরনো দলিলপত্র অধ্যয়ন করেন।","history ইতিহাস, historian ইতিহাসবিদ, historical ঐতিহাসিক (বিশেষণ) — তিন রূপ আলাদা করে মনে রাখো।","archaeologist","emperor","sultan"},
{"ঘটনা ও প্রমাণ","archaeology — প্রত্নতত্ত্ব","____ helps us learn about ancient people from the things they left behind.","Archaeology","Archaeology helps us learn about ancient people from the things they left behind.","প্রত্নতত্ত্ব প্রাচীন মানুষের রেখে যাওয়া জিনিস থেকে তাদের সম্পর্কে জানতে সাহায্য করে।","archaeology মাটি খুঁড়ে পাওয়া নিদর্শন নিয়ে পড়াশোনা; যিনি করেন archaeologist। বানানে ae খেয়াল করো।","history","geography","heritage"},
{"ঘটনা ও প্রমাণ","artefact — প্রত্নবস্তু / নিদর্শন","This stone ____ in the museum is more than a thousand years old.","artefact","This stone artefact in the museum is more than a thousand years old.","জাদুঘরের এই পাথরের প্রত্নবস্তুটি হাজার বছরেরও বেশি পুরনো।","artefact মানুষের তৈরি পুরনো বস্তু; আমেরিকান বানান artifact — বোর্ড পরীক্ষায় artefact নিরাপদ।","monument","source","timeline"},
{"ঘটনা ও প্রমাণ","monument / memorial — স্মৃতিস্তম্ভ / স্মৃতিসৌধ","The National Martyrs' ____ at Savar honours the heroes of 1971.","Memorial","The National Martyrs' Memorial at Savar honours the heroes of 1971.","সাভারের জাতীয় স্মৃতিসৌধ ১৯৭১ সালের বীরদের সম্মান জানায়।","monument স্মরণে তৈরি স্থাপনা; memorial-ও স্মৃতিসৌধ — জাতীয় স্মৃতিসৌধের ইংরেজি নাম National Martyrs' Memorial।","museum","artefact","heritage"},
{"ঘটনা ও প্রমাণ","heritage — ঐতিহ্য","The Sixty Dome Mosque is part of our national ____.","heritage","The Sixty Dome Mosque is part of our national heritage.","ষাট গম্বুজ মসজিদ আমাদের জাতীয় ঐতিহ্যের অংশ।","heritage পূর্বপুরুষদের কাছ থেকে পাওয়া ঐতিহ্য; বিশ্ব ঐতিহ্য World Heritage। inherit মানে উত্তরাধিকার পাওয়া।","constitution","colony","era"},
{"ঘটনা ও প্রমাণ","museum — জাদুঘর","We saw old coins and weapons at the national ____.","museum","We saw old coins and weapons at the national museum.","আমরা জাতীয় জাদুঘরে পুরনো মুদ্রা ও অস্ত্র দেখেছিলাম।","museum-এ ঐতিহাসিক বস্তু সংরক্ষণ ও প্রদর্শন করা হয়; বহুবচন museums।","monument","archive","library"},
{"ঘটনা ও প্রমাণ","primary source — প্রাথমিক উৎস","A letter written by a freedom fighter in 1971 is a ____ for historians.","primary source","A letter written by a freedom fighter in 1971 is a primary source for historians.","১৯৭১ সালে একজন মুক্তিযোদ্ধার লেখা চিঠি ইতিহাসবিদদের জন্য একটি প্রাথমিক উৎস।","primary source ঘটনার সময়ের সরাসরি প্রমাণ (চিঠি, ছবি, দলিল); পরে লেখা বই secondary source।","timeline","heritage","artefact"},
{"ঘটনা ও প্রমাণ","civilisation — সভ্যতা","The Indus Valley ____ is one of the oldest in the world.","civilisation","The Indus Valley civilisation is one of the oldest in the world.","সিন্ধু উপত্যকার সভ্যতা বিশ্বের প্রাচীনতম সভ্যতাগুলোর একটি।","civilisation মানুষের উন্নত সমাজব্যবস্থা; আমেরিকান বানান civilization — British বানানে s।","empire","kingdom","colony"}
}; }
  // v11.18.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🏛️ ‘History English’-এ (শব্দভাণ্ডার/টুলস থেকে) ইতিহাসের ইংরেজি শব্দ — যুগ ও সময় (ancient, medieval, prehistoric, century, decade, era, timeline, BC and AD), শাসন ও যুদ্ধ (empire, kingdom, colony, independence, Liberation War, revolution, treaty, constitution) ও ঘটনা ও প্রমাণ (historian, archaeology, artefact, monument/memorial, heritage, museum, primary source, civilisation) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক ইতিহাসের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; century ১০০ বছর কিন্তু decade ১০, ১৯৭১ বিংশ শতাব্দী, BC-র সংখ্যা পেছনের দিকে বাড়ে, empire অনেক রাজ্য নিয়ে কিন্তু kingdom এক রাজার, independence স্বাধীনতা কিন্তু independent স্বাধীন, history ইতিহাস কিন্তু historian ইতিহাসবিদ ও historical ঐতিহাসিক, artefact British বানান কিন্তু artifact আমেরিকান, জাতীয় স্মৃতিসৌধ National Martyrs' Memorial; এটা সবচেয়ে দরকারি ২৪টাই, ইতিহাসের সব শব্দ নয় — ইতিহাসের তথ্য আলাদা পর্দায় আছে)\n"+MathsEnglishData.t(0), // v11.19.0: Maths English তথ্য chain
"ইতিহাসের ইংরেজি তিন দলে শেখো: যুগ ও সময় (ancient, medieval, prehistoric, century, decade, era, timeline, BC and AD), শাসন ও যুদ্ধ (empire, kingdom, colony, independence, Liberation War, revolution, treaty, constitution) আর ঘটনা ও প্রমাণ (historian, archaeology, artefact, monument/memorial, heritage, museum, primary source, civilisation)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: century ১০০ বছর কিন্তু decade ১০, empire অনেক রাজ্য নিয়ে কিন্তু kingdom এক রাজার, history ইতিহাস কিন্তু historian ইতিহাসবিদ। এটা সবচেয়ে দরকারি ২৪টাই — ইতিহাসের তথ্য আলাদা পর্দায় আছে।",
"🎉 সবগুলো ঠিক! ইতিহাসের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: ancient প্রাচীন, medieval মধ্যযুগীয়, century ১০০ বছর কিন্তু decade ১০, empire সাম্রাজ্য কিন্তু kingdom রাজ্য, colony উপনিবেশ, treaty চুক্তি, artefact প্রত্নবস্তু, heritage ঐতিহ্য।",
"যুগ ও সময়",
"শাসন ও যুদ্ধ",
"ঘটনা ও প্রমাণ",
"historyEnglishQuizBest",
"historyEnglishQuery",
"historyEnglishFilter",
"ancient, empire, treaty + কুইজ",
"🏛️ History English — ইতিহাসের ইংরেজি শেখো",
"History English শেখো ও কুইজ খেলো",
"🏛️ History English শেখো",
"🏛️ History English শেখো ও কুইজ খেলো",
"🏛️ History English কুইজ — ফল ",
"  🏛️ History English",
"🏛️ ইতিহাসের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"History English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: ancient, empire, treaty",
"খোঁজা ও filter ছেড়ে সব History English কার্ড দেখাও",
"দেখানো History English কার্ডের তালিকা কপি করো",
"🏛️ History English — ",
"History English (",
"History English: ",
"History English",
"নোটে সেভ হয়েছে 🏛️",
"history-english-list",
"history-english",
"english,vocabulary,history,study"
  }[i];}
}
