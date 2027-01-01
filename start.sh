#!/usr/bin/env bash
# Starts the magazine on this computer: the database, the seeder (ACC-DEC-31), then the magazine itself.
# The first run writes random settings to .env, with the System Administrator's email and password.
set -euo pipefail
cd "$(dirname "$0")"

random() { LC_ALL=C od -An -N"$1" -tx1 /dev/urandom | tr -d ' \n'; }

if [ ! -f .env ]; then
    (umask 077 && cat > .env <<SETTINGS
DATABASE_PORT=54329
DATABASE_PASSWORD=$(random 16)
TOKEN_SIGNING_KEY=$(random 32)
SERVER_PORT=8080
SEED_EMAIL=admin@magazine.local
SEED_PASSWORD=Admin-$(random 6)-1
SETTINGS
)
    echo "Wrote new settings to .env"
fi
set -a
# shellcheck disable=SC1091
. ./.env
set +a
export DATABASE_URL="jdbc:postgresql://localhost:${DATABASE_PORT}/magazine" DATABASE_USER=magazine
export SECURE_COOKIES=false   # plain HTTP on this computer only

# Gradle needs a JDK from 21 to 23; on a Mac it is found even when a newer one is the default.
if [ -x /usr/libexec/java_home ]; then
    for version in 21 22 23; do
        if found="$(/usr/libexec/java_home -F -v "$version" 2>/dev/null)"; then
            export JAVA_HOME="$found"
            break
        fi
    done
fi
java="${JAVA_HOME:+$JAVA_HOME/bin/}java"

docker compose up -d --wait
./gradlew --quiet bootJar
jar="$(ls build/libs/*-SNAPSHOT.jar)"

"$java" -jar "$jar" --spring.profiles.active=seed --spring.main.banner-mode=off --logging.level.root=WARN
echo
echo "The magazine:         http://localhost:${SERVER_PORT}"
echo "System Administrator: ${SEED_EMAIL}  (the password is SEED_PASSWORD in .env)"
echo "Stop it with Ctrl+C; stop the database with: docker compose down"
echo
unset SEED_EMAIL SEED_PASSWORD
exec "$java" -jar "$jar"
