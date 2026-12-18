package com.plabon.studynotes;

// v11.29.0: Accounting / Business English-এর ২৪ কার্ডের ডেটা — MainActivity-র constant-pool সীমা এড়াতে আলাদা ক্লাসে
// profit/loss/revenue/trade Economics English-এ, price/receipt/customer/salary Money & Shopping English-এ, accounting/business বিষয়ের নাম School Subjects English-এ আগেই আছে; হিসাববিজ্ঞান ও ব্যবসায়ের বাংলা পড়া আলাদা পর্দায়।
final class AccountingBusinessEnglishData {
  static String[][] data(){return new String[][]{
{"হিসাবের মূল ধারণা","asset — সম্পদ","The shop's furniture and cash are its ___s.","assets","The shop's furniture and cash are its assets.","দোকানের আসবাব ও নগদ টাকা তার সম্পদ।","asset ব্যবসার মালিকানাধীন মূল্যবান জিনিস; সাধারণত বহুবচনে assets। উল্টো দিকে liability (দায়)।","liabilities","capitals","ledgers"},
{"হিসাবের মূল ধারণা","liability — দায়, দেনা","A bank loan is a ___ for the business.","liability","A bank loan is a liability for the business.","ব্যাংক ঋণ ব্যবসার জন্য একটা দায়।","liability অন্যের কাছে দেনা/দায়িত্ব; asset নিজের সম্পদ। বহুবচন liabilities।","asset","capital","dividend"},
{"হিসাবের মূল ধারণা","capital — মূলধন","He started the shop with a small ___ of two lakh taka.","capital","He started the shop with a small capital of two lakh taka.","তিনি দুই লাখ টাকার ছোট মূলধন দিয়ে দোকান শুরু করলেন।","capital ব্যবসায় মালিকের দেওয়া মূলধন; রাজধানী অর্থেও capital হয় — প্রসঙ্গ বুঝে অর্থ।","asset","liability","invoice"},
{"হিসাবের মূল ধারণা","debit — ডেবিট, খরচ/সম্পদ পাশ","In the account, cash received is recorded as a ___.","debit","In the account, cash received is recorded as a debit.","হিসাবে নগদ পাওয়া ডেবিট হিসেবে লেখা হয়।","debit হিসাবের বাম পাশ; সংক্ষেপ Dr. সম্পদ/খরচ বাড়লে সাধারণত debit হয়।","credit","ledger","voucher"},
{"হিসাবের মূল ধারণা","credit — ক্রেডিট, আয়/দায় পাশ","Goods sold on ___ will be paid for next month.","credit","Goods sold on credit will be paid for next month.","বাকিতে বিক্রি করা পণ্যের টাকা আগামী মাসে দেওয়া হবে।","credit হিসাবের ডান পাশ (Cr.); on credit মানে বাকিতে। debit-এর উল্টো পাশ।","debit","capital","audit"},
{"হিসাবের মূল ধারণা","journal — জাবেদা","Every transaction is first written in the ___.","journal","Every transaction is first written in the journal.","প্রতিটা লেনদেন প্রথমে জাবেদায় লেখা হয়।","journal লেনদেনের প্রথম খাতা (তারিখ অনুযায়ী); সেখান থেকে ledger-এ তোলা হয়।","ledger","invoice","payroll"},
{"হিসাবের মূল ধারণা","ledger — খতিয়ান","Entries from the journal are posted to the ___.","ledger","Entries from the journal are posted to the ledger.","জাবেদার লেখা খতিয়ানে তোলা হয়।","ledger হিসাব অনুযায়ী সাজানো প্রধান বই; journal তারিখ অনুযায়ী প্রথম লেখা।","journal","voucher","inventory"},
{"হিসাবের মূল ধারণা","balance sheet — উদ্বৃত্তপত্র","The ___ shows assets, liabilities and capital on a fixed date.","balance sheet","The balance sheet shows assets, liabilities and capital on a fixed date.","উদ্বৃত্তপত্র নির্দিষ্ট তারিখে সম্পদ, দায় ও মূলধন দেখায়।","balance sheet একটা নির্দিষ্ট দিনের আর্থিক অবস্থা; সারা বছরের লাভ-ক্ষতি নয়।","trial balance","cash flow","payroll"},
{"ব্যবসার ধরন ও মানুষ","sole proprietorship — একমালিকানা ব্যবসা","A small tea stall is usually a ___, owned by one person.","sole proprietorship","A small tea stall is usually a sole proprietorship, owned by one person.","ছোট চায়ের দোকান সাধারণত একমালিকানা ব্যবসা, একজন মালিকের।","sole মানে একমাত্র, proprietor মালিক — মালিক একজনই, দায়ও তার একার।","partnership","shareholder","wholesale"},
{"ব্যবসার ধরন ও মানুষ","partnership — অংশীদারি ব্যবসা","Two friends opened a ___ and share the profit equally.","partnership","Two friends opened a partnership and share the profit equally.","দুই বন্ধু অংশীদারি ব্যবসা খুললেন এবং লাভ সমান ভাগ করেন।","partnership-এ দুই বা ততোধিক partner; একমালিকানায় মালিক একজন।","sole proprietorship","dividend","retail"},
{"ব্যবসার ধরন ও মানুষ","shareholder — শেয়ারহোল্ডার, অংশীদার মালিক","Every ___ of the company received a letter about the meeting.","shareholder","Every shareholder of the company received a letter about the meeting.","কোম্পানির প্রত্যেক শেয়ারহোল্ডার সভার চিঠি পেলেন।","shareholder কোম্পানির share (অংশ) কেনা মালিক; লাভের ভাগ dividend পান।","supplier","entrepreneur","auditor"},
{"ব্যবসার ধরন ও মানুষ","dividend — লভ্যাংশ","The company paid a ___ to its shareholders this year.","dividend","The company paid a dividend to its shareholders this year.","কোম্পানি এ বছর শেয়ারহোল্ডারদের লভ্যাংশ দিল।","dividend লাভ থেকে শেয়ারহোল্ডারদের দেওয়া অংশ; পুরো লাভটাই profit।","capital","liability","voucher"},
{"ব্যবসার ধরন ও মানুষ","entrepreneur — উদ্যোক্তা","A young ___ started an online shop from her home.","entrepreneur","A young entrepreneur started an online shop from her home.","এক তরুণ উদ্যোক্তা বাসা থেকে অনলাইন দোকান শুরু করলেন।","entrepreneur ঝুঁকি নিয়ে নতুন ব্যবসা গড়েন; বানানটা খেয়াল করো — entre-preneur।","shareholder","supplier","customer"},
{"ব্যবসার ধরন ও মানুষ","wholesale — পাইকারি","Shopkeepers buy rice at ___ prices from the big market.","wholesale","Shopkeepers buy rice at wholesale prices from the big market.","দোকানদারেরা বড় বাজার থেকে পাইকারি দামে চাল কেনেন।","wholesale বড় পরিমাণে ব্যবসায়ীদের কাছে বিক্রি; খুচরা retail। wholesaler পাইকার।","retail","dividend","invoice"},
{"ব্যবসার ধরন ও মানুষ","retail — খুচরা বিক্রি","In ___ trade, goods are sold directly to customers in small amounts.","retail","In retail trade, goods are sold directly to customers in small amounts.","খুচরা ব্যবসায় পণ্য সরাসরি ক্রেতাদের কাছে অল্প পরিমাণে বিক্রি হয়।","retail শেষ ক্রেতার কাছে খুচরা; wholesale পাইকারি বড় বিক্রি।","wholesale","partnership","audit"},
{"ব্যবসার ধরন ও মানুষ","supplier — সরবরাহকারী","Our ___ delivers fresh vegetables to the shop every morning.","supplier","Our supplier delivers fresh vegetables to the shop every morning.","আমাদের সরবরাহকারী প্রতিদিন সকালে দোকানে তাজা সবজি পৌঁছে দেন।","supplier যে পণ্য সরবরাহ করে (supply থেকে); ক্রেতা customer Money English-এ আছে।","shareholder","entrepreneur","retailer"},
{"লেনদেন, নথি ও যাচাই","invoice — চালান, বিলের বিবরণী","Please send the ___ with the list of goods and prices.","invoice","Please send the invoice with the list of goods and prices.","পণ্যের তালিকা ও দামসহ চালানটা পাঠান।","invoice বিক্রেতার পাঠানো দাম-পরিমাণের বিবরণী; টাকা পাওয়ার প্রমাণ receipt Money English-এ আছে।","voucher","ledger","dividend"},
{"লেনদেন, নথি ও যাচাই","voucher — ভাউচার, লেনদেনের প্রমাণপত্র","Keep the ___ as proof of every payment.","voucher","Keep the voucher as proof of every payment.","প্রতিটা পরিশোধের প্রমাণ হিসেবে ভাউচারটা রাখো।","voucher লেনদেনের লিখিত প্রমাণ; invoice দাবির বিবরণী, voucher প্রমাণপত্র।","invoice","journal","capital"},
{"লেনদেন, নথি ও যাচাই","inventory — মজুত পণ্য","The shop counts its ___ at the end of every month.","inventory","The shop counts its inventory at the end of every month.","দোকান প্রতি মাসের শেষে মজুত পণ্য গোনে।","inventory বিক্রির জন্য রাখা মজুত পণ্য (stock-ও বলা হয়); আসবাবের মতো স্থায়ী সম্পদ নয়।","asset","payroll","audit"},
{"লেনদেন, নথি ও যাচাই","depreciation — অবচয়","The value of the machine falls every year because of ___.","depreciation","The value of the machine falls every year because of depreciation.","অবচয়ের কারণে যন্ত্রটার মূল্য প্রতি বছর কমে।","depreciation ব্যবহারে স্থায়ী সম্পদের মূল্য ধীরে কমা; জমির সাধারণত অবচয় হয় না।","dividend","inventory","liability"},
{"লেনদেন, নথি ও যাচাই","audit — নিরীক্ষা, হিসাব যাচাই","An independent firm will ___ the company's accounts.","audit","An independent firm will audit the company's accounts.","একটা স্বাধীন প্রতিষ্ঠান কোম্পানির হিসাব নিরীক্ষা করবে।","audit হিসাব ঠিক আছে কিনা যাচাই; যিনি করেন auditor।","invoice","depreciation","wholesale"},
{"লেনদেন, নথি ও যাচাই","payroll — বেতন-তালিকা/মোট বেতন খরচ","The factory's monthly ___ covers two hundred workers.","payroll","The factory's monthly payroll covers two hundred workers.","কারখানার মাসিক বেতন-তালিকায় দুইশো শ্রমিক আছেন।","payroll সব কর্মীর বেতনের তালিকা/মোট খরচ; একজনের বেতন salary Money English-এ আছে।","invoice","voucher","dividend"},
{"লেনদেন, নথি ও যাচাই","trial balance — রেওয়ামিল","If the ___ does not agree, there is a mistake in the ledger.","trial balance","If the trial balance does not agree, there is a mistake in the ledger.","রেওয়ামিল না মিললে খতিয়ানে ভুল আছে।","trial balance debit ও credit মোট মেলানোর যাচাই-তালিকা; balance sheet চূড়ান্ত অবস্থা।","balance sheet","cash flow","journal"},
{"লেনদেন, নথি ও যাচাই","cash flow — নগদ প্রবাহ","Good ___ means money comes in faster than it goes out.","cash flow","Good cash flow means money comes in faster than it goes out.","ভালো নগদ প্রবাহ মানে টাকা বেরোনোর চেয়ে দ্রুত ঢোকে।","cash flow নগদ আসা-যাওয়ার ধারা; লাভ (profit) থাকলেও নগদ আটকে থাকতে পারে।","payroll","inventory","capital"}
}; }
  // v11.29.0: UI লেখা — MainActivity-র constant-pool সীমা এড়াতে এখানে; index অনুযায়ী t(i)
  static String t(int i){return new String[]{
"; 🧾 ‘Accounting / Business English’-এ (শব্দভাণ্ডার/টুলস থেকে) হিসাব ও ব্যবসার ইংরেজি শব্দ — হিসাবের মূল ধারণা (asset, liability, capital, debit, credit, journal, ledger, balance sheet), ব্যবসার ধরন ও মানুষ (sole proprietorship, partnership, shareholder, dividend, entrepreneur, wholesale, retail, supplier) ও লেনদেন, নথি ও যাচাই (invoice, voucher, inventory, depreciation, audit, payroll, trial balance, cash flow) মিলিয়ে ২৪টা কার্ড — filter ও মনে-থাকা খোঁজা, 🔊 পুরো বাক্য শোনা, কপি ও একই কার্ড দুবার না জমিয়ে নোটে সেভ, দেখানো তালিকা কপি, আর ৫ প্রশ্নের শূন্যস্থান MCQ কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয় (কুইজে 🔊 চাপলে শূন্যস্থানসহ বাক্যটা শোনা যায়, উত্তর ফাঁস হয় না; ভুলগুলো শেষে টিপসসহ আসে, সেরা ফল মনে থাকে; asset নিজের সম্পদ কিন্তু liability অন্যের কাছে দায়, capital মূলধন কিন্তু রাজধানী অর্থেও হয়, debit বাম পাশ (Dr.) কিন্তু credit ডান পাশ (Cr.) আর on credit মানে বাকিতে, journal তারিখ অনুযায়ী প্রথম খাতা কিন্তু ledger হিসাব অনুযায়ী প্রধান বই, balance sheet নির্দিষ্ট দিনের অবস্থা কিন্তু trial balance debit-credit মেলানোর যাচাই, sole proprietorship-এ মালিক একজন কিন্তু partnership-এ দুই বা বেশি, shareholder share-এর মালিক আর dividend তার পাওয়া লভ্যাংশ কিন্তু profit পুরো লাভ, wholesale পাইকারি কিন্তু retail খুচরা, invoice দামের বিবরণী কিন্তু voucher লেনদেনের প্রমাণ, inventory মজুত পণ্য কিন্তু depreciation স্থায়ী সম্পদের মূল্য কমা, payroll সবার বেতনের তালিকা কিন্তু salary একজনের বেতন, cash flow নগদের আসা-যাওয়া কিন্তু profit থাকলেও নগদ আটকাতে পারে; profit, loss, revenue, trade ‘Economics English’-এ, price, discount, receipt, customer, salary ‘Money & Shopping English’-এ, accounting ও business বিষয়ের নাম ‘School Subjects English’-এ আগেই আছে বলে এখানে আবার রাখা হয়নি, আর হিসাববিজ্ঞান ও ব্যবসায়ের বাংলা পড়া আলাদা পর্দায় আছে; এটা সবচেয়ে দরকারি ২৪টাই, হিসাব-ব্যবসার সব শব্দ নয়)\\n"+FinanceEnglishData.t(0), // v11.30.0: Finance English তথ্য chain
"হিসাব ও ব্যবসার ইংরেজি তিন দলে শেখো: হিসাবের মূল ধারণা (asset, liability, capital, debit, credit, journal, ledger, balance sheet), ব্যবসার ধরন ও মানুষ (sole proprietorship, partnership, shareholder, dividend, entrepreneur, wholesale, retail, supplier) আর লেনদেন, নথি ও যাচাই (invoice, voucher, inventory, depreciation, audit, payroll, trial balance, cash flow)। তিন দলের প্রতিটির ৮টা করে ২৪টা কার্ড। profit, loss Economics English-এ আর price, receipt, salary Money & Shopping English-এ আছে; হিসাববিজ্ঞানের বাংলা পড়া আলাদা পর্দায় — এটা শুধু ইংরেজি শব্দের পর্দা। কুইজে প্রসঙ্গ দেখে ঠিক শব্দটা বাছতে হয়; 🔊 চাপলে শূন্যস্থানসহ শোনা যায়, উত্তর ফাঁস হয় না। মনে রাখো: journal প্রথম খাতা, ledger প্রধান বই। এটা সবচেয়ে দরকারি ২৪টাই।",
"🎉 সবগুলো ঠিক! হিসাব ও ব্যবসার শব্দ ইংরেজিতে ঠিকঠাক বলতে পারছ।",
"ভুলগুলো নিচে আছে — মনে রাখো: asset সম্পদ কিন্তু liability দায়, debit বাম পাশ কিন্তু credit ডান পাশ, journal প্রথম খাতা কিন্তু ledger প্রধান বই, wholesale পাইকারি কিন্তু retail খুচরা, invoice বিবরণী কিন্তু voucher প্রমাণ।",
"হিসাবের মূল ধারণা",
"ব্যবসার ধরন ও মানুষ",
"লেনদেন, নথি ও যাচাই",
"accountingBusinessEnglishQuizBest",
"accountingBusinessEnglishQuery",
"accountingBusinessEnglishFilter",
"asset, debit, ledger, invoice + কুইজ",
"🧾 Accounting / Business English — হিসাব ও ব্যবসার ইংরেজি শেখো",
"Accounting and Business English শেখো ও কুইজ খেলো",
"🧾 Accounting / Business English শেখো",
"🧾 Accounting / Business English শেখো ও কুইজ খেলো",
"🧾 Accounting / Business English কুইজ — ফল ",
"  🧾 Accounting / Business",
"🧾 হিসাব ও ব্যবসার শব্দ বাছো কুইজ — ৫ প্রশ্ন",
"Accounting and Business English কুইজ খেলো, পাঁচটা প্রশ্ন",
"খোঁজো — যেমন: asset, debit, invoice",
"খোঁজা ও filter ছেড়ে সব Accounting / Business English কার্ড দেখাও",
"দেখানো Accounting / Business English কার্ডের তালিকা কপি করো",
"🧾 Accounting / Business English — ",
"Accounting / Business English (",
"Accounting / Business English: ",
"Accounting / Business English",
"নোটে সেভ হয়েছে 🧾",
"accounting-business-english-list",
"accounting-business-english",
"english,vocabulary,accounting,business,debit,credit,study"
  }[i];}
}
