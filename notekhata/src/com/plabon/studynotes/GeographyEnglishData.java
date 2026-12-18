package com.plabon.studynotes;

// v11.17.0: Geography English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class GeographyEnglishData {
  static String[][] data(){return new String[][]{
{"ভূমি ও পানি","continent — মহাদেশ","Asia is the largest ____ in the world.","continent","Asia is the largest continent in the world.","এশিয়া বিশ্বের সবচেয়ে বড় মহাদেশ।","continent বড় ভূখণ্ড; country তার ভেতরের দেশ। Asia, Africa, Europe মহাদেশের নাম — বড় হাতের অক্ষরে লেখা হয়।","ocean","capital","border"},
{"ভূমি ও পানি","ocean — মহাসাগর","The Pacific ____ is the largest and deepest in the world.","ocean","The Pacific Ocean is the largest and deepest in the world.","প্রশান্ত মহাসাগর বিশ্বের সবচেয়ে বড় ও গভীর।","ocean সবচেয়ে বড় জলভাগ; sea তার চেয়ে ছোট — Bay of Bengal একটা sea/উপসাগর। নামের সঙ্গে Ocean বড় হাতের হয়।","continent","lake","valley"},
{"ভূমি ও পানি","delta — বদ্বীপ","Bangladesh lies mostly on the ____ formed by the Ganges, Brahmaputra and Meghna.","delta","Bangladesh lies mostly on the delta formed by the Ganges, Brahmaputra and Meghna.","বাংলাদেশের বেশিরভাগ অংশ গঙ্গা, ব্রহ্মপুত্র ও মেঘনার তৈরি বদ্বীপে অবস্থিত।","নদী মোহনায় পলি জমিয়ে যে ত্রিভুজাকার ভূমি গড়ে তা delta; পলিকে বলে silt/alluvium।","peninsula","coast","plain"},
{"ভূমি ও পানি","plain — সমভূমি","Most of Bangladesh is a flat ____ crossed by many rivers.","plain","Most of Bangladesh is a flat plain crossed by many rivers.","বাংলাদেশের বেশিরভাগ অংশ অনেক নদী-বিধৌত সমতল সমভূমি।","plain বিশেষ্য হলে সমভূমি; বিশেষণ হলে মানে সাধারণ/সাদামাটা — a plain shirt। plane মানে বিমান বা তল, বানান আলাদা।","valley","ocean","hemisphere"},
{"ভূমি ও পানি","valley — উপত্যকা","The river flows through a green ____ between two hills.","valley","The river flows through a green valley between two hills.","নদীটা দুই পাহাড়ের মাঝখানের সবুজ উপত্যকা দিয়ে বয়ে যায়।","valley পাহাড়-পর্বতের মাঝের নিচু ভূমি; নদী সাধারণত উপত্যকা দিয়েই বয়।","delta","coast","continent"},
{"ভূমি ও পানি","peninsula — উপদ্বীপ","India is often called a ____ because water surrounds it on three sides.","peninsula","India is often called a peninsula because water surrounds it on three sides.","তিন দিকে পানি থাকায় ভারতকে প্রায়ই উপদ্বীপ বলা হয়।","peninsula তিন দিকে পানি, এক দিকে স্থল; island চারদিকেই পানি দিয়ে ঘেরা — দুটো গুলিয়ো না।","island","lake","plain"},
{"ভূমি ও পানি","coast — উপকূল","Cox's Bazar is a famous town on the ____ of the Bay of Bengal.","coast","Cox's Bazar is a famous town on the coast of the Bay of Bengal.","কক্সবাজার বঙ্গোপসাগরের উপকূলের একটি বিখ্যাত শহর।","coast স্থল ও সমুদ্রের মিলনরেখার এলাকা; beach বালুকাময় তীর যেখানে মানুষ বেড়ায়। উপকূলীয় = coastal।","border","valley","equator"},
{"ভূমি ও পানি","lake — হ্রদ","Kaptai ____ was created by building a dam on the Karnaphuli river.","lake","Kaptai Lake was created by building a dam on the Karnaphuli river.","কর্ণফুলী নদীতে বাঁধ দিয়ে কাপ্তাই হ্রদ তৈরি করা হয়েছে।","lake চারদিকে স্থলঘেরা জলভাগ; নামের সঙ্গে Lake বড় হাতের হয়। পুকুর pond, তার চেয়ে বড় lake।","ocean","delta","peninsula"},
{"মানচিত্র ও অবস্থান","map — মানচিত্র","Use a ____ to find the way from Netrokona to Mymensingh.","map","Use a map to find the way from Netrokona to Mymensingh.","নেত্রকোনা থেকে ময়মনসিংহ যাওয়ার পথ খুঁজতে মানচিত্র ব্যবহার করো।","map-এর ক্রিয়া রূপও হয় — map out মানে পরিকল্পনা সাজানো। মানচিত্রের স্কেলকে বলে map scale।","atlas","compass","border"},
{"মানচিত্র ও অবস্থান","atlas — মানচিত্রের বই","An ____ contains maps of all the countries of the world.","atlas","An atlas contains maps of all the countries of the world.","একটা অ্যাটলাসে বিশ্বের সব দেশের মানচিত্র থাকে।","atlas অনেক মানচিত্রের বই; একটা মানচিত্র map। বহুবচন atlases।","map","equator","capital"},
{"মানচিত্র ও অবস্থান","compass — দিকনির্ণয় যন্ত্র (কম্পাস)","A ____ needle always points to the north.","compass","A compass needle always points to the north.","কম্পাসের কাঁটা সবসময় উত্তরের দিকে নির্দেশ করে।","compass দিয়ে দিক জানা যায়; বৃত্ত আঁকার যন্ত্রকেও compass বলে — প্রসঙ্গ দেখে বুঝতে হয়।","atlas","latitude","port"},
{"মানচিত্র ও অবস্থান","latitude — অক্ষাংশ","____ measures how far north or south a place is from the equator.","Latitude","Latitude measures how far north or south a place is from the equator.","অক্ষাংশ দিয়ে বোঝা যায় কোনো জায়গা নিরক্ষরেখা থেকে কতটা উত্তরে বা দক্ষিণে।","latitude উত্তর-দক্ষিণের অবস্থান (০°–৯০°); longitude পূর্ব-পশ্চিমের। মনে রাখো: latitude-এর রেখা আড়াআড়ি (horizontal)।","longitude","hemisphere","coast"},
{"মানচিত্র ও অবস্থান","longitude — দ্রাঘিমাংশ","Bangladesh Standard Time is based on 90 degrees east ____.","longitude","Bangladesh Standard Time is based on 90 degrees east longitude.","বাংলাদেশের প্রমাণ সময় ৯০ ডিগ্রি পূর্ব দ্রাঘিমাংশ অনুযায়ী ধরা হয়।","longitude মূল মধ্যরেখা (Greenwich, ০°) থেকে পূর্ব-পশ্চিমে ১৮০° পর্যন্ত; দ্রাঘিমা বদলালে স্থানীয় সময়ও বদলায়।","latitude","equator","atlas"},
{"মানচিত্র ও অবস্থান","equator — নিরক্ষরেখা / বিষুবরেখা","The ____ divides the Earth into the Northern and Southern Hemispheres.","equator","The equator divides the Earth into the Northern and Southern Hemispheres.","নিরক্ষরেখা পৃথিবীকে উত্তর ও দক্ষিণ গোলার্ধে ভাগ করে।","equator ০° অক্ষাংশের কাল্পনিক রেখা; এর কাছাকাছি জায়গা সারাবছর গরম থাকে।","border","compass","delta"},
{"মানচিত্র ও অবস্থান","hemisphere — গোলার্ধ","Bangladesh is in the Northern ____.","Hemisphere","Bangladesh is in the Northern Hemisphere.","বাংলাদেশ উত্তর গোলার্ধে অবস্থিত।","hemi মানে অর্ধেক, sphere মানে গোলক — hemisphere পৃথিবীর অর্ধেক। Northern/Southern/Eastern/Western Hemisphere বড় হাতের হয়।","continent","equator","latitude"},
{"মানচিত্র ও অবস্থান","border — সীমান্ত","Bangladesh shares a long ____ with India.","border","Bangladesh shares a long border with India.","বাংলাদেশের সঙ্গে ভারতের দীর্ঘ সীমান্ত রয়েছে।","border দুই দেশের সীমানা; share a border মানে সীমান্ত ভাগ করা। সীমান্তবর্তী এলাকা border area।","coast","capital","map"},
{"মানুষ ও পরিবেশ","capital — রাজধানী","Dhaka is the ____ of Bangladesh.","capital","Dhaka is the capital of Bangladesh.","ঢাকা বাংলাদেশের রাজধানী।","capital রাজধানী; বড় হাতের অক্ষরও capital letter, আর মূলধনও capital — প্রসঙ্গই অর্থ ঠিক করে।","port","border","atlas"},
{"মানুষ ও পরিবেশ","population — জনসংখ্যা","The ____ of Bangladesh is more than 170 million.","population","The population of Bangladesh is more than 170 million.","বাংলাদেশের জনসংখ্যা ১৭ কোটির বেশি।","population কোনো এলাকার মোট মানুষ; people সাধারণ কথায় মানুষ। জনগণনাকে বলে census।","density","environment","resource"},
{"মানুষ ও পরিবেশ","population density — জনসংখ্যার ঘনত্ব","____ means the number of people living in one square kilometre.","Population density","Population density means the number of people living in one square kilometre.","জনসংখ্যার ঘনত্ব মানে প্রতি বর্গকিলোমিটারে কতজন মানুষ বাস করে।","density = population ÷ area। ঘনবসতিপূর্ণ = densely populated; কম বসতি = sparsely populated।","population","urban area","natural resource"},
{"মানুষ ও পরিবেশ","urban — শহুরে / নগরের","Life in ____ areas is busy, with traffic and tall buildings.","urban","Life in urban areas is busy, with traffic and tall buildings.","শহুরে এলাকায় জীবন ব্যস্ত — যানজট আর উঁচু ভবন।","urban শহরের, rural গ্রামের — বিপরীত জোড়া। নগরায়ণকে বলে urbanisation (আমেরিকানে urbanization)।","rural","coastal","northern"},
{"মানুষ ও পরিবেশ","rural — গ্রামীণ","Most people in ____ Bangladesh depend on farming.","rural","Most people in rural Bangladesh depend on farming.","গ্রামীণ বাংলাদেশের বেশিরভাগ মানুষ কৃষির ওপর নির্ভরশীল।","rural গ্রামের; বিপরীত urban। depend on মানে নির্ভর করা — on বসবেই, depend of নয়।","urban","capital","dense"},
{"মানুষ ও পরিবেশ","port — বন্দর","Chattogram is the main sea ____ of Bangladesh.","port","Chattogram is the main sea port of Bangladesh.","চট্টগ্রাম বাংলাদেশের প্রধান সমুদ্রবন্দর।","port জাহাজ ভেড়ার বন্দর; harbour জাহাজের নিরাপদ আশ্রয়ের জলভাগ। বিমানবন্দর airport।","capital","coast","border"},
{"মানুষ ও পরিবেশ","natural resource — প্রাকৃতিক সম্পদ","Natural gas is an important ____ of Bangladesh.","natural resource","Natural gas is an important natural resource of Bangladesh.","প্রাকৃতিক গ্যাস বাংলাদেশের একটি গুরুত্বপূর্ণ প্রাকৃতিক সম্পদ।","resource সম্পদ; নবায়নযোগ্য renewable (সৌর, বায়ু), অনবায়নযোগ্য non-renewable (কয়লা, গ্যাস)।","environment","population","industry"},
{"মানুষ ও পরিবেশ","environment — পরিবেশ","We must protect the ____ by planting more trees.","environment","We must protect the environment by planting more trees.","আরও গাছ লাগিয়ে আমাদের পরিবেশ রক্ষা করতে হবে।","environment আমাদের চারপাশের প্রকৃতি ও অবস্থা; পরিবেশদূষণ environmental pollution। protect the environment নির্দিষ্ট জোড়া।","resource","density","hemisphere"}
}; }
  // v11.17.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🗺️ ‘Geography English’-এ (শব্দভাণ্ডার/টুলস থেকে) ভূগোলের ইংরেজি শব্দ — ভূমি ও পানি (continent, ocean, delta, plain, valley, peninsula, coast, lake), মানচিত্র ও অবস্থান (map, atlas, compass, latitude, longitude, equator, hemisphere, border) ও মানুষ ও পরিবেশ (capital, population, population density, urban, rural, port, natural resource, environment) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক ভূগোলের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; ocean মহাসাগর কিন্তু sea ছোট, peninsula তিন দিকে পানি কিন্তু island চারদিকে, plain সমভূমি কিন্তু plane বিমান, latitude উত্তর-দক্ষিণ কিন্তু longitude পূর্ব-পশ্চিম, urban শহুরে কিন্তু rural গ্রামীণ, capital রাজধানীও আবার বড় হাতের অক্ষরও; এটা সবচেয়ে দরকারি ২৪টাই, ভূগোলের সব শব্দ নয় — ভূগোলের তথ্য আলাদা ‘ভূগোল ও পরিবেশ’ পর্দায় আছে)\n"+HistoryEnglishData.t(0), // v11.18.0: History English তথ্য chain
