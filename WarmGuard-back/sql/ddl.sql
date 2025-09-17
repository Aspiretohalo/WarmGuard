-- 1. 残疾人档案表
CREATE TABLE disabled_person
(
    id                BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name              VARCHAR(50)                           NOT NULL COMMENT '姓名',
    gender            ENUM ('男', '女')                     NOT NULL COMMENT '性别',
    birth_date        DATE                                  NOT NULL COMMENT '出生日期',
    age               TINYINT                               NOT NULL CHECK (age BETWEEN 0 AND 150) COMMENT '年龄',
    id_card           CHAR(18)                              NOT NULL UNIQUE COMMENT '身份证号',
    disability_type   VARCHAR(50)                           NOT NULL COMMENT '残疾类别',
    disability_level  ENUM ('一级', '二级', '三级', '四级') NOT NULL COMMENT '残疾等级',
    phone             CHAR(11)                              NOT NULL COMMENT '联系电话',
    address           VARCHAR(200)                          NOT NULL COMMENT '家庭住址',
    emergency_contact VARCHAR(50)                           NOT NULL COMMENT '紧急联系人姓名',
    emergency_phone   CHAR(11)                              NOT NULL COMMENT '紧急联系电话',
    remarks           TEXT COMMENT '备注',
    created_at        DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at        DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='残疾人档案表';

-- 2. 服务记录表
CREATE TABLE service_record
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    person_id        BIGINT      NOT NULL COMMENT '关联残疾人ID',
    person_name      VARCHAR(50) NOT NULL COMMENT '残疾人姓名（冗余）',
    service_type     VARCHAR(50) NOT NULL COMMENT '服务类型',
    service_content  TEXT        NOT NULL COMMENT '服务内容',
    service_time     DATETIME    NOT NULL COMMENT '服务时间',
    service_provider VARCHAR(50) NOT NULL COMMENT '服务提供者',
    remarks          TEXT COMMENT '备注',
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='服务记录表';

-- 3. 用户信息表
CREATE TABLE user
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID，主键，自增',
    user_name     VARCHAR(24)  NOT NULL COMMENT '用户名',
    user_account  VARCHAR(16)  NOT NULL UNIQUE COMMENT '用户账号，使用手机号作为账号',
    user_password VARCHAR(255) NOT NULL COMMENT '用户密码，使用MD5加密',
    role          VARCHAR(24) COMMENT '用户角色：admin 或 user',
    delete_flag   tinyint   DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
    create_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    update_time   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    delete_time   TIMESTAMP    NULL COMMENT '记录删除时间'
) COMMENT ='用户信息表';