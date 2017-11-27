/**
 * Created by Zhang Peng on 2017/7/6.
 */
import { combineReducers } from 'redux';
import { routerReducer as router } from 'react-router-redux';
import menu from '../../features/menu/redux/reducers';
import role from '../../features/role/redux/reducers';
import user from '../../features/user/redux/reducers';
import perm from '../../features/perm/redux/reducers';

const rootReducer = combineReducers({
  menu,
  role,
  user,
  perm,
  router,
});
export default rootReducer;
