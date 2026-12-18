package com.plabon.studynotes;

// v11.6.0: Colours & Shapes English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
final class ColoursShapesData {
  static String[][] data(){return new String[][]{
{"মূল রং","red — লাল","The ripe tomato is bright ____.","red","The ripe tomato is bright red.","পাকা টমেটোটা উজ্জ্বল লাল।","red = লাল। গোলাপ, পাকা টমেটো, রক্ত — সবই red। read (পড়া, অতীত) শুনতে একই হলেও বানান আলাদা।","green","yellow","blue"},
{"মূল রং","blue — নীল","The clear sky above us is ____.","blue","The clear sky above us is blue.","আমাদের উপরের পরিষ্কার আকাশটা নীল।","blue = নীল। আকাশ আর সমুদ্রের রং। blew (বাতাস বইল) শুনতে একই, বানান আলাদা।","red","black","orange"},
{"মূল রং","green — সবুজ","After the rain, the field looks fresh and ____.","green","After the rain, the field looks fresh and green.","বৃষ্টির পরে মাঠটা সতেজ আর সবুজ দেখাচ্ছে।","green = সবুজ — ঘাস, পাতা, ধানক্ষেতের রং। বাংলাদেশের পতাকার বড় অংশটাও green।","yellow","brown","pink"},
{"মূল রং","yellow — হলুদ","The ripe banana turned ____.","yellow","The ripe banana turned yellow.","পাকা কলাটা হলুদ হয়ে গেল।","yellow = হলুদ। কাঁচা কলা green, পাকলে yellow — turned মানে রং বদলে গেল।","green","purple","white"},
{"মূল রং","black — কালো","She wrote the title with a ____ pen.","black","She wrote the title with a black pen.","সে কালো কলম দিয়ে শিরোনামটা লিখল।","black = কালো, white-এর বিপরীত। রঙের নাম noun-এর আগে বসে: a black pen।","white","red","golden"},
{"মূল রং","white — সাদা","Fresh snow on the hill is ____.","white","Fresh snow on the hill is white.","পাহাড়ের তাজা বরফ সাদা।","white = সাদা — বরফ, দুধ, কাগজের রং। black-এর বিপরীত জোড়া মনে রাখো।","black","grey","blue"},
{"মূল রং","orange — কমলা (রং ও ফল)","The sunset painted the sky ____.","orange","The sunset painted the sky orange.","সূর্যাস্ত আকাশটাকে কমলা রঙে রাঙিয়ে দিল।","orange একই সঙ্গে ফল আর তার রং — কমলা ফল থেকেই রঙের নাম। লাল-হলুদ মেশালে orange হয়।","purple","green","pink"},
{"মূল রং","pink — গোলাপি","She wore a ____ ribbon in her hair.","pink","She wore a pink ribbon in her hair.","সে চুলে গোলাপি ফিতা পরেছিল।","pink = গোলাপি — হালকা লাল। light red না বলে সাধারণত pink-ই বলা হয়।","red","brown","silver"},
{"আরও রং ও ছায়া","purple — বেগুনি","The brinjal in the basket is deep ____.","purple","The brinjal in the basket is deep purple.","ঝুড়ির বেগুনটা গাঢ় বেগুনি।","purple = বেগুনি — লাল আর নীল মেশালে হয়। deep purple মানে গাঢ় বেগুনি।","green","orange","yellow"},
{"আরও রং ও ছায়া","brown — বাদামি","The old wooden door is dark ____.","brown","The old wooden door is dark brown.","পুরনো কাঠের দরজাটা গাঢ় বাদামি।","brown = বাদামি — কাঠ, মাটি, চকলেটের রং। dark brown = গাঢ় বাদামি।","blue","pink","white"},
{"আরও রং ও ছায়া","grey — ধূসর (আমেরিকানে gray)","On a cloudy day, the sky turns ____.","grey","On a cloudy day, the sky turns grey.","মেঘলা দিনে আকাশ ধূসর হয়ে যায়।","grey = ধূসর, কালো-সাদার মাঝামাঝি। ব্রিটিশে grey, আমেরিকানে gray — দুটোই ঠিক।","golden","red","green"},
{"আরও রং ও ছায়া","golden — সোনালি","The ripe paddy field shone ____ in the sun.","golden","The ripe paddy field shone golden in the sun.","পাকা ধানক্ষেত রোদে সোনালি ঝলমল করছিল।","golden = সোনালি, সোনার মতো ঝকঝকে হলুদ। gold মানে সোনা (ধাতু), golden তার রং/আভা।","silver","black","purple"},
{"আরও রং ও ছায়া","silver — রুপালি","The moon looked ____ over the river.","silver","The moon looked silver over the river.","নদীর উপরে চাঁদটা রুপালি দেখাচ্ছিল।","silver = রুপালি, রুপোর মতো ঝকঝকে ধূসর-সাদা। grey-র সঙ্গে গুলিয়ো না — silver-এ ঝলক থাকে।","golden","brown","orange"},
{"আরও রং ও ছায়া","light blue — হালকা নীল","She chose a ____ scarf for the summer.","light blue","She chose a light blue scarf for the summer.","সে গ্রীষ্মের জন্য হালকা নীল ওড়না বেছে নিল।","হালকা ছায়া বোঝাতে light + রং: light blue, light green। light মানে এখানে আলো নয়, হালকা।","dark blue","deep blue","bright blue"},
{"আরও রং ও ছায়া","dark green — গাঢ় সবুজ","The mango leaves are ____.","dark green","The mango leaves are dark green.","আমগাছের পাতাগুলো গাঢ় সবুজ।","গাঢ় ছায়া বোঝাতে dark + রং: dark green, dark brown। light-এর বিপরীত dark।","light green","pale green","bright green"},
{"আরও রং ও ছায়া","colourful — রঙিন (আমেরিকানে colorful)","The fair was full of ____ balloons.","colourful","The fair was full of colourful balloons.","মেলাটা রঙিন বেলুনে ভরা ছিল।","colourful = অনেক রঙে ভরা, রঙিন। ব্রিটিশে colour/colourful, আমেরিকানে color/colorful।","colourless","plain","dark"},
{"আকার ও শেপ","circle — বৃত্ত / গোল","Draw a ____ around the right answer.","circle","Draw a circle around the right answer.","ঠিক উত্তরের চারপাশে একটা বৃত্ত আঁকো।","circle = বৃত্ত, পুরোপুরি গোল আকার। চাকা, থালা, পূর্ণিমার চাঁদ — circle-এর মতো।","square","triangle","rectangle"},
{"আকার ও শেপ","square — বর্গক্ষেত্র (চার বাহু সমান)","A chessboard is divided into small ____ boxes.","square","A chessboard is divided into small square boxes.","দাবার বোর্ড ছোট ছোট বর্গাকার ঘরে ভাগ করা।","square-এর চার বাহু সমান, চার কোণই সমকোণ। বাহু অসমান হলে সেটা rectangle।","rectangle","oval","diamond"},
{"আকার ও শেপ","triangle — ত্রিভুজ (তিন বাহু)","The warning sign is shaped like a ____.","triangle","The warning sign is shaped like a triangle.","সতর্ক চিহ্নটা ত্রিভুজের আকারের।","triangle = ত্রিভুজ — tri মানে তিন, তিন বাহু তিন কোণ। সড়কের সতর্ক চিহ্ন সাধারণত triangle।","circle","square","star"},
{"আকার ও শেপ","rectangle — আয়তক্ষেত্র","Most phone screens are shaped like a ____.","rectangle","Most phone screens are shaped like a rectangle.","বেশিরভাগ ফোনের পর্দা আয়তক্ষেত্রের আকারের।","rectangle-এর বিপরীত বাহু সমান, লম্বা বাহু ছোট বাহুর চেয়ে বড়। বই, দরজা, ফোনের পর্দা rectangle।","square","triangle","heart"},
{"আকার ও শেপ","oval — ডিম্বাকৃতি","An egg is not round; it is ____.","oval","An egg is not round; it is oval.","ডিম গোল নয়; এটা ডিম্বাকৃতি।","oval = ডিমের মতো লম্বাটে গোল। circle পুরো গোল, oval একদিকে লম্বা।","round","square","straight"},
{"আকার ও শেপ","star — তারা (পাঁচ কোণা আকার)","The child drew a five-pointed ____ on the card.","star","The child drew a five-pointed star on the card.","শিশুটা কার্ডে পাঁচ কোণা তারা আঁকল।","star আকাশের তারা, আবার পাঁচ কোণা আকারও। পতাকা আর স্টিকারে এই আকারটা দেখা যায়।","circle","diamond","triangle"},
{"আকার ও শেপ","heart — হৃদয় আকার","She cut the paper into a ____ shape for the card.","heart","She cut the paper into a heart shape for the card.","সে কার্ডের জন্য কাগজটা হৃদয় আকারে কাটল।","heart মানে হৃদয়, আবার ভালোবাসার চিহ্নের আকারটাও heart shape।","oval","star","square"},
{"আকার ও শেপ","round — গোল (আকার বর্ণনায়)","The ball is ____, so it rolls easily.","round","The ball is round, so it rolls easily.","বলটা গোল, তাই সহজে গড়িয়ে যায়।","round বিশেষণ — গোল আকারের। circle নাম (বৃত্ত), round বর্ণনা: a round ball, a round table।","flat","straight","square"}
}; }
  // v11.6.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🎨 ‘Colours & Shapes English’-এ (শব্দভাণ্ডার/টুলস থেকে) রং ও আকারের ইংরেজি — মূল রং (red, blue, green, yellow, black, white, orange, pink), আরও রং ও ছায়া (purple, brown, grey, golden, silver, light blue, dark green, colourful) ও আকার ও শেপ (circle, square, triangle, rectangle, oval, star, heart, round) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক রং বা আকারটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; orange ফলও রংও, pink মানে হালকা লাল, হালকা ছায়ায় light + রং আর গাঢ় ছায়ায় dark + রং, ব্রিটিশে grey/colourful আমেরিকানে gray/colorful, square-এর চার বাহু সমান কিন্তু rectangle-এর লম্বা বাহু বড়, circle বৃত্তের নাম আর round গোল আকারের বর্ণনা — এটা সবচেয়ে দরকারি ২৪টাই, সব রং-আকার নয়)\n"+GreetingsEnglishData.t(0), // v11.8.0: Greetings+Emotions তথ্য chain
"রং আর আকার — বর্ণনা দিতে গেলেই লাগে: পাকা টমেটো red, আকাশ blue, মাঠ green, আবার বল round আর ফোনের পর্দা rectangle। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড: মূল রং (red, blue, green, yellow, black, white, orange, pink), আরও রং ও ছায়া (purple, brown, grey, golden, silver, light blue, dark green, colourful) আর আকার ও শেপ (circle, square, triangle, rectangle, oval, star, heart, round)। কুইজে শূন্যস্থানসহ বাক্যে প্রসঙ্গ দেখে ঠিক রং বা আকারটা বাছতে হয় — 🔊 চাপলে শূন্যস্থানসহ বাক্যটাই শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: orange ফলের নামও, রঙের নামও; pink = হালকা লাল (light red সাধারণত বলা হয় না); হালকা ছায়ায় light + রং (light blue), গাঢ় ছায়ায় dark + রং (dark green); golden সোনালি আর silver রুপালি — দুটোতেই ঝলক থাকে, grey শুধু ধূসর; ব্রিটিশে grey/colour/colourful, আমেরিকানে gray/color/colorful; square-এর চার বাহুই সমান, rectangle-এর লম্বা বাহু ছোট বাহুর চেয়ে বড়; circle বৃত্তের নাম, round গোল আকারের বর্ণনা (a round ball); oval ডিমের মতো লম্বাটে গোল। এটা সবচেয়ে দরকারি ২৪টাই — সব রং আর আকার এখানে নেই।",
"🎉 সবগুলো ঠিক! রং আর আকার এখন ইংরেজিতে বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: orange ফলও রংও; pink হালকা লাল; হালকা ছায়ায় light + রং, গাঢ় ছায়ায় dark + রং; golden সোনালি, silver রুপালি, grey ধূসর (আমেরিকানে gray); square-এর চার বাহু সমান, rectangle-এর লম্বা বাহু বড়; circle বৃত্তের নাম, round গোলের বর্ণনা।",
"মূল রং",
"আরও রং ও ছায়া",
"আকার ও শেপ",
"coloursShapesQuizBest",
"coloursShapesQuery",
"coloursShapesFilter",
"red, blue, circle, square + কুইজ",
"🎨 Colours & Shapes English — red, blue, circle শেখো",
"Colours and Shapes English শেখো ও কুইজ খেলো",
"🎨 Colours & Shapes শেখো",
"🎨 Colours & Shapes English শেখো ও কুইজ খেলো",
"🎨 Colours কুইজ — ফল ",
"  🎨 Colours & Shapes",
"🎨 প্রসঙ্গ দেখে রং/আকার বাছো কুইজ — ৫ প্রশ্ন",
"Colours and Shapes কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: red, circle, golden, oval",
"খোঁজা ও filter ছেড়ে সব Colours কার্ড দেখাও",
"দেখানো Colours কার্ডের তালিকা কপি করো",
"🎨 Colours & Shapes English — ",
"Colours & Shapes English (",
"Colours: ",
"Colours & Shapes English",
"নোটে সেভ হয়েছে 🎨",
"colours-shapes-list",
"colours-shapes",
"english,vocabulary,colours,shapes"
  }[i];}
}
