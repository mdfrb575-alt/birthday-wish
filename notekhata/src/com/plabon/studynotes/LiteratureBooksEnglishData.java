package com.plabon.studynotes;

// v11.38.0: Literature & Books English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// library Directions-এ, editor Media News-এ, sentence (সাজা অর্থে) Law-তে আগেই কার্ড আছে বলে এখানে আবার রাখা হয়নি।
final class LiteratureBooksEnglishData {
  static String[][] data(){return new String[][]{
{"বই ও ধরন","literature — সাহিত্য","Bangla ___ is rich in poems and stories.","literature","Bangla literature is rich in poems and stories.","বাংলা সাহিত্য কবিতা আর গল্পে সমৃদ্ধ।","literature সাহিত্য — গল্প, কবিতা, নাটক সব মিলিয়ে; বিশেষণ literary।","novel","poem","fiction"},
{"বই ও ধরন","novel — উপন্যাস","She finished the long ___ in two days.","novel","She finished the long novel in two days.","দুই দিনে সে লম্বা উপন্যাসটা শেষ করল।","novel লম্বা কাল্পনিক গল্পের বই; novel মানে নতুন/অভিনবও হয় বিশেষণে।","short story","essay","biography"},
{"বই ও ধরন","short story — ছোটগল্প","He read a ___ before going to sleep.","short story","He read a short story before going to sleep.","ঘুমাতে যাওয়ার আগে সে একটা ছোটগল্প পড়ল।","short story ছোটগল্প — এক বসায় পড়া যায়; বহুবচনে short stories, story-র y বদলে ies।","novel","poem","essay"},
{"বই ও ধরন","poem — কবিতা","We learnt a ___ about the rainy season.","poem","We learnt a poem about the rainy season.","বর্ষাকাল নিয়ে আমরা একটা কবিতা শিখলাম।","poem একটা কবিতা; কবিতার পুরো ধারাটা poetry, যিনি লেখেন poet।","essay","novel","fiction"},
{"বই ও ধরন","essay — প্রবন্ধ, রচনা","Write an ___ on your favourite book.","essay","Write an essay on your favourite book.","তোমার প্রিয় বই নিয়ে একটা রচনা লেখো।","essay নির্দিষ্ট বিষয়ে লেখা রচনা/প্রবন্ধ; পরীক্ষায় essay writing আসে।","poem","biography","short story"},
{"বই ও ধরন","biography — জীবনী","I read a ___ of Kazi Nazrul Islam.","biography","I read a biography of Kazi Nazrul Islam.","আমি কাজী নজরুল ইসলামের একটা জীবনী পড়লাম।","biography অন্যের লেখা কারও জীবনকাহিনি; bio মানে জীবন, graphy লেখা।","autobiography","essay","novel"},
{"বই ও ধরন","autobiography — আত্মজীবনী","In his ___, the writer tells about his childhood.","autobiography","In his autobiography, the writer tells about his childhood.","আত্মজীবনীতে লেখক নিজের ছোটবেলার কথা বলেছেন।","autobiography নিজের লেখা নিজের জীবনী; auto মানে নিজে — biography থেকে এটাই তফাত।","biography","essay","fiction"},
{"বই ও ধরন","fiction — কল্পকাহিনি","This book is ___; the characters are not real.","fiction","This book is fiction; the characters are not real.","এই বইটা কল্পকাহিনি; চরিত্রগুলো বাস্তব নয়।","fiction কল্পনা থেকে বানানো গল্প; বাস্তব তথ্যের লেখা non-fiction।","literature","biography","essay"},
{"লেখক ও পাঠক","author — লেখক (বইয়ের)","Who is the ___ of this novel?","author","Who is the author of this novel?","এই উপন্যাসের লেখক কে?","author বইয়ের লেখক; যেকোনো লেখালেখি করেন writer — দুটো কাছাকাছি।","writer","poet","publisher"},
{"লেখক ও পাঠক","poet — কবি","The ___ wrote about the river and the village.","poet","The poet wrote about the river and the village.","কবি নদী আর গ্রাম নিয়ে লিখলেন।","poet কবি; নারী কবিকেও আজকাল poet-ই বলা হয়, poetess পুরনো।","author","writer","narrator"},
{"লেখক ও পাঠক","writer — লেখক, সাহিত্যিক","She wants to become a ___ when she grows up.","writer","She wants to become a writer when she grows up.","বড় হয়ে সে লেখক হতে চায়।","writer যিনি লেখেন; ক্রিয়া write, অতীতে wrote, লেখা written।","author","poet","critic"},
{"লেখক ও পাঠক","narrator — বর্ণনাকারী, কথক","The ___ of the story is a young boy.","narrator","The narrator of the story is a young boy.","গল্পের বর্ণনাকারী একটা ছোট ছেলে।","narrator যিনি গল্পটা বলে যান; ক্রিয়া narrate মানে বর্ণনা করা।","author","reader","critic"},
{"লেখক ও পাঠক","publisher — প্রকাশক","The ___ printed five hundred copies of the book.","publisher","The publisher printed five hundred copies of the book.","প্রকাশক বইটার পাঁচশ কপি ছাপলেন।","publisher যিনি/যে প্রতিষ্ঠান বই ছাপিয়ে বের করেন; ক্রিয়া publish।","author","translator","reader"},
{"লেখক ও পাঠক","reader — পাঠক","A good ___ reads a little every day.","reader","A good reader reads a little every day.","ভালো পাঠক প্রতিদিন অল্প অল্প পড়েন।","reader পাঠক; ক্রিয়া read — বর্তমানে রিড, অতীতে রেড উচ্চারণ।","writer","critic","narrator"},
{"লেখক ও পাঠক","critic — সমালোচক","The ___ praised the novel in the newspaper.","critic","The critic praised the novel in the newspaper.","সমালোচক খবরের কাগজে উপন্যাসটার প্রশংসা করলেন।","critic বই/সিনেমার গুণাগুণ বিচার করেন; সমালোচনাটা criticism।","reader","author","publisher"},
{"লেখক ও পাঠক","translator — অনুবাদক","The ___ turned the English novel into Bangla.","translator","The translator turned the English novel into Bangla.","অনুবাদক ইংরেজি উপন্যাসটা বাংলায় রূপ দিলেন।","translator এক ভাষা থেকে অন্য ভাষায় বদলান; কাজটা translation।","publisher","writer","narrator"},
{"অংশ ও গঠন","chapter — অধ্যায়, পরিচ্ছেদ","Read the first ___ before tomorrow's class.","chapter","Read the first chapter before tomorrow's class.","আগামীকালের ক্লাসের আগে প্রথম অধ্যায়টা পড়ো।","chapter বইয়ের অধ্যায়; Chapter One, Chapter Two এভাবে বলা হয়।","page","paragraph","edition"},
{"অংশ ও গঠন","page — পৃষ্ঠা, পাতা","Open your book at ___ twenty.","page","Open your book at page twenty.","বইয়ের বিশ নম্বর পৃষ্ঠা খোলো।","page পৃষ্ঠা; at page twenty / on page twenty দুটোই চলে।","chapter","paragraph","verse"},
{"অংশ ও গঠন","paragraph — অনুচ্ছেদ, প্যারা","Write a ___ about your school.","paragraph","Write a paragraph about your school.","তোমার স্কুল নিয়ে একটা অনুচ্ছেদ লেখো।","paragraph কয়েকটা বাক্যের একটা অংশ; নতুন paragraph মানে নতুন লাইন থেকে শুরু।","page","chapter","prose"},
{"অংশ ও গঠন","prose — গদ্য","Stories and essays are written in ___.","prose","Stories and essays are written in prose.","গল্প আর প্রবন্ধ গদ্যে লেখা হয়।","prose সাধারণ গদ্য ভাষা; ছন্দে বাঁধা লেখা verse/poetry।","verse","rhyme","paragraph"},
{"অংশ ও গঠন","verse — পদ্য, কবিতার স্তবক/লাইন","She can recite the first ___ of the poem.","verse","She can recite the first verse of the poem.","সে কবিতার প্রথম স্তবকটা আবৃত্তি করতে পারে।","verse পদ্য বা কবিতার একটা স্তবক; prose-এর উল্টো।","prose","rhyme","page"},
{"অংশ ও গঠন","rhyme — ছড়ার মিল, অন্ত্যমিল","In the poem, 'light' and 'night' ___.","rhyme","In the poem, 'light' and 'night' rhyme.","কবিতায় light আর night শব্দের অন্ত্যমিল আছে।","rhyme লাইনের শেষে শব্দের মিল; উচ্চারণ রাইম, বানানে h আছে।","verse","prose","plot"},
{"অংশ ও গঠন","plot — কাহিনি, গল্পের ঘটনাপ্রবাহ","The ___ of the novel has a surprising end.","plot","The plot of the novel has a surprising end.","উপন্যাসের কাহিনির শেষটা চমকে দেওয়ার মতো।","plot গল্পে কী কী ঘটে তার সাজানো ধারা; জমির প্লটও plot।","chapter","edition","rhyme"},
{"অংশ ও গঠন","edition — সংস্করণ","This is the second ___ of the grammar book.","edition","This is the second edition of the grammar book.","এটা ব্যাকরণ বইটার দ্বিতীয় সংস্করণ।","edition বইয়ের সংস্করণ; first edition, revised edition এভাবে বলা হয়।","chapter","page","plot"}
}; }
  // v11.38.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 📚 ‘Literature & Books English’-এ (শব্দভাণ্ডার/টুলস থেকে) সাহিত্য ও বইয়ের ইংরেজি শব্দ — বই ও ধরন (literature, novel, short story, poem, essay, biography, autobiography, fiction), লেখক ও পাঠক (author, poet, writer, narrator, publisher, reader, critic, translator) ও অংশ ও গঠন (chapter, page, paragraph, prose, verse, rhyme, plot, edition) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; literature সাহিত্য, novel লম্বা উপন্যাস কিন্তু short story ছোটগল্প (বহুবচনে short stories), poem একটা কবিতা কিন্তু poetry পুরো ধারা আর poet কবি, essay রচনা/প্রবন্ধ, biography অন্যের লেখা জীবনী কিন্তু autobiography নিজের লেখা আত্মজীবনী, fiction কল্পকাহিনি কিন্তু non-fiction বাস্তব তথ্য, author বইয়ের লেখক আর writer যিনি লেখেন, narrator গল্পের বর্ণনাকারী, publisher প্রকাশক, reader পাঠক (read বর্তমানে রিড, অতীতে রেড), critic সমালোচক, translator অনুবাদক, chapter অধ্যায়, page পৃষ্ঠা, paragraph অনুচ্ছেদ, prose গদ্য কিন্তু verse পদ্য/স্তবক, rhyme অন্ত্যমিল (উচ্চারণ রাইম), plot কাহিনির ঘটনাপ্রবাহ, edition সংস্করণ; library, editor ও sentence-এর কার্ড অন্য মডিউলে আগেই আছে বলে এখানে আবার রাখা হয়নি; এটা সবচেয়ে দরকারি ২৪টাই, সাহিত্যের সব শব্দ নয়)\n"+PhotographyEnglishData.t(0), // v11.39.0: Photography English তথ্য chain
"সাহিত্য ও বইয়ের ইংরেজি তিন দলে শেখো: বই ও ধরন (literature, novel, short story, poem, essay, biography, autobiography, fiction), লেখক ও পাঠক (author, poet, writer, narrator, publisher, reader, critic, translator) আর অংশ ও গঠন (chapter, page, paragraph, prose, verse, rhyme, plot, edition)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: biography অন্যের লেখা জীবনী, autobiography নিজের লেখা; prose গদ্য, verse পদ্য। library ও editor অন্য মডিউলে আছে। এটা সবচেয়ে দরকারি ২৪টাই, সাহিত্যের সব শব্দ নয়।",
"🎉 সবগুলো ঠিক! সাহিত্য ও বইয়ের শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: novel উপন্যাস কিন্তু short story ছোটগল্প, poem কবিতা কিন্তু poet কবি, biography জীবনী কিন্তু autobiography আত্মজীবনী, author/writer লেখক কিন্তু reader পাঠক, prose গদ্য কিন্তু verse পদ্য।",
"বই ও ধরন",
"লেখক ও পাঠক",
"অংশ ও গঠন",
"literatureBooksEnglishQuizBest",
"literatureBooksEnglishQuery",
"literatureBooksEnglishFilter",
"novel, poem, author, chapter + কুইজ",
"📚 Literature & Books English — সাহিত্য ও বইয়ের ইংরেজি শেখো",
"Literature and Books English শেখো ও কুইজ খেলো",
"📚 Literature & Books English শেখো",
"📚 Literature & Books English শেখো ও কুইজ খেলো",
"📚 Literature & Books English কুইজ — ফল ",
"  📚 Literature & Books English",
"📚 বইয়ের শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Literature and Books English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: novel, poem, author",
"খোঁজা ও filter ছেড়ে সব Literature & Books English কার্ড দেখাও",
"দেখানো Literature & Books English কার্ডের তালিকা কপি করো",
"📚 Literature & Books English — ",
"Literature & Books English (",
"Literature & Books English: ",
"Literature & Books English",
"নোটে সেভ হয়েছে 📚",
"literature-books-english-list",
"literature-books-english",
"english,vocabulary,literature,books,novel,poem,study"
  }[i];}
}
