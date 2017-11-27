import { createAction } from 'redux-actions';
import { message } from 'antd';
import { getRoleList } from '../../../api/role';
import { bindRoles, getSelectedRoleList } from '../../../api/user';
import ERROR_HANDLER_TYPE from '../../../common/apiutils';
import {
  USER_RELATE_ROLE_CHANGE,
  ROLE_LIST_FILTER_CHANGE,
  ROLE_LIST_SEARCH,
  ROLE_LIST_SEARCH_SUC,
  ROLE_LIST_SEARCH_FAIL,
  ROLE_SELECTED_LIST_SEARCH,
  ROLE_SELECTED_LIST_SEARCH_SUC,
  ROLE_SELECTED_LIST_SEARCH_FAIL,
  USER_BIND_ROLES_CHANGE,
  USER_BIND_ROLES_CHANGE_SUC,
  USER_BIND_ROLES_CHANGE_FAIL
} from './constants';

/**
 * 角色列表
 */
export const onRoleListFilterChange = createAction(ROLE_LIST_FILTER_CHANGE);
const roleListSearch = createAction(ROLE_LIST_SEARCH);
const roleListSearchSuc = createAction(ROLE_LIST_SEARCH_SUC);
const roleListSearchFail = createAction(ROLE_LIST_SEARCH_FAIL);
export function onRoleListSearch(parms) {
  console.log('onRoleListSearch', parms);
  return (dispatch) => {
    dispatch(roleListSearch());
    getRoleList({ data: { ...parms } }, (data) => {
      dispatch(roleListSearchSuc(data));
    }, (e) => {
      dispatch(roleListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`查询角色列表信息失败。code: ${e.ret}, msg: ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

const roleSelectedListSearch = createAction(ROLE_SELECTED_LIST_SEARCH);
const roleSelectedListSearchSuc = createAction(ROLE_SELECTED_LIST_SEARCH_SUC);
const roleSelectedListSearchFail = createAction(ROLE_SELECTED_LIST_SEARCH_FAIL);
export function onRoleSelectedListSearch(parms) {
  console.log('onRoleSelectedListSearch', parms);
  return (dispatch) => {
    dispatch(roleSelectedListSearch());
    getSelectedRoleList({ data: { ...parms } }, (data) => {
      dispatch(roleSelectedListSearchSuc({ dataList: data }));
    }, (e) => {
      dispatch(roleSelectedListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

export const onUserRelateRoleChange = createAction(USER_RELATE_ROLE_CHANGE);

export const userBindRolesChange = createAction(USER_BIND_ROLES_CHANGE);
export const userBindRolesChangeSuc = createAction(USER_BIND_ROLES_CHANGE_SUC);
export const userBindRolesChangeFail = createAction(USER_BIND_ROLES_CHANGE_FAIL);
export function onUserBindRolesChange(parms) {
  console.log('onRoleSelectedListSearch', parms);
  return (dispatch) => {
    dispatch(userBindRolesChange());
    bindRoles({ data: parms }, (res) => {
      dispatch(userBindRolesChangeSuc(res));
    }, (e) => {
      dispatch(userBindRolesChangeFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`用户绑定角色信息失败。code: ${e.ret}, msg: ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}
