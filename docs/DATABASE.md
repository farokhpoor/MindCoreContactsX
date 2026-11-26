# طراحی داده
schema.sql طرح منطقی SQLite است، نه migration اجرایی. Room entities و migrations باید از آن استخراج و با SQLCipher تست شوند. Provider منبع اصلی؛ snapshot/cache با برچسب stale و sync timestamp. تمامی جداول حساس در DB رمزنگاری‌شده؛ کلید خارج DB. تاریخ UTC epoch milliseconds؛ UUID رشته؛ FK و index؛ عدم destructive migration. تصاویر در blob رمزنگاری‌شده با hash و سقف حجم. Vault کلید و DB مستقل در P09.
## ارتباط‌ها
contacts 1:N source_links, fields, history, issues؛ groups N:M contacts؛ jobs 1:N recipients 1:N attempts؛ backups 1:N restore_operations. شماره/ایمیل در contact_fields با type و raw/normalized؛ چند مقدار حفظ می‌شود. شماره تکراری الزام unique ندارد چون ممکن است مشترک باشد. عملیات journal مستقل از حذف contact است. حذف metadata با تصمیم صریح و سیاست نگهداری؛ هیچ cascade روی تاریخچه یا بک‌آپ.
## همزمانی
قبل از mutation raw contact version و fingerprint دوباره بررسی شود؛ source mapping پس از sync بازسازی شود. Room migration test برای همه نسخه‌های منتشر شده. جدول schema_migrations فقط گزارش کاربردی؛ Room schema identity مستقل.

## v1.2 — P07–P10
مستندات مرحله سوم و schema_v3_additions.sql و vault_schema_prototype.sql افزوده شد؛ Android و API واقعی هنوز اجرا نشده‌اند.

## v4 prototype
جدول ai_preferences، ai_consent_events و release_gate_results افزوده شد؛ جدول gate فقط نمونه کنترل وضعیت است و مدرک اجرای واقعی نیست.
