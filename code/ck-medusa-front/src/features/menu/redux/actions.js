import { createAction } from 'redux-actions';
import { message } from 'antd';
import ERROR_HANDLER_TYPE from '../../../common/apiutils';
import { getValidMenuList, getAllMenuList } from '../../../api/menu';
import {
  MENU_LIST_SEARCH,
  MENU_LIST_SEARCH_SUC,
  MENU_LIST_SEARCH_FAIL,
  MENU_VALID_LIST_SEARCH,
  MENU_VALID_LIST_SEARCH_SUC,
  MENU_VALID_LIST_SEARCH_FAIL,
  MENU_DETAIL_KEY_CHANGE,
  MENU_NAVPATH_CHANGE,
} from './constants';

const menuListSearch = createAction(MENU_LIST_SEARCH);
const menuListSearchSuc = createAction(MENU_LIST_SEARCH_SUC);
const menuListSearchFail = createAction(MENU_LIST_SEARCH_FAIL);
export function onMenuListSearch() {
  return (dispatch) => {
    dispatch(menuListSearch());
    getAllMenuList({ data: {} }, (res) => {
      dispatch(menuListSearchSuc(res));
    }, (e) => {
      dispatch(menuListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`菜单列表数据获取失败：[error code]${e.ret}, ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

/**
 * 菜单有效列表
 */
const menuValidListSearch = createAction(MENU_VALID_LIST_SEARCH);
const menuValidListSearchSuc = createAction(MENU_VALID_LIST_SEARCH_SUC);
const menuValidListSearchFail = createAction(MENU_VALID_LIST_SEARCH_FAIL);
export function onMenuValidListSearch() {
  return (dispatch) => {
    dispatch(menuValidListSearch());

    getValidMenuList({ data: {} }, (res) => {
      dispatch(menuValidListSearchSuc(res));
    }, (e) => {
      dispatch(menuValidListSearchFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`菜单有效列表数据获取失败：[error code]${e.ret}, ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

export const onMenuDetailKeyChange = createAction(MENU_DETAIL_KEY_CHANGE);
const menuNavpathChange = createAction(MENU_NAVPATH_CHANGE);
export const onMenuNavpathChange = (path, key) => {
  return (dispatch) => {
    dispatch(menuNavpathChange(path, key));
  }
};
