import { createAction, createActions } from 'redux-actions';
import { message, Modal } from 'antd';
import { getUserList, setUserStatus, saveUser } from '../../../api/user';
import { getOrgList } from '../../../api/org';
import ERROR_HANDLER_TYPE from '../../../common/apiutils';
import {
  USER_EDIT_CHANGE,
  USER_EDIT_PWD_CHANGE,
  USER_LIST_FILTER_INIT,
  USER_LIST_FILTER_CHANGE,
  USER_LIST_SEARCH,
  USER_LIST_SEARCH_SUC,
  USER_LIST_SEARCH_FAIL,
  ORG_LIST_SEARCH,
  ORG_LIST_SEARCH_SUC,
  ORG_LIST_SEARCH_FAIL,
  USER_EDIT,
  USER_EDIT_SUC,
  USER_EDIT_FAIL
} from './constants';

/**
 * 用户列表
 */
export const onUserListFilterInit = createAction(USER_LIST_FILTER_INIT);
export const onUserListFilterChange = createAction(USER_LIST_FILTER_CHANGE);
export const userListSearch = createAction(USER_LIST_SEARCH);
export const userListSearchSuc = createAction(USER_LIST_SEARCH_SUC);
export const userListSearchFail = createAction(USER_LIST_SEARCH_FAIL);

export function onUserListSearch(params) {
  return (dispatch) => {
    dispatch(userListSearch());
    getUserList({ data: params }, (res) => {
      dispatch(userListSearchSuc(res));
    }, (e) => {
      dispatch(userListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`查询用户列表失败。code: ${e.ret}, msg: ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

/**
 * 用户编辑
 */
export const onUserEditChange = createAction(USER_EDIT_CHANGE);
export const onUserEditPwdChange = createAction(USER_EDIT_PWD_CHANGE);
export const userEdit = createAction(USER_EDIT);
export const userEditSuc = createAction(USER_EDIT_SUC);
export const userEditFail = createAction(USER_EDIT_FAIL);

export function onUserStatusChange(userId, status, dispatchCallBack = () => {
}) {
  const data = { userId, status };
  return () => {
    setUserStatus({ data }, (res) => {
      dispatchCallBack({ suc: res });
    }, (e) => {
      dispatchCallBack({ error: e });
      return true;
    });
  };
}

export function onUserEdit(params) {
  return (dispatch) => {
    dispatch(userEdit());
    saveUser({ data: params }, (res) => {
      dispatch(userEditSuc(res));
    }, (e) => {
      dispatch(userEditFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`存储记录失败。code: ${e.ret}, msg: ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

/**
 * 组织列表
 */
export const orgListSearch = createAction(ORG_LIST_SEARCH);
export const orgListSearchSuc = createAction(ORG_LIST_SEARCH_SUC);
export const orgListSearchFail = createAction(ORG_LIST_SEARCH_FAIL);

export function onOrgListSearch() {
  return (dispatch) => {
    dispatch(orgListSearch());
    getOrgList({}, (res) => {
      dispatch(orgListSearchSuc({ list: res }));
    }, (e) => {
      dispatch(orgListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`组织列表数据获取失败。code: ${e.ret}, msg: ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}
