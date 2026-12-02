"""Apply DATA-AI-01 to the approved local demo schema. Requires DB_USER and DB_PASSWORD."""
import csv
import os
import subprocess
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DATABASE = "beautyshop_demo_20261202"
BIN = Path(os.environ.get("MARIADB_BIN", "C:/Program Files/MariaDB 12.2/bin"))
OPTIONS = ["--no-defaults", "--protocol=tcp", "--host=127.0.0.1", "--port=3306",
           "--default-character-set=utf8mb4", "--user=" + os.environ["DB_USER"]]
ENV = dict(os.environ, MYSQL_PWD=os.environ["DB_PASSWORD"])


def query(sql):
    return subprocess.run([BIN / "mariadb", *OPTIONS, "--batch", "--skip-column-names", DATABASE],
                          input=sql.encode(), stdout=subprocess.PIPE, env=ENV, check=True).stdout.decode().strip()


def literal(value):
    return "CONVERT(X'" + value.encode().hex() + "' USING utf8mb4)" if value else "NULL"


def main():
    with (ROOT / "docs/data/product-research.csv").open(encoding="utf-8-sig", newline="") as source:
        rows = list(csv.DictReader(source))
    if len(rows) != 32 or len({r["research_id"] for r in rows}) != 31:
        raise ValueError("Unexpected seed catalog")
    if query("SELECT DATABASE(), (SELECT version FROM flyway_schema_history WHERE success=1 ORDER BY installed_rank DESC LIMIT 1)") != DATABASE + "\t26":
        raise ValueError("Unexpected database or Flyway version")

    backup = ROOT / "runtime-private/DATA-AI-01" / datetime.now().strftime("%Y%m%d-%H%M%S-%f.sql")
    backup.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run([BIN / "mariadb-dump", *OPTIONS, "--single-transaction", "--quick", "--hex-blob",
                    "--events", "--routines", "--triggers", "--result-file=" + str(backup), DATABASE],
                   env=ENV, check=True)
    dump = backup.read_bytes()
    if not all(x in dump for x in (b"INSERT INTO `san_pham`", b"INSERT INTO `bien_the_san_pham`",
                                    b"-- Dump completed on")):
        raise RuntimeError("Incomplete backup")

    values = []
    for row in rows:
        desc = f"{row['description']} Giá và tồn dùng cho demo. Nguồn đối chiếu: {row['source_url']} ({row['reviewed_at']})."
        fields = [row["variant_sku"], "demo-" + row["research_id"].lower(), row["product_name"],
                  row["brand"], desc, row["ingredients"], row["skin_type"], row["usage"]]
        values.append("(" + ",".join(map(literal, fields)) + ")")
    join = """FROM expected e JOIN bien_the_san_pham b ON BINARY b.sku=e.sku
              JOIN san_pham s ON s.ma_san_pham=b.ma_san_pham AND BINARY s.duong_dan=e.slug
              AND BINARY s.ten_san_pham=e.name
              JOIN thuong_hieu t ON t.ma_thuong_hieu=s.ma_thuong_hieu AND BINARY t.ten_thuong_hieu=e.brand"""
    same = """BINARY s.mo_ta <=> e.description AND BINARY s.thanh_phan <=> e.ingredients
              AND BINARY s.loai_da_phu_hop <=> e.skin AND BINARY s.huong_dan_su_dung <=> e.instructions"""
    result = query(f"""
        CREATE TEMPORARY TABLE expected (sku VARCHAR(100) PRIMARY KEY, slug VARCHAR(190), name VARCHAR(255),
            brand VARCHAR(255), description TEXT, ingredients TEXT, skin TEXT, instructions TEXT) CHARACTER SET utf8mb4;
        INSERT INTO expected VALUES {','.join(values)};
        SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
        DELIMITER //
        BEGIN NOT ATOMIC
          DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
          START TRANSACTION;
          IF (SELECT COUNT(*) FROM san_pham) <> 32 OR (SELECT COUNT(*) FROM bien_the_san_pham) <> 32
            OR (SELECT COUNT(*) FROM san_pham WHERE ma_san_pham=32 AND BINARY duong_dan='aaaa') <> 1
            OR (SELECT COUNT(*) {join}) <> 32 OR (SELECT COUNT(DISTINCT s.ma_san_pham) {join}) <> 31
            OR (SELECT COUNT(*) {join} WHERE b.sku IN ('DEMO-026','DEMO-026-B') AND s.duong_dan='demo-r026') <> 2
          THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Unexpected catalog identity'; END IF;
          UPDATE san_pham s JOIN expected e ON BINARY s.duong_dan=e.slug
             SET s.mo_ta=e.description, s.thanh_phan=e.ingredients, s.loai_da_phu_hop=e.skin,
                 s.huong_dan_su_dung=e.instructions WHERE NOT ({same});
          SELECT ROW_COUNT();
          IF (SELECT COUNT(*) {join} WHERE {same}) <> 32
          THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Content validation failed'; END IF;
          COMMIT;
        END//
        DELIMITER ;
    """)
    print(f"Changed products: {result}. Verified backup: {backup.name} ({len(dump)} bytes)")


if __name__ == "__main__":
    main()
