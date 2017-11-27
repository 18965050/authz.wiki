import { combineReducers } from 'redux';
import {
  ROLE_LIST_FILTER_CHANGE,
  ROLE_LIST_SEARCH,
  ROLE_LIST_SEARCH_SUC,
  ROLE_LIST_SEARCH_FAIL,
  USER_RELATE_ROLE_CHANGE,
  ROLE_SELECTED_LIST_SEARCH,
  ROLE_SELECTED_LIST_SEARCH_SUC,
  ROLE_SELECTED_LIST_SEARCH_FAIL
} from './constants';
import _ from 'lodash';

function filter(state = { limit: 10, pageIndex: 1, statusEq: 1 }, action = {}) {
  switch (action.type) {
    case ROLE_LIST_FILTER_CHANGE: {
      return action.payload;
    }
    default:
      return state;
  }
}

const initRoleListResult = {
  dataList: [],
  totalPage: 0,
  totalCount: 0,
  currentPage: 0
};
function result(state = initRoleListResult, action = {}) {
  switch (action.type) {
    case ROLE_LIST_SEARCH:
      return { ...state, loading: true };
    case ROLE_LIST_SEARCH_SUC: {
      return { ..._.get(action, ['payload'], state), loading: false };
    }
    case ROLE_LIST_SEARCH_FAIL:
      return { ...state, loading: false };
    default:
      return state;
  }
}

const list = combineReducers({
  filter, result
});

function key(state = { visible: false }, action = {}) {
  switch (action.type) {
    case USER_RELATE_ROLE_CHANGE: {
      return action.payload;
    }
    default:
      return state;
  }
}

const initSelectedListResult = {
  dataList: [],
};
function selectedList(state = initSelectedListResult, action = {}) {
  switch (action.type) {
    case ROLE_SELECTED_LIST_SEARCH:
      return { ...state, loading: true };
    case ROLE_SELECTED_LIST_SEARCH_SUC: {
      return { ..._.get(action, ['payload'], state), loading: false };
    }
    case ROLE_SELECTED_LIST_SEARCH_FAIL:
      return initSelectedListResult;
    default:
      return state;
  }
}

const role = combineReducers({
  list, selectedList, key
});
export default role;
