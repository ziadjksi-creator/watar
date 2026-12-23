# وتر
مشغّل موسيقى أندرويد. `ui/` الواجهة، `android/` المشغّل الأصلي، `docs/` اللي بيتنشر والتطبيق بيتحدّث منه.
- تحديث الواجهة: عدّل `ui/`، زوّد `build` و`name` في `version.json`، شغّل `python3 build.py`، وانشر `docs/`.
- تحديث أساسي: زوّد `versionCode` و`SHELL` كمان، وشغّل `python3 build.py --apk` بنفس مفتاح التوقيع.
- الاختبارات: `tests/ui_test.py` و`android/test`.
