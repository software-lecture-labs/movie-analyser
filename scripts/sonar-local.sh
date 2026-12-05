#!/usr/bin/env bash
# SonarCloud token'ı olmadan aynı analizi Docker'daki bir SonarQube sunucusunda çalıştırır.
# Testleri ve JaCoCo raporunu üretir, analizi gönderir ve notları (A-E) yazdırır.
#
# Kullanım:  bash scripts/sonar-local.sh
#   SONAR_PORT       (varsayılan 9000)
#   MAVEN_ARGS       mvn'e eklenecek ek argümanlar (örn. "-DskipITs=false")
#   SONAR_KEEP=true  bitince SonarQube konteynerini açık bırakır (sonuçlara tarayıcıdan bakmak için)
set -euo pipefail

PORT="${SONAR_PORT:-9000}"
HOST="http://localhost:${PORT}"
CONTAINER="movieanalyser-sonarqube"
IMAGE="sonarqube:10.7.0-community"
ADMIN_PASSWORD="LocalSonar-2026"
PROJECT_KEY="software-lecture-labs_movie-analyser"

cleanup() {
  if [ "${SONAR_KEEP:-false}" != "true" ]; then
    docker rm -f "$CONTAINER" >/dev/null 2>&1 || true
  fi
}
trap cleanup EXIT

if ! docker inspect "$CONTAINER" >/dev/null 2>&1; then
  echo "SonarQube başlatılıyor (${IMAGE})..."
  # Elasticsearch'ün vm.max_map_count kontrolü yerel deneme için kapatılır
  docker run -d --name "$CONTAINER" -p "${PORT}:9000" \
    -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true "$IMAGE" >/dev/null
fi

echo "SonarQube hazır olana kadar bekleniyor..."
for _ in $(seq 1 120); do
  # Sunucu açılana kadar bağlantı reddedilir; bu döngüde hata sayılmaz
  status=$(curl -s "${HOST}/api/system/status" | sed -n 's/.*"status":"\([A-Z_]*\)".*/\1/p' || true)
  [ "$status" = "UP" ] && break
  sleep 3
done
if [ "${status:-}" != "UP" ]; then
  echo "SonarQube açılmadı (durum: ${status:-yok})." >&2
  exit 1
fi

# İlk açılışta yönetici parolası admin'dir; bir kez değiştirilir, sonraki çalıştırmalarda yeni parola kullanılır
curl -s -u admin:admin -X POST "${HOST}/api/users/change_password" \
  --data-urlencode "login=admin" --data-urlencode "previousPassword=admin" \
  --data-urlencode "password=${ADMIN_PASSWORD}" >/dev/null || true

TOKEN_NAME="local-$(date +%s)"
TOKEN=$(curl -s -f -u "admin:${ADMIN_PASSWORD}" -X POST "${HOST}/api/user_tokens/generate" \
  --data-urlencode "name=${TOKEN_NAME}" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
if [ -z "$TOKEN" ]; then
  echo "SonarQube token'ı alınamadı." >&2
  exit 1
fi

echo "Testler, kapsam ve analiz çalışıyor..."
# pom.xml'deki SonarCloud adresi ve organizasyonu burada yerel sunucuyla değiştirilir
# shellcheck disable=SC2086
mvn -B verify ${MAVEN_ARGS:-} org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
  -Dsonar.host.url="$HOST" -Dsonar.token="$TOKEN" -Dsonar.organization= \
  -Dsonar.projectKey="$PROJECT_KEY"

# Analiz sunucuda arka planda işlenir; bitmesi beklenir
TASK_URL=$(sed -n 's/^ceTaskUrl=//p' target/sonar/report-task.txt)
for _ in $(seq 1 60); do
  task_status=$(curl -s -u "${TOKEN}:" "$TASK_URL" | sed -n 's/.*"status":"\([A-Z_]*\)".*/\1/p' || true)
  case "$task_status" in
    SUCCESS) break ;;
    FAILED|CANCELED) echo "Analiz işlenemedi: $task_status" >&2; exit 1 ;;
  esac
  sleep 2
done

METRICS="reliability_rating,security_rating,sqale_rating,coverage,duplicated_lines_density,bugs,vulnerabilities,code_smells"
MEASURES=$(curl -s -u "${TOKEN}:" \
  "${HOST}/api/measures/component?component=${PROJECT_KEY}&metricKeys=${METRICS}")

value() {
  echo "$MEASURES" | tr '{' '\n' | grep "\"metric\":\"$1\"" | sed -n 's/.*"value":"\([^"]*\)".*/\1/p'
}
grade() {
  case "$(value "$1" | cut -d. -f1)" in
    1) echo A ;; 2) echo B ;; 3) echo C ;; 4) echo D ;; 5) echo E ;; *) echo "?" ;;
  esac
}

REPORT=$(cat <<EOF
| Ölçüt | Sonuç |
|---|---|
| Güvenilirlik (reliability) | $(grade reliability_rating) ($(value bugs) bug) |
| Güvenlik (security) | $(grade security_rating) ($(value vulnerabilities) açık) |
| Bakım (maintainability) | $(grade sqale_rating) ($(value code_smells) code smell) |
| Test kapsamı | %$(value coverage) |
| Tekrarlanan satır | %$(value duplicated_lines_density) |
EOF
)

echo
echo "$REPORT"
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
  { echo "## SonarQube (Docker) sonucu"; echo; echo "$REPORT"; } >> "$GITHUB_STEP_SUMMARY"
fi
if [ "${SONAR_KEEP:-false}" = "true" ]; then
  echo
  echo "Ayrıntılar: ${HOST}/dashboard?id=${PROJECT_KEY}  (admin / ${ADMIN_PASSWORD})"
fi
