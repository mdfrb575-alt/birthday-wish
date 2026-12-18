package com.plabon.studynotes;

// v11.11.0: Action Verbs English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ActionVerbsData {
  static String[][] data(){return new String[][]{
{"দৈনন্দিন কাজ","eat — খাওয়া","I ____ rice and fish for lunch every day.","eat","I eat rice and fish for lunch every day.","আমি প্রতিদিন দুপুরে ভাত আর মাছ খাই।","অতীত ate, সম্পন্ন eaten: Yesterday I ate rice. খাবার খাওয়া eat, পানীয় drink।","drink","sleep","cook"},
{"দৈনন্দিন কাজ","drink — পান করা","Please ____ enough water in this heat.","drink","Please drink enough water in this heat.","এই গরমে দয়া করে যথেষ্ট পানি পান করো।","অতীত drank, সম্পন্ন drunk: He drank a glass of water. ওষুধ খাওয়াও take medicine, drink medicine নয় সাধারণত।","eat","wash","buy"},
{"দৈনন্দিন কাজ","sleep — ঘুমানো","Babies ____ for many hours a day.","sleep","Babies sleep for many hours a day.","শিশুরা দিনে অনেক ঘণ্টা ঘুমায়।","অতীত slept। ঘুমিয়ে পড়া fall asleep, ঘুমানো অবস্থা be asleep, ক্রিয়া sleep — তিনটা আলাদা।","wake up","clean","read"},
{"দৈনন্দিন কাজ","wake up — ঘুম থেকে ওঠা","I ____ at six every morning for school.","wake up","I wake up at six every morning for school.","স্কুলের জন্য আমি প্রতিদিন সকাল ছয়টায় ঘুম থেকে উঠি।","অতীত woke up। বিছানা ছেড়ে ওঠা get up — চোখ খুললেই wake up, বিছানা ছাড়লে get up।","sleep","sit down","listen"},
{"দৈনন্দিন কাজ","wash — ধোয়া","____ your hands with soap before eating.","Wash","Wash your hands with soap before eating.","খাওয়ার আগে সাবান দিয়ে হাত ধোও।","নিয়মিত অতীত washed। কাপড় ধোয়া wash clothes, গোসল করা take a bath/shower।","cook","clean","buy"},
{"দৈনন্দিন কাজ","cook — রান্না করা","My mother can ____ delicious fish curry.","cook","My mother can cook delicious fish curry.","আমার মা মজার মাছের তরকারি রান্না করতে পারেন।","রান্না করা cook, রাঁধুনি ব্যক্তিও cook (নাম)। চুলায় ফুটিয়ে রান্না boil, ভাজা fry।","eat","wash","clean"},
{"দৈনন্দিন কাজ","clean — পরিষ্কার করা","We ____ our classroom every Thursday.","clean","We clean our classroom every Thursday.","আমরা প্রতি বৃহস্পতিবার আমাদের শ্রেণিকক্ষ পরিষ্কার করি।","clean ক্রিয়া পরিষ্কার করা, বিশেষণ পরিষ্কার: a clean room। বিপরীত dirty।","cook","buy","drink"},
{"দৈনন্দিন কাজ","buy — কেনা","I want to ____ a new notebook from the shop.","buy","I want to buy a new notebook from the shop.","আমি দোকান থেকে একটা নতুন খাতা কিনতে চাই।","অতীত bought। কেনা buy, বেচা sell — দোকানদার sells, ক্রেতা buys।","sell","wash","sleep"},
{"পড়াশোনা ও যোগাযোগ","read — পড়া","She can ____ English stories without help.","read","She can read English stories without help.","সে সাহায্য ছাড়া ইংরেজি গল্প পড়তে পারে।","অতীতও বানানে read, কিন্তু উচ্চারণ red। জোরে পড়া read aloud, মনে মনে পড়া read silently।","write","listen","ask"},
{"পড়াশোনা ও যোগাযোগ","write — লেখা","Please ____ your name at the top of the page.","write","Please write your name at the top of the page.","দয়া করে পৃষ্ঠার ওপরে তোমার নাম লেখো।","অতীত wrote, সম্পন্ন written। কলমে লেখা write with a pen, খাতায় লেখা write in a notebook।","read","speak","learn"},
{"পড়াশোনা ও যোগাযোগ","listen — মন দিয়ে শোনা","____ to the teacher carefully.","Listen","Listen to the teacher carefully.","শিক্ষকের কথা মন দিয়ে শোনো।","listen-এর পরে to লাগে: listen to music। hear শুধু কানে আসা, listen মন দিয়ে শোনা।","speak","ask","teach"},
{"পড়াশোনা ও যোগাযোগ","speak — কথা বলা/বলা","Can you ____ English with your friends?","speak","Can you speak English with your friends?","তুমি কি বন্ধুদের সঙ্গে ইংরেজিতে কথা বলতে পারো?","অতীত spoke। ভাষা বলা speak English, কারো সঙ্গে কথা বলা speak to/with someone, সত্য বলা tell the truth।","listen","read","answer"},
{"পড়াশোনা ও যোগাযোগ","learn — শেখা","We ____ new words every day in this app.","learn","We learn new words every day in this app.","আমরা এই অ্যাপে প্রতিদিন নতুন শব্দ শিখি।","অতীত learned/learnt দুটোই চলে। নিজে শেখা learn, অন্যকে শেখানো teach।","teach","ask","write"},
{"পড়াশোনা ও যোগাযোগ","teach — শেখানো/পড়ানো","Our teacher ____ us mathematics very clearly.","teaches","Our teacher teaches us mathematics very clearly.","আমাদের শিক্ষক আমাদের খুব পরিষ্কারভাবে গণিত পড়ান।","he/she-এর পরে teaches। অতীত taught। teach someone something — মাঝে ব্যক্তি বসে।","learns","asks","reads"},
{"পড়াশোনা ও যোগাযোগ","ask — জিজ্ঞেস করা/চাওয়া","If you do not understand, ____ the teacher a question.","ask","If you do not understand, ask the teacher a question.","বুঝতে না পারলে শিক্ষককে একটা প্রশ্ন জিজ্ঞেস করো।","ask a question, ask for help। প্রশ্নের উত্তর দেওয়া answer — ask আর answer জোড়া।","answer","listen","speak"},
{"পড়াশোনা ও যোগাযোগ","answer — উত্তর দেওয়া","Please ____ my question in one sentence.","answer","Please answer my question in one sentence.","দয়া করে এক বাক্যে আমার প্রশ্নের উত্তর দাও।","answer-এর পরে সরাসরি question বসে, to লাগে না: answer the question। চিঠির উত্তর reply to a letter।","ask","learn","teach"},
{"চলাচল ও কাজ","run — দৌড়ানো","The children ____ in the field every afternoon.","run","The children run in the field every afternoon.","বাচ্চারা প্রতিদিন বিকেলে মাঠে দৌড়ায়।","অতীত ran, সম্পন্ন run। দ্রুত পায়ে চলা run, ধীরে হাঁটা walk।","walk","jump","climb"},
{"চলাচল ও কাজ","walk — হাঁটা","I ____ to school because it is near my house.","walk","I walk to school because it is near my house.","স্কুল বাড়ির কাছে বলে আমি হেঁটে স্কুলে যাই।","হেঁটে যাওয়া walk to, হাঁটতে বের হওয়া go for a walk। অতীত walked।","run","drive","ride"},
{"চলাচল ও কাজ","jump — লাফ দেওয়া","The frog can ____ from one leaf to another.","jump","The frog can jump from one leaf to another.","ব্যাঙটা এক পাতা থেকে আরেক পাতায় লাফ দিতে পারে।","লাফ দিয়ে পার হওয়া jump over: jump over the fence। অতীত jumped।","climb","swim","walk"},
{"চলাচল ও কাজ","swim — সাঁতার কাটা","He learned to ____ in the village pond.","swim","He learned to swim in the village pond.","সে গ্রামের পুকুরে সাঁতার কাটতে শিখেছিল।","অতীত swam, সম্পন্ন swum। পানিতে ভেসে থাকা float, ডুবে যাওয়া sink/drown।","jump","climb","run"},
{"চলাচল ও কাজ","climb — ওঠা/চড়া","Do not ____ that tall tree; it is dangerous.","climb","Do not climb that tall tree; it is dangerous.","ওই উঁচু গাছে উঠো না; এটা বিপজ্জনক।","গাছ/পাহাড়ে climb, সিঁড়ি দিয়ে ওঠা go up the stairs। অতীত climbed, b নীরব।","jump","swim","drive"},
{"চলাচল ও কাজ","drive — গাড়ি চালানো","My uncle can ____ a car very safely.","drive","My uncle can drive a car very safely.","আমার চাচা খুব নিরাপদে গাড়ি চালাতে পারেন।","অতীত drove, সম্পন্ন driven। গাড়ি/বাস drive, সাইকেল/ঘোড়া ride — যান অনুযায়ী বদলায়।","ride","walk","run"},
{"চলাচল ও কাজ","ride — চড়া (সাইকেল/ঘোড়া)","I ____ a bicycle to the market.","ride","I ride a bicycle to the market.","আমি সাইকেলে চড়ে বাজারে যাই।","অতীত rode, সম্পন্ন ridden। সাইকেল/মোটরসাইকেল/ঘোড়ায় ride, গাড়ি চালালে drive।","drive","climb","jump"},
{"চলাচল ও কাজ","play — খেলা","They ____ cricket in the school field.","play","They play cricket in the school field.","তারা স্কুলের মাঠে ক্রিকেট খেলে।","খেলার নামের আগে the নয়: play cricket/football। বাদ্যযন্ত্র বাজানোও play the guitar — ওখানে the লাগে।","run","swim","walk"}
}; }
  // v11.11.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🏃 ‘Action Verbs English’-এ (শব্দভাণ্ডার/টুলস থেকে) কাজের ক্রিয়ার ইংরেজি — দৈনন্দিন কাজ (eat, drink, sleep, wake up, wash, cook, clean, buy), পড়াশোনা ও যোগাযোগ (read, write, listen, speak, learn, teach, ask, answer) ও চলাচল ও কাজ (run, walk, jump, swim, climb, drive, ride, play) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে বাক্য দেখে ঠিক ক্রিয়াটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; eat-ate, drink-drank, sleep-slept, buy-bought, read অতীতেও বানানে read কিন্তু উচ্চারণ red, write-wrote, speak-spoke, teach-taught, run-ran, swim-swam, drive-drove, ride-rode, hear কানে আসা কিন্তু listen to মন দিয়ে শোনা, নিজে শেখা learn কিন্তু অন্যকে শেখানো teach, গাড়ি drive কিন্তু সাইকেল ride, খেলায় play cricket কিন্তু বাদ্যে play the guitar — এটা সবচেয়ে দরকারি ২৪টাই, সব ক্রিয়া নয়)\n"+QuestionWordsData.t(0), // v11.12.0: Question Words তথ্য chain
