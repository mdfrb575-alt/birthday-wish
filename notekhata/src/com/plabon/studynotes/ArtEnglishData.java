package com.plabon.studynotes;

// v11.36.0: Art English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// রং ও আকারের কার্ড Colours & Shapes-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; brush দাঁত মাজায় ছিল বলে রঙের তুলি paintbrush।
final class ArtEnglishData {
  static String[][] data(){return new String[][]{
{"শিল্পী ও সৃষ্টি","artist — শিল্পী","The ___ signed her name at the bottom of the painting.","artist","The artist signed her name at the bottom of the painting.","শিল্পী ছবিটার নিচে নিজের নাম সই করলেন।","artist যেকোনো শিল্পের শিল্পী; শুধু ছবি আঁকলে painter আরও নির্দিষ্ট।","painter","gallery","canvas"},
{"শিল্পী ও সৃষ্টি","painter — চিত্রশিল্পী, রংমিস্ত্রিও","The ___ mixed blue and white on the palette.","painter","The painter mixed blue and white on the palette.","চিত্রশিল্পী প্যালেটে নীল আর সাদা মেশালেন।","painter ছবি আঁকা শিল্পী, আবার দেয়ালে রং করা মিস্ত্রিও — প্রসঙ্গ দেখো।","artist","sketch","frame"},
{"শিল্পী ও সৃষ্টি","sketch — খসড়া আঁকা, স্কেচ","First draw a quick ___ in pencil.","sketch","First draw a quick sketch in pencil.","আগে পেনসিলে দ্রুত একটা খসড়া এঁকে নাও।","sketch দ্রুত খসড়া আঁকা; শেষ করা বিস্তারিত কাজ drawing/painting।","portrait","mural","easel"},
{"শিল্পী ও সৃষ্টি","portrait — প্রতিকৃতি, মুখের ছবি","She painted a ___ of her grandfather.","portrait","She painted a portrait of her grandfather.","সে তার দাদার প্রতিকৃতি এঁকেছিল।","portrait মানুষের মুখ/চেহারার ছবি; প্রকৃতির দৃশ্য landscape।","landscape","sketch","sculpture"},
{"শিল্পী ও সৃষ্টি","landscape — প্রাকৃতিক দৃশ্যের ছবি","The ___ shows a river, fields and a distant hill.","landscape","The landscape shows a river, fields and a distant hill.","প্রাকৃতিক দৃশ্যের ছবিটায় নদী, মাঠ আর দূরের পাহাড় দেখা যাচ্ছে।","landscape প্রকৃতির দৃশ্য, আবার সেই দৃশ্যের ছবিও; portrait-এর বিপরীত ধরন।","portrait","gallery","charcoal"},
{"শিল্পী ও সৃষ্টি","painting — চিত্রকর্ম, রং দিয়ে আঁকা ছবি","A large ___ of a boat hangs on the wall.","painting","A large painting of a boat hangs on the wall.","দেয়ালে নৌকার একটা বড় চিত্রকর্ম ঝুলছে।","painting রং দিয়ে আঁকা ছবি; paint রং/রং করা, painter যিনি আঁকেন।","drawing","sketch","palette"},
{"শিল্পী ও সৃষ্টি","drawing — অঙ্কন, পেনসিল/কলমে আঁকা ছবি","His ___ of the school building won a prize.","drawing","His drawing of the school building won a prize.","স্কুল ভবনের তার আঁকা ছবিটা পুরস্কার পেয়েছে।","drawing সাধারণত পেনসিল/কলমের রেখায় আঁকা; রঙের কাজ painting।","painting","mural","canvas"},
{"শিল্পী ও সৃষ্টি","illustration — বইয়ের ছবি, চিত্রণ","Each story in the book has a colourful ___.","illustration","Each story in the book has a colourful illustration.","বইয়ের প্রতিটা গল্পে রঙিন একটা করে ছবি আছে।","illustration লেখা বোঝাতে দেওয়া ছবি; যিনি আঁকেন illustrator।","portrait","exhibition","frame"},
{"উপকরণ ও মাধ্যম","canvas — ক্যানভাস, ছবি আঁকার কাপড়","The artist stretched a clean ___ on a wooden frame.","canvas","The artist stretched a clean canvas on a wooden frame.","শিল্পী কাঠের ফ্রেমে পরিষ্কার ক্যানভাস টানটান করে লাগালেন।","canvas ছবি আঁকার মোটা কাপড়; কাগজে আঁকলে paper-ই বলা হয়।","palette","easel","gallery"},
{"উপকরণ ও মাধ্যম","paintbrush — রঙের তুলি","Wash the ___ before you change the colour.","paintbrush","Wash the paintbrush before you change the colour.","রং বদলানোর আগে তুলিটা ধুয়ে নাও।","paintbrush রঙের তুলি; দাঁত মাজারটা toothbrush — brush একা বললেও প্রসঙ্গে বোঝা যায়।","easel","charcoal","frame"},
{"উপকরণ ও মাধ্যম","easel — ইজেল, ছবি রাখার স্ট্যান্ড","She put the canvas on an ___ and began to paint.","easel","She put the canvas on an easel and began to paint.","সে ক্যানভাসটা ইজেলে রেখে আঁকা শুরু করল।","easel আঁকার সময় canvas ধরে রাখা তিন-পায়া স্ট্যান্ড।","palette","canvas","mural"},
{"উপকরণ ও মাধ্যম","palette — প্যালেট, রং মেশানোর থালা","He squeezed red paint onto his ___.","palette","He squeezed red paint onto his palette.","সে প্যালেটে লাল রং চেপে বের করল।","palette রং মেশানোর থালা; আবার একজন শিল্পীর ব্যবহৃত রঙের সমষ্টিও palette।","paintbrush","easel","sketch"},
{"উপকরণ ও মাধ্যম","watercolour — জলরং (আমেরিকানে watercolor)","She painted the sky in soft ___.","watercolour","She painted the sky in soft watercolour.","সে আকাশটা নরম জলরঙে আঁকল।","watercolour পানিতে গোলা স্বচ্ছ রং; ব্রিটিশে -our, আমেরিকানে watercolor।","acrylic","charcoal","canvas"},
{"উপকরণ ও মাধ্যম","acrylic — অ্যাক্রিলিক রং","___ paint dries faster than oil paint.","acrylic","Acrylic paint dries faster than oil paint.","অ্যাক্রিলিক রং তেলরঙের চেয়ে তাড়াতাড়ি শুকায়।","acrylic পানিতে গোলা হলেও শুকালে পানিরোধী হয়; উচ্চারণ আ-ক্রিলিক।","watercolour","charcoal","palette"},
{"উপকরণ ও মাধ্যম","charcoal — কাঠকয়লা, চারকোল","He shaded the sketch with a stick of ___.","charcoal","He shaded the sketch with a stick of charcoal.","সে কাঠকয়লার কাঠি দিয়ে স্কেচটায় ছায়া দিল।","charcoal কাঠকয়লা দিয়ে কালো-ধূসর ছায়া আঁকা হয়; রান্নার কয়লাও charcoal।","acrylic","watercolour","easel"},
{"উপকরণ ও মাধ্যম","frame — ফ্রেম, ছবির চারপাশের কাঠামো","We bought a wooden ___ for the family photo.","frame","We bought a wooden frame for the family photo.","পারিবারিক ছবিটার জন্য আমরা কাঠের ফ্রেম কিনলাম।","frame ছবির কাঠামো; ক্রিয়া হিসেবে frame মানে কাঠামোয় বাঁধানোও।","canvas","gallery","portrait"},
{"প্রদর্শনী ও শিল্পরূপ","sculpture — ভাস্কর্য","A stone ___ of a horse stands at the gate.","sculpture","A stone sculpture of a horse stands at the gate.","ফটকে পাথরের ঘোড়ার একটা ভাস্কর্য দাঁড়িয়ে আছে।","sculpture খোদাই/গড়া ত্রিমাত্রিক শিল্প; যিনি গড়েন sculptor।","painting","mural","craft"},
{"প্রদর্শনী ও শিল্পরূপ","gallery — গ্যালারি, শিল্পকর্ম দেখার জায়গা","We visited an art ___ in Dhaka last Friday.","gallery","We visited an art gallery in Dhaka last Friday.","গত শুক্রবার আমরা ঢাকায় একটা শিল্পকলা গ্যালারিতে গিয়েছিলাম।","gallery শিল্পকর্ম প্রদর্শন/বিক্রির জায়গা; ফোনের ছবির অ্যালবামকেও gallery বলে।","exhibition","canvas","frame"},
{"প্রদর্শনী ও শিল্পরূপ","exhibition — প্রদর্শনী","The school ___ showed paintings by every class.","exhibition","The school exhibition showed paintings by every class.","স্কুল প্রদর্শনীতে প্রতিটা ক্লাসের ছবি দেখানো হয়েছিল।","exhibition নির্দিষ্ট সময়ের প্রদর্শনী অনুষ্ঠান; gallery সেই জায়গাটা।","gallery","masterpiece","canvas"},
{"প্রদর্শনী ও শিল্পরূপ","masterpiece — শ্রেষ্ঠ শিল্পকর্ম","Critics call this painting the artist's ___.","masterpiece","Critics call this painting the artist's masterpiece.","সমালোচকরা এই ছবিটাকে শিল্পীর শ্রেষ্ঠ শিল্পকর্ম বলেন।","masterpiece শিল্পীর সেরা কাজ; সব ভালো ছবিই masterpiece নয়।","artwork","sketch","exhibition"},
{"প্রদর্শনী ও শিল্পরূপ","mural — দেয়ালচিত্র","A colourful ___ covers the school wall.","mural","A colourful mural covers the school wall.","রঙিন একটা দেয়ালচিত্র স্কুলের দেয়াল জুড়ে আছে।","mural সরাসরি দেয়ালে আঁকা বড় ছবি; ফ্রেমে বাঁধানো ছবি painting।","portrait","landscape","palette"},
{"প্রদর্শনী ও শিল্পরূপ","calligraphy — ক্যালিগ্রাফি, সুন্দর হস্তলিপির শিল্প","She practises Arabic ___ with a bamboo pen.","calligraphy","She practises Arabic calligraphy with a bamboo pen.","সে বাঁশের কলম দিয়ে আরবি ক্যালিগ্রাফি অনুশীলন করে।","calligraphy অক্ষরকে শিল্পের মতো সুন্দর করে লেখা; সাধারণ হাতের লেখা handwriting।","illustration","drawing","craft"},
{"প্রদর্শনী ও শিল্পরূপ","artwork — শিল্পকর্ম (সাধারণ নাম)","Please do not touch the ___ in the gallery.","artwork","Please do not touch the artwork in the gallery.","অনুগ্রহ করে গ্যালারির শিল্পকর্মে হাত দেবেন না।","artwork যেকোনো শিল্পকর্মের সাধারণ নাম — painting, sculpture সবই artwork।","masterpiece","canvas","easel"},
{"প্রদর্শনী ও শিল্পরূপ","craft — হস্তশিল্প, কারুশিল্প","Nakshi kantha is a famous ___ of Bangladesh.","craft","Nakshi kantha is a famous craft of Bangladesh.","নকশি কাঁথা বাংলাদেশের বিখ্যাত হস্তশিল্প।","craft হাতে বানানো শিল্প; যিনি বানান craftsman/craftswoman, হাতে-বানানো handmade।","sculpture","calligraphy","gallery"}
}; }
  // v11.36.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🖌️ ‘Art English’-এ (শব্দভাণ্ডার/টুলস থেকে) ছবি আঁকা ও শিল্পকলার ইংরেজি শব্দ — শিল্পী ও সৃষ্টি (artist, painter, sketch, portrait, landscape, painting, drawing, illustration), উপকরণ ও মাধ্যম (canvas, paintbrush, easel, palette, watercolour, acrylic, charcoal, frame) ও প্রদর্শনী ও শিল্পরূপ (sculpture, gallery, exhibition, masterpiece, mural, calligraphy, artwork, craft) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; artist যেকোনো শিল্পী কিন্তু painter ছবি আঁকেন আবার দেয়ালে রংও করেন, sketch দ্রুত খসড়া কিন্তু drawing শেষ করা অঙ্কন আর painting রঙের চিত্রকর্ম, portrait মানুষের মুখ কিন্তু landscape প্রকৃতির দৃশ্য, illustration বইয়ের ছবি, canvas আঁকার কাপড়, paintbrush রঙের তুলি কিন্তু toothbrush দাঁত মাজার, easel canvas ধরা স্ট্যান্ড, palette রং মেশানোর থালা আবার শিল্পীর রঙের সমষ্টিও, watercolour জলরং (আমেরিকানে watercolor), acrylic শুকালে পানিরোধী, charcoal কাঠকয়লা, frame ছবির কাঠামো, sculpture ত্রিমাত্রিক ভাস্কর্য কিন্তু mural দেয়ালে আঁকা ছবি, gallery প্রদর্শনের জায়গা কিন্তু exhibition নির্দিষ্ট সময়ের প্রদর্শনী, masterpiece শিল্পীর সেরা কাজ কিন্তু artwork যেকোনো শিল্পকর্ম, calligraphy অক্ষরের শিল্প কিন্তু handwriting সাধারণ হাতের লেখা, craft হস্তশিল্প যেমন নকশি কাঁথা; রং ও আকারের কার্ড ‘Colours & Shapes English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, শিল্পকলার সব শব্দ নয়)\n"+FilmTheatreEnglishData.t(0), // v11.37.0: Film & Theatre English তথ্য chain
"ছবি আঁকা ও শিল্পকলার ইংরেজি তিন দলে শেখো: শিল্পী ও সৃষ্টি (artist, painter, sketch, portrait, landscape, painting, drawing, illustration), উপকরণ ও মাধ্যম (canvas, paintbrush, easel, palette, watercolour, acrylic, charcoal, frame) আর প্রদর্শনী ও শিল্পরূপ (sculpture, gallery, exhibition, masterpiece, mural, calligraphy, artwork, craft)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: portrait মানুষের মুখ, landscape প্রকৃতির দৃশ্য; sketch খসড়া, painting রঙের শেষ কাজ। রং ও আকার Colours & Shapes-এ আছে। এটা সবচেয়ে দরকারি ২৪টাই, শিল্পকলার সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! ছবি আঁকা ও শিল্পকলার শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: artist শিল্পী কিন্তু painter চিত্রশিল্পী, sketch খসড়া কিন্তু painting রঙের চিত্রকর্ম, portrait মুখের ছবি কিন্তু landscape প্রকৃতির দৃশ্য, gallery জায়গা কিন্তু exhibition প্রদর্শনী অনুষ্ঠান, masterpiece সেরা কাজ কিন্তু artwork যেকোনো শিল্পকর্ম।",
"শিল্পী ও সৃষ্টি",
"উপকরণ ও মাধ্যম",
"প্রদর্শনী ও শিল্পরূপ",
"artEnglishQuizBest",
"artEnglishQuery",
"artEnglishFilter",
"artist, sketch, canvas, gallery + কুইজ",
"🖌️ Art English — ছবি আঁকা ও শিল্পকলার ইংরেজি শেখো",
"Art English শেখো ও কুইজ খেলো",
"🖌️ Art English শেখো",
"🖌️ Art English শেখো ও কুইজ খেলো",
"🖌️ Art English কুইজ — ফল ",
"  🖌️ Art English",
"🖌️ শিল্পের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Art English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: artist, canvas, gallery",
"খোঁজা ও filter ছেড়ে সব Art English কার্ড দেখাও",
"দেখানো Art English কার্ডের তালিকা কপি করো",
"🖌️ Art English — ",
"Art English (",
"Art English: ",
"Art English",
"নোটে সেভ হয়েছে 🖌️",
"art-english-list",
"art-english",
"english,vocabulary,art,painting,drawing,study"
  }[i];}
}
