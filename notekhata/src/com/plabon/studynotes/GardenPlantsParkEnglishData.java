package com.plabon.studynotes;

// v11.44.0: Garden, Plants & Park English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// tree/butterfly/bee MainActivity-র Nature কার্ডে, flower/leaf/root/stem/seed/germination Biology-তে, soil/orchard/plantation/weed/fertilizer/compost/pesticide/farmer Agriculture-তে, forest/greenhouse gas Environment-এ, branch (শাখা) Finance-এ, shovel Tools-এ, pond Ocean-এ আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি; garden/picnic MainActivity-তে শুধু ভুল বিকল্প ছিল, কার্ড ছিল না।
final class GardenPlantsParkEnglishData {
  static String[][] data(){return new String[][]{
{"বাগান ও গাছপালা","garden — বাগান","Roses and marigolds grow in our ___.","garden","Roses and marigolds grow in our garden.","আমাদের বাগানে গোলাপ ও গাঁদা জন্মে।","garden বাড়ির পাশের বাগান; orchard ফলের বাগান আর plantation বড় আবাদি বাগান Agriculture-তে আছে। tree গাছ MainActivity-র Nature কার্ডে আছে।","lawn","hedge","fence"},
{"বাগান ও গাছপালা","plant — গাছপালা, চারা; রোপণ করা","The ___ in the flower pot needs water.","plant","The plant in the flower pot needs water.","ফুলের টবের চারাটির পানি দরকার।","plant বিশেষ্য গাছপালা/চারা, ক্রিয়া রোপণ করা: We plant trees every year. tree বড় গাছ, plant যেকোনো উদ্ভিদ। seed বীজ Biology-তে আছে।","lawn","hedge","grass"},
{"বাগান ও গাছপালা","grass — ঘাস","Cows eat green ___ in the field.","grass","Cows eat green grass in the field.","গরু মাঠে সবুজ ঘাস খায়।","grass ঘাস — সাধারণত uncountable, grasses কম ব্যবহৃত হয়; lawn যত্নে কাটা ঘাসের চত্বর। field মাঠ Agriculture-র farmer কার্ডের বাক্যে আছে।","lawn","hedge","bush"},
{"বাগান ও গাছপালা","bush — ঝোপ","A small bird hid inside the ___.","bush","A small bird hid inside the bush.","ছোট্ট পাখিটি ঝোপের ভিতরে লুকাল।","bush ছোট ঘন ঝোপ; shrub-ও ঝোপ (একটু আনুষ্ঠানিক), hedge সারি করে কাটা ঝোপের বেড়া। butterfly প্রজাপতি ও bee মৌমাছি MainActivity-তে আছে।","lawn","grass","path"},
{"বাগান ও গাছপালা","hedge — ঝোপের বেড়া","A green ___ grows around the garden instead of a wall.","hedge","A green hedge grows around the garden instead of a wall.","দেয়ালের বদলে বাগানের চারদিকে সবুজ ঝোপের বেড়া আছে।","hedge সারিবদ্ধ কাটা ঝোপের জীবন্ত বেড়া; fence কাঠ, তার বা লোহার বেড়া।","fence","lawn","bench"},
{"বাগান ও গাছপালা","lawn — ঘাসের চত্বর, লন","Guests sat on chairs on the ___ in front of the house.","lawn","Guests sat on chairs on the lawn in front of the house.","অতিথিরা বাড়ির সামনের ঘাসের চত্বরে চেয়ারে বসলেন।","lawn যত্নে রাখা, কাটা ঘাসের খোলা জায়গা; grass ঘাস নিজে। বহুবচন lawns।","hedge","bush","vine"},
{"বাগান ও গাছপালা","sapling — চারা গাছ","We planted a mango ___ beside the school.","sapling","We planted a mango sapling beside the school.","আমরা স্কুলের পাশে একটি আমের চারা রোপণ করলাম।","sapling ছোট কচি গাছ বা চারা; seed বীজ আর germination অঙ্কুরোদ্‌গম Biology-তে আছে। ⚠️ চারা লাগিয়ে নিয়মিত পানি দাও আর গরু-ছাগল থেকে বাঁচাতে ঘের দাও।","vine","bush","grass"},
{"বাগান ও গাছপালা","vine — লতা","The pumpkin ___ climbed up the fence.","vine","The pumpkin vine climbed up the fence.","কুমড়োর লতাটি বেড়া বেয়ে উঠল।","vine লতানো গাছ; climb বেয়ে ওঠা। গাছের ডালও branch, তবে branch কার্ড Finance-এ শাখা অর্থে আছে।","bush","hedge","grass"},
{"ফুল ও বেড়ে ওঠা","blossom — মুকুল, গাছের ফুল; ফোটা","Mango trees ___ in spring.","blossom","Mango trees blossom in spring.","বসন্তে আমগাছে মুকুল ফোটে।","blossom গাছের মুকুল-ফুল এবং ফোটা; flower সাধারণ ফুল Biology-তে আছে। spring বসন্ত MainActivity-র ঋতুর কার্ডে আছে।","petal","watering can","flower pot"},
{"ফুল ও বেড়ে ওঠা","petal — পাপড়ি","One ___ fell from the rose.","petal","One petal fell from the rose.","গোলাপ থেকে একটি পাপড়ি ঝরে পড়ল।","petal ফুলের পাপড়ি; flower পুরো ফুল Biology-তে আছে।","sprout","prune","gardener"},
{"ফুল ও বেড়ে ওঠা","bloom — ফোটা, ফুলে ভরে ওঠা","The roses are in full ___ now.","bloom","The roses are in full bloom now.","গোলাপগুলো এখন পুরোপুরি ফুটে আছে।","in full bloom মানে পুরোপুরি ফোটা অবস্থা; bloom ফোটা বা ফুল, blossom গাছের মুকুল-ফুল।","petal","sprout","prune"},
{"ফুল ও বেড়ে ওঠা","sprout — অঙ্কুর, কচি ডগা","A tiny green ___ came out of the seed.","sprout","A tiny green sprout came out of the seed.","বীজ থেকে ছোট্ট সবুজ অঙ্কুর বের হলো।","sprout অঙ্কুর বা কচি চারা; germination অঙ্কুরোদ্‌গমের প্রক্রিয়া আর seed বীজ Biology-তে আছে।","petal","bloom","prune"},
{"ফুল ও বেড়ে ওঠা","prune — ডালপালা ছাঁটা","The gardener will ___ the rose bushes this week.","prune","The gardener will prune the rose bushes this week.","মালি এই সপ্তাহে গোলাপ ঝোপগুলো ছাঁটবেন।","prune অপ্রয়োজনীয় ডাল কেটে গাছের আকার ঠিক করা। ⚠️ ধারালো কাঁচি সাবধানে ধরো, বড় ডাল নিজে কাটতে যেও না।","bloom","sprout","blossom"},
{"ফুল ও বেড়ে ওঠা","watering can — পানি দেওয়ার ঝারি","Fill the ___ and water the flower pots.","watering can","Fill the watering can and water the flower pots.","ঝারিটা ভরে ফুলের টবগুলোতে পানি দাও।","watering can পানি দেওয়ার ঝারি; water ক্রিয়া হিসেবে পানি দেওয়া। irrigation সেচ Agriculture-তে আছে — সেটা মাঠের জন্য।","gardener","petal","sprout"},
{"ফুল ও বেড়ে ওঠা","flower pot — ফুলের টব","The rose plant grows in a clay ___.","flower pot","The rose plant grows in a clay flower pot.","গোলাপ চারাটি মাটির টবে বেড়ে উঠছে।","flower pot ফুলের টব; clay কাদামাটি, soil চাষের মাটি Agriculture-তে আছে। টবের নিচে পানি বেরোনোর ছিদ্র থাকলে root শিকড় পচে না (root Biology-তে)।","watering can","lawn","hedge"},
{"ফুল ও বেড়ে ওঠা","gardener — মালি, বাগানী","The ___ waters the plants and cuts the grass.","gardener","The gardener waters the plants and cuts the grass.","মালি গাছে পানি দেন ও ঘাস কাটেন।","gardener বাগানের মালি; farmer কৃষক Agriculture-তে আছে — farmer মাঠে ফসল ফলান, gardener বাগান দেখাশোনা করেন।","farmer","bloom","petal"},
{"পার্ক ও খেলার জায়গা","park — পার্ক, উদ্যান","Families walk and children play in the ___ in the evening.","park","Families walk and children play in the park in the evening.","সন্ধ্যায় পরিবার হাঁটে ও শিশুরা পার্কে খেলে।","park সবার জন্য খোলা বড় উদ্যান; garden ছোট বাগান। ক্রিয়া park মানে গাড়ি রাখা — প্রসঙ্গ দেখে অর্থ বুঝো।","bench","fence","path"},
{"পার্ক ও খেলার জায়গা","bench — বেঞ্চ, বসার আসন","We sat on a ___ under the big tree.","bench","We sat on a bench under the big tree.","আমরা বড় গাছের নিচে একটি বেঞ্চে বসলাম।","bench লম্বা বসার আসন; tree গাছ MainActivity-র Nature কার্ডে আছে, shade ছায়া সেই কার্ডের বাক্যেই আছে।","fountain","fence","hedge"},
{"পার্ক ও খেলার জায়গা","playground — খেলার মাঠ","The school ___ has swings and slides.","playground","The school playground has swings and slides.","স্কুলের খেলার মাঠে দোলনা ও স্লাইড আছে।","playground শিশুদের খেলার জায়গা; play + ground।","bench","path","fence"},
{"পার্ক ও খেলার জায়গা","swing — দোলনা; দোল খাওয়া","The little girl laughed on the ___.","swing","The little girl laughed on the swing.","ছোট্ট মেয়েটি দোলনায় হেসে উঠল।","swing দোলনা, ক্রিয়া হিসেবে দোল খাওয়া বা দোলানো। ⚠️ চলন্ত দোলনার সামনে-পেছনে দাঁড়িও না, চলন্ত অবস্থায় লাফ দিও না।","fountain","fence","path"},
{"পার্ক ও খেলার জায়গা","slide — স্লাইড, পিছলে নামার খেলনা","Children climb the steps and come down the ___.","slide","Children climb the steps and come down the slide.","শিশুরা সিঁড়ি বেয়ে উঠে স্লাইড দিয়ে নেমে আসে।","slide স্লাইড, ক্রিয়া হিসেবে পিছলে নামা। ⚠️ স্লাইড বেয়ে উল্টো উঠো না, নিচে কেউ থাকলে নামো না।","swing","bench","park"},
{"পার্ক ও খেলার জায়গা","fountain — ফোয়ারা","Water rises and falls in the ___ at the centre of the park.","fountain","Water rises and falls in the fountain at the centre of the park.","পার্কের মাঝখানের ফোয়ারায় পানি ওঠে ও পড়ে।","fountain ফোয়ারা; pond পুকুর Ocean, River & Water-এ আছে। ⚠️ ফোয়ারার পানি খেও না, ভেজা ধারে পা পিছলে যেতে পারে।","pond","bench","fence"},
{"পার্ক ও খেলার জায়গা","path — পথ, সরু রাস্তা","A narrow ___ leads through the garden to the gate.","path","A narrow path leads through the garden to the gate.","একটি সরু পথ বাগানের মধ্য দিয়ে গেটের দিকে গেছে।","path হাঁটার সরু পথ; road বড় রাস্তা। leads to মানে পৌঁছে দেয়।","fence","bench","fountain"},
{"পার্ক ও খেলার জায়গা","fence — বেড়া","A wooden ___ keeps goats out of the garden.","fence","A wooden fence keeps goats out of the garden.","কাঠের বেড়া ছাগলকে বাগান থেকে দূরে রাখে।","fence কাঠ, তার বা লোহার বেড়া; hedge জীবন্ত ঝোপের বেড়া। ⚠️ কাঁটাতারের বেড়ায় হাত দিও না।","bench","path","fountain"}
}; }
  // v11.44.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🌳 ‘Garden, Plants & Park English’-এ (শব্দভাণ্ডার/টুলস থেকে) বাগান, গাছপালা ও পার্কের ইংরেজি শব্দ — বাগান ও গাছপালা (garden, plant, grass, bush, hedge, lawn, sapling, vine), ফুল ও বেড়ে ওঠা (blossom, petal, bloom, sprout, prune, watering can, flower pot, gardener) ও পার্ক ও খেলার জায়গা (park, bench, playground, swing, slide, fountain, path, fence) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; garden ছোট বাগান কিন্তু orchard ফলের বাগান আর plantation বড় আবাদি বাগান, plant গাছপালা আবার রোপণ করাও কিন্তু tree বড় গাছ, grass ঘাস কিন্তু lawn কাটা ঘাসের চত্বর, bush ঝোপ কিন্তু hedge সারি করে কাটা ঝোপের বেড়া আর fence কাঠ-তারের বেড়া, sapling চারা কিন্তু seed বীজ, vine লতা, blossom গাছের মুকুল-ফুল কিন্তু flower সাধারণ ফুল আর petal পাপড়ি, in full bloom পুরোপুরি ফোটা, sprout অঙ্কুর কিন্তু germination অঙ্কুরোদ্‌গমের প্রক্রিয়া, prune ডাল ছাঁটা, watering can ঝারি, flower pot টব, gardener মালি কিন্তু farmer মাঠের কৃষক, park বড় উদ্যান কিন্তু ক্রিয়া park গাড়ি রাখা, bench বেঞ্চ, playground খেলার মাঠ, swing দোলনা আবার দোল খাওয়াও, slide স্লাইড আবার পিছলে নামাও, fountain ফোয়ারা কিন্তু pond পুকুর, path সরু হাঁটার পথ কিন্তু road বড় রাস্তা; ⚠️ নিরাপত্তা: চলন্ত দোলনার সামনে-পেছনে দাঁড়িও না ও লাফ দিও না, স্লাইডে উল্টো উঠো না ও নিচে কেউ থাকলে নামো না, ফোয়ারার পানি খেও না, কাঁটাতারের বেড়ায় হাত দিও না, ডাল ছাঁটার ধারালো কাঁচি সাবধানে ধরো — এটা শব্দ শেখার কার্ড, বাগান করা বা খেলার নিরাপত্তার পুরো গাইড নয়; tree/butterfly/bee MainActivity-র Nature-এ, flower/leaf/root/stem/seed/germination Biology-তে, soil/orchard/plantation/weed/fertilizer/compost/pesticide/farmer Agriculture-তে, forest Environment-এ, branch Finance-এ, shovel Tools-এ, pond Ocean-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সব গাছপালার নাম নয়)\\n"+CityBuildingsEnglishData.t(0), // v11.45.0: City & Buildings English তথ্য chain
"বাগান-পার্কের ইংরেজি তিন দলে শেখো: বাগান ও গাছপালা (garden, plant, grass, bush, hedge, lawn, sapling, vine), ফুল ও বেড়ে ওঠা (blossom, petal, bloom, sprout, prune, watering can, flower pot, gardener) আর পার্ক ও খেলার জায়গা (park, bench, playground, swing, slide, fountain, path, fence)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: garden বাগান, park পার্ক; grass ঘাস, lawn ঘাসের চত্বর; hedge ঝোপের বেড়া, fence কাঠের বেড়া। ⚠️ চলন্ত দোলনার সামনে দাঁড়িও না, স্লাইডে উল্টো উঠো না। tree, flower, leaf, seed অন্য জায়গায় আছে। এটা সবচেয়ে দরকারি ২৪টাই, সব গাছপালার নাম নয়।",
"🌳 সবগুলো ঠিক! বাগান-পার্কের কথা ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: garden বাগান, park পার্ক; grass ঘাস, lawn ঘাসের চত্বর; bush ঝোপ, hedge ঝোপের বেড়া, fence কাঠের বেড়া; blossom মুকুল, petal পাপড়ি; gardener মালি, farmer কৃষক; swing দোলনা, slide স্লাইড।",
"বাগান ও গাছপালা",
"ফুল ও বেড়ে ওঠা",
"পার্ক ও খেলার জায়গা",
"gardenPlantsParkEnglishQuizBest",
"gardenPlantsParkEnglishQuery",
"gardenPlantsParkEnglishFilter",
"garden, plant, park, swing + কুইজ",
"🌳 Garden, Plants & Park English — বাগান-পার্কের ইংরেজি শেখো",
"Garden Plants and Park English শেখো ও কুইজ খেলো",
"🌳 Garden, Plants & Park English শেখো",
"🌳 Garden, Plants & Park English শেখো ও কুইজ খেলো",
"🌳 Garden, Plants & Park English কুইজ — ফল ",
"  🌳 Garden, Plants & Park English",
"🌳 বাগান-পার্কের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Garden Plants and Park English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: garden, plant, park",
"খোঁজা ও filter ছেড়ে সব Garden, Plants & Park English কার্ড দেখাও",
"দেখানো Garden, Plants & Park English কার্ডের তালিকা কপি করো",
"🌳 Garden, Plants & Park English — ",
"Garden, Plants & Park English (",
"Garden, Plants & Park English: ",
"Garden, Plants & Park English",
"নোটে সেভ হয়েছে 🌳",
"garden-plants-park-english-list",
"garden-plants-park-english",
"english,vocabulary,garden,plants,park,study"
  }[i];}
}
