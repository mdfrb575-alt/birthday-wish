package com.plabon.studynotes;

// v11.7.0: Greetings English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class GreetingsEnglishData {
  static String[][] data(){return new String[][]{
{"শুভেচ্ছা ও পরিচয়","Good morning — সুপ্রভাত","It is 8 a.m. You meet your teacher. Say: ____, teacher!","Good morning","Good morning, teacher!","সুপ্রভাত, শিক্ষক!","সকালে ঘুম থেকে ওঠা থেকে দুপুর ১২টা পর্যন্ত Good morning। জবাবেও একই: Good morning!","Good night","Good afternoon","Goodbye"},
{"শুভেচ্ছা ও পরিচয়","Good afternoon — শুভ অপরাহ্ণ","It is 3 p.m. You meet your uncle. Say: ____, uncle!","Good afternoon","Good afternoon, uncle!","শুভ অপরাহ্ণ, চাচা!","দুপুর ১২টা থেকে বিকেল/সন্ধ্যার আগ পর্যন্ত Good afternoon। সকালে বললে ভুল হবে।","Good morning","Good night","See you later"},
{"শুভেচ্ছা ও পরিচয়","Good evening — শুভ সন্ধ্যা","It is 7 p.m. You meet your neighbour. Say: ____!","Good evening","Good evening! How are you?","শুভ সন্ধ্যা! কেমন আছেন?","সন্ধ্যায় কারো সঙ্গে দেখা হলে Good evening। Good night দেখা হওয়ার শুভেচ্ছা নয় — ওটা বিদায়/ঘুমানোর সময়।","Good morning","Good night","Goodbye"},
{"শুভেচ্ছা ও পরিচয়","How are you? — কেমন আছো?","Hello, Rahim. ____?","How are you","Hello, Rahim. How are you?","হ্যালো রহিম। কেমন আছো?","কুশল জিজ্ঞেস করতে How are you? জবাব: I am fine, thank you. How old are you মানে বয়স কত — গুলিয়ো না।","How old are you","What is your name","Where are you from"},
{"শুভেচ্ছা ও পরিচয়","Nice to meet you — পরিচিত হয়ে খুশি হলাম","This is my friend, Saimon. — ____, Saimon.","Nice to meet you","Nice to meet you, Saimon.","তোমার সঙ্গে পরিচিত হয়ে খুশি হলাম, সাইমন।","প্রথম পরিচয়ে Nice to meet you বলা হয়। জবাবে: Nice to meet you too (আমিও খুশি হলাম)।","See you later","Good night","Take care"},
{"শুভেচ্ছা ও পরিচয়","What is your name? — তোমার নাম কী?","____? — My name is Plabon.","What is your name","What is your name? — My name is Plabon.","তোমার নাম কী? — আমার নাম প্লাবন।","নাম জিজ্ঞেসে What is your name? জবাব My name is... অথবা শুধু I am Plabon-ও চলে।","How are you","Where are you from","How old are you"},
{"শুভেচ্ছা ও পরিচয়","Where are you from? — তুমি কোথা থেকে এসেছ?","____? — I am from Netrokona.","Where are you from","Where are you from? — I am from Netrokona.","তুমি কোথা থেকে এসেছ? — আমি নেত্রকোণা থেকে এসেছি।","এলাকা/দেশ জানতে Where are you from? জবাব I am from + জায়গার নাম।","What is your name","How are you","What do you do"},
{"শুভেচ্ছা ও পরিচয়","I am fine, thank you — আমি ভালো আছি, ধন্যবাদ","How are you? — ____.","I am fine, thank you","How are you? — I am fine, thank you.","কেমন আছো? — আমি ভালো আছি, ধন্যবাদ।","How are you?-এর সাধারণ জবাব I am fine, thank you। শেষে And you? বলে ফিরতি জিজ্ঞেস করা ভদ্রতা।","I am ten years old","I am from Netrokona","My name is Plabon"},
{"ভদ্রতা ও ধন্যবাদ","please — অনুগ্রহ করে","____, open the window.","Please","Please, open the window.","অনুগ্রহ করে জানালাটা খোলো।","অনুরোধে please যোগ করলেই ভদ্র শোনায়: Open the window, please. আদেশের মতো শোনায় না।","Sorry","Excuse me","Goodbye"},
{"ভদ্রতা ও ধন্যবাদ","Thank you very much — অনেক ধন্যবাদ","Here is your book. — ____.","Thank you very much","Here is your book. — Thank you very much.","এই নাও তোমার বই। — অনেক ধন্যবাদ।","সাহায্য পেলে Thank you; বেশি কৃতজ্ঞতায় Thank you very much। শুধু Thanks-ও চলে বন্ধুদের মধ্যে।","Please","I am sorry","Excuse me"},
{"ভদ্রতা ও ধন্যবাদ","You're welcome — স্বাগতম (ধন্যবাদের জবাবে)","Thank you for your help. — ____.","You're welcome","Thank you for your help. — You're welcome.","তোমার সাহায্যের জন্য ধন্যবাদ। — স্বাগতম।","Thank you-র জবাব You're welcome। এখানে welcome মানে বাড়িতে স্বাগতম নয়, 'কিছু মনে কোরো না' ভাব।","Please","I am sorry","Good morning"},
{"ভদ্রতা ও ধন্যবাদ","Excuse me — মাফ করবেন (দৃষ্টি আকর্ষণে)","____, may I come in?","Excuse me","Excuse me, may I come in?","মাফ করবেন, আমি কি ভেতরে আসতে পারি?","কারো দৃষ্টি আকর্ষণে বা পাশ কাটাতে Excuse me। ভুলের জন্য দুঃখে I am sorry — দুটো আলাদা।","Thank you","Goodbye","You're welcome"},
{"ভদ্রতা ও ধন্যবাদ","I am sorry — আমি দুঃখিত","I am late for class. ____.","I am sorry","I am late for class. I am sorry.","ক্লাসে দেরি হয়ে গেল। আমি দুঃখিত।","ভুল/দেরির জন্য I am sorry। জবাবে শুনবে: That's all right / No problem।","Thank you","Please","Welcome"},
{"ভদ্রতা ও ধন্যবাদ","That's all right — ঠিক আছে (ক্ষমার জবাবে)","I am sorry. — ____.","That's all right","I am sorry. — That's all right.","আমি দুঃখিত। — ঠিক আছে, কোনো ব্যাপার না।","I am sorry-র জবাব That's all right বা No problem। Thank you-র জবাব কিন্তু You're welcome।","Please","Good night","How are you"},
{"ভদ্রতা ও ধন্যবাদ","May I...? — আমি কি ... পারি? (অনুমতি)","____ I use your pen?","May","May I use your pen?","আমি কি তোমার কলমটা ব্যবহার করতে পারি?","অনুমতি চাইতে May I...? সবচেয়ে ভদ্র। Can I...?-ও চলে, তবে May I বেশি আনুষ্ঠানিক।","Am","Are","Do"},
{"ভদ্রতা ও ধন্যবাদ","Could you help me, please? — সাহায্য করবে কি?","____ you help me, please?","Could","Could you help me, please?","তুমি কি অনুগ্রহ করে আমাকে সাহায্য করবে?","ভদ্র অনুরোধে Could you...? Can you...?-র চেয়ে নরম ও ভদ্র শোনায়।","Are","Is","Do"},
{"বিদায় ও শুভকামনা","Goodbye — বিদায়","____, see you tomorrow.","Goodbye","Goodbye, see you tomorrow.","বিদায়, আগামীকাল দেখা হবে।","বিদায় নিতে Goodbye; ঘনিষ্ঠদের মধ্যে শুধু Bye!-ও চলে। দেখা হওয়ার সময় Goodbye বলা যায় না।","Good morning","Welcome","Please"},
{"বিদায় ও শুভকামনা","See you later — পরে দেখা হবে","I have to go now. ____!","See you later","I have to go now. See you later!","আমাকে এখন যেতে হবে। পরে দেখা হবে!","আবার দেখা হবে বোঝাতে See you later; নির্দিষ্ট দিন জানা থাকলে See you tomorrow।","Nice to meet you","How are you","Thank you very much"},
{"বিদায় ও শুভকামনা","Good night — শুভরাত্রি","____, Mother. I am going to sleep.","Good night","Good night, Mother. I am going to sleep.","শুভরাত্রি, মা। আমি ঘুমাতে যাচ্ছি।","Good night শুধু বিদায়/ঘুমানোর সময়। সন্ধ্যায় দেখা হলে Good evening — এই জোড়াটা সবচেয়ে বেশি গুলায়।","Good evening","Good morning","Good afternoon"},
{"বিদায় ও শুভকামনা","Take care — নিজের খেয়াল রেখো","____ of yourself on the journey.","Take care","Take care of yourself on the journey.","যাত্রায় নিজের খেয়াল রেখো।","বিদায়ের সময় যত্নের কথা Take care (of yourself)। যাত্রা বা অসুস্থতায় বিশেষভাবে বলা হয়।","Good morning","Please","Welcome"},
{"বিদায় ও শুভকামনা","Have a nice day — দিনটা ভালো কাটুক","Goodbye! ____.","Have a nice day","Goodbye! Have a nice day.","বিদায়! দিনটা ভালো কাটুক।","দিনের বেলা বিদায়ে Have a nice day। রাতে বিদায়ে এর বদলে Good night।","Good night","I am sorry","Excuse me"},
{"বিদায় ও শুভকামনা","Good luck — শুভকামনা রইল","____ for your exam tomorrow!","Good luck","Good luck for your exam tomorrow!","আগামীকালের পরীক্ষার জন্য শুভকামনা রইল!","পরীক্ষা/খেলা/কাজের আগে Good luck! সফল হওয়ার পর বলতে হয় Congratulations।","Good evening","You're welcome","Please"},
{"বিদায় ও শুভকামনা","Happy birthday — জন্মদিনের শুভেচ্ছা","____ to you, Nayeem!","Happy birthday","Happy birthday to you, Nayeem!","জন্মদিনের শুভেচ্ছা তোমাকে, নাঈম!","জন্মদিনে Happy birthday (to you)! জবাবে Thank you। ঈদে Eid Mubarak একইভাবে বলা হয়।","Good luck","Goodbye","Welcome"},
{"বিদায় ও শুভকামনা","Congratulations — অভিনন্দন","You passed the exam! ____!","Congratulations","You passed the exam! Congratulations!","তুমি পরীক্ষায় পাস করেছ! অভিনন্দন!","সাফল্যের পর Congratulations! বহুবচন s-টা ভুলো না — Congratulation একা বলা হয় না।","I am sorry","Excuse me","Good night"}
}; }
  // v11.7.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 👋 ‘Greetings English’-এ (শব্দভাণ্ডার/টুলস থেকে) শুভেচ্ছা ও দৈনন্দিন কথার ইংরেজি — শুভেচ্ছা ও পরিচয় (Good morning, Good afternoon, Good evening, How are you?, Nice to meet you, What is your name?, Where are you from?, I am fine, thank you), ভদ্রতা ও ধন্যবাদ (please, Thank you very much, You're welcome, Excuse me, I am sorry, That's all right, May I...?, Could you help me, please?) ও বিদায় ও শুভকামনা (Goodbye, See you later, Good night, Take care, Have a nice day, Good luck, Happy birthday, Congratulations) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে পরিস্থিতি দেখে ঠিক শুভেচ্ছা/জবাবটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; সকালে Good morning, দুপুরের পর Good afternoon, সন্ধ্যায় দেখা হলে Good evening কিন্তু Good night শুধু বিদায়/ঘুমে, Thank you-র জবাব You're welcome আর I am sorry-র জবাব That's all right, দৃষ্টি আকর্ষণে Excuse me কিন্তু ভুলে I am sorry, অনুমতিতে May I...? আর ভদ্র অনুরোধে Could you...? — এটা সবচেয়ে দরকারি ২৪টাই, সব দৈনন্দিন কথা নয়)\n"+EmotionsEnglishData.t(0), // v11.8.0: Emotions তথ্য chain
