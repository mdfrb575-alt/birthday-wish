package com.plabon.studynotes;

// v11.40.0: Space & Astronomy English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// star Colours & Shapes-এ, gravity Physics-এ, equator/latitude/longitude Geography-তে, microscope Science Lab-এ আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি।
final class SpaceAstronomyEnglishData {
  static String[][] data(){return new String[][]{
{"সৌরজগৎ ও গ্রহ","planet — গ্রহ","A ___ goes round a star and does not make its own light.","planet","A planet goes round a star and does not make its own light.","গ্রহ তারাকে ঘোরে, নিজে আলো তৈরি করে না।","planet তারাকে ঘোরে ও নিজে আলো দেয় না; তারা নিজে আলো দেয়। সৌরজগতে গ্রহ আটটি।","Moon","comet","galaxy"},
{"সৌরজগৎ ও গ্রহ","solar system — সৌরজগৎ","The Sun and the eight planets together make our ___.","solar system","The Sun and the eight planets together make our solar system.","সূর্য ও আটটি গ্রহ মিলে আমাদের সৌরজগৎ।","solar system সূর্য ও তাকে ঘোরা সবকিছু; galaxy তার চেয়ে অনেক বড়।","galaxy","universe","constellation"},
{"সৌরজগৎ ও গ্রহ","Sun — সূর্য","The ___ gives us light and heat.","Sun","The Sun gives us light and heat.","সূর্য আমাদের আলো ও তাপ দেয়।","Sun পৃথিবীর সবচেয়ে কাছের তারা; আমাদের সূর্যের নাম হিসেবে বড় হাতের S।","Moon","Earth","Venus"},
{"সৌরজগৎ ও গ্রহ","Earth — পৃথিবী","We live on ___, the third planet from the Sun.","Earth","We live on Earth, the third planet from the Sun.","আমরা পৃথিবীতে থাকি, সূর্য থেকে তৃতীয় গ্রহে।","Earth সূর্য থেকে তৃতীয় গ্রহ; গ্রহের নাম হিসেবে বড় হাতের E, মাটি অর্থে ছোট earth-ও হয়।","Mars","Venus","Moon"},
{"সৌরজগৎ ও গ্রহ","Venus — শুক্র গ্রহ","___ is the hottest planet and shines brightly in the morning sky.","Venus","Venus is the hottest planet and shines brightly in the morning sky.","শুক্র সবচেয়ে গরম গ্রহ, সকালের আকাশে উজ্জ্বল জ্বলে।","Venus সূর্য থেকে দ্বিতীয় ও সবচেয়ে গরম; সকাল-সন্ধ্যার তারা বলা হলেও এটা গ্রহ।","Mars","Jupiter","Saturn"},
{"সৌরজগৎ ও গ্রহ","Mars — মঙ্গল গ্রহ","___ is called the red planet because of its red soil.","Mars","Mars is called the red planet because of its red soil.","লাল মাটির জন্য মঙ্গলকে লাল গ্রহ বলা হয়।","Mars সূর্য থেকে চতুর্থ, লালচে দেখায় বলে red planet।","Venus","Saturn","Earth"},
{"সৌরজগৎ ও গ্রহ","Jupiter — বৃহস্পতি গ্রহ","___ is the largest planet in the solar system.","Jupiter","Jupiter is the largest planet in the solar system.","বৃহস্পতি সৌরজগতের সবচেয়ে বড় গ্রহ।","Jupiter সূর্য থেকে পঞ্চম ও সবচেয়ে বড় গ্রহ।","Saturn","Mars","Venus"},
{"সৌরজগৎ ও গ্রহ","Saturn — শনি গ্রহ","___ is famous for the wide rings around it.","Saturn","Saturn is famous for the wide rings around it.","শনি তার চারপাশের চওড়া বলয়ের জন্য বিখ্যাত।","Saturn সূর্য থেকে ষষ্ঠ; বলয়গুলো বরফ ও পাথরের টুকরো দিয়ে তৈরি।","Jupiter","Venus","Mars"},
{"আকাশ ও মহাবিশ্ব","Moon — চাঁদ","The ___ goes round the Earth once in about a month.","Moon","The Moon goes round the Earth once in about a month.","চাঁদ প্রায় এক মাসে একবার পৃথিবীকে ঘোরে।","Moon পৃথিবীর একমাত্র প্রাকৃতিক উপগ্রহ; মানুষের তৈরি হলে artificial satellite।","Sun","Earth","comet"},
{"আকাশ ও মহাবিশ্ব","galaxy — ছায়াপথ, নক্ষত্রজগৎ","A ___ is a huge group of stars, gas and dust.","galaxy","A galaxy is a huge group of stars, gas and dust.","ছায়াপথ তারা, গ্যাস ও ধূলির বিশাল দল।","galaxy অসংখ্য তারার দল; আমাদের galaxy-র নাম Milky Way (আকাশগঙ্গা)।","universe","nebula","constellation"},
{"আকাশ ও মহাবিশ্ব","universe — মহাবিশ্ব","Everything that exists — space, time and matter — is the ___.","universe","Everything that exists — space, time and matter — is the universe.","যা কিছু আছে — স্থান, সময় ও বস্তু — সবই মহাবিশ্ব।","universe সবকিছু মিলিয়ে; galaxy ও solar system তার ছোট অংশ।","galaxy","solar system","atmosphere"},
{"আকাশ ও মহাবিশ্ব","nebula — নীহারিকা","A ___ is a cloud of gas and dust where new stars can form.","nebula","A nebula is a cloud of gas and dust where new stars can form.","নীহারিকা গ্যাস ও ধূলির মেঘ, যেখানে নতুন তারা তৈরি হতে পারে।","nebula গ্যাস-ধূলির মেঘ; বহুবচনে nebulae বা nebulas।","galaxy","comet","atmosphere"},
{"আকাশ ও মহাবিশ্ব","constellation — নক্ষত্রমণ্ডল","Orion is a ___ that looks like a hunter in the winter sky.","constellation","Orion is a constellation that looks like a hunter in the winter sky.","কালপুরুষ শীতের আকাশে শিকারির মতো দেখতে একটা নক্ষত্রমণ্ডল।","constellation আকাশে তারাদের চেনা আকার/নকশা, যেমন Orion (কালপুরুষ)।","galaxy","nebula","eclipse"},
{"আকাশ ও মহাবিশ্ব","comet — ধূমকেতু","A ___ grows a bright tail when it comes near the Sun.","comet","A comet grows a bright tail when it comes near the Sun.","ধূমকেতু সূর্যের কাছে এলে উজ্জ্বল লেজ তৈরি হয়।","comet বরফ-ধূলির বস্তু; সূর্যের কাছে এলে লেজ হয়, লেজ সূর্যের উল্টো দিকে থাকে।","asteroid","meteor","satellite"},
{"আকাশ ও মহাবিশ্ব","asteroid — গ্রহাণু","An ___ is a rocky object that goes round the Sun, smaller than a planet.","asteroid","An asteroid is a rocky object that goes round the Sun, smaller than a planet.","গ্রহাণু সূর্যকে ঘোরা পাথুরে বস্তু, গ্রহের চেয়ে ছোট।","asteroid পাথুরে ছোট বস্তু; বেশিরভাগ Mars ও Jupiter-এর মাঝে ঘোরে।","comet","meteor","Moon"},
{"আকাশ ও মহাবিশ্ব","meteor — উল্কা","A ___ is the bright streak we see when a small rock burns in the air.","meteor","A meteor is the bright streak we see when a small rock burns in the air.","উল্কা হলো ছোট পাথর বাতাসে পুড়লে দেখা উজ্জ্বল রেখা।","meteor আকাশে জ্বলন্ত রেখা; shooting star বললেও তারা নয়। মাটিতে পড়লে meteorite।","comet","asteroid","eclipse"},
{"মহাকাশ ও পর্যবেক্ষণ","orbit — কক্ষপথ","The Moon's ___ round the Earth takes about 27 days.","orbit","The Moon's orbit round the Earth takes about 27 days.","পৃথিবীকে ঘিরে চাঁদের কক্ষপথ পূর্ণ হতে প্রায় ২৭ দিন লাগে।","orbit কক্ষপথ, আবার কক্ষপথে ঘোরা অর্থে ক্রিয়াও; in orbit মানে কক্ষপথে আছে।","atmosphere","constellation","eclipse"},
{"মহাকাশ ও পর্যবেক্ষণ","telescope — দূরবীক্ষণ যন্ত্র","With a ___, we can see the rings of Saturn.","telescope","With a telescope, we can see the rings of Saturn.","দূরবীক্ষণ যন্ত্র দিয়ে শনির বলয় দেখা যায়।","telescope দূরের জিনিস বড় করে দেখায়; microscope কাছের ছোট জিনিসের জন্য।","rocket","satellite","astronaut"},
{"মহাকাশ ও পর্যবেক্ষণ","astronaut — মহাকাশচারী","An ___ trains for years before travelling into space.","astronaut","An astronaut trains for years before travelling into space.","মহাকাশচারী মহাকাশে যাওয়ার আগে বছর ধরে প্রশিক্ষণ নেন।","astronaut মহাকাশে ভ্রমণকারী মানুষ; রুশ মহাকাশচারীকে cosmonaut-ও বলা হয়।","telescope","rocket","satellite"},
{"মহাকাশ ও পর্যবেক্ষণ","satellite — কৃত্রিম উপগ্রহ","A weather ___ sends pictures of clouds back to Earth.","satellite","A weather satellite sends pictures of clouds back to Earth.","আবহাওয়া উপগ্রহ মেঘের ছবি পৃথিবীতে পাঠায়।","satellite পৃথিবীকে ঘোরা বস্তু; Moon প্রাকৃতিক, আবহাওয়া/যোগাযোগেরটা মানুষের তৈরি।","rocket","telescope","asteroid"},
{"মহাকাশ ও পর্যবেক্ষণ","rocket — রকেট","A ___ carries astronauts and satellites into space.","rocket","A rocket carries astronauts and satellites into space.","রকেট মহাকাশচারী ও উপগ্রহ মহাকাশে নিয়ে যায়।","rocket মহাকাশে পাঠানোর যান; ছাড়াকে launch (উৎক্ষেপণ) বলে।","satellite","telescope","comet"},
{"মহাকাশ ও পর্যবেক্ষণ","eclipse — গ্রহণ (ঢাকা পড়া)","During a solar ___, the Moon passes in front of the Sun.","eclipse","During a solar eclipse, the Moon passes in front of the Sun.","সূর্যগ্রহণের সময় চাঁদ সূর্যের সামনে দিয়ে যায়।","solar eclipse সূর্যগ্রহণ, lunar eclipse চন্দ্রগ্রহণ; সূর্যগ্রহণ খালি চোখে সরাসরি দেখা বিপজ্জনক।","orbit","constellation","atmosphere"},
{"মহাকাশ ও পর্যবেক্ষণ","atmosphere — বায়ুমণ্ডল","The Earth's ___ is the layer of air around it.","atmosphere","The Earth's atmosphere is the layer of air around it.","পৃথিবীর বায়ুমণ্ডল তার চারপাশের বাতাসের স্তর।","atmosphere গ্রহকে ঘিরে বাতাসের স্তর; আবহাওয়া এই স্তরেই হয়।","orbit","universe","nebula"},
{"মহাকাশ ও পর্যবেক্ষণ","black hole — কৃষ্ণগহ্বর","A ___ pulls in everything near it, even light.","black hole","A black hole pulls in everything near it, even light.","কৃষ্ণগহ্বর কাছের সবকিছু, এমনকি আলোও টেনে নেয়।","black hole এত শক্তিশালী টান যে আলোও বেরোতে পারে না, তাই কালো দেখায়।","galaxy","nebula","eclipse"}
}; }
  // v11.40.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🚀 ‘Space & Astronomy English’-এ (শব্দভাণ্ডার/টুলস থেকে) মহাকাশ ও জ্যোতির্বিজ্ঞানের ইংরেজি শব্দ — সৌরজগৎ ও গ্রহ (planet, solar system, Sun, Earth, Venus, Mars, Jupiter, Saturn), আকাশ ও মহাবিশ্ব (Moon, galaxy, universe, nebula, constellation, comet, asteroid, meteor) ও মহাকাশ ও পর্যবেক্ষণ (orbit, telescope, astronaut, satellite, rocket, eclipse, atmosphere, black hole) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; planet তারাকে ঘোরে কিন্তু নিজে আলো দেয় না, solar system সূর্য ও আট গ্রহ মিলিয়ে কিন্তু galaxy অসংখ্য তারার দল আর universe সবকিছু, Sun সবচেয়ে কাছের তারা, Earth সূর্য থেকে তৃতীয়, Venus দ্বিতীয় ও সবচেয়ে গরম, Mars চতুর্থ ও লাল গ্রহ, Jupiter পঞ্চম ও সবচেয়ে বড়, Saturn ষষ্ঠ ও বলয়ের জন্য বিখ্যাত, Moon পৃথিবীর প্রাকৃতিক উপগ্রহ কিন্তু weather satellite মানুষের তৈরি, nebula গ্যাস-ধূলির মেঘ যেখানে তারা তৈরি হতে পারে, constellation তারাদের চেনা নকশা, comet-এর লেজ সূর্যের কাছে এলে হয় কিন্তু asteroid পাথুরে ছোট বস্তু আর meteor আকাশে জ্বলন্ত রেখা (shooting star বললেও তারা নয়, মাটিতে পড়লে meteorite), orbit কক্ষপথ, telescope দূরের জিনিসের কিন্তু microscope কাছের ছোট জিনিসের, astronaut মহাকাশচারী, rocket মহাকাশে নিয়ে যায় ও ছাড়াকে launch বলে, solar eclipse সূর্যগ্রহণ কিন্তু lunar eclipse চন্দ্রগ্রহণ আর সূর্যগ্রহণ খালি চোখে দেখা বিপজ্জনক, atmosphere বাতাসের স্তর, black hole থেকে আলোও বেরোতে পারে না; star-এর আকার অর্থের কার্ড Colours & Shapes-এ, gravity Physics-এ, equator/latitude/longitude Geography-তে আর microscope Science Lab-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, মহাকাশের সব শব্দ নয়)\\n"+ToolsWorkshopEnglishData.t(0), // v11.41.0: Tools & Workshop English তথ্য chain
"মহাকাশের ইংরেজি তিন দলে শেখো: সৌরজগৎ ও গ্রহ (planet, solar system, Sun, Earth, Venus, Mars, Jupiter, Saturn), আকাশ ও মহাবিশ্ব (Moon, galaxy, universe, nebula, constellation, comet, asteroid, meteor) আর মহাকাশ ও পর্যবেক্ষণ (orbit, telescope, astronaut, satellite, rocket, eclipse, atmosphere, black hole)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: Venus সবচেয়ে গরম, Mars লাল, Jupiter সবচেয়ে বড়, Saturn-এর বলয়; comet-এর লেজ হয়, meteor জ্বলন্ত রেখা। star, gravity, equator ও microscope অন্য মডিউলে আছে। এটা সবচেয়ে দরকারি ২৪টাই, মহাকাশের সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! মহাকাশের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: planet নিজে আলো দেয় না; Venus গরম, Mars লাল, Jupiter বড়, Saturn-এর বলয়; galaxy তারার দল কিন্তু universe সবকিছু; comet-এর লেজ, asteroid পাথুরে, meteor জ্বলন্ত রেখা; solar eclipse সূর্যগ্রহণ, lunar eclipse চন্দ্রগ্রহণ।",
"সৌরজগৎ ও গ্রহ",
"আকাশ ও মহাবিশ্ব",
"মহাকাশ ও পর্যবেক্ষণ",
"spaceAstronomyEnglishQuizBest",
"spaceAstronomyEnglishQuery",
"spaceAstronomyEnglishFilter",
"planet, Moon, telescope, astronaut + কুইজ",
"🚀 Space & Astronomy English — মহাকাশের ইংরেজি শেখো",
"Space and Astronomy English শেখো ও কুইজ খেলো",
"🚀 Space & Astronomy English শেখো",
"🚀 Space & Astronomy English শেখো ও কুইজ খেলো",
"🚀 Space & Astronomy English কুইজ — ফল ",
"  🚀 Space & Astronomy English",
"🚀 মহাকাশের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Space and Astronomy English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: planet, Moon, telescope",
"খোঁজা ও filter ছেড়ে সব Space & Astronomy English কার্ড দেখাও",
"দেখানো Space & Astronomy English কার্ডের তালিকা কপি করো",
"🚀 Space & Astronomy English — ",
"Space & Astronomy English (",
"Space & Astronomy English: ",
"Space & Astronomy English",
"নোটে সেভ হয়েছে 🚀",
"space-astronomy-english-list",
"space-astronomy-english",
"english,vocabulary,space,astronomy,planet,study"
  }[i];}
}
