import { MENU_SELECTED, INIT_CURRENT_MENU } from './menuActions';

const initialMenu = {
  currentKey: 'home',
  currentSubMenu: '',
  navpath: [],
};

export default function menu(menuState = initialMenu, action) {
  switch (action.type) {
    case MENU_SELECTED:
      return { ...menuState, currentKey: action.payload.key, navpath: action.payload.keyPath };
    case INIT_CURRENT_MENU:
      return { ...menuState, ...action.payload };
    default:
      return menuState;
  }
}
