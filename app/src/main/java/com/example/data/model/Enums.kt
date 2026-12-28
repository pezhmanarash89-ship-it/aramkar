package com.example.data.model

enum class IdeaStage(val labelFa: String) {
    RAW("ایده خام"),
    REVIEWING("در حال بررسی"),
    REFINING("در حال تکمیل"),
    READY_FOR_PROJECT("آماده تبدیل به پروژه"),
    QUEUED("در صف ساخت"),
    CONVERTED("تبدیل‌شده به پروژه"),
    ARCHIVED("بایگانی‌شده")
}

enum class DocumentType(val labelFa: String) {
    IDEA_DOC("مستند ایده"),
    PROJECT_DOC("مستند پروژه"),
    AI_PROMPT("پرامپت هوش مصنوعی"),
    TECHNICAL_NOTE("یادداشت فنی")
}

enum class ProjectPurpose(val labelFa: String) {
    PERSONAL("شخصی"),
    COMMERCIAL("درآمدزا")
}

enum class ProjectDifficulty(
    val labelFa: String,
    val baseHours: Int,
    val baseMinutes: Int,
    val scopeHintFa: String
) {
    EASY(
        labelFa = "آسان",
        baseHours = 20,
        baseMinutes = 1200,
        scopeHintFa = "ابزارهای ساده، یادداشت‌برداری، یادآورها و برنامه‌های تک‌منظوره"
    ),
    MEDIUM(
        labelFa = "متوسط",
        baseHours = 35,
        baseMinutes = 2100,
        scopeHintFa = "برنامه‌های چندصفحه‌ای، مدیریت اطلاعات، جست‌وجو، فیلتر و گزارش‌گیری"
    ),
    HARD(
        labelFa = "سخت",
        baseHours = 50,
        baseMinutes = 3000,
        scopeHintFa = "اپلیکیشن‌های پیچیده، چندبخشی، تعاملات پیشرفته و داده‌های تخصصی"
    )
}

enum class ProjectStatus(val labelFa: String) {
    RAW_IDEA("ایده خام"),
    REFINING("در حال تکمیل ایده"),
    READY("آماده شروع"),
    IN_PROGRESS("در حال ساخت"),
    PAUSED("متوقف‌شده"),
    READY_FOR_TEST("آماده آزمایش"),
    BUG_FIXING("در حال رفع اشکال"),
    COMPLETED("تکمیل‌شده"),
    PUBLISHED("منتشرشده"),
    NEEDS_UPDATE("نیازمند به‌روزرسانی")
}

enum class FeatureStatus(val labelFa: String) {
    REGISTERED("ثبت‌شده"),
    PENDING("در انتظار"),
    IN_PROGRESS("در حال اجرا"),
    COMPLETED("تکمیل‌شده"),
    TESTED("آزمایش‌شده"),
    DEFERRED_V2("منتقل‌شده به نسخه بعد"),
    REMOVED_APPROVED("حذف‌شده با تأیید کاربر")
}

enum class StageStatus(val labelFa: String) {
    PENDING("در انتظار"),
    IN_PROGRESS("در حال اجرا"),
    COMPLETED("تکمیل‌شده"),
    PAUSED("متوقف‌شده")
}

enum class HistoryEntryType(val labelFa: String) {
    ACTIVITY("فعالیت"),
    DECISION("تصمیم مهم"),
    TECHNICAL_CHANGE("تغییر فنی"),
    BUG("خطای مشاهده‌شده"),
    TRIED_SOLUTION("راه‌حل امتحان‌شده"),
    PROMPT_USED("پرامپت استفاده‌شده"),
    FEATURE_CHANGE("تغییر امکانات"),
    BUDGET_CHANGE("تغییر بودجه"),
    APK_STATUS("وضعیت APK"),
    NEXT_ACTION("اقدام بعدی"),
    STATUS_CHANGE("تغییر وضعیت")
}

enum class SessionStatus(val labelFa: String) {
    RUNNING("در حال اجرا"),
    PAUSED("متوقف"),
    COMPLETED("تکمیل‌شده")
}

enum class TaskType(val labelFa: String) {
    PROJECT("پروژه"),
    FIXED_BLOCK("فعالیت ثابت"),
    PERSONAL("شخصی"),
    FINANCIAL("تحلیل مالی")
}

enum class TaskStatus(val labelFa: String) {
    PENDING("در انتظار"),
    PARTIAL("انجام بخشی"),
    DONE("انجام شد"),
    DEFERRED("منتقل‌شده")
}

enum class HabitLogStatus(val labelFa: String) {
    DONE("انجام شد"),
    SHORT_DONE("نسخه کوتاه"),
    SKIPPED("انجام نشد"),
    REST_DAY("روز استراحت")
}

enum class DayMode(val labelFa: String, val descFa: String) {
    NORMAL("روز عادی", "اجرای متعارف برنامه روزانه و پروژه"),
    BUSY("روز پُرکار", "حفظ اولویت‌های ضروری و نسخه کوتاه عادت‌ها"),
    RECOVERY("روز سبک و بازیابی", "کاهش فشار و اختصاص زمان بیشتر به استراحت")
}

enum class MindConvertTarget(val labelFa: String) {
    TASK("وظیفه"),
    IDEA("ایده"),
    PROJECT("پروژه"),
    NOTE("یادداشت"),
    REMINDER("یادآوری")
}

val DEFAULT_PROJECT_STAGES: List<Pair<String, String>> = listOf(
    "بررسی ایده و نیازمندی‌ها" to "جمع‌بندی هدف، کاربر نهایی و قوانین اصلی پروژه",
    "تعیین امکانات نسخه اول" to "انتخاب محدوده واقع‌بینانه متناسب با سطح دشواری",
    "طراحی رابط کاربری" to "طراحی ساده، راست‌چین و آرامش‌بخش صفحه‌های اصلی",
    "انتخاب روش فنی ساخت" to "تصمیم‌گیری درباره پایگاه داده، معماری و ابزارها",
    "برنامه‌نویسی با کمک هوش مصنوعی" to "پیاده‌سازی مرحله‌به‌مرحله با حفظ کیفیت کد",
    "اجرای اولیه" to "ساخت و اجرای نخستین نسخه قابل لمس",
    "آزمایش روی گوشی واقعی" to "بررسی عملکرد واقعی و روانی تجربه کاربری",
    "شناسایی و رفع خطاها" to "ثبت و برطرف کردن باگ‌های بحرانی و ظاهری",
    "اصلاح تجربه کاربری" to "ساده‌سازی جزئیات، فاصله‌گذاری و خوانایی فارسی",
    "تهیه APK نهایی" to "خروجی گرفتن از فایل قابل نصب نهایی",
    "تهیه نسخه پشتیبان" to "ذخیره کد، مستندات و فایل‌های کلیدی پروژه",
    "آماده‌سازی برای انتشار" to "تهیه توضیحات، آیکون نهایی و کنترل کیفیت پایانی"
)
