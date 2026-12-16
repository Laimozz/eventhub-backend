#!/bin/sh
# EventHub Automation Test CLI argument resolver for POSIX sh / Git Bash
MVN_BIN="$1"
shift

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
TESTS_ROOT="$PROJECT_ROOT/src/test/java/com/eventhub/automation/tests"

suite_pkg() {
  case "$1" in
    01) echo "register" ;;
    02) echo "login" ;;
    03) echo "explore" ;;
    04) echo "booking" ;;
    05) echo "my_tickets" ;;
    06) echo "staff_checkin" ;;
    07) echo "create_event" ;;
    08) echo "cancel_event" ;;
    09) echo "organizer_bookings" ;;
    10) echo "organizer_wallet" ;;
    11) echo "admin_event_approval" ;;
    12) echo "admin_payout" ;;
    13) echo "admin_refunds" ;;
    *) echo "" ;;
  esac
}

suite_label() {
  case "$1" in
    01) echo "Dang ky tai khoan" ;;
    02) echo "Dang nhap" ;;
    03) echo "Tim kiem va loc su kien" ;;
    04) echo "Dat ve va thanh toan" ;;
    05) echo "Xem ve dien tu va ma QR" ;;
    06) echo "Soat ve (Check-in)" ;;
    07) echo "Tao su kien" ;;
    08) echo "Huy su kien" ;;
    09) echo "Quan ly don dat ve" ;;
    10) echo "Quan ly vi va yeu cau rut tien" ;;
    11) echo "Xet duyet su kien" ;;
    12) echo "Xet duyet yeu cau rut tien" ;;
    13) echo "Hoan tien su kien da huy" ;;
    *) echo "" ;;
  esac
}

pad2() {
  case "$1" in
    [0-9]) echo "0$1" ;;
    *) echo "$1" ;;
  esac
}

show_usage() {
  echo ""
  echo "=== EventHub Automation Test CLI ==="
  echo "Cu phap: ./mvnw test <muc-tieu> [tuy-chon]"
  echo ""
  echo "Vi du nhanh:"
  echo "  ./mvnw test list                   Xem danh sach 13 nhom chuc nang cot loi (01 - 13)"
  echo "  ./mvnw test 1                      Chay toan bo test cua nhom 01"
  echo "  ./mvnw test 1 2                    Chay nhieu nhom (01 va 02)"
  echo "  ./mvnw test 1-5                    Chay theo dai nhom (01 den 05)"
  echo "  ./mvnw test register               Chay theo ten package Java"
  echo "  ./mvnw test RegisterCustomerSuccessTest  Chay 1 class test cu the"
  echo "  ./mvnw test guest|customer|staff|organizer|admin"
  echo "  ./mvnw test env | smoke | all"
  echo ""
  echo "Tuy chon: headless | fast | slow | chrome | edge | no-rollback | ignore-fail"
  echo ""
  total=0
  for code in 01 02 03 04 05 06 07 08 09 10 11 12 13; do
    pkg="$(suite_pkg "$code")"
    cnt=$(find "$TESTS_ROOT/$pkg" -maxdepth 1 -type f -name "*Test.java" 2>/dev/null | wc -l | tr -d ' ')
    total=$((total + cnt))
    printf "  %s  (%2s tests)  %-22s - %s\n" "$code" "$cnt" "$pkg" "$(suite_label "$code")"
  done
  echo ""
  echo "Tong cong: $total Test Cases."
  echo ""
}

GOALS=""
FLAGS=""
PATTERNS=""
HAS_DTEST=0
FORCE_ALL=0

append_pattern() {
  case ",$PATTERNS," in
    *,"$1",*) ;;
    *) PATTERNS="${PATTERNS:+$PATTERNS,}$1" ;;
  esac
}

add_suite() {
  padded=$(pad2 "$1")
  pkg="$(suite_pkg "$padded")"
  if [ -z "$pkg" ]; then
    echo "[EventHub Test] Khong tim thay nhom so $padded. Go './mvnw test list' de xem danh sach." >&2
    return 1
  fi
  append_pattern "com.eventhub.automation.tests.$pkg.*Test"
  return 0
}

