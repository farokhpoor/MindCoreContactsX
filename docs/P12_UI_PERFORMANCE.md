# P12 — UI/UX و عملکرد
## طراحی
Material 3، RTL واقعی در فارسی و LTR در انگلیسی؛ اعداد فارسی در نمایش، شماره تلفن با جهت LTR. فونت Estedad با بررسی مجوز توزیع. Dark #090E18 / #131D30 / #00C9A7؛ Light #F4F7FB / #131D30 / #087F72. رنگ طلایی #D6B779 فقط تزئینی. کنتراست متن عادی حداقل 4.5:1، هدف لمسی حداقل 48dp. عدم اتکا به رنگ تنها.
## صفحات
خانه: سلامت، آخرین بک‌آپ، عملیات سریع؛ مخاطبین: فهرست صفحه‌بندی، منبع، فیلتر، انتخاب؛ پروفایل: فیلدها و تاریخچه؛ اصلاح: diff و تعارض؛ پیام‌ها: کانال، گیرندگان، preview، صف؛ بک‌آپ: وضعیت و بازیابی؛ تنظیمات: زبان، تم، مجوز و حریم خصوصی. صندوق امن صفحه جدا با قفل.
## وضعیت هر صفحه
Loading / Empty / Content / Error / PermissionDenied؛ امکان retry؛ پیشرفت قابل لغو برای پردازش طولانی؛ عدم افشای داده در preview سیستم برای صندوق امن. حفظ state در rotation و process recreation بدون ذخیره متن حساس در saved state.
## عملکرد
Paging و lazy list، query ایندکس‌شده، debounce جست‌وجو، thumbnail محدود، عملیات I/O خارج main thread، chunk عملیات انبوه و cancellation. داده مصنوعی 1k/10k/50k؛ benchmark سرد و گرم روی دستگاه میان‌رده؛ هدف P95 جست‌وجو 300ms پس از آماده بودن index؛ گزارش RAM، زمان scan و jank، بدون ادعای تحقق پیش از اندازه‌گیری.
## پذیرش
TalkBack، font scale 200%، RTL، تم سیستم، نمایشگر کوچک، landscape، process death، permission revoke، بدون ANR در سناریوهای آزمون. آزمون screenshot و Compose UI، Macrobenchmark روی دستگاه واقعی.
