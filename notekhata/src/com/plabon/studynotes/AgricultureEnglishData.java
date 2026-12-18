package com.plabon.studynotes;

// v11.25.0: Agriculture English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class AgricultureEnglishData {
  static String[][] data(){return new String[][]{
{"মাটি ও ফসল","soil — মাটি","Plants grow well in rich ____ with enough water.","soil","Plants grow well in rich soil with enough water.","উর্বর মাটিতে যথেষ্ট পানি থাকলে গাছ ভালো বাড়ে।","soil চাষের মাটি; মাটি/ভূমি অর্থে land-ও হয়, কিন্তু গাছের নিচের মাটি soil।","crop","harvest","poultry"},
{"মাটি ও ফসল","crop — ফসল","Rice is the main ____ grown in Bangladesh.","crop","Rice is the main crop grown in Bangladesh.","ধান বাংলাদেশে চাষ করা প্রধান ফসল।","crop মাঠের ফসল; ফসল কাটার কাজ/সময় harvest।","soil","farmer","tractor"},
{"মাটি ও ফসল","paddy — ধান (ক্ষেতের/খোসাসহ)","Farmers dry the ____ in the sun before milling it.","paddy","Farmers dry the paddy in the sun before milling it.","কৃষকরা ভাঙানোর আগে ধান রোদে শুকান।","ক্ষেতের ও খোসাসহ ধান paddy, খোসা ছাড়ানো চাল rice, রান্না করা ভাতও rice।","wheat","soil","yield"},
{"মাটি ও ফসল","wheat — গম","Bread and flour are made from ____.","wheat","Bread and flour are made from wheat.","রুটি ও আটা গম থেকে তৈরি হয়।","wheat গম; গমের আটা flour, কিন্তু flower মানে ফুল — উচ্চারণ কাছাকাছি।","paddy","orchard","manure"},
{"মাটি ও ফসল","cultivation — চাষাবাদ","____ of vegetables needs regular watering and care.","Cultivation","Cultivation of vegetables needs regular watering and care.","সবজির চাষাবাদে নিয়মিত পানি ও যত্ন লাগে।","cultivation চাষাবাদের পুরো প্রক্রিয়া; cultivate ক্রিয়া।","Harvest","Irrigation","Poultry"},
{"মাটি ও ফসল","plantation — বাগান/আবাদি বনভূমি (বড় আকারের)","Tea is grown on a large ____ in Sylhet.","plantation","Tea is grown on a large plantation in Sylhet.","সিলেটে বড় চা-বাগানে চা চাষ হয়।","plantation বড় আকারের একফসলি বাগান, যেমন tea plantation; ছোট বাগান garden।","orchard","granary","livestock"},
{"মাটি ও ফসল","orchard — ফলের বাগান","Mangoes and litchis grow in our ____.","orchard","Mangoes and litchis grow in our orchard.","আমাদের ফলের বাগানে আম ও লিচু হয়।","orchard শুধু ফলের গাছের বাগান; ফুল/সবজির বাগান garden।","plantation","field","dairy"},
{"মাটি ও ফসল","farmer — কৃষক","A ____ works in the field from morning to evening.","farmer","A farmer works in the field from morning to evening.","একজন কৃষক সকাল থেকে সন্ধ্যা পর্যন্ত মাঠে কাজ করেন।","farmer কৃষক; farm খামার/চাষের জমি, farming কৃষিকাজ।","crop","tractor","soil"},
{"চাষের কাজ ও যত্ন","sowing — বীজ বোনা","____ seeds at the right time gives a better harvest.","Sowing","Sowing seeds at the right time gives a better harvest.","ঠিক সময়ে বীজ বুনলে ভালো ফসল পাওয়া যায়।","sow বীজ বোনা, অতীত sowed; sowing কাজটার নাম। seed শব্দটা Biology English-এ আছে।","Harvest","Weed","Yield"},
{"চাষের কাজ ও যত্ন","irrigation — সেচ","____ brings water to dry fields through canals and pumps.","Irrigation","Irrigation brings water to dry fields through canals and pumps.","সেচ খাল ও পাম্প দিয়ে শুকনো মাঠে পানি পৌঁছে দেয়।","irrigation সেচব্যবস্থা; শুধু পানি দেওয়া watering।","Cultivation","Fertilizer","Drought"},
{"চাষের কাজ ও যত্ন","fertilizer — সার (রাসায়নিক/তৈরি)","Too much ____ can harm the soil and water.","fertilizer","Too much fertilizer can harm the soil and water.","অতিরিক্ত সার মাটি ও পানির ক্ষতি করতে পারে।","fertilizer সাধারণত তৈরি/রাসায়নিক সার; গোবরসার manure।","manure","pesticide","weed"},
{"চাষের কাজ ও যত্ন","manure — গোবরসার/জৈব সার","Cow dung is used as ____ in village fields.","manure","Cow dung is used as manure in village fields.","গ্রামের মাঠে গোবর সার হিসেবে ব্যবহৃত হয়।","manure প্রাণীর বর্জ্য থেকে জৈব সার; fertilizer কারখানায় তৈরি সারও হতে পারে।","fertilizer","compost","soil"},
{"চাষের কাজ ও যত্ন","compost — পচা জৈব সার (কম্পোস্ট)","Kitchen waste can be turned into ____ for the garden.","compost","Kitchen waste can be turned into compost for the garden.","রান্নাঘরের বর্জ্য পচিয়ে বাগানের কম্পোস্ট বানানো যায়।","compost পাতা-বর্জ্য পচিয়ে তৈরি সার; manure মূলত গোবরজাতীয়।","manure","fertilizer","pesticide"},
{"চাষের কাজ ও যত্ন","weed — আগাছা","A ____ steals water and food from the crop.","weed","A weed steals water and food from the crop.","আগাছা ফসলের পানি ও খাবার কেড়ে নেয়।","weed আগাছা (নাম) আবার আগাছা তোলাও (ক্রিয়া): weed the field।","crop","seedling","pesticide"},
{"চাষের কাজ ও যত্ন","pesticide — কীটনাশক","Farmers spray ____ to protect crops from insects.","pesticide","Farmers spray pesticide to protect crops from insects.","কৃষকরা পোকা থেকে ফসল বাঁচাতে কীটনাশক ছিটান।","pesticide পোকা মারার ওষুধ; অতিরিক্ত ব্যবহার মাটি-পানি ও উপকারী পোকার ক্ষতি করে।","fertilizer","irrigation","compost"},
{"চাষের কাজ ও যত্ন","harvest — ফসল কাটা/তোলা","Villagers celebrate after the rice ____.","harvest","Villagers celebrate after the rice harvest.","ধান কাটার পর গ্রামবাসী উৎসব করে।","harvest ফসল কাটা/তোলা ও সেই সময়; crop মাঠে থাকা ফসল।","sowing","cultivation","yield"},
{"খামার ও ফলন","livestock — গবাদিপশু","Cows, goats and buffaloes are ____.","livestock","Cows, goats and buffaloes are livestock.","গরু, ছাগল ও মহিষ গবাদিপশু।","livestock খামারের পশুসমষ্টি; একবচন-বহুবচনে রূপ একই থাকে।","poultry","cattle","fishery"},
{"খামার ও ফলন","poultry — হাঁস-মুরগি (খামারি পাখি)","Chickens and ducks are kept as ____.","poultry","Chickens and ducks are kept as poultry.","মুরগি ও হাঁস খামারি পাখি হিসেবে পালা হয়।","poultry হাঁস-মুরগিজাতীয় পাখি; মুরগির মাংসও poultry বলা হয়।","livestock","dairy","granary"},
{"খামার ও ফলন","fishery — মৎস্যচাষ/মৎস্যক্ষেত্র","A pond ____ can give income throughout the year.","fishery","A pond fishery can give income throughout the year.","পুকুরে মৎস্যচাষ সারা বছর আয় দিতে পারে।","fishery মাছ চাষ/ধরার ক্ষেত্র বা ব্যবসা; fish মাছ।","poultry","livestock","orchard"},
{"খামার ও ফলন","cattle — গরু-মহিষ জাতীয় পশু","____ graze in the open field near the river.","Cattle","Cattle graze in the open field near the river.","নদীর পাশের খোলা মাঠে গরু-মহিষ চরে।","cattle সবসময় বহুবচন হিসেবে ব্যবহৃত হয়: cattle are, cattle is নয়।","Livestock","Poultry","Farmer"},
{"খামার ও ফলন","dairy — দুগ্ধ খামার/দুগ্ধজাত","Milk, curd and butter are ____ products.","dairy","Milk, curd and butter are dairy products.","দুধ, দই ও মাখন দুগ্ধজাত পণ্য।","dairy দুধের খামারও, দুগ্ধজাত পণ্যের বিশেষণও: dairy farm, dairy products।","poultry","fishery","granary"},
{"খামার ও ফলন","yield — ফলন","Good seeds and rain increased the rice ____.","yield","Good seeds and rain increased the rice yield.","ভালো বীজ ও বৃষ্টিতে ধানের ফলন বেড়েছে।","yield এখানে ফলনের পরিমাণ; crop ফসলটা নিজে।","harvest","crop","soil"},
{"খামার ও ফলন","tractor — ট্রাক্টর","A ____ can plough a large field quickly.","tractor","A tractor can plough a large field quickly.","ট্রাক্টর বড় মাঠ দ্রুত চাষ করতে পারে।","tractor দিয়ে plough (লাঙল দেওয়া) হয়; ব্রিটিশ বানান plough, আমেরিকান plow।","farmer","granary","irrigation"},
{"খামার ও ফলন","granary — গোলা/শস্যভান্ডার","Rice is stored in a ____ after harvest.","granary","Rice is stored in a granary after harvest.","ফসল কাটার পর ধান গোলায় রাখা হয়।","granary শস্য রাখার গোলা; grain শস্যদানা।","orchard","dairy","plantation"}
}; }
  // v11.25.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🌾 ‘Agriculture English’-এ (শব্দভাণ্ডার/টুলস থেকে) কৃষির ইংরেজি শব্দ — মাটি ও ফসল (soil, crop, paddy, wheat, cultivation, plantation, orchard, farmer), চাষের কাজ ও যত্ন (sowing, irrigation, fertilizer, manure, compost, weed, pesticide, harvest) ও খামার ও ফলন (livestock, poultry, fishery, cattle, dairy, yield, tractor, granary) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক কৃষির শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; soil চাষের মাটি কিন্তু crop মাঠের ফসল আর harvest ফসল কাটা, paddy খোসাসহ ধান কিন্তু rice চাল/ভাত, wheat গম কিন্তু flour আটা আর flower ফুল, plantation বড় একফসলি বাগান কিন্তু orchard ফলের বাগান, sowing বীজ বোনা কিন্তু harvest তোলা, fertilizer তৈরি সার কিন্তু manure গোবরসার আর compost পচা বর্জ্যের সার, weed আগাছা কিন্তু pesticide পোকা মারার ওষুধ, livestock সব খামারি পশু কিন্তু cattle শুধু গরু-মহিষ জাতীয় ও সবসময় বহুবচন, poultry হাঁস-মুরগি কিন্তু fishery মাছচাষ, yield ফলনের পরিমাণ কিন্তু crop ফসলটা নিজে; seed ও germination ‘Biology English’-এ এবং agriculture বিষয়ের নাম হিসেবে ‘School Subjects English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, কৃষির সব শব্দ নয় — কৃষি শিক্ষার তথ্য আলাদা পর্দায় আছে)\n"+IctAdvancedData.t(0), // v11.26.0: ICT Advanced তথ্য chain
