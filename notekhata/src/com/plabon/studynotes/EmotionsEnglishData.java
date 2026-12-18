package com.plabon.studynotes;

// v11.8.0: Emotions / Feelings English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class EmotionsEnglishData {
  static String[][] data(){return new String[][]{
{"খুশি ও ভালো লাগা","happy — খুশি","I passed the exam, so I am very ____.","happy","I passed the exam, so I am very happy.","আমি পরীক্ষায় পাস করেছি, তাই খুব খুশি।","অনুভূতির আগে be verb: I am happy / I feel happy। বিপরীত sad।","sad","angry","tired"},
{"খুশি ও ভালো লাগা","glad — আনন্দিত (খবর শুনে)","I am ____ to hear that you are well again.","glad","I am glad to hear that you are well again.","তুমি আবার সুস্থ হয়েছ শুনে আমি আনন্দিত।","glad সাধারণত কোনো খবরে খুশি বোঝায়: glad to hear / glad to see you। happy-র কাছাকাছি অর্থ।","sad","afraid","hungry"},
{"খুশি ও ভালো লাগা","excited — উত্তেজিত/উৎসাহী","Tomorrow is our picnic. I am so ____ that I cannot wait!","excited","Tomorrow is our picnic. I am so excited that I cannot wait!","আগামীকাল আমাদের পিকনিক। আমি এতই উৎসাহী যে অপেক্ষা করতে পারছি না!","মানুষের অনুভূতি excited, জিনিস/ঘটনা exciting: I am excited, the picnic is exciting। এই জোড়াটা সবচেয়ে বেশি গুলায়।","bored","sleepy","angry"},
{"খুশি ও ভালো লাগা","proud — গর্বিত","My son won first prize. I am ____ of him.","proud","My son won first prize. I am proud of him.","আমার ছেলে প্রথম পুরস্কার পেয়েছে। আমি তাকে নিয়ে গর্বিত।","proud-এর পরে of: proud of him / proud of you। proud for বলা হয় না।","afraid","tired","shy"},
{"খুশি ও ভালো লাগা","grateful — কৃতজ্ঞ","You helped me a lot. I am ____ to you.","grateful","You helped me a lot. I am grateful to you.","তুমি আমাকে অনেক সাহায্য করেছ। আমি তোমার কাছে কৃতজ্ঞ।","grateful to + মানুষ, grateful for + জিনিস/সাহায্য: grateful to you, grateful for your help।","angry","lonely","confused"},
{"খুশি ও ভালো লাগা","calm — শান্ত/স্থির","Do not panic. Stay ____ and think slowly.","calm","Do not panic. Stay calm and think slowly.","আতঙ্কিত হয়ো না। শান্ত থাকো আর ধীরে ভাবো।","calm মানে মন স্থির, উত্তেজনা নেই। বিপরীত nervous / panicky। Keep calm-ও বলা হয়।","excited","nervous","hungry"},
{"খুশি ও ভালো লাগা","relaxed — আরামে/চাপমুক্ত","After a long bath, I feel ____ and fresh.","relaxed","After a long bath, I feel relaxed and fresh.","লম্বা গোসলের পর আমি আরাম আর সতেজ বোধ করছি।","relaxed মানে চাপ ছেড়ে আরামে থাকা। calm মনের স্থিরতা, relaxed শরীর-মনের আরাম — দুটো কাছাকাছি।","worried","thirsty","sad"},
{"খুশি ও ভালো লাগা","cheerful — হাসিখুশি","She always smiles and laughs. She is a ____ girl.","cheerful","She always smiles and laughs. She is a cheerful girl.","সে সবসময় হাসে। সে হাসিখুশি মেয়ে।","cheerful স্বভাবের বর্ণনা — সবসময় হাসিখুশি। happy সেই মুহূর্তের খুশি।","lonely","angry","sleepy"},
{"দুঃখ ও খারাপ লাগা","sad — দুঃখিত/মন খারাপ","My friend moved to another town. I feel ____ without him.","sad","My friend moved to another town. I feel sad without him.","আমার বন্ধু অন্য শহরে চলে গেছে। তাকে ছাড়া মন খারাপ লাগে।","sad-এর বিপরীত happy। মন খারাপে feel sad / be sad দুটোই চলে।","cheerful","proud","hungry"},
{"দুঃখ ও খারাপ লাগা","angry — রাগান্বিত","He broke my pen on purpose, so I am ____ with him.","angry","He broke my pen on purpose, so I am angry with him.","সে ইচ্ছে করে আমার কলম ভেঙেছে, তাই আমি তার ওপর রাগান্বিত।","মানুষের ওপর রাগ angry with, ঘটনায় angry about: angry with him, angry about the delay।","grateful","calm","sleepy"},
{"দুঃখ ও খারাপ লাগা","afraid — ভীত/ভয় পাওয়া","The little boy is ____ of the dark.","afraid","The little boy is afraid of the dark.","ছোট ছেলেটা অন্ধকারে ভয় পায়।","afraid of + যেটাতে ভয়: afraid of the dark / of dogs। scared-ও একই অর্থে চলে।","proud","glad","thirsty"},
{"দুঃখ ও খারাপ লাগা","worried — চিন্তিত","Mother is ____ about my fever.","worried","Mother is worried about my fever.","মা আমার জ্বর নিয়ে চিন্তিত।","worried about + চিন্তার বিষয়। worry ক্রিয়া: Do not worry (চিন্তা কোরো না)।","excited","cheerful","relaxed"},
{"দুঃখ ও খারাপ লাগা","nervous — ঘাবড়ানো/নার্ভাস","My hands are shaking before the viva. I feel ____.","nervous","My hands are shaking before the viva. I feel nervous.","ভাইভার আগে আমার হাত কাঁপছে। ঘাবড়ে যাচ্ছি।","পরীক্ষা/মঞ্চের আগের ঘাবড়ানো nervous। worried সাধারণ চিন্তা, nervous শরীরে টের পাওয়া অস্থিরতা।","relaxed","proud","hungry"},
{"দুঃখ ও খারাপ লাগা","disappointed — হতাশ","The match was cancelled, so we were ____.","disappointed","The match was cancelled, so we were disappointed.","খেলাটা বাতিল হয়ে গেল, তাই আমরা হতাশ হলাম।","আশা ভাঙলে disappointed। ঘটনাটা disappointing, মানুষের অনুভূতি disappointed — excited/exciting-এর মতোই জোড়া।","grateful","cheerful","confident"},
{"দুঃখ ও খারাপ লাগা","lonely — একাকী (মন খারাপে)","Everyone went home and I was alone. I felt ____.","lonely","Everyone went home and I was alone. I felt lonely.","সবাই বাড়ি চলে গেল আর আমি একা রইলাম। একাকী লাগল।","alone মানে শুধু একা থাকা, lonely মানে একা থেকে মন খারাপ। একা থাকলেই lonely নয়।","cheerful","excited","thirsty"},
{"দুঃখ ও খারাপ লাগা","upset — মন খারাপ/বিচলিত","She lost her notebook and was very ____.","upset","She lost her notebook and was very upset.","সে তার খাতা হারিয়ে খুব মন খারাপ করল।","upset মানে কোনো ঘটনায় মন খারাপ/বিচলিত — sad আর angry দুটোরই ছোঁয়া থাকতে পারে।","glad","calm","confident"},
{"শরীর ও মনের অবস্থা","tired — ক্লান্ত","I walked ten kilometres and my legs hurt. I am very ____.","tired","I walked ten kilometres and my legs hurt. I am very tired.","আমি দশ কিলোমিটার হেঁটেছি আর পা ব্যথা করছে। খুব ক্লান্ত।","শারীরিক ক্লান্তি tired। tired of মানে কোনো কিছুতে বিরক্ত/হাঁপিয়ে ওঠা: tired of waiting।","hungry","shy","proud"},
{"শরীর ও মনের অবস্থা","sleepy — ঘুমঘুম","It is midnight and my eyes are closing. I am ____.","sleepy","It is midnight and my eyes are closing. I am sleepy.","মধ্যরাত হয়ে গেছে আর চোখ বুজে আসছে। ঘুম পাচ্ছে।","sleepy মানে ঘুম পাওয়া, tired মানে ক্লান্তি — ক্লান্ত হলেও ঘুম নাও পেতে পারে।","hungry","confident","angry"},
{"শরীর ও মনের অবস্থা","hungry — ক্ষুধার্ত","My stomach is empty; I have not eaten since morning. I am ____.","hungry","My stomach is empty; I have not eaten since morning. I am hungry.","পেট খালি; সকাল থেকে খাইনি। ক্ষুধা পেয়েছে।","I am hungry — এখানে be verb লাগে, I have hungry বলা হয় না।","sleepy","shy","calm"},
{"শরীর ও মনের অবস্থা","thirsty — তৃষ্ণার্ত","My mouth is dry after running. I am ____.","thirsty","My mouth is dry after running. I am thirsty.","দৌড়ের পর মুখ শুকিয়ে গেছে। পিপাসা পেয়েছে।","পানির পিপাসা thirsty, খাবারের ক্ষুধা hungry। I am thirsty — be verb লাগে।","sleepy","bored","shy"},
{"শরীর ও মনের অবস্থা","bored — বিরক্ত/একঘেয়ে লাগা","This lesson is so dull that I feel ____.","bored","This lesson is so dull that I feel bored.","পাঠটা এতই নীরস যে একঘেয়ে লাগছে।","মানুষ bored, জিনিস boring: I am bored, the lesson is boring। I am boring মানে আমি নিজেই বিরক্তিকর — সাবধান!","excited","grateful","confident"},
{"শরীর ও মনের অবস্থা","confused — বিভ্রান্ত/গুলিয়ে যাওয়া","The instructions are not clear, so I am ____.","confused","The instructions are not clear, so I am confused.","নির্দেশনাগুলো স্পষ্ট নয়, তাই গুলিয়ে যাচ্ছি।","মানুষ confused, জিনিস confusing: I am confused, the instructions are confusing।","confident","relaxed","cheerful"},
{"শরীর ও মনের অবস্থা","shy — লাজুক","He does not talk to new people; he is very ____.","shy","He does not talk to new people; he is very shy.","সে নতুন মানুষের সঙ্গে কথা বলে না; সে খুব লাজুক।","shy স্বভাবের লাজুকতা। বিপরীত confident / outgoing।","cheerful","confident","angry"},
{"শরীর ও মনের অবস্থা","confident — আত্মবিশ্বাসী","I practised well, so I feel ____ about the exam.","confident","I practised well, so I feel confident about the exam.","ভালো অনুশীলন করেছি, তাই পরীক্ষা নিয়ে আত্মবিশ্বাসী বোধ করছি।","confident about + বিষয়। বিপরীত nervous / shy। নাম confidence (আত্মবিশ্বাস)।","nervous","confused","lonely"}
}; }
  // v11.8.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 😊 ‘Emotions / Feelings English’-এ (শব্দভাণ্ডার/টুলস থেকে) অনুভূতি ও মনের অবস্থার ইংরেজি — খুশি ও ভালো লাগা (happy, glad, excited, proud, grateful, calm, relaxed, cheerful), দুঃখ ও খারাপ লাগা (sad, angry, afraid, worried, nervous, disappointed, lonely, upset) ও শরীর ও মনের অবস্থা (tired, sleepy, hungry, thirsty, bored, confused, shy, confident) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে পরিস্থিতি দেখে ঠিক অনুভূতির শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; মানুষের অনুভূতিতে -ed আর জিনিসের বর্ণনায় -ing — I am excited/bored/confused/disappointed কিন্তু the game is exciting, the lesson is boring/confusing/disappointing; proud of, grateful to মানুষের ক্ষেত্রে আর grateful for জিনিসে, angry with মানুষে আর angry about ঘটনায়, afraid of, worried about, confident about; alone শুধু একা থাকা কিন্তু lonely একা থেকে মন খারাপ, tired ক্লান্তি কিন্তু sleepy ঘুম পাওয়া, hungry ক্ষুধা আর thirsty পিপাসা দুটোতেই I am লাগে — এটা সবচেয়ে দরকারি ২৪টাই, অনুভূতির সব শব্দ নয়)\n"+OppositesEnglishData.t(0), // v11.9.0: Opposites তথ্য chain
