#!/usr/bin/env bash
set -euo pipefail
export MSYS_NO_PATHCONV=1

# Supply a new project name and unused app/mail ports before running this QA.
compose=(docker compose --env-file .env.team -p "${TEAM_PROJECT:?Set a new Compose project name}" -f compose.team.yml)

sql() {
    "${compose[@]}" exec -T mariadb sh -ec '
        MYSQL_PWD="$MARIADB_PASSWORD" exec mariadb --no-defaults -h mariadb --protocol=tcp -u "$MARIADB_USER" -D "$MARIADB_DATABASE" --batch --skip-column-names -e "$1"
    ' sql "$1"
}

expect_sql() {
    local expected=$1 query=$2 actual
    actual=$(sql "$query")
    if [[ "$actual" != "$expected" ]]; then
        printf 'Unexpected SQL result. Expected %s, got %s\n' "$expected" "$actual" >&2
        exit 1
    fi
}

# Match Flyway history to the versioned migrations packaged from this checkout.
migration_dir=src/main/resources/db/migration
shopt -s nullglob
migrations=("$migration_dir"/V[0-9]*__*.sql)
shopt -u nullglob
if (( ${#migrations[@]} == 0 )); then
    echo "No versioned Flyway migrations found in $migration_dir." >&2
    exit 1
fi
migration_count=${#migrations[@]}
expected_history=$(printf '%s\n' "${migrations[@]##*/}" | LC_ALL=C sort)

state="(SELECT COUNT(*) FROM san_pham WHERE duong_dan LIKE 'demo-r%'), (SELECT COUNT(*) FROM bien_the_san_pham WHERE sku LIKE 'DEMO-%'), (SELECT COUNT(*) FROM phieu_giam_gia WHERE ma_ap_dung='DEMO10'), (SELECT COUNT(*) FROM don_hang WHERE ma_don_hang_hien_thi LIKE 'DEMO-ORD-%')"
docker version --format '{{.Server.Version}}'
docker compose version
"${compose[@]}" config --quiet
if [[ -n "$(docker volume ls -q --filter "label=com.docker.compose.project=$TEAM_PROJECT")" ]]; then
    echo "Choose a new project name for the fresh-volume verification." >&2
    exit 1
fi
"${compose[@]}" up -d --build --wait --wait-timeout 300
"${compose[@]}" ps
docker image inspect beautyshop-app:local --format '{{.Id}} {{.Config.User}}'
"${compose[@]}" exec -T app java -version
"${compose[@]}" exec -T app sh -ec 'test "$(id -u)" -ne 0 && test -w /app/uploads && test -r /app/assets-raw/products/manifest.json'
expect_sql "$expected_history" "SELECT script FROM flyway_schema_history WHERE version=SUBSTRING_INDEX(SUBSTRING(script,2),'__',1) AND success=1 ORDER BY BINARY script"
expect_sql "$migration_count" "SELECT COUNT(*) FROM flyway_schema_history"
expect_sql 7 "SELECT COUNT(*) FROM flyway_schema_history WHERE version IN ('17','27','28','29','30','32','33') AND success=1"
expect_sql 1 "SELECT DEFAULT_CHARACTER_SET_NAME='utf8mb4' AND DEFAULT_COLLATION_NAME=COLLATION(CONVERT('' USING utf8mb4)) FROM information_schema.SCHEMATA WHERE SCHEMA_NAME=DATABASE()"
expect_sql 1 "SELECT COUNT(DISTINCT COLLATION_NAME)=1 AND COUNT(*)=2 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('chien_dich_thong_bao','thu_quang_cao') AND COLUMN_NAME='ma_chien_dich'"
expect_sql 1 "SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='thu_quang_cao' AND COLUMN_NAME='ma_chien_dich' AND REFERENCED_TABLE_NAME='chien_dich_thong_bao' AND REFERENCED_COLUMN_NAME='ma_chien_dich'"
expect_sql 1 "SELECT USER() NOT LIKE 'root@%' AND VERSION() LIKE '11.4.%'"
expect_sql 2 "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' AND TABLE_NAME IN ('kien_thuc_san_pham','dong_bo_tri_thuc')"
expect_sql 1 "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='phieu_giam_gia' AND COLUMN_NAME='cho_phep_goi_y' AND DATA_TYPE='tinyint' AND IS_NULLABLE='NO' AND COLUMN_DEFAULT='0'"
expect_sql 4 "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE' AND TABLE_NAME IN ('cuoc_ho_tro_chung','tin_ho_tro_chung','doc_tin_ho_tro_chung','trang_thai_ho_tro_chung')"
startup_logs=$("${compose[@]}" logs --no-color app)
expect_sql 1 "SELECT COUNT(*) FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='anh_san_pham' AND COLUMN_NAME='ma_san_pham' AND REFERENCED_TABLE_NAME='san_pham' AND REFERENCED_COLUMN_NAME='ma_san_pham'"
grep -F "Successfully applied $migration_count migrations " <<< "$startup_logs"
grep -F 'Initialized JPA EntityManagerFactory' <<< "$startup_logs"
expect_sql 1 "SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME='su_kien_phan_tich' AND REFERENCED_TABLE_NAME='lua_chon_phan_tich' AND DELETE_RULE='CASCADE'"
expect_sql 2 "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='bien_nhan_nhap_catalog' AND NON_UNIQUE=0 AND ((INDEX_NAME='uq_nhap_catalog_yeu_cau' AND COLUMN_NAME='ma_yeu_cau') OR (INDEX_NAME='uq_nhap_catalog_bam' AND COLUMN_NAME='bam_tap_tin'))"
echo "PASS MariaDB 11.4, all $migration_count Flyway migrations, schema collation, foreign keys, knowledge tables, voucher opt-in, gallery, consent cascade, import receipts, live support tables and Hibernate"
expect_sql $'0\t0\t0\t0' "SELECT $state"
"${compose[@]}" run --build --rm demo catalog
expect_sql $'31\t32\t1\t0' "SELECT $state"
"${compose[@]}" run --rm demo full
expect_sql $'31\t32\t1\t120' "SELECT $state"
expect_sql 32 "SELECT COUNT(*) FROM bien_the_san_pham WHERE sku LIKE 'DEMO-%' AND url_hinh_anh LIKE '/product-images/%/main.png'"
expect_sql 6 "SELECT COUNT(*) FROM nguoi_dung WHERE vai_tro='CUSTOMER' AND email LIKE 'demo-khach-%@example.test'"
expect_sql 30 "SELECT COUNT(*) FROM san_pham_yeu_thich"
before=$(sql "SELECT SUM(so_luong_trong_kho), SUM(so_luong_tam_giu), SUM(so_luong_trong_kho < 0 OR so_luong_tam_giu > so_luong_trong_kho) FROM bien_the_san_pham")
[[ "$before" == *$'\t0' ]]
"${compose[@]}" run --rm demo full
expect_sql $'31\t32\t1\t120' "SELECT $state"
expect_sql "$before" "SELECT SUM(so_luong_trong_kho), SUM(so_luong_tam_giu), SUM(so_luong_trong_kho < 0 OR so_luong_tam_giu > so_luong_trong_kho) FROM bien_the_san_pham"
echo "PASS catalog, full demo and rerun preserving inventory"
python3 docs/qa/DOCKER-TEAM-01/verify-http.py --project "$TEAM_PROJECT"
"${compose[@]}" restart app
"${compose[@]}" up -d --wait --wait-timeout 240
"${compose[@]}" stop
"${compose[@]}" up -d --wait --wait-timeout 240
expect_sql $'31\t32\t1\t120' "SELECT $state"
python3 docs/qa/DOCKER-TEAM-01/verify-http.py --project "$TEAM_PROJECT" --after-restart
docker volume ls --filter "label=com.docker.compose.project=$TEAM_PROJECT" --format '{{.Name}}'
echo "PASS app and stack restart with persistent SQL, reviews and mail"
