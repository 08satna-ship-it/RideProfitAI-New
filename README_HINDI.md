# Ride Profit AI V3 — Android prototype

यह Android native starter project है। इसमें MediaProjection screen capture permission, ML Kit OCR, ₹103/L fuel calculation और ₹10/km threshold का प्रारंभिक implementation है।

## महत्वपूर्ण
यह अभी tested/production-ready Rapido reader नहीं है। OCR parser पहली prototype अवस्था में है; यह fare और km text को पहचानने की कोशिश करता है, लेकिन Rapido के अलग-अलग screen layouts, pickup/drop labels और OCR errors के कारण गलत या अधूरी reading हो सकती है। कोई result न मिले तो notification नहीं आएगी। लाइव राइड पर निर्भर करने से पहले screenshots के साथ parser को calibrate और APK को वास्तविक फोन पर test करना जरूरी है। ऐप Rapido पर auto-click नहीं करता; अंतिम फैसला आपका रहेगा।

## APK build (GitHub)
1. ZIP extract करके सभी files/folders उसी structure में GitHub repository में upload करें।
2. GitHub में Actions tab खोलें।
3. `Build Ride Profit AI APK` workflow चुनकर Run workflow दबाएँ।
4. सफल होने पर `Ride-Profit-AI-debug` artifact डाउनलोड करें; उसके अंदर `app-debug.apk` होगा।
