import { createAction, createActions } from "redux-actions";
import { message } from "antd";
import { getModules, getRoles } from "../../../api/perm";
import ERROR_HANDLER_TYPE from "../../../common/apiutils";
import {
  PERM_LIST_FILTER_CHANGE,
  PERM_LIST_SEARCH,
  PERM_LIST_SEARCH_SUC,
  PERM_LIST_SEARCH_FAIL,
  PERM_DETAIL_KEY_CHANGE,
  PERM_ROLES_SEARCH,
  PERM_ROLES_SEARCH_SUC,
  PERM_ROLES_SEARCH_FAIL,
} from "./constants";

/******************************
 * 权限模块列表
 ******************************/
export const onPermListFilterChange = createAction(PERM_LIST_FILTER_CHANGE);
const PermListSearch = createAction(PERM_LIST_SEARCH);
const PermListSearchSuc = createAction(PERM_LIST_SEARCH_SUC);
const PermListSearchFail = createAction(PERM_LIST_SEARCH_FAIL);
export function onPermListSearch() {
  return (dispatch) => {
    dispatch(PermListSearch());
    getModules({}, (res) => {
      dispatch(PermListSearchSuc(res));
    }, (e) => {
      dispatch(PermListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`权限模块列表数据获取失败：[error code]${e.ret}, ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

/******************************
 * 权限详情
 ******************************/
export const onPermDetailKeyChange = createAction(PERM_DETAIL_KEY_CHANGE);
const permRolesSearch = createAction(PERM_ROLES_SEARCH);
const permRolesSearchSuc = createAction(PERM_ROLES_SEARCH_SUC);
const permRolesSearchFail = createAction(PERM_ROLES_SEARCH_FAIL);
export function onPermRolesSearch(params) {
  console.log('onPermRolesSearch permId', params)
  return (dispatch) => {
    dispatch(permRolesSearch());
    getRoles({data: params}, (res) => {
      console.log('onPermRolesSearch res', res);
      dispatch(permRolesSearchSuc(res));
    }, (e) => {
      dispatch(permRolesSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`权限详情数据获取失败：[error code]${e.ret}, ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}