"অনুভূতি বলতে গিয়ে সবচেয়ে বেশি গুলায় -ed আর -ing: I am excited (আমি উৎসাহী), কিন্তু the game is exciting (খেলাটা উত্তেজনাপূর্ণ) — মানুষের অনুভূতিতে -ed, জিনিসের বর্ণনায় -ing। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: খুশি ও ভালো লাগা (happy, glad, excited, proud, grateful, calm, relaxed, cheerful), দুঃখ ও খারাপ লাগা (sad, angry, afraid, worried, nervous, disappointed, lonely, upset) আর শরীর ও মনের অবস্থা (tired, sleepy, hungry, thirsty, bored, confused, shy, confident)। কুইজে পরিস্থিতি পড়ে ঠিক অনুভূতির শব্দটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: proud of him; grateful to you কিন্তু grateful for your help; angry with him কিন্তু angry about the delay; afraid of the dark; worried about, confident about; alone = শুধু একা, lonely = একা থেকে মন খারাপ; tired = ক্লান্ত, sleepy = ঘুম পাচ্ছে; I am hungry / I am thirsty — দুটোতেই be verb লাগে; I am bored মানে আমার একঘেয়ে লাগছে, I am boring মানে আমি নিজে বিরক্তিকর। এটা সবচেয়ে দরকারি ২৪টাই — অনুভূতির সব শব্দ এখানে নেই।",
"🎉 সবগুলো ঠিক! অনুভূতি এখন ইংরেজিতে বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: মানুষের অনুভূতিতে -ed (excited, bored, confused, disappointed), জিনিসের বর্ণনায় -ing (exciting, boring, confusing, disappointing); proud of, afraid of, worried about, confident about; grateful to মানুষে, grateful for জিনিসে; angry with মানুষে, angry about ঘটনায়; alone শুধু একা, lonely মন খারাপসহ একা; tired ক্লান্ত, sleepy ঘুমঘুম।",
"খুশি ও ভালো লাগা",
"দুঃখ ও খারাপ লাগা",
"শরীর ও মনের অবস্থা",
"emotionsEnglishQuizBest",
"emotionsEnglishQuery",
"emotionsEnglishFilter",
"happy, excited, bored, tired + কুইজ",
"😊 Emotions English — happy, excited, bored শেখো",
"Emotions and Feelings English শেখো ও কুইজ খেলো",
"😊 Emotions শেখো",
"😊 Emotions English শেখো ও কুইজ খেলো",
"😊 Emotions কুইজ — ফল ",
"  😊 Emotions / Feelings",
"😊 পরিস্থিতি দেখে অনুভূতি বাছো কুইজ — ৫ প্রশ্ন",
"Emotions কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: happy, excited, bored, tired",
"খোঁজা ও filter ছেড়ে সব Emotions কার্ড দেখাও",
"দেখানো Emotions কার্ডের তালিকা কপি করো",
"😊 Emotions / Feelings English — ",
"Emotions English (",
"Emotions: ",
"Emotions English",
"নোটে সেভ হয়েছে 😊",
"emotions-english-list",
"emotions-english",
"english,vocabulary,emotions,feelings"
  }[i];}
}