"ভূগোলের ইংরেজি তিন দলে শেখো: ভূমি ও পানি (continent, ocean, delta, plain, peninsula, coast), মানচিত্র ও অবস্থান (map, atlas, compass, latitude, longitude, equator, hemisphere, border) আর মানুষ ও পরিবেশ (capital, population, population density, urban, rural, port, natural resource, environment)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: peninsula তিন দিকে পানি কিন্তু island চারদিকে, latitude উত্তর-দক্ষিণ কিন্তু longitude পূর্ব-পশ্চিম, urban শহুরে কিন্তু rural গ্রামীণ। এটা সবচেয়ে দরকারি ২৪টাই — ভূগোলের তথ্য আলাদা ‘ভূগোল ও পরিবেশ’ পর্দায় আছে।",
"🎉 সবগুলো ঠিক! ভূগোলের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: delta বদ্বীপ, peninsula তিন দিকে পানি, latitude উত্তর-দক্ষিণ কিন্তু longitude পূর্ব-পশ্চিম, equator নিরক্ষরেখা, urban শহুরে কিন্তু rural গ্রামীণ, port বন্দর।",
"ভূমি ও পানি",
"মানচিত্র ও অবস্থান",
"মানুষ ও পরিবেশ",
"geographyEnglishQuizBest",
"geographyEnglishQuery",
"geographyEnglishFilter",
"continent, delta, latitude + কুইজ",
"🗺️ Geography English — ভূগোলের ইংরেজি শেখো",
"Geography English শেখো ও কুইজ খেলো",
"🗺️ Geography English শেখো",
"🗺️ Geography English শেখো ও কুইজ খেলো",
"🗺️ Geography English কুইজ — ফল ",
"  🗺️ Geography English",
"🗺️ ভূগোলের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Geography English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: delta, latitude, urban",
"খোঁজা ও filter ছেড়ে সব Geography English কার্ড দেখাও",
"দেখানো Geography English কার্ডের তালিকা কপি করো",
"🗺️ Geography English — ",
"Geography English (",
"Geography English: ",
"Geography English",
"নোটে সেভ হয়েছে 🗺️",
"geography-english-list",
"geography-english",
"english,vocabulary,geography,study"
  }[i];}
}
