#!/bin/sh
set -e
mkdir -p /data/uploads/audio /data/uploads/images
if [ -f /app/default-uploads/audio/A1b.mp3 ]; then
  cp -n /app/default-uploads/audio/A1b.mp3 /data/uploads/audio/ 2>/dev/null || true
fi
exec java -Dfile.encoding=UTF-8 -jar /app/app.jar
