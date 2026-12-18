package com.plabon.studynotes;

// v11.24.0: Environment English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class EnvironmentEnglishData {
  static String[][] data(){return new String[][]{
{"প্রকৃতি ও জীববৈচিত্র্য","ecosystem — বাস্তুতন্ত্র","An ____ includes living things and the environment they interact with.","ecosystem","An ecosystem includes living things and the environment they interact with.","বাস্তুতন্ত্রে জীব ও তাদের সঙ্গে মিথস্ক্রিয়াকারী পরিবেশ থাকে।","পুকুর, বন ও হাওর প্রতিটিই ecosystem হতে পারে।","habitat","species","pollution"},
{"প্রকৃতি ও জীববৈচিত্র্য","biodiversity — জীববৈচিত্র্য","____ is the variety of living things in a place.","biodiversity","Biodiversity is the variety of living things in a place.","জীববৈচিত্র্য হলো কোনো জায়গায় জীবের বৈচিত্র্য।","সুন্দরবনে অনেক ধরনের প্রাণী ও গাছ থাকায় biodiversity বেশি।","ecosystem","climate change","recycle"},
{"প্রকৃতি ও জীববৈচিত্র্য","habitat — আবাসস্থল","A ____ is the natural home of a plant or animal.","habitat","A habitat is the natural home of a plant or animal.","আবাসস্থল হলো উদ্ভিদ বা প্রাণীর প্রাকৃতিক বাসস্থান।","বাঘের habitat বন, মাছের habitat পানি।","ecosystem","species","wetland"},
{"প্রকৃতি ও জীববৈচিত্র্য","species — প্রজাতি","A ____ is a group of living things that can breed with each other.","species","A species is a group of living things that can breed with each other.","প্রজাতি হলো পরস্পরের সঙ্গে প্রজনন করতে পারা জীবের দল।","species একবচন-বহুবচনে একই থাকে: one species, two species।","habitat","biodiversity","forest"},
{"প্রকৃতি ও জীববৈচিত্র্য","forest — বন","A ____ is a large area covered with trees.","forest","A forest is a large area covered with trees.","বন হলো গাছে ঢাকা বড় এলাকা।","forest বড় বন; ছোট বনভূমিকে wood/woodland-ও বলা হয়।","wetland","habitat","ecosystem"},
{"প্রকৃতি ও জীববৈচিত্র্য","wetland — জলাভূমি","A ____ is land that is covered with shallow water for much of the year.","wetland","A wetland is land that is covered with shallow water for much of the year.","জলাভূমি হলো বছরের অনেকটা সময় অগভীর পানিতে ঢাকা জমি।","হাওর-বাঁওড় wetland-এর উদাহরণ; পাখি ও মাছের জন্য খুব দরকারি।","forest","freshwater","habitat"},
{"প্রকৃতি ও জীববৈচিত্র্য","freshwater — মিঠা পানি","____ is water with very little salt, found in rivers and lakes.","freshwater","Freshwater is water with very little salt, found in rivers and lakes.","মিঠা পানি হলো খুব কম লবণযুক্ত পানি, নদী ও হ্রদে পাওয়া যায়।","সাগরের লবণাক্ত পানি saltwater, নদীর পানি freshwater।","wetland","pollution","ecosystem"},
{"প্রকৃতি ও জীববৈচিত্র্য","endangered — বিপন্ন","An ____ species is in danger of disappearing forever.","endangered","An endangered species is in danger of disappearing forever.","বিপন্ন প্রজাতি চিরতরে হারিয়ে যাওয়ার ঝুঁকিতে থাকে।","একেবারে হারিয়ে গেলে extinct; ঝুঁকিতে থাকলে endangered।","sustainable","renewable energy","freshwater"},
{"দূষণ ও জলবায়ু","pollution — দূষণ","____ is damage to air, water or land by harmful substances.","pollution","Pollution is damage to air, water or land by harmful substances.","দূষণ হলো ক্ষতিকর পদার্থে বাতাস, পানি বা মাটির ক্ষতি।","কারখানার ধোঁয়া air pollution, নদীতে বর্জ্য water pollution।","recycle","biodiversity","habitat"},
{"দূষণ ও জলবায়ু","plastic waste — প্লাস্টিক বর্জ্য","____ harms rivers and animals because it does not break down quickly.","plastic waste","Plastic waste harms rivers and animals because it does not break down quickly.","প্লাস্টিক বর্জ্য নদী ও প্রাণীর ক্ষতি করে, কারণ এটি সহজে পচে না।","পলিথিন ব্যাগ plastic waste; কাপড়ের ব্যাগ বারবার ব্যবহার করা যায়।","fossil fuel","greenhouse gas","freshwater"},
{"দূষণ ও জলবায়ু","greenhouse gas — গ্রিনহাউস গ্যাস","A ____ traps heat in the atmosphere.","greenhouse gas","A greenhouse gas traps heat in the atmosphere.","গ্রিনহাউস গ্যাস বায়ুমণ্ডলে তাপ আটকে রাখে।","carbon dioxide ও methane প্রধান greenhouse gas।","oxygen","freshwater","biodiversity"},
{"দূষণ ও জলবায়ু","carbon dioxide — কার্বন ডাই-অক্সাইড","Plants absorb ____ from the air for photosynthesis.","carbon dioxide","Plants absorb carbon dioxide from the air for photosynthesis.","গাছ সালোকসংশ্লেষণের জন্য বাতাস থেকে কার্বন ডাই-অক্সাইড শোষণ করে।","এর সংকেত CO₂; জ্বালানি পোড়ালে এটি বাতাসে বাড়ে।","oxygen","greenhouse gas","pollution"},
{"দূষণ ও জলবায়ু","global warming — বিশ্ব উষ্ণায়ন","____ is the long-term rise in Earth's average temperature.","global warming","Global warming is the long-term rise in Earth's average temperature.","বিশ্ব উষ্ণায়ন হলো পৃথিবীর গড় তাপমাত্রার দীর্ঘমেয়াদি বৃদ্ধি।","global warming তাপমাত্রা বাড়া; তার বড় ফলাফলের ধারণা climate change।","climate change","deforestation","pollution"},
{"দূষণ ও জলবায়ু","climate change — জলবায়ু পরিবর্তন","____ causes stronger floods, droughts and heatwaves in many places.","climate change","Climate change causes stronger floods, droughts and heatwaves in many places.","জলবায়ু পরিবর্তনে অনেক জায়গায় বন্যা, খরা ও তাপপ্রবাহ বাড়ে।","একদিনের weather নয়; দীর্ঘদিনের climate-এর বদলই climate change।","global warming","ecosystem","habitat"},
{"দূষণ ও জলবায়ু","deforestation — বন উজাড়","____ destroys habitats and increases carbon dioxide in the air.","deforestation","Deforestation destroys habitats and increases carbon dioxide in the air.","বন উজাড়ে আবাসস্থল নষ্ট হয় ও বাতাসে কার্বন ডাই-অক্সাইড বাড়ে।","deforestation বন কাটা; উল্টোটা afforestation/বনায়ন।","afforestation","recycle","biodiversity"},
{"দূষণ ও জলবায়ু","fossil fuel — জীবাশ্ম জ্বালানি","Coal, oil and natural gas are examples of a ____.","fossil fuel","Coal, oil and natural gas are examples of a fossil fuel.","কয়লা, তেল ও প্রাকৃতিক গ্যাস জীবাশ্ম জ্বালানির উদাহরণ।","fossil fuel শেষ হয়ে যায়; solar/wind renewable।","renewable energy","solar power","plastic waste"},
{"রক্ষা ও সমাধান","recycle — পুনর্ব্যবহারের জন্য প্রক্রিয়াজাত করা","We can ____ old paper and plastic bottles to make new products.","recycle","We can recycle old paper and plastic bottles to make new products.","পুরোনো কাগজ ও প্লাস্টিক বোতল প্রক্রিয়াজাত করে নতুন জিনিস বানানো যায়।","recycle মানে গলিয়ে/প্রক্রিয়া করে নতুন করা; reuse মানে যেমন আছে তেমনই আবার ব্যবহার।","reuse","reduce waste","pollution"},
{"রক্ষা ও সমাধান","reuse — আবার ব্যবহার করা","____ a cloth bag instead of taking a new plastic bag.","Reuse","Reuse a cloth bag instead of taking a new plastic bag.","নতুন প্লাস্টিক ব্যাগ না নিয়ে কাপড়ের ব্যাগ আবার ব্যবহার করো।","reuse-এ জিনিসটা ভাঙা বা গলানো হয় না, সরাসরি আবার কাজে লাগে।","Recycle","Reduce waste","Conserve"},
{"রক্ষা ও সমাধান","reduce waste — বর্জ্য কমানো","We should ____ by buying only what we need.","reduce waste","We should reduce waste by buying only what we need.","প্রয়োজনমতো কিনে বর্জ্য কমানো উচিত।","মনে রাখো 3R: reduce, reuse, recycle — প্রথমেই reduce।","recycle","reuse","pollution"},
{"রক্ষা ও সমাধান","renewable energy — নবায়নযোগ্য শক্তি","Solar and wind power are forms of ____.","renewable energy","Solar and wind power are forms of renewable energy.","সৌর ও বায়ুশক্তি নবায়নযোগ্য শক্তির ধরন।","renewable শেষ হয় না; fossil fuel সীমিত।","fossil fuel","global warming","plastic waste"},
{"রক্ষা ও সমাধান","solar power — সৌরশক্তি","____ comes from sunlight and can light homes in villages.","Solar power","Solar power comes from sunlight and can light homes in villages.","সৌরশক্তি সূর্যের আলো থেকে আসে ও গ্রামের ঘরে আলো দিতে পারে।","solar panel দিয়ে sunlight থেকে বিদ্যুৎ হয়।","Fossil fuel","Greenhouse gas","Climate change"},
{"রক্ষা ও সমাধান","afforestation — বনায়ন","____ means planting trees where there was no forest before.","Afforestation","Afforestation means planting trees where there was no forest before.","বনায়ন মানে যেখানে আগে বন ছিল না সেখানে গাছ লাগানো।","কাটা বন আবার লাগালে reforestation; নতুন জায়গায় afforestation।","Deforestation","Pollution","Biodiversity"},
{"রক্ষা ও সমাধান","conserve — সংরক্ষণ করা","We must ____ water and electricity for the future.","conserve","We must conserve water and electricity for the future.","ভবিষ্যতের জন্য পানি ও বিদ্যুৎ সংরক্ষণ করতে হবে।","conserve মানে অপচয় না করে যত্নে রাখা।","pollute","recycle","reuse"},
{"রক্ষা ও সমাধান","sustainable — টেকসই","____ farming protects the soil for future generations.","Sustainable","Sustainable farming protects the soil for future generations.","টেকসই চাষ ভবিষ্যৎ প্রজন্মের জন্য মাটি রক্ষা করে।","sustainable মানে আজকের চাহিদা মিটিয়ে ভবিষ্যতের ক্ষতি না করা।","Endangered","Renewable energy","Freshwater"}
}; }
  // v11.24.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🌍 ‘Environment English’-এ (শব্দভাণ্ডার/টুলস থেকে) পরিবেশের ইংরেজি শব্দ — প্রকৃতি ও জীববৈচিত্র্য (ecosystem, biodiversity, habitat, species, forest, wetland, freshwater, endangered), দূষণ ও জলবায়ু (pollution, plastic waste, greenhouse gas, carbon dioxide, global warming, climate change, deforestation, fossil fuel) ও রক্ষা ও সমাধান (recycle, reuse, reduce waste, renewable energy, solar power, afforestation, conserve, sustainable) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক পরিবেশের শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; ecosystem জীব ও পরিবেশের পুরো ব্যবস্থা কিন্তু habitat শুধু প্রাকৃতিক বাসস্থান, biodiversity জীবের বৈচিত্র্য কিন্তু species প্রজননক্ষম দল, wetland হাওরের মতো জলাভূমি কিন্তু freshwater কম লবণের মিঠা পানি, endangered ঝুঁকিতে কিন্তু extinct চিরতরে হারানো, global warming গড় তাপমাত্রা বাড়া কিন্তু climate change তার দীর্ঘমেয়াদি ফল, deforestation বন উজাড় কিন্তু afforestation বনায়ন, fossil fuel সীমিত কিন্তু renewable energy শেষ হয় না, recycle প্রক্রিয়া করে নতুন কিন্তু reuse সরাসরি আবার ব্যবহার আর reduce waste সবার আগে বর্জ্য কমানো; environment ও natural resource ‘Geography English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, পরিবেশের সব শব্দ নয়)\n"+AgricultureEnglishData.t(0), // v11.25.0: Agriculture English তথ্য chain
