# Movie King India — Android starter app

यह Android Studio के लिए शुरुआती Kotlin + Jetpack Compose प्रोजेक्ट है।
इसमें Black/Gold होम स्क्रीन, मूवी सूची, सर्च और Admin UI का डेमो है।

## चलाने का तरीका
1. Android Studio (नया संस्करण) इंस्टॉल करें।
2. इस ZIP को Extract करें।
3. Android Studio में `MovieKingIndia` फ़ोल्डर Open करें।
4. Gradle Sync पूरा होने दें।
5. Emulator या Android फोन जोड़कर Run दबाएँ।

## जरूरी सीमाएँ
यह अभी **चलने योग्य UI prototype** है, पूरा production ऐप/APK नहीं।
- Admin authentication अभी वास्तविक रूप से लागू नहीं है।
- मूवी फाइल अपलोड/क्लाउड स्टोरेज और वीडियो स्ट्रीमिंग backend अभी जोड़ना बाकी है।
- YouTube upload के लिए Google Cloud project, YouTube Data API v3, OAuth consent और user authorization जरूरी हैं।
- किसी भी मूवी को प्रकाशित करने से पहले उसके कॉपीराइट/वितरण अधिकार सुनिश्चित करें।

## Production के अगले चरण
Firebase Authentication (केवल Admin), Firebase Storage या सुरक्षित video hosting,
Firestore database, playback player, server-side security rules और YouTube OAuth integration जोड़ें।
Admin password को ऐप के अंदर hard-code या plain text में store न करें।
