# طراحی رابط کاربری — مشخصات قابل پیاده‌سازی
فونت Estedad با مجوز معتبر؛ RTL فارسی و LTR انگلیسی؛ Dark/Light/System. توکن‌ها: dark background #090E18، surface #131D30، accent #00C9A7، gold #D6B779؛ light background #F4F7FB، surface #FFFFFF، accent #087F72. کنتراست متن و touch target حداقل 48dp؛ عدم اتکا به رنگ تنها؛ dynamic font.
| صفحه | عناصر | حالت‌ها |
|---|---|---|
| Onboarding | توضیح privacy، درخواست مجوز | رد/تایید/تنظیمات |
| خانه | شمارش، سلامت، آخرین backup، عملیات سریع | loading/empty/error/stale |
| مخاطبین | search، source filter، list، multi-select | empty/permission/read-only |
| پروفایل | نام، تصویر، فیلدها، منبع، تاریخچه | conflict/unsaved |
| اصلاح | issue cards، diff کنار هم، preview | scan/no issue/conflict |
| بک‌آپ | نسخه‌ها، مقصد SAF، رمز، verify | progress/error/success |
| بازیابی | انتخاب فایل، اعتبارسنجی، نگاشت حساب، diff | wrong password/tamper/conflict |
| پیام | channel، recipients، template، preview، queue | unavailable/unknown/failed |
| تنظیمات | theme، language، privacy، backup | offline/opt-in |
نوار پایین: خانه، مخاطبین، اصلاح، پیام‌ها، بک‌آپ. عملیات destructive دارای تایید مستقل و نمایش تعداد/منبع. UI اولیه P00–P02 برای خانه، مخاطبین، پروفایل، backup/restore و settings؛ سایر صفحات با برچسب در دست توسعه، نه قابلیت ساختگی. این سند طرح است، نه mockup نهایی گرافیکی.
