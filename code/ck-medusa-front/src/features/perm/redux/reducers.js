import { combineReducers } from "redux";
import {
  PERM_LIST_FILTER_CHANGE,
  PERM_LIST_SEARCH_SUC,
  PERM_DETAIL_KEY_CHANGE,
  PERM_ROLES_SEARCH,
  PERM_ROLES_SEARCH_SUC,
  PERM_ROLES_SEARCH_FAIL
} from "./constants";
import _ from "lodash";

function filter(state = {content: ''}, action = {}) {
  switch (action.type) {
    case PERM_LIST_FILTER_CHANGE: {
      return action.payload;
    }
    default:
      return state;
  }
}
function result(state = [], action = {}) {
  switch (action.type) {
    case PERM_LIST_SEARCH_SUC: {
      return {dataList: _.get(action, ['payload'], state)};
    }
    default:
      return state;
  }
}
const list = combineReducers({
  filter, result
});

const permDetailKey = {
  visible: false,
};
function key(state = permDetailKey, action = {}) {
  switch (action.type) {
    case PERM_DETAIL_KEY_CHANGE: {
      return action.payload;
    }
    default:
      return state;
  }
}
function roles(state = [], action = {}) {
  switch (action.type) {
    case PERM_ROLES_SEARCH:
      return state;
    case PERM_ROLES_SEARCH_SUC:
      return [..._.get(action, ['payload'], [])];
    case PERM_ROLES_SEARCH_FAIL: {
      return state;
    }
    default:
      return state;
  }
}
const detail = combineReducers({
  key, roles
});

const perm = combineReducers({
  list, detail
});
export default perm;
