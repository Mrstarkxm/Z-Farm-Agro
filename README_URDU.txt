Z FARM AGRO — Native Android Project

یہ Android Studio / Gradle کا Native Android source project ہے، ویب یا browser app نہیں۔
App name: Z FARM AGRO
Package: com.zfarmagro.app

موجودہ سورس میں:
• ہر ایکڑ کی الگ فائل اور ڈیش بورڈ کارڈ
• فصل، قسم، بوائی کی تاریخ، رقبہ اور آبپاشی کا وقفہ
• ہر ایکڑ کی مکمل سرگرمیوں کی تاریخ وار ہسٹری
• آبپاشی، کھاد، سپرے، بوائی، گوڈی، معائنہ، فصل کا مرحلہ، مشینری اور کٹائی
• مزدور کا نام اور گھنٹے، شروع/ختم وقت
• برانڈ، مقدار، مقصد، مشین، ڈیزل، مزدوری، دیگر خرچ اور آمدن
• تصویر کا URI سرگرمی کے ساتھ محفوظ کرنا
• الگ Yearly Crop Comparison صفحہ
• SQLite مقامی ڈیٹا بیس، انٹرنیٹ کے بغیر بنیادی استعمال

APK بنانے کے لیے GitHub Actions workflow شامل ہے:
1) GitHub پر نیا repository بنائیں: Z-Farm-Agro
2) ZIP کی تمام فائلیں repository میں upload کریں۔
3) Actions tab میں Build Z FARM AGRO APK workflow چلائیں۔
4) مکمل ہونے پر Artifacts سے Z-FARM-AGRO-debug-apk ڈاؤن لوڈ کریں۔
5) Artifact ZIP کھولیں، app-debug.apk انسٹال کریں۔

یہ ابھی source project ہے، تیار شدہ APK نہیں۔ اس چیٹ کے ماحول میں Android SDK/Gradle build نہیں چل سکتا۔
اس ابتدائی ورژن میں cloud sync، automatic background irrigation notifications، multi-worker entries in one task،
image binary backup/export، اور graphical season charts ابھی شامل نہیں؛ اگلے مرحلے کے کام ہیں۔
