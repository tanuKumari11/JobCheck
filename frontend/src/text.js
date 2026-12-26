/** Words for each result, in English and Hindi. The English reasons come from the server. */
export const VERDICT = {
  HIGH: {
    en: ['Stop. This looks like a scam.', 'Do not pay, and do not share any code or document.'],
    hi: ['रुकिए। यह नकली लगता है।', 'पैसे मत दीजिए, और कोई कोड या दस्तावेज़ मत भेजिए।'],
  },
  MEDIUM: {
    en: ['Slow down. Something is off.', 'Check with the company before you do anything else.'],
    hi: ['ज़रा रुकिए। कुछ गड़बड़ है।', 'आगे बढ़ने से पहले कंपनी से पूछ लीजिए।'],
  },
  LOW: {
    en: ['No common warning signs.', 'That is not proof. Still look the job up on the company website.'],
    hi: ['कोई आम ख़तरे का निशान नहीं मिला।', 'यह सबूत नहीं है। नौकरी को कंपनी की वेबसाइट पर ज़रूर देखिए।'],
  },
};

export const SHORT = {
  ASKS_MONEY: 'Asks for money',
  ASKS_SECRET: 'Asks for OTP or PIN',
  TASK_JOB: 'Paid likes and tasks',
  WRONG_CONTACT: 'Fake company contact',
  NO_INTERVIEW: 'No interview',
  BAD_LINK: 'Hidden link',
  EASY_MONEY: 'Easy money',
  FREE_EMAIL: 'Free email address',
  BIG_SALARY: 'Unreal salary',
  PRESSURE: 'Hurry',
  CHAT_ONLY: 'WhatsApp or Telegram',
  ASKS_DOCUMENTS: 'Asks for ID',
};

export const HINDI = {
  ASKS_MONEY: ['पैसे माँगे जा रहे हैं', 'असली कंपनी नौकरी देने के लिए पैसे नहीं लेती।'],
  ASKS_SECRET: ['OTP, PIN या कार्ड माँगा जा रहा है', 'इनसे आपका खाता खाली हो सकता है। भर्ती में इनकी ज़रूरत नहीं होती।'],
  TASK_JOB: ['लाइक, रिव्यू या टास्क के पैसे', 'पहले थोड़े पैसे मिलते हैं, फिर आपसे पैसे लगवाए जाते हैं।'],
  WRONG_CONTACT: ['कंपनी का नाम और पता मेल नहीं खाते', 'नाम बड़ी कंपनी का है, पर ईमेल या लिंक उसका नहीं है।'],
  NO_INTERVIEW: ['बिना इंटरव्यू के चयन', 'कंपनियाँ नौकरी देने से पहले बात करती हैं।'],
  BAD_LINK: ['लिंक असली पता छिपाता है', 'छोटे और अजीब लिंक अक्सर नकली साइट छिपाते हैं।'],
  EASY_MONEY: ['आसान कमाई का वादा', 'आसान काम की बहुत ज़्यादा रोज़ाना कमाई एक आम जाल है।'],
  FREE_EMAIL: ['मुफ़्त ईमेल का इस्तेमाल', 'ज़्यादातर कंपनियाँ Gmail नहीं, अपने डोमेन से लिखती हैं।'],
  BIG_SALARY: ['काम के हिसाब से बहुत ज़्यादा वेतन', 'फ्रेशर को आम तौर पर इतना वेतन नहीं मिलता।'],
  PRESSURE: ['जल्दी मचाई जा रही है', 'जल्दबाज़ी में आप जाँच नहीं कर पाते।'],
  CHAT_ONLY: ['बात WhatsApp या Telegram पर', 'चैट अकाउंट नकली बनाना और मिटाना आसान है।'],
  ASKS_DOCUMENTS: ['पहचान पत्र या बैंक की जानकारी', 'कंपनी की पुष्टि और लिखित ऑफ़र के बाद ही दीजिए।'],
  COMPANY_EMAIL: ['कंपनी का ईमेल', 'पता कंपनी के डोमेन का है। देख लीजिए कि डोमेन सच में उन्हीं का है।'],
  HAS_INTERVIEW: ['टेस्ट या इंटरव्यू है', 'भर्ती का तरीका सामान्य लगता है।'],
  SAYS_NO_FEE: ['फ़ीस नहीं है', 'लिखा है कि पैसे नहीं लगेंगे। बाद में माँगें तो बात बंद कर दीजिए।'],
};

export const SAFE_REPLY = `Hello, thank you for the message. Before I go ahead, please help me confirm three things:
1. The link to this job on your company's official website
2. A reply from your official company email address
3. A written note that there is no fee or deposit at any stage
Thank you.`;
