import { push } from 'react-router-redux';
import { createAction } from 'redux-actions';

export const MENU_SELECTED = 'MENU_SELECTED';
export const INIT_CURRENT_MENU = 'INIT_CURRENT_MENU';
export const menuSelectedAction = createAction(MENU_SELECTED);
// 第一次load页面初始化菜单选中状态
export const initCurrentMenuAction = createAction(INIT_CURRENT_MENU);

export function selectMenu({ key, keyPath }) {
  return (dispatch) => {
    dispatch(menuSelectedAction({ key, keyPath }));
    // 路由
    const path = keyPath.reduceRight((parent, current) => `${parent}/${current}`, '');
    dispatch(push(path));
  };
}
