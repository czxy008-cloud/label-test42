-- =====================================================
-- 私人画廊藏品管理系统 数据库初始化脚本
-- 数据库: PostgreSQL 14+
-- 作者: Gallery Management System
-- 说明: 执行前请确保已创建数据库 gallery_db
-- =====================================================

-- 切换到目标数据库
-- \c gallery_db;

-- =====================================================
-- 一、系统基础表
-- =====================================================

-- -----------------------------------------------------
-- 表1: sys_user - 系统用户表
-- 描述: 存储系统管理员和普通用户账号，用于Spring Security认证
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGSERIAL           PRIMARY KEY,
    username        VARCHAR(50)         NOT NULL UNIQUE,
    password        VARCHAR(255)        NOT NULL,
    real_name       VARCHAR(50),
    email           VARCHAR(100),
    phone           VARCHAR(20),
    role            VARCHAR(20)         NOT NULL DEFAULT 'USER',
    enabled         BOOLEAN             NOT NULL DEFAULT TRUE,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 表注释
COMMENT ON TABLE  sys_user                 IS '系统用户表';
COMMENT ON COLUMN sys_user.id              IS '用户ID，主键自增';
COMMENT ON COLUMN sys_user.username        IS '登录用户名，唯一';
COMMENT ON COLUMN sys_user.password        IS '密码，BCrypt加密存储';
COMMENT ON COLUMN sys_user.real_name       IS '真实姓名';
COMMENT ON COLUMN sys_user.email           IS '邮箱';
COMMENT ON COLUMN sys_user.phone           IS '联系电话';
COMMENT ON COLUMN sys_user.role            IS '角色：ADMIN-管理员，USER-普通用户';
COMMENT ON COLUMN sys_user.enabled         IS '是否启用：true-启用，false-禁用';
COMMENT ON COLUMN sys_user.create_time     IS '创建时间';
COMMENT ON COLUMN sys_user.update_time     IS '更新时间';

-- 初始化默认管理员账号（密码: admin123，需通过BCrypt加密后使用）
INSERT INTO sys_user (username, password, real_name, role) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'ADMIN')
ON CONFLICT (username) DO NOTHING;

-- =====================================================
-- 二、藏品管理模块
-- =====================================================

-- -----------------------------------------------------
-- 表2: artwork - 藏品主表
-- 描述: 存储画作/艺术品的核心信息
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS artwork (
    id              BIGSERIAL           PRIMARY KEY,
    artwork_no      VARCHAR(50)         NOT NULL UNIQUE,
    title           VARCHAR(200)        NOT NULL,
    artist          VARCHAR(100),
    creation_year   VARCHAR(20),
    material        VARCHAR(100),
    width_cm        DECIMAL(10,2),
    height_cm       DECIMAL(10,2),
    purchase_channel VARCHAR(200),
    purchase_date   DATE,
    purchase_price  DECIMAL(15,2),
    status          VARCHAR(20)         NOT NULL DEFAULT 'IN_STOCK',
    description     TEXT,
    create_by       BIGINT              NOT NULL,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN             NOT NULL DEFAULT FALSE
);

COMMENT ON TABLE  artwork                  IS '藏品主表';
COMMENT ON COLUMN artwork.id               IS '藏品ID，主键自增';
COMMENT ON COLUMN artwork.artwork_no       IS '藏品编号，业务唯一标识';
COMMENT ON COLUMN artwork.title            IS '作品名称';
COMMENT ON COLUMN artwork.artist           IS '艺术家';
COMMENT ON COLUMN artwork.creation_year    IS '创作年代';
COMMENT ON COLUMN artwork.material         IS '材质（如：布面油画、纸本水墨等）';
COMMENT ON COLUMN artwork.width_cm         IS '宽度（厘米）';
COMMENT ON COLUMN artwork.height_cm        IS '高度（厘米）';
COMMENT ON COLUMN artwork.purchase_channel IS '购入渠道';
COMMENT ON COLUMN artwork.purchase_date    IS '购入日期';
COMMENT ON COLUMN artwork.purchase_price   IS '购入价格';
COMMENT ON COLUMN artwork.status           IS '状态：IN_STOCK-在库，LOANED-外借';
COMMENT ON COLUMN artwork.description      IS '作品描述';
COMMENT ON COLUMN artwork.create_by        IS '创建人ID';
COMMENT ON COLUMN artwork.create_time      IS '创建时间';
COMMENT ON COLUMN artwork.update_time      IS '更新时间';
COMMENT ON COLUMN artwork.deleted          IS '逻辑删除标记';

