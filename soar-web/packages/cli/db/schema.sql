/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : PostgreSQL-compatible source (V2 baseline)
 Source Server Version : 90001 (9.0.1)
 Source Host           : localhost:3306
 Source Schema         : soar

 Target Server Type    : PostgreSQL V2
 Target Server Version : 90001 (9.0.1)
 File Encoding         : 65001

 Date: 04/07/2026 15:09:29
*/

SET client_encoding = 'UTF8';
-- PostgreSQL does not support FOREIGN_KEY_CHECKS; constraints are handled natively.

-- ----------------------------
-- Table structure for gen_table
-- ----------------------------
DROP TABLE IF EXISTS "gen_table" CASCADE;
CREATE TABLE "gen_table" (
  "id" bigint NOT NULL,
  "table_name" varchar(200) DEFAULT '',
  "table_comment" varchar(500) DEFAULT '',
  "sub_table_name" varchar(64) DEFAULT NULL,
  "sub_table_fk_name" varchar(64) DEFAULT NULL,
  "class_name" varchar(100) DEFAULT '',
  "tpl_category" varchar(200) DEFAULT 'crud',
  "package_name" varchar(100) DEFAULT NULL,
  "module_name" varchar(30) DEFAULT NULL,
  "business_name" varchar(30) DEFAULT NULL,
  "function_name" varchar(50) DEFAULT NULL,
  "function_author" varchar(50) DEFAULT NULL,
  "gen_type" char(1) DEFAULT '0',
  "gen_path" varchar(200) DEFAULT '/',
  "options" varchar(1000) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "info_page" varchar(1) DEFAULT NULL,
  "remark" varchar(500) DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for gen_table_column
-- ----------------------------
DROP TABLE IF EXISTS "gen_table_column" CASCADE;
CREATE TABLE "gen_table_column" (
  "id" bigint NOT NULL,
  "table_id" varchar(64) DEFAULT NULL,
  "column_name" varchar(200) DEFAULT NULL,
  "column_comment" varchar(500) DEFAULT NULL,
  "column_type" varchar(100) DEFAULT NULL,
  "java_type" varchar(500) DEFAULT NULL,
  "java_field" varchar(200) DEFAULT NULL,
  "is_pk" char(1) DEFAULT NULL,
  "is_increment" char(1) DEFAULT NULL,
  "is_required" char(1) DEFAULT NULL,
  "is_insert" char(1) DEFAULT NULL,
  "is_edit" char(1) DEFAULT NULL,
  "is_list" char(1) DEFAULT NULL,
  "is_query" char(1) DEFAULT NULL,
  "query_type" varchar(200) DEFAULT 'EQ',
  "html_type" varchar(200) DEFAULT NULL,
  "dict_type" varchar(200) DEFAULT '',
  "sort" int DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for qrtz_job_details
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_job_details" CASCADE;
CREATE TABLE "qrtz_job_details" (
  "sched_name" varchar(120) NOT NULL,
  "job_name" varchar(200) NOT NULL,
  "job_group" varchar(200) NOT NULL,
  "description" varchar(250) DEFAULT NULL,
  "job_class_name" varchar(250) NOT NULL,
  "is_durable" varchar(1) NOT NULL,
  "is_nonconcurrent" varchar(1) NOT NULL,
  "is_update_data" varchar(1) NOT NULL,
  "requests_recovery" varchar(1) NOT NULL,
  "job_data" bytea,
  PRIMARY KEY ("sched_name","job_name","job_group")
);

-- ----------------------------
-- Table structure for qrtz_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_triggers" CASCADE;
CREATE TABLE "qrtz_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "job_name" varchar(200) NOT NULL,
  "job_group" varchar(200) NOT NULL,
  "description" varchar(250) DEFAULT NULL,
  "next_fire_time" bigint DEFAULT NULL,
  "prev_fire_time" bigint DEFAULT NULL,
  "priority" int DEFAULT NULL,
  "trigger_state" varchar(16) NOT NULL,
  "trigger_type" varchar(8) NOT NULL,
  "start_time" bigint NOT NULL,
  "end_time" bigint DEFAULT NULL,
  "calendar_name" varchar(200) DEFAULT NULL,
  "misfire_instr" smallint DEFAULT NULL,
  "job_data" bytea,
  PRIMARY KEY ("sched_name","trigger_name","trigger_group"),
  CONSTRAINT "qrtz_triggers_ibfk_1" FOREIGN KEY ("sched_name", "job_name", "job_group") REFERENCES "qrtz_job_details" ("sched_name", "job_name", "job_group") ON DELETE RESTRICT
);

-- ----------------------------
-- Table structure for qrtz_blob_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_blob_triggers" CASCADE;
CREATE TABLE "qrtz_blob_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "blob_data" bytea,
  PRIMARY KEY ("sched_name","trigger_name","trigger_group"),
  CONSTRAINT "qrtz_blob_triggers_ibfk_1" FOREIGN KEY ("sched_name", "trigger_name", "trigger_group") REFERENCES "qrtz_triggers" ("sched_name", "trigger_name", "trigger_group") ON DELETE RESTRICT
);

-- ----------------------------
-- Table structure for qrtz_calendars
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_calendars" CASCADE;
CREATE TABLE "qrtz_calendars" (
  "sched_name" varchar(120) NOT NULL,
  "calendar_name" varchar(200) NOT NULL,
  "calendar" bytea NOT NULL,
  PRIMARY KEY ("sched_name","calendar_name")
);

-- ----------------------------
-- Table structure for qrtz_cron_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_cron_triggers" CASCADE;
CREATE TABLE "qrtz_cron_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "cron_expression" varchar(200) NOT NULL,
  "time_zone_id" varchar(80) DEFAULT NULL,
  PRIMARY KEY ("sched_name","trigger_name","trigger_group"),
  CONSTRAINT "qrtz_cron_triggers_ibfk_1" FOREIGN KEY ("sched_name", "trigger_name", "trigger_group") REFERENCES "qrtz_triggers" ("sched_name", "trigger_name", "trigger_group") ON DELETE RESTRICT
);

-- ----------------------------
-- Table structure for qrtz_fired_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_fired_triggers" CASCADE;
CREATE TABLE "qrtz_fired_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "entry_id" varchar(95) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "instance_name" varchar(200) NOT NULL,
  "fired_time" bigint NOT NULL,
  "sched_time" bigint NOT NULL,
  "priority" int NOT NULL,
  "state" varchar(16) NOT NULL,
  "job_name" varchar(200) DEFAULT NULL,
  "job_group" varchar(200) DEFAULT NULL,
  "is_nonconcurrent" varchar(1) DEFAULT NULL,
  "requests_recovery" varchar(1) DEFAULT NULL,
  PRIMARY KEY ("sched_name","entry_id")
);

-- ----------------------------
-- Table structure for qrtz_locks
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_locks" CASCADE;
CREATE TABLE "qrtz_locks" (
  "sched_name" varchar(120) NOT NULL,
  "lock_name" varchar(40) NOT NULL,
  PRIMARY KEY ("sched_name","lock_name")
);

-- ----------------------------
-- Table structure for qrtz_paused_trigger_grps
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_paused_trigger_grps" CASCADE;
CREATE TABLE "qrtz_paused_trigger_grps" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  PRIMARY KEY ("sched_name","trigger_group")
);

-- ----------------------------
-- Table structure for qrtz_scheduler_state
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_scheduler_state" CASCADE;
CREATE TABLE "qrtz_scheduler_state" (
  "sched_name" varchar(120) NOT NULL,
  "instance_name" varchar(200) NOT NULL,
  "last_checkin_time" bigint NOT NULL,
  "checkin_interval" bigint NOT NULL,
  PRIMARY KEY ("sched_name","instance_name")
);

-- ----------------------------
-- Table structure for qrtz_simple_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_simple_triggers" CASCADE;
CREATE TABLE "qrtz_simple_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "repeat_count" bigint NOT NULL,
  "repeat_interval" bigint NOT NULL,
  "times_triggered" bigint NOT NULL,
  PRIMARY KEY ("sched_name","trigger_name","trigger_group"),
  CONSTRAINT "qrtz_simple_triggers_ibfk_1" FOREIGN KEY ("sched_name", "trigger_name", "trigger_group") REFERENCES "qrtz_triggers" ("sched_name", "trigger_name", "trigger_group") ON DELETE RESTRICT
);

-- ----------------------------
-- Table structure for qrtz_simprop_triggers
-- ----------------------------
DROP TABLE IF EXISTS "qrtz_simprop_triggers" CASCADE;
CREATE TABLE "qrtz_simprop_triggers" (
  "sched_name" varchar(120) NOT NULL,
  "trigger_name" varchar(200) NOT NULL,
  "trigger_group" varchar(200) NOT NULL,
  "str_prop_1" varchar(512) DEFAULT NULL,
  "str_prop_2" varchar(512) DEFAULT NULL,
  "str_prop_3" varchar(512) DEFAULT NULL,
  "int_prop_1" int DEFAULT NULL,
  "int_prop_2" int DEFAULT NULL,
  "long_prop_1" bigint DEFAULT NULL,
  "long_prop_2" bigint DEFAULT NULL,
  "dec_prop_1" decimal(13,4) DEFAULT NULL,
  "dec_prop_2" decimal(13,4) DEFAULT NULL,
  "bool_prop_1" varchar(1) DEFAULT NULL,
  "bool_prop_2" varchar(1) DEFAULT NULL,
  PRIMARY KEY ("sched_name","trigger_name","trigger_group"),
  CONSTRAINT "QRTZ_SIMPROP_TRIGGERS_ibfk_1" FOREIGN KEY ("sched_name", "trigger_name", "trigger_group") REFERENCES "qrtz_triggers" ("sched_name", "trigger_name", "trigger_group") ON DELETE RESTRICT
);

