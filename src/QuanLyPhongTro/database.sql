
CREATE DATABASE IF NOT EXISTS quan_ly_phong_tro
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quan_ly_phong_tro;

CREATE TABLE IF NOT EXISTS phong_tro (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    so_phong    VARCHAR(10)  NOT NULL UNIQUE,
    loai_phong  VARCHAR(50)  DEFAULT 'Phòng thường',
    gia_thue    DOUBLE       NOT NULL,
    dien_tich   DOUBLE       DEFAULT 0,
    trang_thai  VARCHAR(20)  DEFAULT 'Trống',  
    mo_ta       TEXT
);


CREATE TABLE IF NOT EXISTS khach_thue (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    ho_ten          VARCHAR(100) NOT NULL,
    cmnd            VARCHAR(20)  UNIQUE,
    ngay_sinh       DATE,
    gioi_tinh       VARCHAR(10)  DEFAULT 'Nam',
    so_dien_thoai   VARCHAR(15),
    dia_chi         VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS hop_dong (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_phong        INT  NOT NULL,
    id_khach        INT  NOT NULL,
    ngay_bat_dau    DATE NOT NULL,
    ngay_ket_thuc   DATE,
    tien_coc        DOUBLE  DEFAULT 0,
    trang_thai      VARCHAR(20) DEFAULT 'Đang thuê',  
    FOREIGN KEY (id_phong) REFERENCES phong_tro(id),
    FOREIGN KEY (id_khach) REFERENCES khach_thue(id)
);

CREATE TABLE IF NOT EXISTS hoa_don (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    id_hop_dong         INT NOT NULL,
    thang               INT NOT NULL,
    nam                 INT NOT NULL,
    chi_so_dien_cu      INT    DEFAULT 0,
    chi_so_dien_moi     INT    DEFAULT 0,
    chi_so_nuoc_cu      INT    DEFAULT 0,
    chi_so_nuoc_moi     INT    DEFAULT 0,
    don_gia_dien        DOUBLE DEFAULT 3500,
    don_gia_nuoc        DOUBLE DEFAULT 15000,
    tien_phong          DOUBLE DEFAULT 0,
    tong_tien           DOUBLE DEFAULT 0,
    ngay_tao            DATE,
    trang_thai          VARCHAR(20) DEFAULT 'Chưa thanh toán',  
    FOREIGN KEY (id_hop_dong) REFERENCES hop_dong(id)
);


INSERT INTO phong_tro (so_phong, loai_phong, gia_thue, dien_tich, trang_thai, mo_ta) VALUES
('P101', 'Phòng thường',   1500000, 18, 'Đã thuê', 'Phòng tầng 1, có cửa sổ'),
('P102', 'Phòng thường',   1500000, 18, 'Trống',   'Phòng tầng 1'),
('P201', 'Phòng cao cấp',  2500000, 25, 'Đã thuê', 'Phòng tầng 2, có ban công'),
('P202', 'Phòng cao cấp',  2500000, 25, 'Trống',   'Phòng tầng 2'),
('P301', 'Căn hộ mini',    3500000, 35, 'Trống',   'Căn hộ đầy đủ tiện nghi');

INSERT INTO khach_thue (ho_ten, cmnd, ngay_sinh, gioi_tinh, so_dien_thoai, dia_chi) VALUES
('Nguyễn Văn An',   '001234567890', '2000-05-15', 'Nam',  '0901234567', 'Đà Nẵng'),
('Trần Thị Bình',   '001234567891', '1998-08-20', 'Nữ',   '0912345678', 'Huế'),
('Lê Văn Cường',    '001234567892', '2001-03-10', 'Nam',  '0923456789', 'Quảng Nam');

INSERT INTO hop_dong (id_phong, id_khach, ngay_bat_dau, ngay_ket_thuc, tien_coc, trang_thai) VALUES
(1, 1, '2024-01-01', NULL, 3000000, 'Đang thuê'),
(3, 2, '2024-03-01', NULL, 5000000, 'Đang thuê');
