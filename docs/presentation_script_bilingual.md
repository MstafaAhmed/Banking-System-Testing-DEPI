# Presentation Script (3 Presenters — Arabic & English)

**Project:** Banking-System-Testing-DEPI (DEPI Software Testing Track Graduation Project)

## Role Distribution

* **Speaker 1 (المتحدث الأول):** Project Overview, Java Domain Architecture & Business Rules (Slides 1–4)

* **Speaker 2 (المتحدث الثاني):** Build Stack, CLI, JUnit 5 Test Suite & JaCoCo Coverage (Slides 5–7)

* **Speaker 3 (المتحدث الثالث):** SQL Server Database, Documentation, Jira QA & Conclusion (Slides 8–11)

## Slide 1 — Cover: Banking-System-Testing-DEPI

**Speaker 1**

**English:**

Hello everyone, and welcome to our DEPI Software Testing Track graduation project presentation: **Banking-System-Testing-DEPI**. Today, our team will walk you through an end-to-end Java 26 banking application, its 109-test JUnit 5 suite, our 5-phase SQL Server database script, and our Jira QA deliverables.

**العربية:**

أهلاً بكم جميعاً في عرض مشروع التخرج الخاص بمسار اختبار البرمجيات في مبادرة رواد مصر الرقمية (DEPI): **Banking-System-Testing-DEPI**. سنستعرض معكم اليوم نظاماً بنكياً متكاملاً بلغة Java 26، مدعوماً بـ 109 اختباراً آلياً باستخدام JUnit 5، وسكربت قاعدة بيانات SQL Server من 5 مراحل، بالإضافة إلى توثيق المشروع وحالات الاختبار على Jira.

## Slide 2 — Project Scope Verified End to End

**Speaker 1**

**English:**

Our project covers four integrated layers: 11 Java source files built with Java 26 and Maven, 109 passing JUnit 5 unit tests with zero failures or skipped cases, a 5-phase SQL Server script covering DDL through complex joins, and 58 Jira-ready test cases bridging automated and manual testing.

**العربية:**

يغطي مشروعنا أربعة محاور متكاملة: 11 ملف كود مصدر بلغة Java 26 وإدارة Maven، و109 اختباراً ناجحاً باستخدام JUnit 5 بدون أي أخطاء، وسكربت SQL Server مكوّناً من 5 مراحل من إنشاء الجداول وحتى الاستعلامات المتقدمة، وأخيراً 58 حالة اختبار جاهزة للاستيراد في Jira.

## Slide 3 — Six Core Java Domain Components

**Speaker 1**

**English:**

The Java application follows a clean object-oriented architecture. `Customer` validates IDs, names, and emails while keeping accounts unmodifiable. `Account` is an abstract base class handling `BigDecimal` precision. `Account_Checking` earns zero interest, while `Account_Savings` applies a default 2% rate. `Transaction` logs every operation with `T`-prefixed IDs, `Bank` manages registries via `LinkedHashMap`, and `BankingSystem` provides the 10-option CLI.

**العربية:**

يعتمد التطبيق على تصميم كائني التوجه (OOP) منظم: كلاس `Customer` للتحقق من بيانات العميل، والكلاس المجرد `Account` لإدارة الأرصدة بدقة `BigDecimal`، وكلاسي `Account_Checking` (بفائدة 0.00) و`Account_Savings` (بفائدة افتراضية 2%). كما يسجل كلاس `Transaction` العمليات برقم تسلسلي يبدأ بـ `T`، ويدير كلاس `Bank` السجلات، بينما يقدم `BankingSystem` واجهة سطر أوامر من 10 خيارات.

## Slide 4 — Account Lifecycle & Transaction Safety Rules

**Speaker 1**

**English:**

Every account starts as `ACTIVE` with a non-negative balance rounded `HALF_UP` to two decimals. Deposits and withdrawals record `COMPLETED` transactions, and if a withdrawal exceeds the balance, the system logs a `FAILED` transaction before throwing an `IllegalStateException`. Accounts can be frozen and reactivated, while `CLOSED` accounts permanently block all transactions. Now, I'll hand over to Speaker 2 to cover the build stack and automated testing.

**العربية:**

يبدأ كل حساب بحالة `ACTIVE` ورصيد غير سالب مقرب لأقرب منزلتين عشريتين. عند السحب برصيد غير كافٍ، يسجل النظام معاملة `FAILED` في السجل قبل إطلاق استثناء `IllegalStateException`. يمكن تجميد الحساب وإعادة تفعيله، أما الحساب المغلق (`CLOSED`) فيمنع أي عمليات أو إعادة تفعيل نهائياً. والآن أنتقل إلى زميلي المتحدث الثاني للحديث عن بيئة البناء والاختبارات الآلية.

## Slide 5 — Built on Java 26, Maven & JaCoCo 0.8.15

**Speaker 2**

**English:**

Thank you. Moving to the build and runtime layer in `pom.xml`, the project targets Java 26 with Maven. We use JUnit Jupiter `5.11.4` and Maven Surefire `3.5.2` for test execution, along with JaCoCo `0.8.15`—specifically chosen because it officially supports Java 26 bytecode. All core features are accessible through the interactive 10-option console menu.

**العربية:**

شكراً لك. بالانتقال إلى بيئة البناء في ملف `pom.xml`، يعمل المشروع على Java 26 مع Apache Maven، ويستخدم JUnit Jupiter `5.11.4` وMaven Surefire `3.5.2` لتشغيل الاختبارات، بالإضافة إلى JaCoCo `0.8.15` الذي تم اختياره تحديداً لدعمه الرسمي لـ Java 26. كما تتيح واجهة CLI التفاعلية تنفيذ جميع العمليات البنكية بسهولة.

