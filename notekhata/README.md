# নোটখাতা (NoteKhata) — Study Notes App

বাংলাদেশি ছাত্রদের জন্য পড়াশোনার নোটের Android অ্যাপ।

## যা আছে
- বই › বিষয় › টপিক অনুযায়ী সাজানো নোট
- টাইপ করে, ছবি তুলে (scan) বা গ্যালারি থেকে নোট রাখা
- নোট ফোনেই সেভ থাকে (internet ছাড়াও পড়া যায়)
- শেয়ার লিংক: নোট compress করে ফ্রি cloud (Firebase RTDB)-এ ওঠে, ৬ অক্ষরের কোডসহ লিংক তৈরি হয়
- কোড দিয়ে অন্যের নোট নিজের খাতায় আনা
- Google Drive-এ share করে রাখা (নিজের 15 GB ফ্রি storage)

## সৎ সীমাবদ্ধতা
- শুধু ফোনের storage দিয়ে লিংক হয় না — লিংকের জন্য cloud লাগেই
- ফ্রি cloud storage সীমিত (প্রায় 1 GB ≈ compress করা ৫,০০০ ছবি)
- সরাসরি Drive auto-save-এর জন্য Google OAuth সেটআপ লাগবে (এখনো করা হয়নি)

## Build
`bash build.sh` — JDK 17 + Android build-tools 34 লাগবে। APK তৈরি হয় `../notekhata-1.0.0.apk`।
Launcher icon build-এর সময় `res/mipmap-xxxhdpi/ic_launcher.png`-এ রাখতে হয়।

Package: `com.plabon.studynotes` · minSdk 24 · targetSdk 34
