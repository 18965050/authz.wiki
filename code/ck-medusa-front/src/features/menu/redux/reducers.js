import _ from 'lodash';
import { combineReducers } from 'redux';
import {
  MENU_LIST_SEARCH,
  MENU_LIST_SEARCH_SUC,
  MENU_LIST_SEARCH_FAIL,
  MENU_VALID_LIST_SEARCH,
  MENU_VALID_LIST_SEARCH_SUC,
  MENU_VALID_LIST_SEARCH_FAIL,
  MENU_DETAIL_KEY_CHANGE,
  MENU_NAVPATH_CHANGE
} from './constants';

const initialState = {
  loading: false
};
const validList = (state = initialState, action = {}) => {
  switch (action.type) {
    case MENU_VALID_LIST_SEARCH:
      return { ...state, loading: false };
    case MENU_VALID_LIST_SEARCH_SUC:
      return _.get(action, ['payload'], initialState);
    case MENU_VALID_LIST_SEARCH_FAIL:
      return { ...state, loading: false };
    case MENU_NAVPATH_CHANGE: {
      // let navpath = [], tmpOb, tmpKey, children;
      // if (Array.isArray(action.payload)) {
      //   action.payload.reverse().map((item) => {
      //     if (item.indexOf('sub') !== -1) {
      //       tmpKey = item.replace('sub', '');
      //       tmpOb = _.find(state.validList, function (o) {
      //         return o.key == tmpKey;
      //       });
      //       children = tmpOb.children;
      //       navpath.push({
      //         key: tmpOb.key,
      //         title: tmpOb.title,
      //         icon: tmpOb.icon,
      //         type: tmpOb.type,
      //         url: tmpOb.url,
      //       })
      //     }
      //     if (item.indexOf('menu') !== -1) {
      //       tmpKey = item.replace('menu', '');
      //       if (children) {
      //         tmpOb = _.find(children, function (o) {
      //           return o.key == tmpKey;
      //         });
      //         navpath.push({
      //           key: tmpOb.key,
      //           title: tmpOb.title,
      //           icon: tmpOb.icon,
      //           type: tmpOb.type,
      //           url: tmpOb.url,
      //         });
      //       }
      //     }
      //   })
      // }
      // return Object.assign({}, state, {
      //   currentIndex: action.payload.key,
      //   navpath: navpath
      // });
    }
      return state;
    default:
      return state;
  }
};
const list = (state = initialState, action = {}) => {
  switch (action.type) {
    case MENU_LIST_SEARCH:
      return state;
    case MENU_LIST_SEARCH_SUC:
      return _.get(action, ['payload'], initialState);
    case MENU_LIST_SEARCH_FAIL:
      return state;
    default:
      return state;
  }
};
function key(state = { visible: false }, action = {}) {
  switch (action.type) {
    case MENU_DETAIL_KEY_CHANGE: {
      return action.payload;
    }
    default:
      return state;
  }
}
const menu = combineReducers({
  validList, list, key
});
export default menu;