-- ----------------------------
-- Table structure for rpt_report_file
-- ----------------------------
DROP TABLE IF EXISTS "rpt_report_file" CASCADE;
CREATE TABLE "rpt_report_file" (
  "id" bigint NOT NULL,
  "code" varchar(64) DEFAULT NULL,
  "name" varchar(255) DEFAULT NULL,
  "report_type" varchar(1) DEFAULT NULL,
  "content" bytea,
  "menu_id" bigint DEFAULT NULL,
  "show_type" varchar(20) DEFAULT NULL,
  "remark" varchar(500) DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "rpt_report_file_uk_code" UNIQUE ("code"),
  CONSTRAINT "rpt_report_file_uk_name" UNIQUE ("name")
);

-- ----------------------------
-- Table structure for sys_app
-- ----------------------------
DROP TABLE IF EXISTS "sys_app" CASCADE;
CREATE TABLE "sys_app" (
  "id" bigint NOT NULL,
  "name" varchar(255) DEFAULT NULL,
  "appid" varchar(64) DEFAULT NULL,
  "appkey" varchar(64) DEFAULT NULL,
  "prikey" varchar(255) DEFAULT NULL,
  "pubkey" varchar(255) DEFAULT NULL,
  "platprikey" varchar(255) DEFAULT NULL,
  "platpubkey" varchar(255) DEFAULT NULL,
  "valid_code" int DEFAULT NULL,
  "app_type" varchar(20) DEFAULT NULL,
  "qrcode" varchar(255) DEFAULT NULL,
  "about_us" text,
  "register_protocol" text,
  "privacy_protocol" text,
  "contact_user" varchar(50) DEFAULT NULL,
  "contact_phone" varchar(20) DEFAULT NULL,
  "description" varchar(255) DEFAULT NULL,
  "version" varchar(20) DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uni_app" UNIQUE ("appid")
);

