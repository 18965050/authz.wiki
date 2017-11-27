SET DEFINE OFF;

--cps
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.development','http://cps.xyz.cn','渠道后台管理系统url(开发环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.test','http://cps.xyz.cn','渠道后台管理系统url(测试环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.preview','http://cps.xyz.cn','渠道后台管理系统url(P版环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps','http://cps.xyz.cn','渠道后台管理系统url','3adbeccaa7c2159d6254f503ddd8cbb1');


INSERT INTO INS.ADM2_MENU (MENU_ID, PARENT_ID, TYPE, MENU_GROUP, KEY, TITLE, DESCRIPTION, URL, PERMS_EXPS, POWER, STATUS, ICON)
VALUES (400, 0, 0, 'DEFAULT', 'UNION_ADMIN', 'UNION系统(cps)', 'UNION系统(cps)', '${cps}', NULL, 4, 1,'link');

COMMIT;