## Slide 6 — 109 JUnit 5 Tests Across Six Test Classes

**Speaker 2**

**English:**

Our automated test suite contains 109 unit test executions distributed across six test classes, achieving a 100% pass rate with zero failures, errors, or skipped tests. `AccountTest` is the largest suite with 36 tests, followed by `BankTest` with 26, `CustomerTest` and `TransactionTest` with 15 each, `AccountSavingsTest` with 13, and `AccountCheckingTest` with 4.

**العربية:**

تضم مجموعة الاختبارات الآلية لدينا 109 اختباراً موزعة على ستة ملفات اختبار، بنسبة نجاح 100% دون أي إخفاقات أو اختبارات متجاهلة. يتصدرها `AccountTest` بـ 36 اختباراً، يليه `BankTest` بـ 26 اختباراً، و`CustomerTest` و`TransactionTest` بـ 15 اختباراً لكل منهما، ثم `AccountSavingsTest` بـ 13 اختباراً، و`AccountCheckingTest` بـ 4 اختبارات.

## Slide 7 — Test Suite Breakdown & Execution Metrics

**Speaker 2**

**English:**

This table summarizes the exact Maven Surefire metrics and validation focus for each class. Using `@ParameterizedTest`, `@CsvSource`, and `@NullAndEmptySource`, we verified boundary values, `HALF_UP` rounding, exception messages, and unmodifiable lists in just a few seconds total. Next, Speaker 3 will present our SQL Server database and QA documentation.

**العربية:**

يلخص هذا الجدول نتائج تقارير Surefire وأوقات التنفيذ ونطاق التحقق لكل ملف اختبار. باستخدام الاختبارات المعلمية (`@ParameterizedTest`)، تحققنا من القيم الحدية، وقواعد التقريب المالي، ورسائل الأخطاء، وحماية القوائم من التعديل الخارجي في ثوانٍ معدودة. والآن يتفضل المتحدث الثالث لعرض قاعدة البيانات وتوثيق الجودة.

## Slide 8 — Five-Phase SQL Server Script

**Speaker 3**

**English:**

Thank you. In `Data Base/SQLQuery1.sql`, we built a 292-line T-SQL script for SQL Server Management Studio that mirrors our Java model across five sequential phases: Phase 1 (DDL) creates the tables and `CHECK` constraints; Phase 2 (DCL) configures `teller_user` and `auditor_user` permissions; Phase 3 (DML) inserts sample data; Phase 4 (DQL) demonstrates filtering; and Phase 5 covers `JOIN`s, `GROUP BY` aggregates, and 3-level nested subqueries.

**العربية:**

شكراً لك. في ملف `Data Base/SQLQuery1.sql`، أعددنا سكربت T-SQL من 292 سطراً يحاكي نموذج الجافا عبر 5 مراحل متسلسلة: المرحلة الأولى (DDL) لإنشاء الجداول وقيود `CHECK`؛ والثانية (DCL) لإدارة صلاحيات `teller_user` و`auditor_user`؛ والثالثة (DML) لإدخال البيانات وتعديلها؛ والرابعة (DQL) للبحث والفرز؛ والخامسة للاستعلامات المتقدمة مثل `JOIN` و`GROUP BY` والاستعلامات المتداخلة من 3 مستويات.

## Slide 9 — Repository Documentation & Jira Test Management

**Speaker 3**

**English:**

To make the project easy to adopt and track, we produced two key QA deliverables. First, a comprehensive GitHub `README.md` with tech badges, project structure, and Maven/JaCoCo commands. Second, `jira_test_cases.csv` containing 58 structured test cases—50 mapped to our JUnit 5 methods, 5 for manual CLI testing, and 3 for SQL Server verification.

**العربية:**

لتسهيل استخدام المشروع ومتابعة اختباره، أعددنا مخرجين أساسيين: أولاً ملف `README.md` شامل لـ GitHub يوضح هيكل المشروع وأوامر Maven وJaCoCo. وثانياً ملف `jira_test_cases.csv` الذي يضم 58 حالة اختبار مهيكلة للاستيراد في Jira: 50 حالة مرتبطة باختبارات JUnit 5، و5 حالات لاختبار واجهة CLI يدوياً، و3 حالات للتحقق من قاعدة بيانات SQL Server.

## Slide 10 — Verified Quality from Code to Database

**Speaker 3**

**English:**

To conclude, **Banking-System-Testing-DEPI** delivers 109/109 passing JUnit 5 tests, Java 26 and JaCoCo 0.8.15 compatibility, a 5-phase SQL Server schema with role-based security, and 58 Jira test cases ready for sprint execution. Thank you for listening—we are now happy to take your questions.

**العربية:**

في الختام، يجمع مشروع **Banking-System-Testing-DEPI** بين 109 اختباراً ناجحاً بالكامل في JUnit 5، والتوافق الكامل مع Java 26 وJaCoCo 0.8.15، وقاعدة بيانات SQL Server من 5 مراحل بصلاحيات دقيقة، و58 حالة اختبار جاهزة لإدارتها عبر Jira. شكراً لحسن استماعكم، ويسعدنا الإجابة عن أسئلتكم.

## Slide 11 — Project Sources & Files

*(Reference slide — no spoken narration required unless asked by the panel.)*