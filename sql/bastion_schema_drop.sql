-- 开发环境重置脚本：仅用于清空测试库，切勿在生产环境执行
SET FOREIGN_KEY_CHECKS = 0;
drop table if exists sys_dept;
drop table if exists sys_user;
drop table if exists sys_role;
drop table if exists sys_menu;
drop table if exists sys_user_role;
drop table if exists sys_role_menu;
drop table if exists sys_role_dept;
drop table if exists sys_dict_type;
drop table if exists sys_dict_data;
drop table if exists sys_config;
drop table if exists sys_notice;
drop table if exists sys_notice_read;
drop table if exists sys_oper_log;
drop table if exists sys_logininfor;
drop table if exists sys_menu_i18n;
SET FOREIGN_KEY_CHECKS = 1;