"পরিবেশের ইংরেজি তিন দলে শেখো: প্রকৃতি ও জীববৈচিত্র্য (ecosystem, biodiversity, habitat, species, forest, wetland, freshwater, endangered), দূষণ ও জলবায়ু (pollution, plastic waste, greenhouse gas, carbon dioxide, global warming, climate change, deforestation, fossil fuel) আর রক্ষা ও সমাধান (recycle, reuse, reduce waste, renewable energy, solar power, afforestation, conserve, sustainable)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো 3R: reduce, reuse, recycle। environment শব্দটা Geography English-এ আছে। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! পরিবেশের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: ecosystem বাস্তুতন্ত্র কিন্তু habitat আবাসস্থল, endangered বিপন্ন কিন্তু extinct বিলুপ্ত, deforestation বন উজাড় কিন্তু afforestation বনায়ন, recycle প্রক্রিয়া করে নতুন কিন্তু reuse সরাসরি আবার ব্যবহার।",
"প্রকৃতি ও জীববৈচিত্র্য",
"দূষণ ও জলবায়ু",
"রক্ষা ও সমাধান",
"environmentEnglishQuizBest",
"environmentEnglishQuery",
"environmentEnglishFilter",
"ecosystem, pollution, recycle + কুইজ",
"🌍 Environment English — পরিবেশের ইংরেজি শেখো",
"Environment English শেখো ও কুইজ খেলো",
"🌍 Environment English শেখো",
"🌍 Environment English শেখো ও কুইজ খেলো",
"🌍 Environment English কুইজ — ফল ",
"  🌍 Environment English",
"🌍 পরিবেশের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Environment English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: ecosystem, pollution, recycle",
"খোঁজা ও filter ছেড়ে সব Environment English কার্ড দেখাও",
"দেখানো Environment English কার্ডের তালিকা কপি করো",
"🌍 Environment English — ",
"Environment English (",
"Environment English: ",
"Environment English",
"নোটে সেভ হয়েছে 🌍",
"environment-english-list",
"environment-english",
"english,vocabulary,environment,nature,study"
  }[i];}
}
