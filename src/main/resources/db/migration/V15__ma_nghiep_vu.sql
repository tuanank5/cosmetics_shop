-- Application DATETIME values are UTC. Modern Asia/Ho_Chi_Minh is UTC+07.
CREATE FUNCTION dinh_dang_ma_nghiep_vu(tien_to VARCHAR(8), ngay_utc DATETIME(6), thu_tu BIGINT)
RETURNS VARCHAR(40) DETERMINISTIC NO SQL
RETURN CONCAT(tien_to, DATE_FORMAT(ngay_utc + INTERVAL 7 HOUR, '%d%m%Y'), '-',
              LPAD(thu_tu, GREATEST(5, CHAR_LENGTH(thu_tu)), '0'));

CREATE SEQUENCE thu_tu_dh START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE TRIGGER cap_ma_don_hang BEFORE INSERT ON don_hang FOR EACH ROW
SET NEW.ma_don_hang_hien_thi = IF(NEW.ma_don_hang_hien_thi = '', dinh_dang_ma_nghiep_vu('DH', NEW.ngay_tao, NEXT VALUE FOR thu_tu_dh), NEW.ma_don_hang_hien_thi);

CREATE SEQUENCE thu_tu_dm START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE danh_muc ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_danh_muc BEFORE INSERT ON danh_muc FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('DM', UTC_TIMESTAMP(6), NEXT VALUE FOR thu_tu_dm);

CREATE SEQUENCE thu_tu_th START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE thuong_hieu ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_thuong_hieu BEFORE INSERT ON thuong_hieu FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('TH', UTC_TIMESTAMP(6), NEXT VALUE FOR thu_tu_th);

CREATE SEQUENCE thu_tu_sp START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE san_pham ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_san_pham BEFORE INSERT ON san_pham FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('SP', NEW.ngay_tao, NEXT VALUE FOR thu_tu_sp);

CREATE SEQUENCE thu_tu_dt START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE yeu_cau_doi_tra ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_yeu_cau_doi_tra BEFORE INSERT ON yeu_cau_doi_tra FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('DT', NEW.ngay_yeu_cau, NEXT VALUE FOR thu_tu_dt);

CREATE SEQUENCE thu_tu_ht START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE so_hoan_tien ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_so_hoan_tien BEFORE INSERT ON so_hoan_tien FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('HT', NEW.ngay_tao, NEXT VALUE FOR thu_tu_ht);
