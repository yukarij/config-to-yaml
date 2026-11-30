set -eu
cd "$(dirname "$0")"
mvn -q -DskipTests package >&2
exec java -jar target/config-to-yaml.jar "$@"