"কাজের ক্রিয়ায় সবচেয়ে বেশি গুলায় অনিয়মিত অতীত রূপ আর কাছাকাছি জোড়া: eat–ate, drink–drank, sleep–slept, buy–bought, write–wrote, speak–spoke, teach–taught, run–ran, swim–swam, drive–drove, ride–rode; read অতীতেও বানানে read, উচ্চারণ red। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: দৈনন্দিন কাজ (eat, drink, sleep, wake up, wash, cook, clean, buy), পড়াশোনা ও যোগাযোগ (read, write, listen, speak, learn, teach, ask, answer) আর চলাচল ও কাজ (run, walk, jump, swim, climb, drive, ride, play)। কুইজে বাক্য পড়ে ঠিক ক্রিয়াটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: hear শুধু কানে আসা, listen to মন দিয়ে শোনা; নিজে শেখা learn, অন্যকে শেখানো teach; গাড়ি চালানো drive, সাইকেলে চড়া ride; play cricket-এ the নেই, কিন্তু play the guitar-এ আছে। এটা সবচেয়ে দরকারি ২৪টাই — সব ক্রিয়া এখানে নেই।",
"🎉 সবগুলো ঠিক! দৈনন্দিন কাজের ক্রিয়া এখন ইংরেজিতে বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: eat–ate, drink–drank, buy–bought, teach–taught, run–ran, swim–swam; listen-এর পরে to, answer-এর পরে to নয়; learn নিজে শেখা, teach অন্যকে শেখানো; drive গাড়ি, ride সাইকেল।",
"দৈনন্দিন কাজ",
"পড়াশোনা ও যোগাযোগ",
"চলাচল ও কাজ",
"actionVerbsQuizBest",
"actionVerbsQuery",
"actionVerbsFilter",
"eat, read, run, teach + কুইজ",
"🏃 Action Verbs English — eat, read, run শেখো",
"Action Verbs English শেখো ও কুইজ খেলো",
"🏃 Action Verbs শেখো",
"🏃 Action Verbs English শেখো ও কুইজ খেলো",
"🏃 Action Verbs কুইজ — ফল ",
"  🏃 Action Verbs",
"🏃 বাক্য দেখে ক্রিয়া বাছো কুইজ — ৫ প্রশ্ন",
"Action Verbs কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: eat, read, swim, taught",
"খোঁজা ও filter ছেড়ে সব Action Verbs কার্ড দেখাও",
"দেখানো Action Verbs কার্ডের তালিকা কপি করো",
"🏃 Action Verbs English — ",
"Action Verbs English (",
"Action Verbs: ",
"Action Verbs English",
"নোটে সেভ হয়েছে 🏃",
"action-verbs-list",
"action-verbs",
"english,vocabulary,verbs,action"
  }[i];}
}
