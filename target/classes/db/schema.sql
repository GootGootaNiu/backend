-- ============================================================
-- 三角洲哈夫币租赁 / 担保交易 / 跑刀代肝 平台
-- 数据库：gl_backend
-- 版本：V2（移动端、收藏、订单群、标签、通知、审计）
-- 说明：全新初始化脚本；已有库如需升级请备份后重建。
-- ============================================================

CREATE DATABASE IF NOT EXISTS gl_backend
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE gl_backend;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  username VARCHAR(50) NOT NULL COMMENT '登录账号',
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
  nickname VARCHAR(50) NOT NULL COMMENT '昵称',
  phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  role VARCHAR(20) NOT NULL COMMENT 'BUYER/SUPPLIER/ADMIN/CS',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0封禁',
  real_name_status TINYINT NOT NULL DEFAULT 0 COMMENT '0未实名 1已实名',
  avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品表（账号租赁 / 哈夫币出租 / 哈夫币出售 / 跑刀代肝）
CREATE TABLE IF NOT EXISTS t_goods (
  id BIGINT NOT NULL AUTO_INCREMENT,
  supplier_id BIGINT NOT NULL COMMENT '供方 ID',
  type VARCHAR(30) NOT NULL COMMENT 'COIN_SALE/MISSION/BOOST/ACCOUNT_RENT',
  title VARCHAR(120) NOT NULL,
  subtitle VARCHAR(200) DEFAULT NULL,
  description TEXT,
  price DECIMAL(12,2) NOT NULL COMMENT '参考售价/租金',
  unit VARCHAR(20) NOT NULL DEFAULT '份',
  stock INT NOT NULL DEFAULT 0,
  deposit DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  min_qty INT NOT NULL DEFAULT 1,
  delivery_desc VARCHAR(255) DEFAULT NULL,
  duration_options VARCHAR(255) DEFAULT NULL,
  guarantee_desc VARCHAR(255) DEFAULT NULL,
  images TEXT COMMENT '图片 JSON 数组',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ON_SALE/FROZEN/FORCE_OFF/OFF_SALE/REJECTED',
  audit_remark VARCHAR(255) DEFAULT NULL,
  sort_weight INT NOT NULL DEFAULT 0,
  coin_amount BIGINT NOT NULL DEFAULT 0 COMMENT '哈夫币数量',
  exchange_rate DECIMAL(10,4) NOT NULL DEFAULT 40.0000 COMMENT '发布时兑换比例',
  tags VARCHAR(500) DEFAULT '' COMMENT '标签 CSV',
  can_rent TINYINT NOT NULL DEFAULT 1 COMMENT '是否可租',
  can_sale TINYINT NOT NULL DEFAULT 1 COMMENT '是否可售',
  delivery_minutes INT NOT NULL DEFAULT 5 COMMENT '交付时长(分钟)',
  delivery_days INT NOT NULL DEFAULT 1 COMMENT '分几天交付',
  kd VARCHAR(20) DEFAULT '',
  rank_name VARCHAR(50) DEFAULT '',
  game_level INT NOT NULL DEFAULT 0,
  special_forces VARCHAR(100) DEFAULT '',
  insurance_grid VARCHAR(20) DEFAULT '',
  helmet_level VARCHAR(20) DEFAULT '',
  armor_level VARCHAR(20) DEFAULT '',
  red_egg VARCHAR(50) DEFAULT '',
  skins TEXT COMMENT '皮肤 CSV',
  gun_skins TEXT COMMENT '枪皮 CSV',
  login_method VARCHAR(50) DEFAULT '' COMMENT 'QQ/微信/账号',
  mission_type VARCHAR(50) DEFAULT '' COMMENT '任务代练类型',
  start_progress VARCHAR(100) DEFAULT '' COMMENT '任务起始进度',
  target_progress VARCHAR(100) DEFAULT '' COMMENT '任务目标进度',
  delivery_cycle VARCHAR(20) DEFAULT '普通' COMMENT '普通/加急',
  daily_limit INT NOT NULL DEFAULT 0 COMMENT '当日可接任务上限',
  task_packages TEXT COMMENT '任务套餐',
  compensation_plan VARCHAR(50) DEFAULT '普通赔付',
  compensation_fee_rate DECIMAL(6,2) NOT NULL DEFAULT 0.00 COMMENT '赔付服务费%',
  rent_packages TEXT COMMENT '租期套餐 JSON',
  favorite_count INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_type_status (type, status),
  KEY idx_supplier (supplier_id),
  KEY idx_coin (coin_amount)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 订单表
CREATE TABLE IF NOT EXISTS t_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL,
  type VARCHAR(30) NOT NULL,
  goods_id BIGINT NOT NULL,
  goods_title VARCHAR(120) NOT NULL,
  buyer_id BIGINT NOT NULL,
  supplier_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  unit_price DECIMAL(12,2) NOT NULL,
  rent_amount DECIMAL(12,2) NOT NULL,
  deposit_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  commission_rate DECIMAL(6,4) NOT NULL DEFAULT 0.0200,
  commission_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total_amount DECIMAL(12,2) NOT NULL,
  status VARCHAR(30) NOT NULL,
  pay_type VARCHAR(20) NOT NULL DEFAULT 'BALANCE' COMMENT 'BALANCE/ALIPAY',
  delivery_proof TEXT,
  return_proof TEXT,
  buyer_remark VARCHAR(500) DEFAULT NULL,
  supplier_remark VARCHAR(500) DEFAULT NULL,
  close_reason VARCHAR(255) DEFAULT NULL,
  paid_at DATETIME DEFAULT NULL,
  delivered_at DATETIME DEFAULT NULL,
  completed_at DATETIME DEFAULT NULL,
  auto_confirm_at DATETIME DEFAULT NULL,
  lock_expire_at DATETIME DEFAULT NULL COMMENT '待支付锁单过期时间',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_buyer_status (buyer_id, status),
  KEY idx_supplier_status (supplier_id, status),
  KEY idx_type_status (type, status),
  KEY idx_lock (status, lock_expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 钱包
CREATE TABLE IF NOT EXISTS t_wallet (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
  frozen DECIMAL(14,2) NOT NULL DEFAULT 0.00,
  deposit_frozen DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '订单押金冻结',
  withdraw_frozen DECIMAL(14,2) NOT NULL DEFAULT 0.00 COMMENT '提现冻结',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包表';

-- 资金流水
CREATE TABLE IF NOT EXISTS t_wallet_flow (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  order_id BIGINT DEFAULT NULL,
  type VARCHAR(30) NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  balance_after DECIMAL(14,2) NOT NULL DEFAULT 0.00,
  remark VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_time (user_id, created_at),
  KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金流水表';

-- 申诉
CREATE TABLE IF NOT EXISTS t_appeal (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  type VARCHAR(50) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  evidence TEXT,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  admin_id BIGINT DEFAULT NULL,
  result VARCHAR(500) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handled_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_order (order_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申诉工单表';

-- 附件
CREATE TABLE IF NOT EXISTS t_attachment (
  id BIGINT NOT NULL AUTO_INCREMENT,
  biz_type VARCHAR(30) NOT NULL,
  biz_id BIGINT DEFAULT NULL,
  file_name VARCHAR(255) NOT NULL,
  file_url VARCHAR(500) NOT NULL,
  file_type VARCHAR(30) NOT NULL,
  file_size BIGINT NOT NULL DEFAULT 0,
  uploader_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='附件表';

-- 提现
CREATE TABLE IF NOT EXISTS t_withdraw (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  fee DECIMAL(14,2) NOT NULL DEFAULT 0.00,
  actual_amount DECIMAL(14,2) NOT NULL,
  account_name VARCHAR(50) DEFAULT '' COMMENT '收款人姓名',
  account VARCHAR(100) NOT NULL COMMENT '收款账号',
  channel VARCHAR(20) DEFAULT 'ALIPAY' COMMENT 'ALIPAY/WECHAT',
  qr_url VARCHAR(500) DEFAULT '' COMMENT '收款码',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING待审核/REVIEWED待财务打款/APPROVED已打款/REJECTED驳回',
  review_admin_id BIGINT DEFAULT NULL,
  review_at DATETIME DEFAULT NULL,
  pay_admin_id BIGINT DEFAULT NULL,
  pay_at DATETIME DEFAULT NULL,
  transfer_no VARCHAR(100) DEFAULT '' COMMENT '转账单号',
  pay_voucher VARCHAR(500) DEFAULT '' COMMENT '打款凭证',
  admin_id BIGINT DEFAULT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handled_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请表';

-- 用户收款账户
CREATE TABLE IF NOT EXISTS t_user_account (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  channel VARCHAR(20) NOT NULL DEFAULT 'ALIPAY' COMMENT 'ALIPAY/WECHAT',
  account_name VARCHAR(50) NOT NULL,
  account_no VARCHAR(100) NOT NULL,
  qr_url VARCHAR(500) DEFAULT '',
  is_default TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收款账户';

-- 充值记录
CREATE TABLE IF NOT EXISTS t_recharge (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  amount DECIMAL(14,2) NOT NULL,
  method VARCHAR(20) NOT NULL DEFAULT 'ALIPAY' COMMENT 'ALIPAY/WECHAT',
  remark_code VARCHAR(80) DEFAULT '' COMMENT '转账备注码',
  screenshot VARCHAR(500) DEFAULT '' COMMENT '转账截图',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED',
  review_admin_id BIGINT DEFAULT NULL,
  review_at DATETIME DEFAULT NULL,
  reject_reason VARCHAR(255) DEFAULT '',
  alipay_trade_no VARCHAR(100) DEFAULT '' COMMENT '支付宝交易号',
  notify_time DATETIME DEFAULT NULL COMMENT '异步回调时间',
  remark VARCHAR(255) DEFAULT '',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录';

-- 系统配置
CREATE TABLE IF NOT EXISTS t_config (
  config_key VARCHAR(50) NOT NULL,
  config_value VARCHAR(500) NOT NULL,
  remark VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 商品标签
CREATE TABLE IF NOT EXISTS t_tag (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  group_name VARCHAR(30) NOT NULL DEFAULT '特色',
  color VARCHAR(20) NOT NULL DEFAULT '#22c55e',
  enabled TINYINT NOT NULL DEFAULT 1,
  sort INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品标签表';

-- 收藏
CREATE TABLE IF NOT EXISTS t_favorite (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  goods_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_goods (user_id, goods_id),
  KEY idx_goods (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 订单专属会话群
CREATE TABLE IF NOT EXISTS t_chat_group (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(40) NOT NULL,
  buyer_id BIGINT NOT NULL,
  supplier_id BIGINT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/CLOSED/ARBITRATION',
  close_reason VARCHAR(255) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  closed_at DATETIME DEFAULT NULL,
  reopened_at DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order (order_id),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单群表';

-- 群成员
CREATE TABLE IF NOT EXISTS t_chat_member (
  id BIGINT NOT NULL AUTO_INCREMENT,
  group_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  member_role VARCHAR(20) NOT NULL COMMENT 'BUYER/SUPPLIER/ADMIN/CS',
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_group_user (group_id, user_id),
  KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单群成员表';

-- 订单群已读记录
CREATE TABLE IF NOT EXISTS t_chat_read (
  id BIGINT NOT NULL AUTO_INCREMENT,
  group_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  last_read_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_group_user (group_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单群已读记录';

-- 聊天消息（永久留存）
CREATE TABLE IF NOT EXISTS t_chat_message (
  id BIGINT NOT NULL AUTO_INCREMENT,
  group_id BIGINT NOT NULL,
  sender_id BIGINT DEFAULT NULL COMMENT '系统消息为 NULL',
  sender_role VARCHAR(20) NOT NULL COMMENT 'BUYER/SUPPLIER/ADMIN/SYSTEM',
  msg_type VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT/SYSTEM',
  content VARCHAR(2000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_group_time (group_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单群消息表';

-- 站内通知
CREATE TABLE IF NOT EXISTS t_notification (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  type VARCHAR(30) NOT NULL COMMENT 'ORDER/CHAT/WITHDRAW/GOODS/APPEAL/SYSTEM',
  title VARCHAR(100) NOT NULL,
  content VARCHAR(500) NOT NULL,
  biz_id BIGINT DEFAULT NULL,
  is_read TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知表';

-- 管理员操作审计日志（只增不删）
CREATE TABLE IF NOT EXISTS t_audit_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  admin_id BIGINT NOT NULL,
  action VARCHAR(50) NOT NULL,
  target_type VARCHAR(30) NOT NULL,
  target_id BIGINT DEFAULT NULL,
  before_value VARCHAR(1000) DEFAULT NULL,
  after_value VARCHAR(1000) DEFAULT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_admin_time (admin_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员审计日志';

-- 首页轮播图
CREATE TABLE IF NOT EXISTS t_banner (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL DEFAULT '',
  subtitle VARCHAR(255) DEFAULT '',
  button_text VARCHAR(50) DEFAULT '立即查看',
  link_url VARCHAR(255) DEFAULT '/goods?type=COIN_SALE',
  image_url VARCHAR(500) NOT NULL,
  sort INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图';