"কৃষির ইংরেজি তিন দলে শেখো: মাটি ও ফসল (soil, crop, paddy, wheat, cultivation, plantation, orchard, farmer), চাষের কাজ ও যত্ন (sowing, irrigation, fertilizer, manure, compost, weed, pesticide, harvest) আর খামার ও ফলন (livestock, poultry, fishery, cattle, dairy, yield, tractor, granary)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: paddy খোসাসহ ধান, rice চাল/ভাত; fertilizer তৈরি সার, manure গোবরসার। seed শব্দটা Biology English-এ আছে। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! কৃষির শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: soil মাটি কিন্তু crop ফসল, paddy ধান কিন্তু rice চাল/ভাত, fertilizer তৈরি সার কিন্তু manure গোবরসার, livestock সব খামারি পশু কিন্তু cattle গরু-মহিষ জাতীয়।",
"মাটি ও ফসল",
"চাষের কাজ ও যত্ন",
"খামার ও ফলন",
"agricultureEnglishQuizBest",
"agricultureEnglishQuery",
"agricultureEnglishFilter",
"soil, irrigation, harvest + কুইজ",
"🌾 Agriculture English — কৃষির ইংরেজি শেখো",
"Agriculture English শেখো ও কুইজ খেলো",
"🌾 Agriculture English শেখো",
"🌾 Agriculture English শেখো ও কুইজ খেলো",
"🌾 Agriculture English কুইজ — ফল ",
"  🌾 Agriculture English",
"🌾 কৃষির শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Agriculture English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: soil, irrigation, harvest",
"খোঁজা ও filter ছেড়ে সব Agriculture English কার্ড দেখাও",
"দেখানো Agriculture English কার্ডের তালিকা কপি করো",
"🌾 Agriculture English — ",
"Agriculture English (",
"Agriculture English: ",
"Agriculture English",
"নোটে সেভ হয়েছে 🌾",
"agriculture-english-list",
"agriculture-english",
"english,vocabulary,agriculture,farming,study"
  }[i];}
}
