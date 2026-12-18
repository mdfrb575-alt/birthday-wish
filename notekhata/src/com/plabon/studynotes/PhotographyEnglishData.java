package com.plabon.studynotes;

// v11.39.0: Photography English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// album Music-এ, portrait/frame/gallery Art-এ আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি; image/picture নতুন।
final class PhotographyEnglishData {
  static String[][] data(){return new String[][]{
{"ক্যামেরা ও সরঞ্জাম","photography — আলোকচিত্র, ছবি তোলার শিল্প","She learnt ___ from her uncle and now takes pictures of birds.","photography","She learnt photography from her uncle and now takes pictures of birds.","সে তার চাচার কাছে আলোকচিত্র শিখেছে, এখন পাখির ছবি তোলে।","photography ছবি তোলার শিল্প/কাজ; একটা ছবি photograph, যিনি তোলেন photographer।","camera","lens","tripod"},
{"ক্যামেরা ও সরঞ্জাম","camera — ক্যামেরা","Hold the ___ steady with both hands.","camera","Hold the camera steady with both hands.","দুই হাতে ক্যামেরাটা স্থির করে ধরো।","camera ছবি তোলার যন্ত্র; take a photo/picture বলা হয়, make নয়।","photograph","flash","shutter"},
{"ক্যামেরা ও সরঞ্জাম","photograph — আলোকচিত্র, তোলা ছবি","This old ___ shows my grandfather as a boy.","photograph","This old photograph shows my grandfather as a boy.","এই পুরনো আলোকচিত্রে আমার দাদাকে ছোট ছেলে হিসেবে দেখা যাচ্ছে।","photograph তোলা ছবি, সংক্ষেপে photo; আঁকা ছবি drawing/painting।","camera","photographer","lens"},
{"ক্যামেরা ও সরঞ্জাম","photographer — আলোকচিত্রী, ছবি তোলেন যিনি","The ___ asked everyone to stand near the window.","photographer","The photographer asked everyone to stand near the window.","আলোকচিত্রী সবাইকে জানালার কাছে দাঁড়াতে বললেন।","photographer যিনি ছবি তোলেন; কাজটা photography, ছবিটা photograph।","photograph","camera","tripod"},
{"ক্যামেরা ও সরঞ্জাম","lens — লেন্স, কাচ","Clean the ___ gently with a soft cloth.","lens","Clean the lens gently with a soft cloth.","নরম কাপড় দিয়ে লেন্সটা আলতো করে পরিষ্কার করো।","lens আলো ঢোকার কাচের অংশ; চোখের লেন্সও lens, বহুবচনে lenses।","flash","shutter","tripod"},
{"ক্যামেরা ও সরঞ্জাম","tripod — ত্রিপদ, তিন পায়ার স্ট্যান্ড","Put it on a ___ so the night picture does not shake.","tripod","Put it on a tripod so the night picture does not shake.","রাতের ছবিটা যাতে না কাঁপে, সেটা ত্রিপদে বসাও।","tripod তিন পায়ার স্ট্যান্ড; tri মানে তিন — ক্যামেরা স্থির রাখে।","lens","camera","flash"},
{"ক্যামেরা ও সরঞ্জাম","flash — ফ্ল্যাশ, হঠাৎ ঝলক","In the dark room, use the ___ or the faces will be black.","flash","In the dark room, use the flash or the faces will be black.","অন্ধকার ঘরে ফ্ল্যাশ ব্যবহার করো, নইলে মুখগুলো কালো আসবে।","flash হঠাৎ তীব্র আলোর ঝলক; বেশি কাছে থাকলে মুখ সাদা হয়ে যেতে পারে।","shutter","lens","tripod"},
{"ক্যামেরা ও সরঞ্জাম","shutter — শাটার, আলো ঢোকার দরজা","Press the ___ button halfway first to get it ready.","shutter","Press the shutter button halfway first to get it ready.","প্রস্তুত করতে আগে শাটার বোতামটা অর্ধেক চাপো।","shutter খুলে-বন্ধ হয়ে আলো ঢুকতে দেয়; shut মানে বন্ধ করা থেকে এসেছে।","flash","photograph","camera"},
{"ছবি ও দৃশ্য","picture — ছবি","Draw a ___ of your house in the notebook.","picture","Draw a picture of your house in the notebook.","খাতায় তোমার বাড়ির একটা ছবি আঁকো।","picture আঁকা বা তোলা যেকোনো ছবি; photograph শুধু ক্যামেরায় তোলা।","image","selfie","snapshot"},
{"ছবি ও দৃশ্য","image — প্রতিচ্ছবি, ছবি (ডিজিটাল)","The ___ on the screen is too small to read.","image","The image on the screen is too small to read.","পর্দার প্রতিচ্ছবিটা এত ছোট যে পড়া যাচ্ছে না।","image পর্দা/কম্পিউটারের ছবি বা প্রতিচ্ছবি; মনের ছবি বোঝাতেও image হয়।","picture","background","shadow"},
{"ছবি ও দৃশ্য","selfie — সেলফি, নিজের তোলা নিজের ছবি","She took a ___ with her friends at the fair.","selfie","She took a selfie with her friends at the fair.","মেলায় সে বন্ধুদের সঙ্গে একটা সেলফি তুলল।","selfie নিজের তোলা নিজের ছবি; self মানে নিজে থেকে এসেছে।","snapshot","picture","composition"},
{"ছবি ও দৃশ্য","snapshot — হঠাৎ তোলা সাধারণ ছবি","This quick ___ caught the cat jumping over the fence.","snapshot","This quick snapshot caught the cat jumping over the fence.","হঠাৎ তোলা এই সাধারণ ছবিটায় বেড়া লাফানো বিড়ালটা ধরা পড়েছে।","snapshot তাড়াহুড়োয় তোলা সাধারণ ছবি; সাজানো-গোছানো ছবি নয়।","selfie","image","foreground"},
{"ছবি ও দৃশ্য","background — পেছনের দৃশ্য, পটভূমি","There are green hills in the ___ of the photo.","background","There are green hills in the background of the photo.","ছবিটার পেছনের দৃশ্যে সবুজ পাহাড় আছে।","background পেছনের অংশ; সামনের অংশ foreground — জোড়া শব্দ।","foreground","shadow","composition"},
{"ছবি ও দৃশ্য","foreground — সামনের দৃশ্য","The flowers in the ___ look bigger than the house.","foreground","The flowers in the foreground look bigger than the house.","সামনের দৃশ্যের ফুলগুলো বাড়িটার চেয়ে বড় দেখাচ্ছে।","foreground ক্যামেরার সবচেয়ে কাছের সামনের অংশ; back-এর উল্টো fore।","background","picture","snapshot"},
{"ছবি ও দৃশ্য","shadow — ছায়া","At noon, the tree's ___ is very short.","shadow","At noon, the tree's shadow is very short.","দুপুরে গাছটার ছায়া খুব ছোট থাকে।","shadow আলো আটকে তৈরি ছায়া; অন্ধকার জায়গাটা shade — দুটো আলাদা।","background","image","selfie"},
{"ছবি ও দৃশ্য","composition — ছবির সাজানো, গঠন","Good ___ puts the main subject a little to one side.","composition","Good composition puts the main subject a little to one side.","ভালো ছবির সাজানোতে মূল বিষয়টা একটু পাশে রাখা হয়।","composition ছবিতে জিনিসগুলো কীভাবে সাজানো; লেখার ক্ষেত্রেও রচনা বোঝায়।","snapshot","foreground","shadow"},
{"কৌশল ও শেষ কাজ","focus — ফোকাস, স্পষ্ট করা","Tap on the face to ___ before you take the shot.","focus","Tap on the face to focus before you take the shot.","ছবি তোলার আগে মুখে ছুঁয়ে ফোকাস করো।","focus স্পষ্ট করার জায়গা/কাজ; out of focus মানে ঝাপসা।","zoom","blur","filter"},
{"কৌশল ও শেষ কাজ","zoom — জুম, কাছে টেনে বড় করা","Use ___ to make the distant bird look bigger.","zoom","Use zoom to make the distant bird look bigger.","দূরের পাখিটাকে বড় দেখাতে জুম ব্যবহার করো।","zoom কাছে টেনে বড় করা; zoom in বড় করা, zoom out ছোট করা।","focus","aperture","print"},
{"কৌশল ও শেষ কাজ","aperture — অ্যাপারচার, আলো ঢোকার মুখ","A wide ___ lets in more light at night.","aperture","A wide aperture lets in more light at night.","চওড়া অ্যাপারচার রাতে বেশি আলো ঢুকতে দেয়।","aperture লেন্সের মুখ কতটা খোলা; f-number ছোট মানে মুখ বেশি খোলা।","exposure","zoom","blur"},
{"কৌশল ও শেষ কাজ","exposure — এক্সপোজার, আলো পাওয়ার পরিমাণ","Too much ___ makes the sky look white.","exposure","Too much exposure makes the sky look white.","বেশি এক্সপোজারে আকাশ সাদা দেখায়।","exposure কতটা আলো পেল ছবিটা; বেশি হলে সাদা, কম হলে অন্ধকার।","aperture","filter","sharp"},
{"কৌশল ও শেষ কাজ","blur — ঝাপসা ভাব, ঝাপসা করা","Movement during the shot causes ___ in the picture.","blur","Movement during the shot causes blur in the picture.","ছবি তোলার সময় নড়াচড়ায় ছবিতে ঝাপসা ভাব আসে।","blur ঝাপসা ভাব; বিশেষণ blurry, উল্টোটা sharp।","sharp","focus","exposure"},
{"কৌশল ও শেষ কাজ","sharp — স্পষ্ট, ধারালো (ছবিতে)","This picture is ___; you can see every leaf.","sharp","This picture is sharp; you can see every leaf.","এই ছবিটা স্পষ্ট; প্রতিটা পাতা দেখা যাচ্ছে।","sharp ছবিতে স্পষ্ট/ধারালো; ছুরির ক্ষেত্রেও sharp মানে ধারালো।","blur","zoom","filter"},
{"কৌশল ও শেষ কাজ","filter — ফিল্টার, রঙ বদলানোর স্তর","She added a warm ___ to make the evening look golden.","filter","She added a warm filter to make the evening look golden.","সন্ধ্যাটাকে সোনালি দেখাতে সে একটা উষ্ণ ফিল্টার দিল।","filter রঙ/আলো বদলানোর স্তর; পানি ছাঁকার যন্ত্রও filter।","print","aperture","focus"},
{"কৌশল ও শেষ কাজ","print — ছাপা ছবি, ছাপানো","I want a ___ of this photo for my wall.","print","I want a print of this photo for my wall.","দেয়ালের জন্য এই ছবিটার একটা ছাপা কপি চাই।","print ছাপা ছবি বা ছাপানো; ক্রিয়া হিসেবে print মানে ছাপানো।","filter","sharp","zoom"}
}; }
  // v11.39.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📸 ‘Photography English’-এ (শব্দভাণ্ডার/টুলস থেকে) ছবি তোলার ইংরেজি শব্দ — ক্যামেরা ও সরঞ্জাম (photography, camera, photograph, photographer, lens, tripod, flash, shutter), ছবি ও দৃশ্য (picture, image, selfie, snapshot, background, foreground, shadow, composition) ও কৌশল ও শেষ কাজ (focus, zoom, aperture, exposure, blur, sharp, filter, print) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; photography ছবি তোলার শিল্প, photograph তোলা ছবি (সংক্ষেপে photo), photographer যিনি তোলেন, camera যন্ত্র — take a photo বলা হয়, lens আলো ঢোকার কাচ, tripod তিন পায়ার স্ট্যান্ড, flash হঠাৎ আলোর ঝলক, shutter আলো ঢোকার দরজা, picture আঁকা-তোলা যেকোনো ছবি কিন্তু photograph শুধু ক্যামেরায় তোলা, image পর্দার প্রতিচ্ছবি, selfie নিজের তোলা নিজের ছবি, snapshot হঠাৎ তোলা সাধারণ ছবি, background পেছনের দৃশ্য কিন্তু foreground সামনের, shadow ছায়া কিন্তু shade ছায়াঢাকা জায়গা, composition ছবির সাজানো, focus স্পষ্ট করা (out of focus ঝাপসা), zoom in বড় করা আর zoom out ছোট করা, aperture লেন্সের মুখ কতটা খোলা, exposure কতটা আলো পেল, blur ঝাপসা ভাব কিন্তু sharp স্পষ্ট, filter রঙ বদলানোর স্তর, print ছাপা ছবি; album-এর কার্ড Music-এ আর portrait, frame ও gallery-র কার্ড Art-এ আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, ছবি তোলার সব শব্দ নয়)\n"+SpaceAstronomyEnglishData.t(0), // v11.40.0: Space & Astronomy English তথ্য chain
"ছবি তোলার ইংরেজি তিন দলে শেখো: ক্যামেরা ও সরঞ্জাম (photography, camera, photograph, photographer, lens, tripod, flash, shutter), ছবি ও দৃশ্য (picture, image, selfie, snapshot, background, foreground, shadow, composition) আর কৌশল ও শেষ কাজ (focus, zoom, aperture, exposure, blur, sharp, filter, print)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: photograph তোলা ছবি, photographer যিনি তোলেন; background পেছনে, foreground সামনে; blur ঝাপসা, sharp স্পষ্ট। album, portrait, frame ও gallery অন্য মডিউলে আছে। এটা সবচেয়ে দরকারি ২৪টাই, ছবি তোলার সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! ছবি তোলার শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: photography শিল্পটা, photograph ছবিটা, photographer মানুষটা; picture যেকোনো ছবি কিন্তু photograph ক্যামেরায় তোলা; background পেছনে কিন্তু foreground সামনে; blur ঝাপসা কিন্তু sharp স্পষ্ট; zoom in বড়, zoom out ছোট।",
"ক্যামেরা ও সরঞ্জাম",
"ছবি ও দৃশ্য",
"কৌশল ও শেষ কাজ",
"photographyEnglishQuizBest",
"photographyEnglishQuery",
"photographyEnglishFilter",
"camera, photograph, lens, focus + কুইজ",
"📸 Photography English — ছবি তোলার ইংরেজি শেখো",
"Photography English শেখো ও কুইজ খেলো",
"📸 Photography English শেখো",
"📸 Photography English শেখো ও কুইজ খেলো",
"📸 Photography English কুইজ — ফল ",
"  📸 Photography English",
"📸 ছবির শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Photography English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: camera, lens, focus",
"খোঁজা ও filter ছেড়ে সব Photography English কার্ড দেখাও",
"দেখানো Photography English কার্ডের তালিকা কপি করো",
"📸 Photography English — ",
"Photography English (",
"Photography English: ",
"Photography English",
"নোটে সেভ হয়েছে 📸",
"photography-english-list",
"photography-english",
"english,vocabulary,photography,camera,photo,study"
  }[i];}
}
