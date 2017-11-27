set define off;

--产品2.0
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','puck.development','http://dd.xyz.cn','产品2.0后台管理系统url(开发环境)','11d31efdb5b2b6ff22482fe5bd898a08');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','puck.test','http://td.xyz.cn','产品2.0后台管理系统url(测试环境)','1964394f87788715f6c148282bbc92e6');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','puck.preview','http://pd.xyz.cn','产品2.0后台管理系统url(P版环境)','abb016704e2c6ba2cd9d50eee73ba28d');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','puck','http://d.xyz.cn','产品2.0后台管理系统url','6fcc43d3bfb8beec35cdc53d7333236b');

--权限系统
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','medusa.development','http://dauth.xyz.cn','权限管理系统url(开发环境)','a600def889c4704f5fafcc22400d6f26');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','medusa.test','http://tauth.xyz.cn','权限管理系统url(测试环境)','3ad319a24e36e33ed7e409e41d2b5932');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','medusa.preview','http://pauth.xyz.cn','权限管理系统url(P版环境)','8602a9fecb9405be85123fac086ab25b');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','medusa','http://auth.xyz.cn','权限管理系统url','a600def889c4704f5fafcc22400d6f26');

--cst
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cst.development','http://cst.xyz.cn','官网后台管理系统url(开发环境)','57619a434714b3628283bc2a5348c91c');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cst.test','http://cst.xyz.cn','官网后台管理系统url(测试环境)','57619a434714b3628283bc2a5348c91c');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cst.preview','http://cst.xyz.cn','官网后台管理系统url(P版环境)','57619a434714b3628283bc2a5348c91c');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cst','http://cst.xyz.cn','官网后台管理系统url','57619a434714b3628283bc2a5348c91c');

--cps
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.development','http://cps.xyz.cn','渠道后台管理系统url(开发环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.test','http://cps.xyz.cn','渠道后台管理系统url(测试环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps.preview','http://cps.xyz.cn','渠道后台管理系统url(P版环境)','3adbeccaa7c2159d6254f503ddd8cbb1');
insert into ins.base_config_info(config_id,group_id,data_id,data_value,description,md5)
values(S_BASE_CONFIG_INFO.nextval,'conf_sso_menuurl','cps','http://cps.xyz.cn','渠道后台管理系统url','3adbeccaa7c2159d6254f503ddd8cbb1');

commit;
