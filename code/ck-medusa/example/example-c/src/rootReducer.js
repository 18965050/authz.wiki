import { combineReducers } from 'redux';
import { routerReducer as router } from 'react-router-redux';
/* 公共 */
import menu from './feature/common/menu/menuReducer';
import spinModals from './feature/common/spinModal/spinModalReducers';
import needLeaveConfirm from './feature/common/leaveConfirm/leaveConfirmReducers';

export default combineReducers({
  menu,
  spinModals,
  needLeaveConfirm,
  router,
});
