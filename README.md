# 🎂 Birthday Wish — জন্মদিনের শুভেচ্ছা

নাম, বয়স আর মেসেজ বসিয়ে সুন্দর একটা birthday wish link বানাও, পাঠিয়ে দাও — খুললেই বেলুন, confetti, কেক আর আতশবাজি!

## ব্যবহার

1. Page-টা খোলো — setup form আসবে।
2. নাম, বয়স, মেসেজ, নিজের নাম, থিম (সোনালি / গোলাপি / নীল / সবুজ) বেছে নাও। চাইলে ছবির link-ও দিতে পারো।
3. **Wish Link বানাও** চাপো → link তৈরি।
4. Link copy করে বা WhatsApp বাটনে পাঠিয়ে দাও।

## Link-এর গঠন

```
index.html?name=নাঈম&age=19&msg=শুভ+জন্মদিন!&from=প্লাবন&theme=blue
```

| Parameter | মানে |
|---|---|
| `name` | যার জন্মদিন (আবশ্যক — এটা থাকলেই celebration page খুলবে) |
| `age` | কততম জন্মদিন |
| `msg` | শুভেচ্ছা মেসেজ |
| `from` | কার পক্ষ থেকে |
| `theme` | `gold` / `pink` / `blue` / `green` |
| `photo` | ছবির সরাসরি URL (ঐচ্ছিক) |

## বৈশিষ্ট্য

- 🎈 বেলুন, confetti আর আতশবাজি animation
- 🎂 কেকে ট্যাপ করলে মোমবাতি নেভে, আতশবাজি ফোটে
- 🎵 WebAudio দিয়ে বাজানো Happy Birthday সুর (কোনো external file লাগে না)
- 📱 Mobile responsive, কোনো external dependency নেই — একটাই HTML file

বানিয়েছে প্লাবন 💖
