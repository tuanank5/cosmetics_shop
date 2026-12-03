| # | Class / method | Nhóm | Kết quả | Bằng chứng / dependency |
|---:|---|---|---|---|
| 1 | `OpenAi04WebsiteTest#catalogEvidenceAndCartRenderThroughChat` | AI/RAG P1 | PASS | openai04-r2 (1 invocation) |
| 2 | `OpenAiWebsiteTest#reindexAndAnswerThroughWebsite` | AI/RAG P1 | PASS | openai-http-r2 (1 invocation) |
| 3 | `LocalDatabaseMigration_MariaDb_Test#nangCapV19CapMaSanPhamCuVaGiuSku` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 4 | `LocalDatabaseMigration_MariaDb_Test#nangCapV17GiuMaVoucherDonHangVaLichSu` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 5 | `LocalDatabaseMigration_MariaDb_Test#nangCapV18GiuDuongDanAnhBienThe` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 6 | `LocalDatabaseMigration_MariaDb_Test#nangCapVaGiuNguoiDungTuLichSuChinhThuc(int)` | Migration/auth P0 | PASS | migrations-after (17 invocation) |
| 7 | `LocalDatabaseMigration_MariaDb_Test#tuChoiChecksumKhongKhopTruocKhiChayBanMoi` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 8 | `LocalDatabaseMigration_MariaDb_Test#tuChoiSchemaCuKhongCoLichSu` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 9 | `MariaDbCollationPreflight_MariaDb_Test#blocksEmptyMismatchBeforeHistoryCreation` | Migration/auth P0 | PASS | collation (1 invocation) |
| 10 | `MariaDbCollationPreflight_MariaDb_Test#recognizesRealFailedMigrationAndPreservesPartialDdl` | Migration/auth P0 | PASS | collation (1 invocation) |
| 11 | `MariaDbCollationPreflight_MariaDb_Test#usesExistingParentAtV16AndVerifiesCompletedV17` | Migration/auth P0 | PASS | collation (1 invocation) |
| 12 | `AnhDaiDienSanPham_MariaDb_Test#trinhDuyetThucUploadXemTruocVaResponsive` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 13 | `BanSaoFixture_MariaDb_Test#dumpVaPhucHoiSqlBsonIndexVaAnhSangDichRieng` | Commerce/UI P0 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 14 | `GoiYPhoBienDemoReport_Test#inBangDiemTop5` | Commerce/UI P0 | PASS | popular (1 invocation) |
| 15 | `HoanTien_MariaDb_Test#webKitRefundSsr` | Commerce/UI P0 | PASS | browser-refund-final (1 invocation) |
| 16 | `HoanTienMigration_MariaDb_Test#freshTuV1VaValidate` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 17 | `HoanTienMigration_MariaDb_Test#nangV11CoAttemptVaV12CoYeuCauCho` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 18 | `KhuyenMaiEmail_MariaDb_Test#doiTraNhieuMucChiNhapPhanDuBanVaGiuNguyenThanhToan` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 19 | `KhuyenMaiEmail_MariaDb_Test#haiYeuCauDongThoiKhongVuotSoLuongDaMua` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 20 | `KhuyenMaiEmail_MariaDb_Test#nangCapV16KhongBatConsentCu` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 21 | `KhuyenMaiEmail_MariaDb_Test#backupCanAllowlistVaCsrf` | Commerce/UI P0 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 22 | `LichSuTuVan_Mongo_Test#restoreDeletedAndExpired` | AI/RAG P1 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 23 | `MaNghiepVu_MariaDb_Test#capMaQuaNgayRollbackVaNhieuKetNoi` | Migration/auth P0 | PASS | collation (1 invocation) |
| 24 | `MongoTat_MariaDb_Test#trangChinhVanChayKhiMongoTat` | Mongo/review P1 | PASS | mongo-off (1 invocation) |
| 25 | `NhapCatalog_MariaDb_Test#smokeTrinhDuyet1440Va390` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 26 | `OAuth2Callback_MariaDb_Test#webKitKhoaMoBaPhuongThuc` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 27 | `OAuth2Callback_MariaDb_Test#webkitDatLaiMatKhauVaXacThucLaiGoogleTrenHaiTab` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 28 | `ThongBaoKhuyenMai_MariaDb_Test#webKitSoanGuiVaDocHaiTabKhongJs` | Commerce/UI P0 | PASS | browser-refund-final (1 invocation) |
| 29 | `ThuVienAnhSanPham_MariaDb_Test#trinhDuyet1440Va390` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 30 | `TuVanFaq_MariaDb_Test#webKitFaqVaTrangThaiChuaKiem` | AI/RAG P1 | PASS | browser-refund-final (1 invocation) |
| 31 | `TuVanRag_MariaDb_Test#webKitReindexAdmin` | AI/RAG P1 | PASS | browser-refund-final (1 invocation), rag-browser-r2 (1 invocation) |
| 32 | `XacThucMigration_MariaDb_Test#baoToanIdLichSuVaChiChuyenDanhTinhCoBangChung(int)` | Migration/auth P0 | PASS | auth-upgrade (2 invocation) |
| 33 | `MongoDanhGia_Store_Test#taoMauSaoLuu` | Mongo/review P1 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 34 | `MongoDanhGia_Store_Test#khoiDongKhiMongoTatRoiTaoIndexTruocGhiSauPhucHoi` | Mongo/review P1 | PASS | mongo-recovery-r2 (1 invocation) |
| 35 | `ReviewBsonCompatibilityTest#documentRoundTripAcrossPackageVersions` | Mongo/review P1 | BLOCKED | bson-current-only (1 invocation) |
| 36 | `DanhTinhOAuthSchema_MariaDb_Test#archiveKhongCapQuyenOauthChoAdmin` | Migration/auth P0 | PASS | oauth-schema (1 invocation) |
| 37 | `DanhTinhOAuthSchema_MariaDb_Test#dangNhapVaChuyenPhuongThucTrenSchemaMoi` | Migration/auth P0 | PASS | oauth-schema (1 invocation) |