for raw in "$@"; do
  [ -n "$raw" ] || continue
  lower=$(printf '%s' "$raw" | tr '[:upper:]' '[:lower:]')

  case "$lower" in
    clean|test) GOALS="$GOALS $lower"; continue ;;
    list|help|--help|-h|--list) show_usage; exit 0 ;;
    headless|--headless|-headless) FLAGS="$FLAGS -Dheadless=true"; continue ;;
    ui|headed|--ui|--headed) FLAGS="$FLAGS -Dheadless=false"; continue ;;
    fast|--fast) FLAGS="$FLAGS -Dstep.delay=0"; continue ;;
    normal|--normal) FLAGS="$FLAGS -Dstep.delay=500"; continue ;;
    slow|--slow) FLAGS="$FLAGS -Dstep.delay=2000"; continue ;;
    chrome) FLAGS="$FLAGS -Dbrowser=chrome"; continue ;;
    edge) FLAGS="$FLAGS -Dbrowser=edge"; continue ;;
    docker) FLAGS="$FLAGS -Ddb.url=jdbc:postgresql://localhost:5433/eventhub_db"; continue ;;
    local) FLAGS="$FLAGS -Ddb.url=jdbc:postgresql://localhost:5432/eventhub_db"; continue ;;
    no-rollback|--no-rollback) FLAGS="$FLAGS -Ddb.rollback.enabled=false"; continue ;;
    ignore-fail|--ignore-fail) FLAGS="$FLAGS -Dtest.failure.ignore=true"; continue ;;
    all) FORCE_ALL=1; continue ;;
    env|check) append_pattern "CheckEnvironmentTest"; continue ;;
    guest) for n in 1 2; do add_suite "$n"; done; continue ;;
    customer) for n in 3 4 5; do add_suite "$n"; done; continue ;;
    staff) add_suite 6; continue ;;
    organizer) for n in 7 8 9 10; do add_suite "$n"; done; continue ;;
    admin) for n in 11 12 13; do add_suite "$n"; done; continue ;;
    -Dtest=*) HAS_DTEST=1; FLAGS="$FLAGS $raw"; continue ;;
    -*) FLAGS="$FLAGS $raw"; continue ;;
  esac

  OLD_IFS="$IFS"
  IFS=","
  for token in $raw; do
    IFS="$OLD_IFS"
    [ -n "$token" ] || continue
    case "$token" in
      [0-9]-[0-9]|[0-9]-[0-9][0-9]|[0-9][0-9]-[0-9][0-9])
        start="${token%-*}"
        end="${token#*-}"
        i="$start"
        while [ "$i" -le "$end" ]; do
          add_suite "$i" || exit 1
          i=$((i + 1))
        done
        ;;
      [0-9]|[0-9][0-9])
        add_suite "$token" || exit 1
        ;;
      *Test|*\**|com.eventhub.*)
        append_pattern "$token"
        ;;
      *)
        if [ -d "$TESTS_ROOT/$token" ]; then
          append_pattern "com.eventhub.automation.tests.$token.*Test"
        else
          echo "[EventHub Test] Khong hieu tham so: '$token'" >&2
          echo "Go './mvnw test list' de xem danh sach." >&2
          exit 1
        fi
        ;;
    esac
  done
  IFS="$OLD_IFS"
done

[ -n "$GOALS" ] || GOALS="test"

if [ "$HAS_DTEST" -eq 0 ] && [ "$FORCE_ALL" -eq 0 ] && [ -n "$PATTERNS" ]; then
  echo "[EventHub Test] Target: $PATTERNS"
  # shellcheck disable=SC2086
  exec "$MVN_BIN" $GOALS "-Dtest=$PATTERNS" $FLAGS
else
  echo "[EventHub Test] Target: Full Test Suite (testng.xml)"
  # shellcheck disable=SC2086
  exec "$MVN_BIN" $GOALS $FLAGS
fi
