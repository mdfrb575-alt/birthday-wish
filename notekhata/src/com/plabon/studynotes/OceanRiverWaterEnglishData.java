package com.plabon.studynotes;

// v11.43.0: Ocean, River & Water English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// ocean, lake, delta, coast, peninsula ও port Geography-তে, river Nature-এ, flood/drought Weather-এ, wave Physics-এ, anchor (সংবাদ উপস্থাপক) Media-তে, fisherman Jobs-এ, wetland/freshwater Environment-এ আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি।
final class OceanRiverWaterEnglishData {
  static String[][] data(){return new String[][]{
{"সমুদ্র ও তীর","sea — সাগর, সমুদ্র","Cox's Bazar lies beside the ___.","sea","Cox's Bazar lies beside the sea.","কক্সবাজার সাগরের পাশে অবস্থিত।","sea সাগর; ocean মহাসাগর (Geography-তে কার্ড আছে) sea-র চেয়ে অনেক বড়। Bay of Bengal মানে বঙ্গোপসাগর।","bay","gulf","shore"},
{"সমুদ্র ও তীর","tide — জোয়ার-ভাটা","Boats can enter the harbour at high ___.","tide","Boats can enter the harbour at high tide.","জোয়ারের সময় নৌকা পোতাশ্রয়ে ঢুকতে পারে।","high tide জোয়ার (পানি বেড়ে ওঠা), low tide ভাটা (পানি নেমে যাওয়া); চাঁদের টানে সমুদ্রের পানি ওঠানামা করে। ঢেউ wave Physics-এ আছে।","shore","beach","bay"},
{"সমুদ্র ও তীর","shore — তীর, কিনারা","We walked along the ___ of the lake in the evening.","shore","We walked along the shore of the lake in the evening.","সন্ধ্যায় আমরা হ্রদের তীর ধরে হাঁটলাম।","shore পানির ধারের জমি; coast উপকূল অঞ্চল (Geography-তে আছে), নদীর পাড় bank-ও হয় (Directions-এর bank কার্ডের টিপসে আছে)। lake হ্রদ Geography-তে আছে।","beach","tide","canal"},
{"সমুদ্র ও তীর","beach — সমুদ্রসৈকত, বালুকাবেলা","Children built sand castles on the ___.","beach","Children built sand castles on the beach.","শিশুরা সমুদ্রসৈকতে বালির দুর্গ বানাল।","beach বালি-নুড়ির সৈকত যেখানে মানুষ বেড়ায়; shore যেকোনো পানির তীর, beach সাধারণত সাগর বা বড় হ্রদের বালুকাবেলা।","shore","harbour","dock"},
{"সমুদ্র ও তীর","Bay — উপসাগর (Bay of Bengal)","The ___ of Bengal lies south of Bangladesh.","Bay","The Bay of Bengal lies south of Bangladesh.","বঙ্গোপসাগর বাংলাদেশের দক্ষিণে অবস্থিত।","bay স্থলভাগ দিয়ে আংশিক ঘেরা সাগরের অংশ; নামের অংশ হলে বড় হাতের Bay, যেমন Bay of Bengal।","Gulf","Strait","Sea"},
{"সমুদ্র ও তীর","Gulf — বড় উপসাগর, খাঁড়ি (Persian Gulf)","The Persian ___ is famous for oil trade.","Gulf","The Persian Gulf is famous for oil trade.","পারস্য উপসাগর তেল-বাণিজ্যের জন্য বিখ্যাত।","gulf সাধারণত bay-র চেয়ে বড় ও গভীর উপসাগর; নামে বড় হাতের Gulf। দুটোই উপসাগর — নামটা মুখস্থ রাখাই সহজ।","Bay","Strait","Beach"},
{"সমুদ্র ও তীর","strait — প্রণালী","A narrow ___ joins two seas.","strait","A narrow strait joins two seas.","একটি সরু প্রণালী দুটি সাগরকে যুক্ত করে।","strait দুই বড় জলভাগের মাঝের সরু পানিপথ; straight মানে সোজা — উচ্চারণ কাছাকাছি, বানান আলাদা।","bay","gulf","canal"},
{"সমুদ্র ও তীর","coral — প্রবাল","Colourful ___ grows in warm, shallow sea water.","coral","Colourful coral grows in warm, shallow sea water.","উষ্ণ অগভীর সাগরের পানিতে রঙিন প্রবাল জন্মে।","coral প্রবাল — ছোট সামুদ্রিক প্রাণীর তৈরি কাঠামো, সেন্ট মার্টিনে দেখা যায়। ⚠️ প্রবাল জীবন্ত; ছোঁয়া বা ভেঙে নেওয়া উচিত নয়।","tide","shore","beach"},
{"নদী ও মিঠা পানি","waterfall — জলপ্রপাত","Water fell from the hill as a beautiful ___.","waterfall","Water fell from the hill as a beautiful waterfall.","পাহাড় থেকে পানি সুন্দর জলপ্রপাত হয়ে পড়ছিল।","waterfall জলপ্রপাত; water + fall — পানি উঁচু থেকে নিচে পড়ে। ⚠️ পিচ্ছিল পাথরে সাবধানে হাঁটো।","stream","canal","pond"},
{"নদী ও মিঠা পানি","canal — খাল","Farmers use water from the ___ for their fields.","canal","Farmers use water from the canal for their fields.","কৃষকেরা মাঠের জন্য খালের পানি ব্যবহার করেন।","canal মানুষের খোঁড়া খাল; সেচ irrigation Agriculture-তে আছে। নদী river Nature-এ আছে — river প্রাকৃতিক, canal মানুষের তৈরি।","stream","pond","strait"},
{"নদী ও মিঠা পানি","pond — পুকুর","Ducks swim in the village ___.","pond","Ducks swim in the village pond.","গ্রামের পুকুরে হাঁস সাঁতার কাটে।","pond ছোট পুকুর; lake বড় হ্রদ (Geography-তে আছে)। মাছ চাষ fishery Agriculture-তে আছে।","beach","canal","reservoir"},
{"নদী ও মিঠা পানি","stream — ছোট নদী, ঝরনাধারা","A clear ___ flows through the forest.","stream","A clear stream flows through the forest.","বনের মধ্য দিয়ে একটি স্বচ্ছ ছোট নদী বয়ে যায়।","stream ছোট নদী বা পানির ধারা; river বড় নদী (Nature-এ আছে)। stream মানে স্রোতও হয়।","canal","pond","waterfall"},
{"নদী ও মিঠা পানি","tributary — উপনদী","The Teesta is a ___ of the Brahmaputra.","tributary","The Teesta is a tributary of the Brahmaputra.","তিস্তা ব্রহ্মপুত্রের একটি উপনদী।","tributary যে নদী বড় নদীতে গিয়ে মেশে; বড় নদী থেকে ভাগ হয়ে যাওয়া শাখানদী distributary — উল্টে ফেলো না।","stream","canal","estuary"},
{"নদী ও মিঠা পানি","estuary — মোহনা","River water meets sea water in an ___.","estuary","River water meets sea water in an estuary.","মোহনায় নদীর পানি সাগরের পানির সঙ্গে মেশে।","estuary নদীর মোহনা যেখানে জোয়ার-ভাটার প্রভাব থাকে; delta ব-দ্বীপ Geography-তে আছে।","tributary","bay","reservoir"},
{"নদী ও মিঠা পানি","embankment — বাঁধ, তীরবাঁধ","The ___ protects the village from river water.","embankment","The embankment protects the village from river water.","বাঁধটি গ্রামকে নদীর পানি থেকে রক্ষা করে।","embankment পানি আটকাতে তোলা মাটির বাঁধ; flood বন্যা Weather-এ আছে। ⚠️ বাঁধ কাটা বা দুর্বল করা বিপজ্জনক।","canal","shore","dock"},
{"নদী ও মিঠা পানি","reservoir — জলাধার","Rainwater is stored in a large ___ for the dry months.","reservoir","Rainwater is stored in a large reservoir for the dry months.","শুষ্ক মাসের জন্য বড় জলাধারে বৃষ্টির পানি জমিয়ে রাখা হয়।","reservoir জমানো পানির জলাধার; dam পানি আটকানোর বাঁধ-কাঠামো, reservoir তার পেছনে জমা পানি। উচ্চারণ রেজারভোয়ার-এর কাছাকাছি।","pond","canal","estuary"},
{"নৌযান ও বন্দর","boat — নৌকা","The fisherman crossed the river in a small ___.","boat","The fisherman crossed the river in a small boat.","জেলেটি ছোট নৌকায় নদী পার হলেন।","boat ছোট নৌযান; ship বড় জাহাজ। fisherman জেলে Jobs-এ আছে। ⚠️ নৌকায় উঠলে life jacket পরা নিরাপদ, অতিরিক্ত যাত্রী তোলা বিপজ্জনক।","ship","ferry","dock"},
{"নৌযান ও বন্দর","ferry — ফেরি","The ___ carries people and vehicles across the river.","ferry","The ferry carries people and vehicles across the river.","ফেরিটি মানুষ ও যানবাহন নদীর ওপারে নিয়ে যায়।","ferry পারাপারের নৌযান, আবার পার করা ক্রিয়াও; যাত্রী passenger ও ভাড়া fare Travel-এ আছে।","boat","ship","harbour"},
{"নৌযান ও বন্দর","ship — জাহাজ","A large ___ arrived at Chattogram port.","ship","A large ship arrived at Chattogram port.","একটি বড় জাহাজ চট্টগ্রাম বন্দরে পৌঁছল।","ship বড় জাহাজ; boat ছোট নৌকা। port বন্দর Geography-তে আছে।","boat","ferry","cargo"},
{"নৌযান ও বন্দর","sailor — নাবিক","A ___ works on a ship at sea.","sailor","A sailor works on a ship at sea.","একজন নাবিক সাগরে জাহাজে কাজ করেন।","sailor নাবিক; sail পাল/নৌযাত্রা করা, captain জাহাজের অধিনায়কও হয় (Sports-এর captain কার্ডে দলনেতা অর্থে আছে)।","lighthouse","harbour","cargo"},
{"নৌযান ও বন্দর","harbour — পোতাশ্রয়","Boats stayed safely in the ___ during the storm.","harbour","Boats stayed safely in the harbour during the storm.","ঝড়ের সময় নৌকাগুলো পোতাশ্রয়ে নিরাপদে ছিল।","harbour জাহাজ-নৌকার নিরাপদ আশ্রয়; ব্রিটিশ বানান harbour, আমেরিকান harbor। port বড় বন্দর Geography-তে আছে।","dock","beach","bay"},
{"নৌযান ও বন্দর","lighthouse — বাতিঘর","The ___ guides ships with its bright light at night.","lighthouse","The lighthouse guides ships with its bright light at night.","বাতিঘরটি রাতে উজ্জ্বল আলো দিয়ে জাহাজকে পথ দেখায়।","lighthouse বাতিঘর; light + house — উপকূলে দাঁড়িয়ে জাহাজকে বিপদ ও পথের সংকেত দেয়।","harbour","dock","ship"},
{"নৌযান ও বন্দর","dock — জাহাজঘাট, ডক","Workers loaded goods at the ___.","dock","Workers loaded goods at the dock.","শ্রমিকেরা জাহাজঘাটে মাল তুললেন।","dock যেখানে জাহাজ ভিড়ে মাল ওঠানামা করে; ক্রিয়া হিসেবে dock মানে জাহাজ ভেড়ানো।","harbour","beach","canal"},
{"নৌযান ও বন্দর","cargo — জাহাজের মাল, পণ্য","The ship carried rice as its ___.","cargo","The ship carried rice as its cargo.","জাহাজটি মাল হিসেবে চাল বহন করল।","cargo জাহাজ-বিমানে বহন করা মাল; luggage যাত্রীর ব্যাগ (Travel-এ আছে) — cargo বাণিজ্যিক মাল।","ship","ferry","dock"}
}; }
  // v11.43.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🌊 ‘Ocean, River & Water English’-এ (শব্দভাণ্ডার/টুলস থেকে) সাগর, নদী ও পানির ইংরেজি শব্দ — সমুদ্র ও তীর (sea, tide, shore, beach, Bay, Gulf, strait, coral), নদী ও মিঠা পানি (waterfall, canal, pond, stream, tributary, estuary, embankment, reservoir) ও নৌযান ও বন্দর (boat, ferry, ship, sailor, harbour, lighthouse, dock, cargo) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; sea সাগর কিন্তু ocean মহাসাগর তার চেয়ে বড়, high tide জোয়ার কিন্তু low tide ভাটা, shore পানির ধারের জমি কিন্তু coast উপকূল অঞ্চল আর beach বালুকাবেলা, Bay of Bengal বঙ্গোপসাগর আর Persian Gulf পারস্য উপসাগর — নামে বড় হাতের, strait প্রণালী কিন্তু straight সোজা, coral জীবন্ত প্রবাল ছোঁয়া বা ভাঙা উচিত নয়, waterfall জলপ্রপাত, canal মানুষের খোঁড়া খাল কিন্তু river প্রাকৃতিক নদী, pond ছোট পুকুর কিন্তু lake বড় হ্রদ, stream ছোট নদী, tributary উপনদী কিন্তু distributary শাখানদী, estuary মোহনা কিন্তু delta ব-দ্বীপ, embankment তীরবাঁধ, reservoir জমানো পানি কিন্তু dam বাঁধ-কাঠামো, boat ছোট নৌকা কিন্তু ship বড় জাহাজ, ferry পারাপারের নৌযান, sailor নাবিক, harbour পোতাশ্রয় ব্রিটিশ বানানে কিন্তু আমেরিকানে harbor আর port বড় বন্দর, lighthouse বাতিঘর, dock জাহাজঘাট, cargo বাণিজ্যিক মাল কিন্তু luggage যাত্রীর ব্যাগ; ⚠️ পানি-নিরাপত্তা: নৌকা-ফেরিতে life jacket পরো, অতিরিক্ত যাত্রী ওঠা নৌকায় উঠো না, অজানা গভীর পানিতে নামো না, জলপ্রপাতের পিচ্ছিল পাথরে সাবধান, বাঁধ কাটা বিপজ্জনক, ঝড়ের সতর্কতায় সাগরে যেও না — এটা শব্দ শেখার কার্ড, সাঁতার বা নৌচালনা শেখার গাইড নয়; ocean/lake/delta/coast/peninsula/port Geography-তে, river Nature-এ, flood/drought Weather-এ, wave Physics-এ, anchor Media-তে, fisherman Jobs-এ, passenger/fare/luggage Travel-এ, wetland/freshwater Environment-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সব পানির শব্দ নয়)\\n"+GardenPlantsParkEnglishData.t(0), // v11.44.0: Garden, Plants & Park English তথ্য chain
"সাগর-নদীর ইংরেজি তিন দলে শেখো: সমুদ্র ও তীর (sea, tide, shore, beach, Bay, Gulf, strait, coral), নদী ও মিঠা পানি (waterfall, canal, pond, stream, tributary, estuary, embankment, reservoir) আর নৌযান ও বন্দর (boat, ferry, ship, sailor, harbour, lighthouse, dock, cargo)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: sea সাগর, ocean মহাসাগর; high tide জোয়ার, low tide ভাটা; boat নৌকা, ship জাহাজ। ⚠️ নৌকায় life jacket পরো, অতিরিক্ত যাত্রীর নৌকায় উঠো না, অজানা গভীর পানিতে নামো না। ocean, river, lake, port অন্য জায়গায় আছে। এটা সবচেয়ে দরকারি ২৪টাই, সব পানির শব্দ নয়।",
"🌊 সবগুলো ঠিক! সাগর-নদীর কথা ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: sea সাগর, ocean মহাসাগর; high tide জোয়ার, low tide ভাটা; shore তীর, beach সৈকত; canal খাল, river নদী; boat নৌকা, ship জাহাজ; harbour পোতাশ্রয়, port বন্দর।",
"সমুদ্র ও তীর",
"নদী ও মিঠা পানি",
"নৌযান ও বন্দর",
"oceanRiverWaterEnglishQuizBest",
"oceanRiverWaterEnglishQuery",
"oceanRiverWaterEnglishFilter",
"sea, tide, boat, ferry + কুইজ",
"🌊 Ocean, River & Water English — সাগর-নদীর ইংরেজি শেখো",
"Ocean River and Water English শেখো ও কুইজ খেলো",
"🌊 Ocean, River & Water English শেখো",
"🌊 Ocean, River & Water English শেখো ও কুইজ খেলো",
"🌊 Ocean, River & Water English কুইজ — ফল ",
"  🌊 Ocean, River & Water English",
"🌊 সাগর-নদীর শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Ocean River and Water English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: sea, tide, boat",
"খোঁজা ও filter ছেড়ে সব Ocean, River & Water English কার্ড দেখাও",
"দেখানো Ocean, River & Water English কার্ডের তালিকা কপি করো",
"🌊 Ocean, River & Water English — ",
"Ocean, River & Water English (",
"Ocean, River & Water English: ",
"Ocean, River & Water English",
"নোটে সেভ হয়েছে 🌊",
"ocean-river-water-english-list",
"ocean-river-water-english",
"english,vocabulary,ocean,river,water,sea,study"
  }[i];}
}