-- ----------------------------
-- Table structure for sys_area
-- ----------------------------
DROP TABLE IF EXISTS "sys_area" CASCADE;
CREATE TABLE "sys_area" (
  "id" bigint NOT NULL,
  "code" int DEFAULT NULL,
  "name" varchar(100) DEFAULT NULL,
  "level" smallint DEFAULT NULL,
  "ancestors" text,
  "ancestors_name" text,
  "parent_id" bigint DEFAULT '0',
  "created_at" timestamptz NOT NULL,
  "updated_at" timestamptz NOT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_article
-- ----------------------------
DROP TABLE IF EXISTS "sys_article" CASCADE;
CREATE TABLE "sys_article" (
  "id" bigint NOT NULL,
  "parent_id" bigint NOT NULL DEFAULT '0',
  "topic" varchar(255) DEFAULT NULL,
  "topic_title" varchar(255) DEFAULT NULL,
  "article_type" int DEFAULT NULL,
  "title" varchar(255) DEFAULT NULL,
  "content" varchar(255) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS "sys_config" CASCADE;
CREATE TABLE "sys_config" (
  "id" bigint NOT NULL,
  "config_name" varchar(100) DEFAULT '',
  "config_key" varchar(100) NOT NULL DEFAULT '',
  "config_value" varchar(500) NOT NULL DEFAULT '',
  "config_type" boolean NOT NULL DEFAULT FALSE,
  "remark" varchar(500) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz NULL DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz NULL DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS "sys_dept" CASCADE;
CREATE TABLE "sys_dept" (
  "id" bigint NOT NULL,
  "org_id" bigint DEFAULT NULL,
  "parent_id" bigint DEFAULT NULL,
  "ancestors" varchar(50) DEFAULT '',
  "dept_code" varchar(64) DEFAULT NULL,
  "dept_name" varchar(200) DEFAULT '',
  "order_num" int DEFAULT '0',
  "del_flag" int DEFAULT NULL,
  "status" int DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS "sys_dict" CASCADE;
CREATE TABLE "sys_dict" (
  "id" bigint NOT NULL,
  "dict_code" varchar(50) NOT NULL,
  "dict_name" varchar(100) NOT NULL,
  "status" smallint NOT NULL DEFAULT '1',
  "created_at" timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
  "updated_by" bigint DEFAULT NULL,
  "remark" varchar(500) DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_dict_code" UNIQUE ("dict_code")
);

-- ----------------------------
-- Table structure for sys_dict_item
-- ----------------------------
DROP TABLE IF EXISTS "sys_dict_item" CASCADE;
CREATE TABLE "sys_dict_item" (
  "id" bigint NOT NULL,
  "dict_id" bigint NOT NULL,
  "item_code" varchar(255) DEFAULT NULL,
  "item_name" varchar(255) DEFAULT NULL,
  "parent_id" bigint DEFAULT NULL,
  "sort_no" int NOT NULL DEFAULT '0',
  "status" smallint NOT NULL DEFAULT '1',
  "remark" varchar(500) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_dict_item_dict_id_item_code" UNIQUE ("dict_id","item_code")
);

-- ----------------------------
-- Table structure for sys_disk_file
-- ----------------------------
DROP TABLE IF EXISTS "sys_disk_file" CASCADE;
CREATE TABLE "sys_disk_file" (
  "id" bigint NOT NULL,
  "folder_id" bigint DEFAULT NULL,
  "category" varchar(20) DEFAULT NULL,
  "title" varchar(255) DEFAULT NULL,
  "file_name" varchar(255) DEFAULT NULL,
  "length" bigint DEFAULT NULL,
  "suffix" varchar(20) DEFAULT NULL,
  "url" varchar(255) DEFAULT NULL,
  "biz_type" varchar(100) DEFAULT NULL,
  "biz_id" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_disk_folder
-- ----------------------------
DROP TABLE IF EXISTS "sys_disk_folder" CASCADE;
CREATE TABLE "sys_disk_folder" (
  "id" bigint NOT NULL,
  "parent_id" bigint DEFAULT NULL,
  "name" varchar(255) DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_idea
-- ----------------------------
DROP TABLE IF EXISTS "sys_idea" CASCADE;
CREATE TABLE "sys_idea" (
  "id" bigint NOT NULL,
  "idea_type" varchar(1) DEFAULT NULL,
  "content" varchar(4000) DEFAULT NULL,
  "contact" varchar(255) DEFAULT NULL,
  "img" varchar(1000) DEFAULT NULL,
  "status" smallint DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_idea_reply
-- ----------------------------
DROP TABLE IF EXISTS "sys_idea_reply" CASCADE;
CREATE TABLE "sys_idea_reply" (
  "id" bigint NOT NULL,
  "idea_id" bigint DEFAULT NULL,
  "content" varchar(4000) DEFAULT NULL,
  "reply_to_id" bigint DEFAULT NULL,
  "praise" int DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_job
-- ----------------------------
DROP TABLE IF EXISTS "sys_job" CASCADE;
CREATE TABLE "sys_job" (
  "id" bigint NOT NULL,
  "job_name" varchar(64) DEFAULT '',
  "job_group" varchar(64) DEFAULT 'DEFAULT',
  "invoke_target" varchar(500) DEFAULT NULL,
  "cron_expression" varchar(255) DEFAULT '',
  "misfire_policy" varchar(20) DEFAULT '3',
  "concurrent" char(1) DEFAULT '1',
  "status" char(1) DEFAULT '0',
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "remark" varchar(500) DEFAULT '',
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_job_log
-- ----------------------------
DROP TABLE IF EXISTS "sys_job_log" CASCADE;
CREATE TABLE "sys_job_log" (
  "id" bigint NOT NULL,
  "job_name" varchar(64) NOT NULL,
  "job_group" varchar(64) NOT NULL,
  "invoke_target" varchar(500) NOT NULL,
  "job_message" varchar(500) DEFAULT NULL,
  "status" char(1) DEFAULT '0',
  "exception_info" varchar(2000) DEFAULT '',
  "created_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_login_log
-- ----------------------------
DROP TABLE IF EXISTS "sys_login_log" CASCADE;
CREATE TABLE "sys_login_log" (
  "id" bigint NOT NULL,
  "user_name" varchar(50) DEFAULT '',
  "ipaddr" varchar(50) DEFAULT '',
  "login_location" varchar(255) DEFAULT '',
  "browser" varchar(50) DEFAULT '',
  "os" varchar(50) DEFAULT '',
  "status" char(1) DEFAULT '0',
  "msg" varchar(255) DEFAULT '',
  "login_time" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS "sys_menu" CASCADE;
CREATE TABLE "sys_menu" (
  "id" bigint NOT NULL,
  "parent_id" bigint DEFAULT NULL,
  "menu_name" varchar(50) NOT NULL,
  "order_num" int DEFAULT '0',
  "url" varchar(2000) DEFAULT '#',
  "menu_type" char(1) DEFAULT '',
  "visible" char(1) DEFAULT '0',
  "perms" varchar(100) DEFAULT '',
  "component" varchar(255) DEFAULT NULL,
  "redirect" varchar(255) DEFAULT NULL,
  "target" varchar(20) DEFAULT NULL,
  "icon" varchar(100) DEFAULT '#',
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "remark" varchar(500) DEFAULT '',
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_menu_access
-- ----------------------------
DROP TABLE IF EXISTS "sys_menu_access" CASCADE;
CREATE TABLE "sys_menu_access" (
  "id" bigint NOT NULL,
  "user_id" bigint NOT NULL,
  "menu_id" bigint NOT NULL,
  "quantity" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "created_by" bigint NOT NULL,
  "updated_at" timestamptz NOT NULL,
  "updated_by" bigint NOT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_msg
-- ----------------------------
DROP TABLE IF EXISTS "sys_msg" CASCADE;
CREATE TABLE "sys_msg" (
  "id" bigint NOT NULL,
  "message_id" varchar(64) DEFAULT NULL,
  "group_id" bigint DEFAULT NULL,
  "message_type" varchar(1) DEFAULT NULL,
  "sender_id" bigint DEFAULT NULL,
  "receiver_id" bigint DEFAULT NULL,
  "content" text,
  "reply_to_id" bigint DEFAULT NULL,
  "at_user_id" bigint DEFAULT NULL,
  "is_read" int NOT NULL DEFAULT '0',
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_msg_message_id" UNIQUE ("message_id")
);

-- ----------------------------
-- Table structure for sys_news
-- ----------------------------
DROP TABLE IF EXISTS "sys_news" CASCADE;
CREATE TABLE "sys_news" (
  "id" bigint NOT NULL,
  "cover" varchar(255) DEFAULT NULL,
  "title" varchar(255) DEFAULT NULL,
  "description" varchar(255) DEFAULT NULL,
  "content" text,
  "view_count" bigint DEFAULT NULL,
  "author" varchar(255) DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_notice
-- ----------------------------
DROP TABLE IF EXISTS "sys_notice" CASCADE;
CREATE TABLE "sys_notice" (
  "id" bigint NOT NULL,
  "cover" varchar(255) DEFAULT NULL,
  "notice_type" varchar(1) DEFAULT NULL,
  "title" varchar(255) DEFAULT NULL,
  "description" varchar(255) DEFAULT NULL,
  "attachment_count" int DEFAULT NULL,
  "content" text,
  "file_count" int DEFAULT NULL,
  "read_count" bigint DEFAULT NULL,
  "author" varchar(100) DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_notice_file
-- ----------------------------
DROP TABLE IF EXISTS "sys_notice_file" CASCADE;
CREATE TABLE "sys_notice_file" (
  "id" bigint NOT NULL,
  "notice_id" bigint DEFAULT NULL,
  "file_id" bigint DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_notice_read
-- ----------------------------
DROP TABLE IF EXISTS "sys_notice_read" CASCADE;
CREATE TABLE "sys_notice_read" (
  "id" bigint NOT NULL,
  "user_id" bigint NOT NULL,
  "notice_id" bigint NOT NULL,
  "read_seconds" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_notice_read_user_notice" UNIQUE ("user_id","notice_id")
);

-- ----------------------------
-- Table structure for sys_notice_recv
-- ----------------------------
DROP TABLE IF EXISTS "sys_notice_recv" CASCADE;
CREATE TABLE "sys_notice_recv" (
  "id" bigint NOT NULL,
  "notice_id" bigint DEFAULT NULL,
  "user_id" bigint DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS "sys_oper_log" CASCADE;
CREATE TABLE "sys_oper_log" (
  "id" bigint NOT NULL,
  "title" varchar(50) DEFAULT '',
  "business_type" int DEFAULT '0',
  "method" varchar(100) DEFAULT '',
  "request_method" varchar(10) DEFAULT NULL,
  "operator_type" int DEFAULT '0',
  "oper_name" varchar(50) DEFAULT '',
  "dept_name" varchar(50) DEFAULT '',
  "oper_url" varchar(255) DEFAULT '',
  "oper_ip" varchar(50) DEFAULT '',
  "oper_location" varchar(255) DEFAULT '',
  "oper_param" varchar(2000) DEFAULT '',
  "json_result" varchar(2000) DEFAULT NULL,
  "status" int DEFAULT '0',
  "error_msg" varchar(2000) DEFAULT '',
  "processing_time" integer DEFAULT NULL,
  "oper_time" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_org
-- ----------------------------
DROP TABLE IF EXISTS "sys_org" CASCADE;
CREATE TABLE "sys_org" (
  "id" bigint NOT NULL,
  "org_code" varchar(50) NOT NULL,
  "org_name" varchar(200) NOT NULL,
  "parent_id" bigint DEFAULT NULL,
  "level" int DEFAULT '0',
  "status" smallint DEFAULT '1',
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_org_code" UNIQUE ("org_code")
);

-- ----------------------------
-- Table structure for sys_param
-- ----------------------------
DROP TABLE IF EXISTS "sys_param" CASCADE;
CREATE TABLE "sys_param" (
  "id" bigint NOT NULL,
  "name" varchar(100) DEFAULT '',
  "code" varchar(100) NOT NULL DEFAULT '',
  "value" varchar(500) NOT NULL DEFAULT '',
  "is_builtin" boolean NOT NULL DEFAULT FALSE,
  "remark" varchar(500) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz NULL DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz NULL DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_param_code" UNIQUE ("code")
);

-- ----------------------------
-- Table structure for sys_post
-- ----------------------------
DROP TABLE IF EXISTS "sys_post" CASCADE;
CREATE TABLE "sys_post" (
  "id" bigint NOT NULL,
  "post_code" varchar(64) NOT NULL,
  "post_name" varchar(50) NOT NULL,
  "post_sort" int NOT NULL,
  "status" char(1) NOT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "remark" varchar(500) DEFAULT '',
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS "sys_role" CASCADE;
CREATE TABLE "sys_role" (
  "id" bigint NOT NULL,
  "role_name" varchar(30) NOT NULL,
  "role_key" varchar(100) NOT NULL,
  "role_sort" int NOT NULL,
  "status" int NOT NULL DEFAULT '0',
  "del_flag" int NOT NULL DEFAULT '0',
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "remark" varchar(500) DEFAULT '',
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS "sys_role_menu" CASCADE;
CREATE TABLE "sys_role_menu" (
  "role_id" bigint NOT NULL,
  "menu_id" bigint NOT NULL,
  PRIMARY KEY ("role_id","menu_id")
);

-- ----------------------------
-- Table structure for sys_schedule
-- ----------------------------
DROP TABLE IF EXISTS "sys_schedule" CASCADE;
CREATE TABLE "sys_schedule" (
  "id" bigint NOT NULL,
  "title" varchar(200) NOT NULL,
  "content" text,
  "status" varchar(1) NOT NULL,
  "url" varchar(200) DEFAULT NULL,
  "priority" varchar(1) NOT NULL,
  "start_date" timestamptz DEFAULT NULL,
  "end_date" timestamptz DEFAULT NULL,
  "finish_time" timestamptz DEFAULT NULL,
  "created_by" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_sms_records
-- ----------------------------
DROP TABLE IF EXISTS "sys_sms_records" CASCADE;
CREATE TABLE "sys_sms_records" (
  "id" bigint NOT NULL,
  "template_id" varchar(64) NOT NULL,
  "task_id" varchar(64) DEFAULT NULL,
  "recipient_phone" varchar(20) NOT NULL,
  "content" text NOT NULL,
  "error_message" text,
  "status" varchar(2) NOT NULL,
  "biz_id" varchar(64) DEFAULT NULL,
  "request_id" varchar(64) DEFAULT NULL,
  "created_by" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_sms_task
-- ----------------------------
DROP TABLE IF EXISTS "sys_sms_task" CASCADE;
CREATE TABLE "sys_sms_task" (
  "id" bigint NOT NULL,
  "task_id" varchar(64) NOT NULL,
  "task_name" varchar(200) NOT NULL,
  "template_id" varchar(64) NOT NULL,
  "template_params_data" text,
  "recipient_phone" text NOT NULL,
  "status" varchar(1) NOT NULL,
  "delayed_state" varchar(1) NOT NULL,
  "delayed_time" timestamptz DEFAULT NULL,
  "biz_id" varchar(64) DEFAULT NULL,
  "request_id" varchar(64) DEFAULT NULL,
  "created_by" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_sms_template
-- ----------------------------
DROP TABLE IF EXISTS "sys_sms_template" CASCADE;
CREATE TABLE "sys_sms_template" (
  "id" bigint NOT NULL,
  "template_id" varchar(64) NOT NULL,
  "template_name" varchar(50) NOT NULL,
  "template_sn" varchar(30) NOT NULL,
  "content" text NOT NULL,
  "description" varchar(200) DEFAULT NULL,
  "status" varchar(1) NOT NULL,
  "created_by" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_sms_template_params
-- ----------------------------
DROP TABLE IF EXISTS "sys_sms_template_params" CASCADE;
CREATE TABLE "sys_sms_template_params" (
  "id" bigint NOT NULL,
  "template_param_id" varchar(64) NOT NULL,
  "template_id" varchar(64) NOT NULL,
  "param_name" varchar(50) NOT NULL,
  "param_type" varchar(30) NOT NULL,
  "description" varchar(200) DEFAULT NULL,
  "created_by" bigint NOT NULL,
  "created_at" timestamptz NOT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  PRIMARY KEY ("id")
);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS "sys_user" CASCADE;
CREATE TABLE "sys_user" (
  "id" bigint NOT NULL,
  "dept_id" bigint DEFAULT NULL,
  "org_id" bigint DEFAULT NULL,
  "user_name" varchar(30) NOT NULL,
  "password" varchar(100) DEFAULT '',
  "password_time" timestamptz DEFAULT NULL,
  "salt" varchar(20) DEFAULT '',
  "name" varchar(100) NOT NULL,
  "avatar" varchar(255) DEFAULT '',
  "sex" int DEFAULT '0',
  "email" varchar(100) DEFAULT '',
  "phone_number" varchar(100) DEFAULT '',
  "birthday" timestamptz DEFAULT NULL,
  "status" int DEFAULT '0',
  "user_type" varchar(10) DEFAULT '',
  "del_flag" int DEFAULT '0',
  "login_ip" varchar(50) DEFAULT '',
  "login_date" timestamptz DEFAULT NULL,
  "login_date_phone" timestamptz DEFAULT NULL,
  "login_failed_cnt" int DEFAULT NULL,
  "sso_user_id" varchar(64) DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "remark" varchar(500) DEFAULT '',
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_user_user_name" UNIQUE ("user_name"),
  CONSTRAINT "uk_sys_user_sso_user_id" UNIQUE ("sso_user_id")
);

-- ----------------------------
-- Table structure for sys_user_post
-- ----------------------------
DROP TABLE IF EXISTS "sys_user_post" CASCADE;
CREATE TABLE "sys_user_post" (
  "user_id" bigint NOT NULL,
  "post_id" bigint NOT NULL,
  PRIMARY KEY ("user_id","post_id")
);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS "sys_user_role" CASCADE;
CREATE TABLE "sys_user_role" (
  "user_id" bigint NOT NULL,
  "role_id" bigint NOT NULL,
  PRIMARY KEY ("user_id","role_id")
);

-- ----------------------------
-- Table structure for sys_user_setting
-- ----------------------------
DROP TABLE IF EXISTS "sys_user_setting" CASCADE;
CREATE TABLE "sys_user_setting" (
  "id" bigint NOT NULL,
  "user_id" bigint NOT NULL,
  "fav_menu" varchar(4000) DEFAULT NULL,
  "fav_menu_name" varchar(4000) DEFAULT NULL,
  "skin" varchar(20) DEFAULT NULL,
  "theme" varchar(255) DEFAULT NULL,
  "created_at" timestamptz DEFAULT NULL,
  "created_by" bigint DEFAULT NULL,
  "updated_at" timestamptz DEFAULT NULL,
  "updated_by" bigint DEFAULT NULL,
  PRIMARY KEY ("id"),
  CONSTRAINT "uk_sys_user_setting_user_id" UNIQUE ("user_id")
);


-- Indexes
CREATE INDEX "sched_name" ON "qrtz_triggers" ("sched_name","job_name","job_group");
CREATE INDEX "idx_parent" ON "sys_org" ("parent_id");
CREATE INDEX "idx_code" ON "sys_org" ("org_code");

-- Comments
COMMENT ON COLUMN "gen_table"."id" IS '编号';
COMMENT ON COLUMN "gen_table"."table_name" IS '表名称';
COMMENT ON COLUMN "gen_table"."table_comment" IS '表描述';
COMMENT ON COLUMN "gen_table"."sub_table_name" IS '关联子表的表名';
COMMENT ON COLUMN "gen_table"."sub_table_fk_name" IS '子表关联的外键名';
COMMENT ON COLUMN "gen_table"."class_name" IS '实体类名称';
COMMENT ON COLUMN "gen_table"."tpl_category" IS '使用的模板（crud单表操作 tree树表操作）';
COMMENT ON COLUMN "gen_table"."package_name" IS '生成包路径';
COMMENT ON COLUMN "gen_table"."module_name" IS '生成模块名';
COMMENT ON COLUMN "gen_table"."business_name" IS '生成业务名';
COMMENT ON COLUMN "gen_table"."function_name" IS '生成功能名';
COMMENT ON COLUMN "gen_table"."function_author" IS '生成功能作者';
COMMENT ON COLUMN "gen_table"."gen_type" IS '生成代码方式（0zip压缩包 1自定义路径）';
COMMENT ON COLUMN "gen_table"."gen_path" IS '生成路径（不填默认项目路径）';
COMMENT ON COLUMN "gen_table"."options" IS '其它生成选项';
COMMENT ON COLUMN "gen_table"."created_at" IS '创建时间';
COMMENT ON COLUMN "gen_table"."updated_at" IS '更新时间';
COMMENT ON COLUMN "gen_table"."info_page" IS '是否需要详情页面，0-不需要，1-需要';
COMMENT ON COLUMN "gen_table"."remark" IS '备注';
COMMENT ON TABLE "gen_table" IS '代码生成业务表';
COMMENT ON COLUMN "gen_table_column"."id" IS '编号';
COMMENT ON COLUMN "gen_table_column"."table_id" IS '归属表编号';
COMMENT ON COLUMN "gen_table_column"."column_name" IS '列名称';
COMMENT ON COLUMN "gen_table_column"."column_comment" IS '列描述';
COMMENT ON COLUMN "gen_table_column"."column_type" IS '列类型';
COMMENT ON COLUMN "gen_table_column"."java_type" IS 'JAVA类型';
COMMENT ON COLUMN "gen_table_column"."java_field" IS 'JAVA字段名';
COMMENT ON COLUMN "gen_table_column"."is_pk" IS '是否主键（1是）';
COMMENT ON COLUMN "gen_table_column"."is_increment" IS '是否自增（1是）';
COMMENT ON COLUMN "gen_table_column"."is_required" IS '是否必填（1是）';
COMMENT ON COLUMN "gen_table_column"."is_insert" IS '是否为插入字段（1是）';
COMMENT ON COLUMN "gen_table_column"."is_edit" IS '是否编辑字段（1是）';
COMMENT ON COLUMN "gen_table_column"."is_list" IS '是否列表字段（1是）';
COMMENT ON COLUMN "gen_table_column"."is_query" IS '是否查询字段（1是）';
COMMENT ON COLUMN "gen_table_column"."query_type" IS '查询方式（等于、不等于、大于、小于、范围）';
COMMENT ON COLUMN "gen_table_column"."html_type" IS '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）';
COMMENT ON COLUMN "gen_table_column"."dict_type" IS '字典类型';
COMMENT ON COLUMN "gen_table_column"."sort" IS '排序';
COMMENT ON COLUMN "gen_table_column"."created_at" IS '创建时间';
COMMENT ON COLUMN "gen_table_column"."updated_at" IS '更新时间';
COMMENT ON TABLE "gen_table_column" IS '代码生成业务表字段';
COMMENT ON TABLE "qrtz_blob_triggers" IS '定时任务-用来存储Trigger作为Blob类型';
COMMENT ON TABLE "qrtz_calendars" IS '定时任务-日历信息， quartz可配置一个日历来指定一个时间范围';
COMMENT ON TABLE "qrtz_cron_triggers" IS '定时任务-触发器 Cron表达式和时区信息';
COMMENT ON TABLE "qrtz_fired_triggers" IS '定时任务-触发记录';
COMMENT ON TABLE "qrtz_job_details" IS '定时任务-任务明细';
COMMENT ON TABLE "qrtz_locks" IS '定时任务-悲观锁的信息';
COMMENT ON TABLE "qrtz_paused_trigger_grps" IS '定时任务-已暂停的Trigger组的信息';
COMMENT ON TABLE "qrtz_scheduler_state" IS '定时任务-集群中调度实例信息';
COMMENT ON TABLE "qrtz_simple_triggers" IS '定时任务-简单触发器';
COMMENT ON TABLE "qrtz_simprop_triggers" IS '定时任务-存储CalendarIntervalTrigger和DailyTimeIntervalTrigger';
COMMENT ON TABLE "qrtz_triggers" IS '定时任务-触发器基本信息';
COMMENT ON COLUMN "rpt_report_file"."code" IS '编号';
COMMENT ON COLUMN "rpt_report_file"."name" IS '报表名称';
COMMENT ON COLUMN "rpt_report_file"."report_type" IS '报表类型,1-ureport, 2-jasperReport';
COMMENT ON COLUMN "rpt_report_file"."content" IS '报表内容';
COMMENT ON COLUMN "rpt_report_file"."menu_id" IS '菜单ID';
COMMENT ON COLUMN "rpt_report_file"."show_type" IS '显示类型,pdf,html,excel';
COMMENT ON COLUMN "rpt_report_file"."remark" IS '备注';
COMMENT ON COLUMN "rpt_report_file"."created_at" IS '创建时间';
COMMENT ON COLUMN "rpt_report_file"."updated_at" IS '更新时间';
COMMENT ON TABLE "rpt_report_file" IS '报表内容';
COMMENT ON COLUMN "sys_app"."name" IS '名称';
COMMENT ON COLUMN "sys_app"."appid" IS '应用ID';
COMMENT ON COLUMN "sys_app"."appkey" IS '应用密钥';
COMMENT ON COLUMN "sys_app"."prikey" IS '应用私钥';
COMMENT ON COLUMN "sys_app"."pubkey" IS '应用公钥';
COMMENT ON COLUMN "sys_app"."platprikey" IS '平台私钥';
COMMENT ON COLUMN "sys_app"."platpubkey" IS '平台公钥';
COMMENT ON COLUMN "sys_app"."valid_code" IS '登陆失败几次后开启图形验证码,-1-一直关闭,0-一直开启,1-失败一次后开启';
COMMENT ON COLUMN "sys_app"."app_type" IS '类型：android,ios,web,microapp,uniapp,test\n';
COMMENT ON COLUMN "sys_app"."qrcode" IS '二维码';
COMMENT ON COLUMN "sys_app"."about_us" IS '关于我们';
COMMENT ON COLUMN "sys_app"."register_protocol" IS '注册协议';
COMMENT ON COLUMN "sys_app"."privacy_protocol" IS '隐私协议';
COMMENT ON COLUMN "sys_app"."contact_user" IS '联系人';
COMMENT ON COLUMN "sys_app"."contact_phone" IS '联系电话';
COMMENT ON COLUMN "sys_app"."description" IS '应用描述';
COMMENT ON COLUMN "sys_app"."version" IS 'APP版本';
COMMENT ON COLUMN "sys_app"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_app"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_app" IS '应用程序';
COMMENT ON COLUMN "sys_area"."id" IS '关键字';
COMMENT ON COLUMN "sys_area"."code" IS '地区编码';
COMMENT ON COLUMN "sys_area"."name" IS '地区名称';
COMMENT ON COLUMN "sys_area"."level" IS '地区等级 分省市区';
COMMENT ON COLUMN "sys_area"."ancestors" IS '祖籍ID列表';
COMMENT ON COLUMN "sys_area"."ancestors_name" IS '祖籍名列表';
COMMENT ON COLUMN "sys_area"."parent_id" IS '父id';
COMMENT ON COLUMN "sys_area"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_area"."updated_at" IS '修改时间';
COMMENT ON TABLE "sys_area" IS '地区表';
COMMENT ON COLUMN "sys_article"."parent_id" IS '上级目录';
COMMENT ON COLUMN "sys_article"."topic" IS '主题编号';
COMMENT ON COLUMN "sys_article"."topic_title" IS '主题文字';
COMMENT ON COLUMN "sys_article"."article_type" IS '类型,1-目录,2-文章';
COMMENT ON COLUMN "sys_article"."title" IS '标题';
COMMENT ON COLUMN "sys_article"."content" IS '内容';
COMMENT ON COLUMN "sys_article"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_article"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_article" IS '文章发布';
COMMENT ON COLUMN "sys_config"."id" IS '参数主键';
COMMENT ON COLUMN "sys_config"."config_name" IS '参数名称';
COMMENT ON COLUMN "sys_config"."config_key" IS '参数键名';
COMMENT ON COLUMN "sys_config"."config_value" IS '参数键值';
COMMENT ON COLUMN "sys_config"."config_type" IS '系统内置（1是 0否）';
COMMENT ON COLUMN "sys_config"."remark" IS '备注';
COMMENT ON COLUMN "sys_config"."created_by" IS '创建者';
COMMENT ON COLUMN "sys_config"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_config"."updated_by" IS '更新者';
COMMENT ON COLUMN "sys_config"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_config" IS '参数配置表';
COMMENT ON COLUMN "sys_dept"."id" IS '部门id';
COMMENT ON COLUMN "sys_dept"."org_id" IS '机构ID';
COMMENT ON COLUMN "sys_dept"."parent_id" IS '上级ID';
COMMENT ON COLUMN "sys_dept"."ancestors" IS '祖级列表';
COMMENT ON COLUMN "sys_dept"."dept_code" IS '编码编码';
COMMENT ON COLUMN "sys_dept"."dept_name" IS '部门名称';
COMMENT ON COLUMN "sys_dept"."order_num" IS '显示顺序';
COMMENT ON COLUMN "sys_dept"."del_flag" IS '删除标志（0代表存在 1代表删除）';
COMMENT ON COLUMN "sys_dept"."status" IS '状态 (0 正常 1 停用)';
COMMENT ON COLUMN "sys_dept"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_dept"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_dept" IS '部门表';
COMMENT ON COLUMN "sys_dict"."id" IS '主键';
COMMENT ON COLUMN "sys_dict"."dict_code" IS '字典编码';
COMMENT ON COLUMN "sys_dict"."dict_name" IS '字典名称';
COMMENT ON COLUMN "sys_dict"."status" IS '状态';
COMMENT ON COLUMN "sys_dict"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_dict"."created_by" IS '创建人';
COMMENT ON COLUMN "sys_dict"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_dict"."updated_by" IS '更新人';
COMMENT ON COLUMN "sys_dict"."remark" IS '备注';
COMMENT ON TABLE "sys_dict" IS '字典分类表';
COMMENT ON COLUMN "sys_dict_item"."dict_id" IS '字典ID';
COMMENT ON COLUMN "sys_dict_item"."item_code" IS '编码';
COMMENT ON COLUMN "sys_dict_item"."item_name" IS '名称';
COMMENT ON COLUMN "sys_dict_item"."parent_id" IS '上级ID';
COMMENT ON COLUMN "sys_dict_item"."sort_no" IS '排序';
COMMENT ON COLUMN "sys_dict_item"."status" IS '状态';
COMMENT ON COLUMN "sys_dict_item"."remark" IS '备注';
COMMENT ON COLUMN "sys_dict_item"."created_by" IS '创建人';
COMMENT ON COLUMN "sys_dict_item"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_dict_item"."updated_by" IS '更新人';
COMMENT ON COLUMN "sys_dict_item"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_dict_item" IS '字典明细表';
COMMENT ON COLUMN "sys_disk_file"."folder_id" IS '所属目录ID';
COMMENT ON COLUMN "sys_disk_file"."category" IS '文件分组, disk-网络硬盘,res-资源,tmp-临时';
COMMENT ON COLUMN "sys_disk_file"."title" IS '文件标题(原文件名)';
COMMENT ON COLUMN "sys_disk_file"."file_name" IS '文件名称(系统标准化的文件名，用于存储)';
COMMENT ON COLUMN "sys_disk_file"."length" IS '文件大小';
COMMENT ON COLUMN "sys_disk_file"."suffix" IS '文件类型';
COMMENT ON COLUMN "sys_disk_file"."url" IS '文件保存地址';
COMMENT ON COLUMN "sys_disk_file"."biz_type" IS '业务类型';
COMMENT ON COLUMN "sys_disk_file"."biz_id" IS '业务ID';
COMMENT ON COLUMN "sys_disk_file"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_disk_file"."created_by" IS '创建人';
COMMENT ON COLUMN "sys_disk_file"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_disk_file"."updated_by" IS '更新人';
COMMENT ON TABLE "sys_disk_file" IS '系统文件';
COMMENT ON COLUMN "sys_disk_folder"."parent_id" IS '上级目录';
COMMENT ON COLUMN "sys_disk_folder"."name" IS '目录名称';
COMMENT ON TABLE "sys_disk_folder" IS '系统文件目录';
COMMENT ON COLUMN "sys_idea"."idea_type" IS '类型,1-功能建议,2-BUG反馈,3-业务咨询';
COMMENT ON COLUMN "sys_idea"."content" IS '内容';
COMMENT ON COLUMN "sys_idea"."contact" IS '联系方式';
COMMENT ON COLUMN "sys_idea"."img" IS '图片地址,逗号分隔';
COMMENT ON COLUMN "sys_idea"."status" IS '状态,0-未回复,1-已回复';
COMMENT ON COLUMN "sys_idea"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_idea"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_idea" IS '系统意见建议';
COMMENT ON COLUMN "sys_idea_reply"."idea_id" IS '意见ID';
COMMENT ON COLUMN "sys_idea_reply"."content" IS '回复内容';
COMMENT ON COLUMN "sys_idea_reply"."reply_to_id" IS '回复对象';
COMMENT ON COLUMN "sys_idea_reply"."praise" IS '点赞数量';
COMMENT ON COLUMN "sys_idea_reply"."created_at" IS '回复时间';
COMMENT ON TABLE "sys_idea_reply" IS '系统意见建议回复';
COMMENT ON COLUMN "sys_job"."id" IS '任务ID';
COMMENT ON COLUMN "sys_job"."job_name" IS '任务名称';
COMMENT ON COLUMN "sys_job"."job_group" IS '任务组名';
COMMENT ON COLUMN "sys_job"."invoke_target" IS '调用目标字符串';
COMMENT ON COLUMN "sys_job"."cron_expression" IS 'cron执行表达式';
COMMENT ON COLUMN "sys_job"."misfire_policy" IS '计划执行错误策略（1立即执行 2执行一次 3放弃执行）';
COMMENT ON COLUMN "sys_job"."concurrent" IS '是否并发执行（0允许 1禁止）';
COMMENT ON COLUMN "sys_job"."status" IS '状态（0正常 1暂停）';
COMMENT ON COLUMN "sys_job"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_job"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_job"."remark" IS '备注信息';
COMMENT ON TABLE "sys_job" IS '定时任务调度表';
COMMENT ON COLUMN "sys_job_log"."id" IS '任务日志ID';
COMMENT ON COLUMN "sys_job_log"."job_name" IS '任务名称';
COMMENT ON COLUMN "sys_job_log"."job_group" IS '任务组名';
COMMENT ON COLUMN "sys_job_log"."invoke_target" IS '调用目标字符串';
COMMENT ON COLUMN "sys_job_log"."job_message" IS '日志信息';
COMMENT ON COLUMN "sys_job_log"."status" IS '执行状态（0正常 1失败）';
COMMENT ON COLUMN "sys_job_log"."exception_info" IS '异常信息';
COMMENT ON COLUMN "sys_job_log"."created_at" IS '创建时间';
COMMENT ON TABLE "sys_job_log" IS '定时任务调度日志表';
COMMENT ON COLUMN "sys_login_log"."id" IS '访问ID';
COMMENT ON COLUMN "sys_login_log"."user_name" IS '用户账号';
COMMENT ON COLUMN "sys_login_log"."ipaddr" IS '登录IP地址';
COMMENT ON COLUMN "sys_login_log"."login_location" IS '登录地点';
COMMENT ON COLUMN "sys_login_log"."browser" IS '浏览器类型';
COMMENT ON COLUMN "sys_login_log"."os" IS '操作系统';
COMMENT ON COLUMN "sys_login_log"."status" IS '登录状态（0成功 1失败）';
COMMENT ON COLUMN "sys_login_log"."msg" IS '提示消息';
COMMENT ON COLUMN "sys_login_log"."login_time" IS '访问时间';
COMMENT ON TABLE "sys_login_log" IS '系统访问记录';
COMMENT ON COLUMN "sys_menu"."id" IS '菜单ID';
COMMENT ON COLUMN "sys_menu"."parent_id" IS '上级菜单ID';
COMMENT ON COLUMN "sys_menu"."menu_name" IS '菜单名称';
COMMENT ON COLUMN "sys_menu"."order_num" IS '显示顺序';
COMMENT ON COLUMN "sys_menu"."url" IS '请求地址';
COMMENT ON COLUMN "sys_menu"."menu_type" IS '菜单类型（M目录 C菜单 F按钮）';
COMMENT ON COLUMN "sys_menu"."visible" IS '菜单状态（0隐藏 1显示）';
COMMENT ON COLUMN "sys_menu"."perms" IS '权限标识';
COMMENT ON COLUMN "sys_menu"."component" IS '组件路径';
COMMENT ON COLUMN "sys_menu"."redirect" IS '默认跳转地址';
COMMENT ON COLUMN "sys_menu"."target" IS '目标方式';
COMMENT ON COLUMN "sys_menu"."icon" IS '菜单图标';
COMMENT ON COLUMN "sys_menu"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_menu"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_menu"."remark" IS '备注';
COMMENT ON TABLE "sys_menu" IS '菜单权限表';
COMMENT ON COLUMN "sys_menu_access"."user_id" IS '用户';
COMMENT ON COLUMN "sys_menu_access"."menu_id" IS '菜单UID';
COMMENT ON COLUMN "sys_menu_access"."quantity" IS '访问次数';
COMMENT ON COLUMN "sys_menu_access"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_menu_access"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_menu_access" IS '菜单访问';
COMMENT ON COLUMN "sys_msg"."message_id" IS '消息ID';
COMMENT ON COLUMN "sys_msg"."group_id" IS '消息分组';
COMMENT ON COLUMN "sys_msg"."message_type" IS '消息类型,1-文本,2-文件';
COMMENT ON COLUMN "sys_msg"."sender_id" IS '发送人';
COMMENT ON COLUMN "sys_msg"."receiver_id" IS '接收人';
COMMENT ON COLUMN "sys_msg"."content" IS '内容';
COMMENT ON COLUMN "sys_msg"."reply_to_id" IS '回复消息';
COMMENT ON COLUMN "sys_msg"."at_user_id" IS '@对象';
COMMENT ON COLUMN "sys_msg"."is_read" IS '已读标志,0-未读,1-已读';
COMMENT ON COLUMN "sys_msg"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_msg"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_msg" IS '系统消息';
COMMENT ON COLUMN "sys_news"."cover" IS '封面';
COMMENT ON COLUMN "sys_news"."title" IS '标题';
COMMENT ON COLUMN "sys_news"."description" IS '内容简介';
COMMENT ON COLUMN "sys_news"."content" IS '内容';
COMMENT ON COLUMN "sys_news"."view_count" IS '阅读量';
COMMENT ON COLUMN "sys_news"."author" IS '作者';
COMMENT ON COLUMN "sys_news"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_news"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_news" IS '系统新闻';
COMMENT ON COLUMN "sys_notice"."cover" IS '封面';
COMMENT ON COLUMN "sys_notice"."notice_type" IS '类型';
COMMENT ON COLUMN "sys_notice"."title" IS '标题';
COMMENT ON COLUMN "sys_notice"."description" IS '简介';
COMMENT ON COLUMN "sys_notice"."attachment_count" IS '附件数量';
COMMENT ON COLUMN "sys_notice"."content" IS '内容';
COMMENT ON COLUMN "sys_notice"."file_count" IS '附件数量';
COMMENT ON COLUMN "sys_notice"."read_count" IS '阅读量';
COMMENT ON COLUMN "sys_notice"."author" IS '作者';
COMMENT ON COLUMN "sys_notice"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_notice"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_notice" IS '通知公告';
COMMENT ON COLUMN "sys_notice_file"."notice_id" IS '通知id';
COMMENT ON COLUMN "sys_notice_file"."file_id" IS '文件id';
COMMENT ON TABLE "sys_notice_file" IS '系统消息文件';
COMMENT ON COLUMN "sys_notice_read"."user_id" IS '关联用户编号';
COMMENT ON COLUMN "sys_notice_read"."notice_id" IS '关联通知公告ID';
COMMENT ON COLUMN "sys_notice_read"."read_seconds" IS '阅读时长';
COMMENT ON COLUMN "sys_notice_read"."created_at" IS '阅读时间';
COMMENT ON TABLE "sys_notice_read" IS '通知公告已读表';
COMMENT ON COLUMN "sys_notice_recv"."notice_id" IS '通知ID';
COMMENT ON COLUMN "sys_notice_recv"."user_id" IS '用户编号';
COMMENT ON TABLE "sys_notice_recv" IS '系统通知接收人';
COMMENT ON COLUMN "sys_oper_log"."id" IS '日志主键';
COMMENT ON COLUMN "sys_oper_log"."title" IS '模块标题';
COMMENT ON COLUMN "sys_oper_log"."business_type" IS '业务类型（0其它 1新增 2修改 3删除）';
COMMENT ON COLUMN "sys_oper_log"."method" IS '方法名称';
COMMENT ON COLUMN "sys_oper_log"."request_method" IS '请求方式';
COMMENT ON COLUMN "sys_oper_log"."operator_type" IS '操作类别（0其它 1后台用户 2手机端用户）';
COMMENT ON COLUMN "sys_oper_log"."oper_name" IS '操作人员';
COMMENT ON COLUMN "sys_oper_log"."dept_name" IS '部门名称';
COMMENT ON COLUMN "sys_oper_log"."oper_url" IS '请求URL';
COMMENT ON COLUMN "sys_oper_log"."oper_ip" IS '主机地址';
COMMENT ON COLUMN "sys_oper_log"."oper_location" IS '操作地点';
COMMENT ON COLUMN "sys_oper_log"."oper_param" IS '请求参数';
COMMENT ON COLUMN "sys_oper_log"."json_result" IS '返回参数';
COMMENT ON COLUMN "sys_oper_log"."status" IS '操作状态（0正常 1异常）';
COMMENT ON COLUMN "sys_oper_log"."error_msg" IS '错误消息';
COMMENT ON COLUMN "sys_oper_log"."processing_time" IS '处理耗时';
COMMENT ON COLUMN "sys_oper_log"."oper_time" IS '操作时间';
COMMENT ON TABLE "sys_oper_log" IS '操作日志记录';
COMMENT ON COLUMN "sys_org"."org_code" IS '机构编码';
COMMENT ON COLUMN "sys_org"."org_name" IS '机构名称';
COMMENT ON COLUMN "sys_org"."parent_id" IS '上级机构';
COMMENT ON COLUMN "sys_org"."level" IS '层级，从1开始';
COMMENT ON COLUMN "sys_org"."status" IS '启用/禁用';
COMMENT ON COLUMN "sys_org"."created_by" IS '创建人';
COMMENT ON COLUMN "sys_org"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_org"."updated_by" IS '更新人';
COMMENT ON COLUMN "sys_org"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_org" IS '系统机构';
COMMENT ON COLUMN "sys_param"."id" IS '参数主键';
COMMENT ON COLUMN "sys_param"."name" IS '参数名称';
COMMENT ON COLUMN "sys_param"."code" IS '参数键名';
COMMENT ON COLUMN "sys_param"."value" IS '参数键值';
COMMENT ON COLUMN "sys_param"."is_builtin" IS '系统内置（1是 0否）';
COMMENT ON COLUMN "sys_param"."remark" IS '备注';
COMMENT ON COLUMN "sys_param"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_param"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_param" IS '参数配置表';
COMMENT ON COLUMN "sys_post"."id" IS '岗位ID';
COMMENT ON COLUMN "sys_post"."post_code" IS '岗位编码';
COMMENT ON COLUMN "sys_post"."post_name" IS '岗位名称';
COMMENT ON COLUMN "sys_post"."post_sort" IS '显示顺序';
COMMENT ON COLUMN "sys_post"."status" IS '状态（0正常 1停用）';
COMMENT ON COLUMN "sys_post"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_post"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_post"."remark" IS '备注';
COMMENT ON TABLE "sys_post" IS '岗位信息表';
COMMENT ON COLUMN "sys_role"."id" IS '角色ID';
COMMENT ON COLUMN "sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "sys_role"."role_key" IS '角色权限字符串';
COMMENT ON COLUMN "sys_role"."role_sort" IS '显示顺序';
COMMENT ON COLUMN "sys_role"."status" IS '角色状态（0正常 1停用）';
COMMENT ON COLUMN "sys_role"."del_flag" IS '删除标志（0代表存在 1代表删除）';
COMMENT ON COLUMN "sys_role"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_role"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_role"."remark" IS '备注';
COMMENT ON TABLE "sys_role" IS '角色信息表';
COMMENT ON COLUMN "sys_role_menu"."role_id" IS '角色ID';
COMMENT ON COLUMN "sys_role_menu"."menu_id" IS '菜单ID';
COMMENT ON TABLE "sys_role_menu" IS '角色和菜单关联表';
COMMENT ON COLUMN "sys_schedule"."id" IS '主键ID';
COMMENT ON COLUMN "sys_schedule"."title" IS '标题';
COMMENT ON COLUMN "sys_schedule"."content" IS '备注';
COMMENT ON COLUMN "sys_schedule"."status" IS '完成状态{0:未完成；1：进行中；2：已完成；}';
COMMENT ON COLUMN "sys_schedule"."url" IS 'URL';
COMMENT ON COLUMN "sys_schedule"."priority" IS '优先级{0:一般；1：重要；}';
COMMENT ON COLUMN "sys_schedule"."start_date" IS '开始日期';
COMMENT ON COLUMN "sys_schedule"."end_date" IS '截止日期';
COMMENT ON COLUMN "sys_schedule"."finish_time" IS '完成时间';
COMMENT ON COLUMN "sys_schedule"."created_at" IS '调用时间';
COMMENT ON COLUMN "sys_schedule"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_schedule" IS '待办事项';
COMMENT ON COLUMN "sys_sms_records"."id" IS '主键ID';
COMMENT ON COLUMN "sys_sms_records"."template_id" IS '模板记录ID';
COMMENT ON COLUMN "sys_sms_records"."task_id" IS '任务记录ID';
COMMENT ON COLUMN "sys_sms_records"."recipient_phone" IS '接收手机号';
COMMENT ON COLUMN "sys_sms_records"."content" IS '短信内容';
COMMENT ON COLUMN "sys_sms_records"."error_message" IS '错误描述';
COMMENT ON COLUMN "sys_sms_records"."status" IS '状态{-1：发送失败； 00: 发送中；10：发送成功}';
COMMENT ON COLUMN "sys_sms_records"."biz_id" IS '回执ID';
COMMENT ON COLUMN "sys_sms_records"."request_id" IS '请求ID';
COMMENT ON COLUMN "sys_sms_records"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_sms_records"."updated_at" IS '修改时间';
COMMENT ON TABLE "sys_sms_records" IS '系统短信记录表';
COMMENT ON COLUMN "sys_sms_task"."id" IS '主键ID';
COMMENT ON COLUMN "sys_sms_task"."task_id" IS '任务ID';
COMMENT ON COLUMN "sys_sms_task"."task_name" IS '任务名称';
COMMENT ON COLUMN "sys_sms_task"."template_id" IS '模板记录ID';
COMMENT ON COLUMN "sys_sms_task"."template_params_data" IS '模板参数数据';
COMMENT ON COLUMN "sys_sms_task"."recipient_phone" IS '接收手机号码';
COMMENT ON COLUMN "sys_sms_task"."status" IS '任务状态{0: 待执行；1：执行成功}';
COMMENT ON COLUMN "sys_sms_task"."delayed_state" IS '定时发送{0: 禁用；1：启用}';
COMMENT ON COLUMN "sys_sms_task"."delayed_time" IS '发送时间';
COMMENT ON COLUMN "sys_sms_task"."biz_id" IS '回执ID';
COMMENT ON COLUMN "sys_sms_task"."request_id" IS '请求ID';
COMMENT ON COLUMN "sys_sms_task"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_sms_task"."updated_at" IS '修改时间';
COMMENT ON TABLE "sys_sms_task" IS '系统短信任务表';
COMMENT ON COLUMN "sys_sms_template"."id" IS '主键ID';
COMMENT ON COLUMN "sys_sms_template"."template_id" IS '模板记录ID';
COMMENT ON COLUMN "sys_sms_template"."template_name" IS '短信模板名称';
COMMENT ON COLUMN "sys_sms_template"."template_sn" IS '短信模板编号';
COMMENT ON COLUMN "sys_sms_template"."content" IS '模板内容';
COMMENT ON COLUMN "sys_sms_template"."description" IS '模板描述';
COMMENT ON COLUMN "sys_sms_template"."status" IS '模板状态{0: 禁用； 1：启用}';
COMMENT ON COLUMN "sys_sms_template"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_sms_template"."updated_at" IS '修改时间';
COMMENT ON TABLE "sys_sms_template" IS '系统短信模板表';
COMMENT ON COLUMN "sys_sms_template_params"."id" IS '主键ID';
COMMENT ON COLUMN "sys_sms_template_params"."template_param_id" IS '模板参数ID';
COMMENT ON COLUMN "sys_sms_template_params"."template_id" IS '模板记录ID';
COMMENT ON COLUMN "sys_sms_template_params"."param_name" IS '参数名称';
COMMENT ON COLUMN "sys_sms_template_params"."param_type" IS '参数类型';
COMMENT ON COLUMN "sys_sms_template_params"."description" IS '参数描述';
COMMENT ON COLUMN "sys_sms_template_params"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_sms_template_params"."updated_at" IS '修改时间';
COMMENT ON TABLE "sys_sms_template_params" IS '系统短信模板参数表';
COMMENT ON COLUMN "sys_user"."id" IS '用户ID';
COMMENT ON COLUMN "sys_user"."org_id" IS '机构UID';
COMMENT ON COLUMN "sys_user"."user_name" IS '登录账号';
COMMENT ON COLUMN "sys_user"."password" IS '密码';
COMMENT ON COLUMN "sys_user"."password_time" IS '最后修改密码的时间';
COMMENT ON COLUMN "sys_user"."salt" IS '盐加密';
COMMENT ON COLUMN "sys_user"."name" IS '姓名';
COMMENT ON COLUMN "sys_user"."avatar" IS '头像路径';
COMMENT ON COLUMN "sys_user"."sex" IS '用户性别（0男 1女 2未知）';
COMMENT ON COLUMN "sys_user"."email" IS '用户邮箱';
COMMENT ON COLUMN "sys_user"."phone_number" IS '手机号码';
COMMENT ON COLUMN "sys_user"."birthday" IS '生日';
COMMENT ON COLUMN "sys_user"."status" IS '帐号状态（0正常 1停用）';
COMMENT ON COLUMN "sys_user"."user_type" IS '用户类型';
COMMENT ON COLUMN "sys_user"."del_flag" IS '删除标志（0代表存在 1代表删除）';
COMMENT ON COLUMN "sys_user"."login_ip" IS '最后登陆IP';
COMMENT ON COLUMN "sys_user"."login_date" IS '最后登陆时间';
COMMENT ON COLUMN "sys_user"."login_date_phone" IS '最后手机验证码登陆时间';
COMMENT ON COLUMN "sys_user"."login_failed_cnt" IS '登录失败次数';
COMMENT ON COLUMN "sys_user"."sso_user_id" IS '关联单点用户';
COMMENT ON COLUMN "sys_user"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_user"."updated_at" IS '更新时间';
COMMENT ON COLUMN "sys_user"."remark" IS '备注';
COMMENT ON TABLE "sys_user" IS '用户';
COMMENT ON COLUMN "sys_user_post"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_user_post"."post_id" IS '岗位ID';
COMMENT ON TABLE "sys_user_post" IS '用户与岗位关联表';
COMMENT ON COLUMN "sys_user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_user_role"."role_id" IS '角色ID';
COMMENT ON TABLE "sys_user_role" IS '用户和角色关联表';
COMMENT ON COLUMN "sys_user_setting"."user_id" IS '用户';
COMMENT ON COLUMN "sys_user_setting"."fav_menu" IS '收藏的菜单UID';
COMMENT ON COLUMN "sys_user_setting"."fav_menu_name" IS '收藏的菜单名称';
COMMENT ON COLUMN "sys_user_setting"."skin" IS '系统皮肤';
COMMENT ON COLUMN "sys_user_setting"."theme" IS '样式文件';
COMMENT ON COLUMN "sys_user_setting"."created_at" IS '创建时间';
COMMENT ON COLUMN "sys_user_setting"."updated_at" IS '更新时间';
COMMENT ON TABLE "sys_user_setting" IS '用户设置';

-- V2 convention: all "id" primary keys use application-generated Snowflake IDs; the database does not auto-generate them.

-- V2 hardening: type normalization, keys, foreign keys, and common indexes.
ALTER TABLE "sys_config" ADD CONSTRAINT "uk_sys_config_key" UNIQUE ("config_key");
ALTER TABLE "sys_post" ADD CONSTRAINT "uk_sys_post_code" UNIQUE ("post_code");
ALTER TABLE "sys_role" ADD CONSTRAINT "uk_sys_role_key" UNIQUE ("role_key");
ALTER TABLE "sys_sms_task" ADD CONSTRAINT "uk_sys_sms_task_task_id" UNIQUE ("task_id");
ALTER TABLE "sys_sms_template" ADD CONSTRAINT "uk_sys_sms_template_template_id" UNIQUE ("template_id");
ALTER TABLE "sys_sms_template" ADD CONSTRAINT "uk_sys_sms_template_template_sn" UNIQUE ("template_sn");
ALTER TABLE "sys_sms_template_params" ADD CONSTRAINT "uk_sys_sms_template_param_id" UNIQUE ("template_param_id");
ALTER TABLE "sys_notice_recv" ADD CONSTRAINT "uk_sys_notice_recv_notice_user" UNIQUE ("notice_id", "user_id");

ALTER TABLE "sys_post" ADD CONSTRAINT "ck_sys_post_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_job" ADD CONSTRAINT "ck_sys_job_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_job" ADD CONSTRAINT "ck_sys_job_concurrent" CHECK ("concurrent" IN ('0', '1'));
ALTER TABLE "sys_job_log" ADD CONSTRAINT "ck_sys_job_log_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_login_log" ADD CONSTRAINT "ck_sys_login_log_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_role" ADD CONSTRAINT "ck_sys_role_status" CHECK ("status" IN (0, 1));
ALTER TABLE "sys_role" ADD CONSTRAINT "ck_sys_role_del_flag" CHECK ("del_flag" IN (0, 1));
ALTER TABLE "sys_user" ADD CONSTRAINT "ck_sys_user_status" CHECK ("status" IN (0, 1));
ALTER TABLE "sys_user" ADD CONSTRAINT "ck_sys_user_del_flag" CHECK ("del_flag" IN (0, 1));
ALTER TABLE "sys_user" ADD CONSTRAINT "ck_sys_user_sex" CHECK ("sex" IN (0, 1, 2));
ALTER TABLE "sys_idea" ADD CONSTRAINT "ck_sys_idea_status" CHECK ("status" IN (0, 1));
ALTER TABLE "sys_schedule" ADD CONSTRAINT "ck_sys_schedule_status" CHECK ("status" IN ('0', '1', '2'));
ALTER TABLE "sys_schedule" ADD CONSTRAINT "ck_sys_schedule_priority" CHECK ("priority" IN ('0', '1'));
ALTER TABLE "sys_sms_records" ADD CONSTRAINT "ck_sys_sms_records_status" CHECK ("status" IN ('-1', '00', '10'));
ALTER TABLE "sys_sms_task" ADD CONSTRAINT "ck_sys_sms_task_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_sms_task" ADD CONSTRAINT "ck_sys_sms_task_delayed_state" CHECK ("delayed_state" IN ('0', '1'));
ALTER TABLE "sys_sms_template" ADD CONSTRAINT "ck_sys_sms_template_status" CHECK ("status" IN ('0', '1'));
ALTER TABLE "sys_notice_read" ADD CONSTRAINT "ck_sys_notice_read_seconds" CHECK ("read_seconds" IS NULL OR "read_seconds" >= 0);
ALTER TABLE "sys_menu_access" ADD CONSTRAINT "ck_sys_menu_access_quantity" CHECK ("quantity" >= 0);
ALTER TABLE "sys_area" ADD CONSTRAINT "ck_sys_area_parent_id" CHECK ("parent_id" >= 0);

ALTER TABLE "rpt_report_file" ADD CONSTRAINT "fk_rpt_report_file_menu" FOREIGN KEY ("menu_id") REFERENCES "sys_menu" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_org" ADD CONSTRAINT "fk_sys_org_parent" FOREIGN KEY ("parent_id") REFERENCES "sys_org" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_dept" ADD CONSTRAINT "fk_sys_dept_org" FOREIGN KEY ("org_id") REFERENCES "sys_org" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_dept" ADD CONSTRAINT "fk_sys_dept_parent" FOREIGN KEY ("parent_id") REFERENCES "sys_dept" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_dict_item" ADD CONSTRAINT "fk_sys_dict_item_dict" FOREIGN KEY ("dict_id") REFERENCES "sys_dict" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_dict_item" ADD CONSTRAINT "fk_sys_dict_item_parent" FOREIGN KEY ("parent_id") REFERENCES "sys_dict_item" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_disk_file" ADD CONSTRAINT "fk_sys_disk_file_folder" FOREIGN KEY ("folder_id") REFERENCES "sys_disk_folder" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_idea_reply" ADD CONSTRAINT "fk_sys_idea_reply_idea" FOREIGN KEY ("idea_id") REFERENCES "sys_idea" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_idea_reply" ADD CONSTRAINT "fk_sys_idea_reply_parent" FOREIGN KEY ("reply_to_id") REFERENCES "sys_idea_reply" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_menu" ADD CONSTRAINT "fk_sys_menu_parent" FOREIGN KEY ("parent_id") REFERENCES "sys_menu" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_menu_access" ADD CONSTRAINT "fk_sys_menu_access_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_menu_access" ADD CONSTRAINT "fk_sys_menu_access_menu" FOREIGN KEY ("menu_id") REFERENCES "sys_menu" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_msg" ADD CONSTRAINT "fk_sys_msg_sender" FOREIGN KEY ("sender_id") REFERENCES "sys_user" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_msg" ADD CONSTRAINT "fk_sys_msg_receiver" FOREIGN KEY ("receiver_id") REFERENCES "sys_user" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_msg" ADD CONSTRAINT "fk_sys_msg_reply_to" FOREIGN KEY ("reply_to_id") REFERENCES "sys_msg" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_msg" ADD CONSTRAINT "fk_sys_msg_at_user" FOREIGN KEY ("at_user_id") REFERENCES "sys_user" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_notice_file" ADD CONSTRAINT "fk_sys_notice_file_notice" FOREIGN KEY ("notice_id") REFERENCES "sys_notice" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_notice_file" ADD CONSTRAINT "fk_sys_notice_file_file" FOREIGN KEY ("file_id") REFERENCES "sys_disk_file" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_notice_read" ADD CONSTRAINT "fk_sys_notice_read_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_notice_read" ADD CONSTRAINT "fk_sys_notice_read_notice" FOREIGN KEY ("notice_id") REFERENCES "sys_notice" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_notice_recv" ADD CONSTRAINT "fk_sys_notice_recv_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_notice_recv" ADD CONSTRAINT "fk_sys_notice_recv_notice" FOREIGN KEY ("notice_id") REFERENCES "sys_notice" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_role_menu" ADD CONSTRAINT "fk_sys_role_menu_role" FOREIGN KEY ("role_id") REFERENCES "sys_role" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_role_menu" ADD CONSTRAINT "fk_sys_role_menu_menu" FOREIGN KEY ("menu_id") REFERENCES "sys_menu" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_user" ADD CONSTRAINT "fk_sys_user_dept" FOREIGN KEY ("dept_id") REFERENCES "sys_dept" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_user" ADD CONSTRAINT "fk_sys_user_org" FOREIGN KEY ("org_id") REFERENCES "sys_org" ("id") ON DELETE SET NULL;
ALTER TABLE "sys_user_post" ADD CONSTRAINT "fk_sys_user_post_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_user_post" ADD CONSTRAINT "fk_sys_user_post_post" FOREIGN KEY ("post_id") REFERENCES "sys_post" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_user_role" ADD CONSTRAINT "fk_sys_user_role_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_user_role" ADD CONSTRAINT "fk_sys_user_role_role" FOREIGN KEY ("role_id") REFERENCES "sys_role" ("id") ON DELETE CASCADE;
ALTER TABLE "sys_user_setting" ADD CONSTRAINT "fk_sys_user_setting_user" FOREIGN KEY ("user_id") REFERENCES "sys_user" ("id") ON DELETE CASCADE;

CREATE INDEX "idx_rpt_report_file_menu_id" ON "rpt_report_file" ("menu_id");
CREATE INDEX "idx_sys_dept_org_id" ON "sys_dept" ("org_id");
CREATE INDEX "idx_sys_dept_parent_id" ON "sys_dept" ("parent_id");
CREATE INDEX "idx_sys_dict_item_parent_id" ON "sys_dict_item" ("parent_id");
CREATE INDEX "idx_sys_disk_file_folder_id" ON "sys_disk_file" ("folder_id");
CREATE INDEX "idx_sys_idea_reply_idea_id" ON "sys_idea_reply" ("idea_id");
CREATE INDEX "idx_sys_menu_parent_id" ON "sys_menu" ("parent_id");
CREATE INDEX "idx_sys_msg_sender_id" ON "sys_msg" ("sender_id");
CREATE INDEX "idx_sys_msg_receiver_id" ON "sys_msg" ("receiver_id");
CREATE INDEX "idx_sys_notice_file_notice_id" ON "sys_notice_file" ("notice_id");
CREATE INDEX "idx_sys_notice_file_file_id" ON "sys_notice_file" ("file_id");
CREATE INDEX "idx_sys_notice_read_notice_id" ON "sys_notice_read" ("notice_id");
CREATE INDEX "idx_sys_notice_recv_user_id" ON "sys_notice_recv" ("user_id");
CREATE INDEX "idx_sys_notice_recv_notice_id" ON "sys_notice_recv" ("notice_id");
CREATE INDEX "idx_sys_oper_log_oper_time" ON "sys_oper_log" ("oper_time");
CREATE INDEX "idx_sys_login_log_login_time" ON "sys_login_log" ("login_time");
CREATE INDEX "idx_sys_job_log_created_at" ON "sys_job_log" ("created_at");
CREATE INDEX "idx_sys_role_menu_menu_id" ON "sys_role_menu" ("menu_id");
CREATE INDEX "idx_sys_user_dept_id" ON "sys_user" ("dept_id");
CREATE INDEX "idx_sys_user_org_id" ON "sys_user" ("org_id");
CREATE INDEX "idx_sys_user_post_post_id" ON "sys_user_post" ("post_id");
CREATE INDEX "idx_sys_user_role_role_id" ON "sys_user_role" ("role_id");
CREATE INDEX "idx_sys_schedule_created_by" ON "sys_schedule" ("created_by");
CREATE INDEX "idx_sys_sms_records_template_id" ON "sys_sms_records" ("template_id");
CREATE INDEX "idx_sys_sms_records_task_id" ON "sys_sms_records" ("task_id");
CREATE INDEX "idx_sys_sms_records_status" ON "sys_sms_records" ("status");
CREATE INDEX "idx_sys_sms_task_template_id" ON "sys_sms_task" ("template_id");