-- 索引
CREATE INDEX IF NOT EXISTS idx_artwork_artist ON artwork(artist);
CREATE INDEX IF NOT EXISTS idx_artwork_status ON artwork(status);
CREATE INDEX IF NOT EXISTS idx_artwork_year ON artwork(creation_year);

-- -----------------------------------------------------
-- 表3: artwork_image - 藏品图片表
-- 描述: 存储藏品的高清图片及EXIF元数据
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS artwork_image (
    id              BIGSERIAL           PRIMARY KEY,
    artwork_id      BIGINT              NOT NULL REFERENCES artwork(id) ON DELETE CASCADE,
    file_name       VARCHAR(255)        NOT NULL,
    file_path       VARCHAR(500)        NOT NULL,
    file_size       BIGINT              NOT NULL,
    file_type       VARCHAR(50),
    width_px        INTEGER,
    height_px       INTEGER,
    camera_make     VARCHAR(100),
    camera_model    VARCHAR(100),
    lens            VARCHAR(200),
    focal_length    VARCHAR(50),
    aperture        VARCHAR(20),
    shutter_speed   VARCHAR(20),
    iso             VARCHAR(20),
    shoot_time      TIMESTAMP,
    gps_latitude    DECIMAL(10,7),
    gps_longitude   DECIMAL(10,7),
    exif_raw        TEXT,
    is_cover        BOOLEAN             NOT NULL DEFAULT FALSE,
    sort_order      INTEGER             NOT NULL DEFAULT 0,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE  artwork_image            IS '藏品图片表';
COMMENT ON COLUMN artwork_image.id         IS '图片ID，主键自增';
COMMENT ON COLUMN artwork_image.artwork_id IS '关联藏品ID';
COMMENT ON COLUMN artwork_image.file_name  IS '原始文件名';
COMMENT ON COLUMN artwork_image.file_path  IS '存储路径';
COMMENT ON COLUMN artwork_image.file_size  IS '文件大小（字节）';
COMMENT ON COLUMN artwork_image.file_type  IS '文件类型（MIME）';
COMMENT ON COLUMN artwork_image.width_px   IS '图片宽度（像素）';
COMMENT ON COLUMN artwork_image.height_px  IS '图片高度（像素）';
COMMENT ON COLUMN artwork_image.camera_make IS '相机品牌（EXIF提取）';
COMMENT ON COLUMN artwork_image.camera_model IS '相机型号（EXIF提取）';
COMMENT ON COLUMN artwork_image.lens       IS '镜头信息（EXIF提取）';
COMMENT ON COLUMN artwork_image.focal_length IS '焦距（EXIF提取）';
COMMENT ON COLUMN artwork_image.aperture   IS '光圈（EXIF提取）';
COMMENT ON COLUMN artwork_image.shutter_speed IS '快门速度（EXIF提取）';
COMMENT ON COLUMN artwork_image.iso        IS 'ISO感光度（EXIF提取）';
COMMENT ON COLUMN artwork_image.shoot_time IS '拍摄时间（EXIF提取）';
COMMENT ON COLUMN artwork_image.gps_latitude IS 'GPS纬度（EXIF提取）';
COMMENT ON COLUMN artwork_image.gps_longitude IS 'GPS经度（EXIF提取）';
COMMENT ON COLUMN artwork_image.exif_raw   IS '原始EXIF数据（JSON格式）';
COMMENT ON COLUMN artwork_image.is_cover   IS '是否为封面图';
COMMENT ON COLUMN artwork_image.sort_order IS '排序序号';
COMMENT ON COLUMN artwork_image.create_time IS '创建时间';

-- 索引
CREATE INDEX IF NOT EXISTS idx_artwork_image_artwork ON artwork_image(artwork_id);

-- =====================================================
-- 三、虚拟策展引擎模块
-- =====================================================

-- -----------------------------------------------------
-- 表4: exhibition - 展览表
-- 描述: 存储线上展览主题信息
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS exhibition (
    id              BIGSERIAL           PRIMARY KEY,
    exhibition_no   VARCHAR(50)         NOT NULL UNIQUE,
    title           VARCHAR(200)        NOT NULL,
    subtitle        VARCHAR(500),
    description     TEXT,
    cover_image     VARCHAR(500),
    share_token     VARCHAR(64)         NOT NULL UNIQUE,
    view_count      BIGINT              NOT NULL DEFAULT 0,
    total_duration  BIGINT              NOT NULL DEFAULT 0,
    published       BOOLEAN             NOT NULL DEFAULT FALSE,
    publish_time    TIMESTAMP,
    create_by       BIGINT              NOT NULL,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN             NOT NULL DEFAULT FALSE
);

COMMENT ON TABLE  exhibition               IS '展览表';
COMMENT ON COLUMN exhibition.id            IS '展览ID，主键自增';
COMMENT ON COLUMN exhibition.exhibition_no IS '展览编号';
COMMENT ON COLUMN exhibition.title         IS '展览主题';
COMMENT ON COLUMN exhibition.subtitle      IS '展览副标题';
COMMENT ON COLUMN exhibition.description   IS '展览描述';
COMMENT ON COLUMN exhibition.cover_image   IS '展览封面图';
COMMENT ON COLUMN exhibition.share_token   IS '分享令牌，用于生成专属链接';
COMMENT ON COLUMN exhibition.view_count    IS '浏览次数';
COMMENT ON COLUMN exhibition.total_duration IS '累计浏览时长（秒）';
COMMENT ON COLUMN exhibition.published     IS '是否已发布';
COMMENT ON COLUMN exhibition.publish_time  IS '发布时间';
COMMENT ON COLUMN exhibition.create_by     IS '创建人ID';
COMMENT ON COLUMN exhibition.create_time   IS '创建时间';
COMMENT ON COLUMN exhibition.update_time   IS '更新时间';
COMMENT ON COLUMN exhibition.deleted       IS '逻辑删除标记';

-- 索引
CREATE INDEX IF NOT EXISTS idx_exhibition_token ON exhibition(share_token);
CREATE INDEX IF NOT EXISTS idx_exhibition_published ON exhibition(published);

-- -----------------------------------------------------
-- 表5: exhibition_artwork - 展览藏品关联表
-- 描述: 存储展览与藏品的关联关系及排序
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS exhibition_artwork (
    id              BIGSERIAL           PRIMARY KEY,
    exhibition_id   BIGINT              NOT NULL REFERENCES exhibition(id) ON DELETE CASCADE,
    artwork_id      BIGINT              NOT NULL REFERENCES artwork(id) ON DELETE CASCADE,
    sort_order      INTEGER             NOT NULL DEFAULT 0,
    hotspot_data    JSONB,
    view_count      BIGINT              NOT NULL DEFAULT 0,
    total_duration  BIGINT              NOT NULL DEFAULT 0,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(exhibition_id, artwork_id)
);

COMMENT ON TABLE  exhibition_artwork              IS '展览藏品关联表';
COMMENT ON COLUMN exhibition_artwork.id           IS '关联ID，主键自增';
COMMENT ON COLUMN exhibition_artwork.exhibition_id IS '展览ID';
COMMENT ON COLUMN exhibition_artwork.artwork_id   IS '藏品ID';
COMMENT ON COLUMN exhibition_artwork.sort_order   IS '排序序号（支持拖拽排序）';
COMMENT ON COLUMN exhibition_artwork.hotspot_data IS '热点区域数据（JSON格式，存储热点坐标、次数等）';
COMMENT ON COLUMN exhibition_artwork.view_count   IS '该画作在展览中的浏览次数';
COMMENT ON COLUMN exhibition_artwork.total_duration IS '该画作在展览中的累计浏览时长（秒）';
COMMENT ON COLUMN exhibition_artwork.create_time  IS '创建时间';

-- 索引
CREATE INDEX IF NOT EXISTS idx_exhibition_artwork_exhibition ON exhibition_artwork(exhibition_id);
CREATE INDEX IF NOT EXISTS idx_exhibition_artwork_artwork ON exhibition_artwork(artwork_id);

-- -----------------------------------------------------
-- 表6: visitor_log - 访客浏览记录表
-- 描述: 记录访客的浏览行为数据
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS visitor_log (
    id              BIGSERIAL           PRIMARY KEY,
    exhibition_id   BIGINT              NOT NULL REFERENCES exhibition(id) ON DELETE CASCADE,
    visitor_id      VARCHAR(64)         NOT NULL,
    ip_address      VARCHAR(45),
    user_agent      VARCHAR(500),
    enter_time      TIMESTAMP           NOT NULL,
    leave_time      TIMESTAMP,
    duration        BIGINT              NOT NULL DEFAULT 0,
    artwork_views   JSONB,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE  visitor_log              IS '访客浏览记录表';
COMMENT ON COLUMN visitor_log.id           IS '记录ID，主键自增';
COMMENT ON COLUMN visitor_log.exhibition_id IS '展览ID';
COMMENT ON COLUMN visitor_log.visitor_id   IS '访客标识（Cookie/设备ID）';
COMMENT ON COLUMN visitor_log.ip_address   IS 'IP地址';
COMMENT ON COLUMN visitor_log.user_agent   IS '用户代理（浏览器信息）';
COMMENT ON COLUMN visitor_log.enter_time   IS '进入时间';
COMMENT ON COLUMN visitor_log.leave_time   IS '离开时间';
COMMENT ON COLUMN visitor_log.duration     IS '浏览时长（秒）';
COMMENT ON COLUMN visitor_log.artwork_views IS '画作浏览详情（JSON格式，记录每个画作的浏览时长）';
COMMENT ON COLUMN visitor_log.create_time  IS '创建时间';

-- 索引
CREATE INDEX IF NOT EXISTS idx_visitor_log_exhibition ON visitor_log(exhibition_id);
CREATE INDEX IF NOT EXISTS idx_visitor_log_visitor ON visitor_log(visitor_id);

-- =====================================================
-- 四、收藏家关系维护模块
-- =====================================================

-- -----------------------------------------------------
-- 表7: collector - 收藏家表
-- 描述: 存储收藏家基本信息
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS collector (
    id              BIGSERIAL           PRIMARY KEY,
    collector_no    VARCHAR(50)         NOT NULL UNIQUE,
    name            VARCHAR(100)        NOT NULL,
    gender          VARCHAR(10),
    birthday        DATE,
    phone           VARCHAR(20),
    email           VARCHAR(100),
    address         VARCHAR(500),
    preferred_style VARCHAR(200),
    preferred_artists TEXT[],
    budget_range    VARCHAR(50),
    birthday_remind BOOLEAN             NOT NULL DEFAULT TRUE,
    push_tags       TEXT[],
    remark          TEXT,
    create_by       BIGINT              NOT NULL,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN             NOT NULL DEFAULT FALSE
);

COMMENT ON TABLE  collector                IS '收藏家表';
COMMENT ON COLUMN collector.id             IS '收藏家ID，主键自增';
COMMENT ON COLUMN collector.collector_no   IS '收藏家编号';
COMMENT ON COLUMN collector.name           IS '姓名';
COMMENT ON COLUMN collector.gender         IS '性别：MALE-男，FEMALE-女';
COMMENT ON COLUMN collector.birthday       IS '生日';
COMMENT ON COLUMN collector.phone          IS '联系电话';
COMMENT ON COLUMN collector.email          IS '邮箱';
COMMENT ON COLUMN collector.address        IS '联系地址';
COMMENT ON COLUMN collector.preferred_style IS '偏好风格（如：当代艺术、古典油画等）';
COMMENT ON COLUMN collector.preferred_artists IS '偏好艺术家（数组）';
COMMENT ON COLUMN collector.budget_range   IS '预算范围';
COMMENT ON COLUMN collector.birthday_remind IS '是否开启生日提醒';
COMMENT ON COLUMN collector.push_tags      IS '新品推送标签（数组）';
COMMENT ON COLUMN collector.remark         IS '备注';
COMMENT ON COLUMN collector.create_by      IS '创建人ID';
COMMENT ON COLUMN collector.create_time    IS '创建时间';
COMMENT ON COLUMN collector.update_time    IS '更新时间';
COMMENT ON COLUMN collector.deleted        IS '逻辑删除标记';

-- 索引
CREATE INDEX IF NOT EXISTS idx_collector_name ON collector(name);
CREATE INDEX IF NOT EXISTS idx_collector_birthday ON collector(EXTRACT(MONTH FROM birthday), EXTRACT(DAY FROM birthday));

-- -----------------------------------------------------
-- 表8: transaction - 交易记录表
-- 描述: 存储与收藏家的交易记录
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS transaction (
    id              BIGSERIAL           PRIMARY KEY,
    transaction_no  VARCHAR(50)         NOT NULL UNIQUE,
    collector_id    BIGINT              NOT NULL REFERENCES collector(id) ON DELETE CASCADE,
    artwork_id      BIGINT              REFERENCES artwork(id) ON DELETE SET NULL,
    type            VARCHAR(20)         NOT NULL,
    amount          DECIMAL(15,2)       NOT NULL,
    transaction_date DATE               NOT NULL,
    status          VARCHAR(20)         NOT NULL DEFAULT 'COMPLETED',
    description     TEXT,
    create_by       BIGINT              NOT NULL,
    create_time     TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         BOOLEAN             NOT NULL DEFAULT FALSE
);

COMMENT ON TABLE  transaction              IS '交易记录表';
COMMENT ON COLUMN transaction.id           IS '交易ID，主键自增';
COMMENT ON COLUMN transaction.transaction_no IS '交易编号';
COMMENT ON COLUMN transaction.collector_id IS '关联收藏家ID';
COMMENT ON COLUMN transaction.artwork_id   IS '关联藏品ID';
COMMENT ON COLUMN transaction.type         IS '交易类型：PURCHASE-购入，SALE-售出，RENT-租赁';
COMMENT ON COLUMN transaction.amount       IS '交易金额';
COMMENT ON COLUMN transaction.transaction_date IS '交易日期';
COMMENT ON COLUMN transaction.status       IS '交易状态：PENDING-待处理，COMPLETED-已完成，CANCELLED-已取消';
COMMENT ON COLUMN transaction.description  IS '交易描述';
COMMENT ON COLUMN transaction.create_by    IS '创建人ID';
COMMENT ON COLUMN transaction.create_time  IS '创建时间';
COMMENT ON COLUMN transaction.deleted      IS '逻辑删除标记';

-- 索引
CREATE INDEX IF NOT EXISTS idx_transaction_collector ON transaction(collector_id);
CREATE INDEX IF NOT EXISTS idx_transaction_artwork ON transaction(artwork_id);
CREATE INDEX IF NOT EXISTS idx_transaction_date ON transaction(transaction_date);

-- =====================================================
-- 五、函数与触发器
-- =====================================================

-- -----------------------------------------------------
-- 函数: update_time_trigger()
-- 描述: 自动更新update_time字段的触发器函数
-- -----------------------------------------------------
CREATE OR REPLACE FUNCTION update_time_trigger()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- -----------------------------------------------------
-- 触发器: 为需要自动更新时间的表绑定触发器
-- -----------------------------------------------------
DROP TRIGGER IF EXISTS trigger_update_time_sys_user ON sys_user;
CREATE TRIGGER trigger_update_time_sys_user
    BEFORE UPDATE ON sys_user
    FOR EACH ROW EXECUTE FUNCTION update_time_trigger();

DROP TRIGGER IF EXISTS trigger_update_time_artwork ON artwork;
CREATE TRIGGER trigger_update_time_artwork
    BEFORE UPDATE ON artwork
    FOR EACH ROW EXECUTE FUNCTION update_time_trigger();

DROP TRIGGER IF EXISTS trigger_update_time_exhibition ON exhibition;
CREATE TRIGGER trigger_update_time_exhibition
    BEFORE UPDATE ON exhibition
    FOR EACH ROW EXECUTE FUNCTION update_time_trigger();

DROP TRIGGER IF EXISTS trigger_update_time_collector ON collector;
CREATE TRIGGER trigger_update_time_collector
    BEFORE UPDATE ON collector
    FOR EACH ROW EXECUTE FUNCTION update_time_trigger();

DROP TRIGGER IF EXISTS trigger_update_time_transaction ON transaction;
CREATE TRIGGER trigger_update_time_transaction
    BEFORE UPDATE ON transaction
    FOR EACH ROW EXECUTE FUNCTION update_time_trigger();

-- =====================================================
-- 脚本执行完成
-- =====================================================
