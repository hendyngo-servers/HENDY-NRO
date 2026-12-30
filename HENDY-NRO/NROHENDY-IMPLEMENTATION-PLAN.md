# NROHENDY — kế hoạch hoàn thiện runtime

## Phạm vi nhánh
Nhánh này đổi định danh build từ HENDY-NRO sang NROHENDY nhưng giữ nguyên package Java `com.girlkun.*` và entry point hiện tại để tránh phá liên kết giữa 379 lớp legacy. Đây là đổi tên sản phẩm/build artifact, chưa phải refactor package.

## Trạng thái đã xác minh từ snapshot
- Ant/NetBeans project, Java source/target 17.
- Entry point khai báo: `com.girlkun.server.ServerManager`.
- Cần bảy JAR gốc trong `lib/`: GirlkunNetwork, girlkundb, Commons Lang, JSON.simple, Lombok, OkHttp và Okio.
- Hai thư viện Girlkun là thư viện custom; không được thay bằng JAR tự đoán hoặc tải từ nguồn không rõ.
- SQL snapshot `Hendy.sql` có 51 bảng, dùng database `hendy`; chưa phải migration production.
- Thiếu `data/girlkun/map/tile_set_info`, map/image binary gốc và Unity/C# project.
- Đăng nhập legacy đang so sánh password trực tiếp; phải migrate đồng bộ website/register/game login sang hash trước khi mở public.

## Cách cài dependency đúng
1. Cài JDK 17 hoặc 21, Apache Ant và MySQL 8/MariaDB tương thích.
2. Lấy đúng bảy JAR từ bản phát hành gốc được cấp quyền, xác minh checksum/license rồi đặt vào `lib/`.
3. Không đổi tên `legacy/Arriety_HENDY.jar` thành các JAR còn thiếu.
4. Chỉ sau khi dependency hoàn chỉnh mới chạy `ant clean jar`.

## MySQL staging
- Tạo database staging riêng tên `hendy`; không import trực tiếp vào production.
- Dùng tài khoản DB riêng, quyền tối thiểu; đặt mật khẩu qua biến môi trường/secret manager, không commit vào Git.
- Sao lưu trước import, kiểm tra schema 51 bảng và các routine tương thích như `SPLIT_STR`.
- Kiểm tra JDBC driver thực tế theo thư viện DB gốc. Chưa thể tuyên bố đăng nhập MySQL thành công khi custom `girlkundb-1.0.0.jar` chưa có và chưa chạy integration test.

## Unity/C# và map binary
Không tạo file giả để lấp chỗ trống. Cần bản backup Unity gốc hoặc đặc tả protocol + asset có quyền sử dụng. Khi có đủ nguồn, bổ sung Unity project, transport/client state, manifest tải asset, importer/validator map và test tương thích server.

## Cổng nghiệm thu
1. Dependency/license/checksum pass.
2. Full Java compile pass trên JDK 17/21.
3. MySQL staging connection + schema smoke test pass.
4. Login/register/select-character test pass sau password migration.
5. TCP client handshake + enter-world pass.
6. Map/NPC/mob/combat/EXP/item/save/recovery tests pass.
7. Unity Windows client build; sau đó mới Android/iOS.
8. Không merge hoặc deploy production trước khi các cổng phù hợp pass.

## Không được tuyên bố
Hiện tại chưa có bằng chứng server boot hoàn chỉnh, MySQL login thành công, gameplay end-to-end hoặc Unity client playable. Các trạng thái này chỉ được đánh dấu hoàn thành sau khi CI chạy test thực tế với dependency hợp lệ và staging service.
