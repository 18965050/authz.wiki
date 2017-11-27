set define off;

update ins.base_config_info a set a.data_id='cst.development' where a.group_id='conf_sso_menuurl' and a.data_id='cst.develop';
update ins.base_config_info a set a.data_id='cst.preview' where a.group_id='conf_sso_menuurl' and a.data_id='cst.pversion';
update ins.base_config_info a set a.data_id='medusa.development',a.data_value='http://dauth.xyz.cn' where a.group_id='conf_sso_menuurl' and a.data_id='medusa.develop';
update ins.base_config_info a set a.data_id='medusa.preview' where a.group_id='conf_sso_menuurl' and a.data_id='medusa.pversion';
update ins.base_config_info a set a.data_id='puck.development',a.data_value='http://dd.xyz.cn' where a.group_id='conf_sso_menuurl' and a.data_id='puck.develop';
update ins.base_config_info a set a.data_id='puck.preview' where a.group_id='conf_sso_menuurl' and a.data_id='puck.pversion';
update ins.base_config_info a set a.data_id='lion.development' where a.group_id='conf_sso_menuurl' and a.data_id='lion.develop';
update ins.base_config_info a set a.data_id='lion.preview' where a.group_id='conf_sso_menuurl' and a.data_id='lion.pversion';

commit;