"দেখা হলেই প্রথম কথা শুভেচ্ছা: সকালে Good morning, সন্ধ্যায় Good evening, বিদায়ে Goodbye আর ঘুমানোর আগে Good night। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: শুভেচ্ছা ও পরিচয় (Good morning, Good afternoon, Good evening, How are you?, Nice to meet you, What is your name?, Where are you from?, I am fine, thank you), ভদ্রতা ও ধন্যবাদ (please, Thank you very much, You're welcome, Excuse me, I am sorry, That's all right, May I...?, Could you help me, please?) আর বিদায় ও শুভকামনা (Goodbye, See you later, Good night, Take care, Have a nice day, Good luck, Happy birthday, Congratulations)। কুইজে পরিস্থিতি পড়ে ঠিক শুভেচ্ছা বা জবাবটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: সকালে Good morning, দুপুর ১২টার পর Good afternoon, সন্ধ্যায় দেখা হলে Good evening, কিন্তু Good night শুধু বিদায়/ঘুমানোর সময়; How are you?-র জবাব I am fine, thank you; প্রথম পরিচয়ে Nice to meet you; Thank you-র জবাব You're welcome, I am sorry-র জবাব That's all right; দৃষ্টি আকর্ষণে Excuse me, ভুলের জন্য I am sorry; অনুমতি চাইতে May I...?, ভদ্র অনুরোধে Could you...?; পরীক্ষার আগে Good luck, পাসের পর Congratulations। এটা সবচেয়ে দরকারি ২৪টাই — সব দৈনন্দিন কথা এখানে নেই।",
"🎉 সবগুলো ঠিক! শুভেচ্ছা আর দৈনন্দিন কথা এখন ইংরেজিতে বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: সকালে Good morning, দুপুরের পর Good afternoon, সন্ধ্যায় দেখা হলে Good evening, Good night শুধু বিদায়/ঘুমে; Thank you-র জবাব You're welcome, I am sorry-র জবাব That's all right; Excuse me দৃষ্টি আকর্ষণে, I am sorry ভুলে; অনুমতিতে May I...?, অনুরোধে Could you...?",
"শুভেচ্ছা ও পরিচয়",
"ভদ্রতা ও ধন্যবাদ",
"বিদায় ও শুভকামনা",
"greetingsEnglishQuizBest",
"greetingsEnglishQuery",
"greetingsEnglishFilter",
"Good morning, How are you + কুইজ",
"👋 Greetings English — Good morning, How are you শেখো",
"Greetings and Daily Conversation English শেখো ও কুইজ খেলো",
"👋 Greetings শেখো",
"👋 Greetings English শেখো ও কুইজ খেলো",
"👋 Greetings কুইজ — ফল ",
"  👋 Greetings English",
"👋 পরিস্থিতি দেখে শুভেচ্ছা বাছো কুইজ — ৫ প্রশ্ন",
"Greetings কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: Good morning, please, sorry, goodbye",
"খোঁজা ও filter ছেড়ে সব Greetings কার্ড দেখাও",
"দেখানো Greetings কার্ডের তালিকা কপি করো",
"👋 Greetings English — ",
"Greetings English (",
"Greetings: ",
"Greetings English",
"নোটে সেভ হয়েছে 👋",
"greetings-english-list",
"greetings-english",
"english,vocabulary,greetings,conversation"
  }[i];}
}
