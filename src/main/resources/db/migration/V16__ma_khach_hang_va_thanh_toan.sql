ALTER TABLE san_pham ALTER COLUMN ngay_tao SET DEFAULT UTC_TIMESTAMP(6);

CREATE SEQUENCE thu_tu_kh START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE nguoi_dung ALTER COLUMN ngay_tao SET DEFAULT UTC_TIMESTAMP(6),
    ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_khach_hang BEFORE INSERT ON nguoi_dung FOR EACH ROW
SET NEW.ma_hien_thi = IF(NEW.vai_tro = 'CUSTOMER',
    dinh_dang_ma_nghiep_vu('KH', NEW.ngay_tao, NEXT VALUE FOR thu_tu_kh), NULL);

CREATE SEQUENCE thu_tu_tt START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
ALTER TABLE lan_thanh_toan ALTER COLUMN ngay_tao SET DEFAULT UTC_TIMESTAMP(6),
    ADD COLUMN ma_hien_thi VARCHAR(40) NULL UNIQUE;
CREATE TRIGGER cap_ma_lan_thanh_toan BEFORE INSERT ON lan_thanh_toan FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('TT', NEW.ngay_tao, NEXT VALUE FOR thu_tu_tt);
