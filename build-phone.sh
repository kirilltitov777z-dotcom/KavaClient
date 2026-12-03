#!/bin/sh
# Сборка KavaClient прямо на телефоне (MargyCode -> Linux Alpine).
# Запуск: sh build-phone.sh
# Результат: build/libs/kavaclient-*.jar
set -e
cd "$(dirname "$0")"

echo "[1/4] Java..."
if ! command -v java >/dev/null 2>&1; then
    apk add --no-cache openjdk21 2>/dev/null \
      || apk add --no-cache openjdk21-jdk 2>/dev/null \
      || apk add --no-cache openjdk21-jre 2>/dev/null \
      || { echo "не удалось поставить openjdk21"; exit 1; }
fi
java -version

echo "[2/4] Gradle 8.11.1..."
if [ -d gradle-8.11.1 ]; then
    PATH="$PWD/gradle-8.11.1/bin:$PATH"
elif command -v gradle >/dev/null 2>&1; then
    echo "используем системный gradle: $(gradle --version | grep Gradle || true)"
else
    apk add --no-cache wget unzip 2>/dev/null || true
    wget -q https://services.gradle.org/distributions/gradle-8.11.1-bin.zip -O /tmp/gradle.zip
    unzip -q -o /tmp/gradle.zip -d .
    PATH="$PWD/gradle-8.11.1/bin:$PATH"
fi

echo "[3/4] Сборка (первый раз качает майнкрафт/loom, долго)..."
gradle build --no-daemon --stacktrace

echo "[4/4] Готово:"
ls -la build/libs/
