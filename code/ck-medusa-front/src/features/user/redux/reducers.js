import { combineReducers } from 'redux';
import {
  USER_LIST_FILTER_INIT,
  USER_LIST_FILTER_CHANGE,
  USER_LIST_SEARCH,
  USER_LIST_SEARCH_SUC,
  USER_LIST_SEARCH_FAIL,
  ORG_LIST_SEARCH,
  ORG_LIST_SEARCH_SUC,
  ORG_LIST_SEARCH_FAIL,
  USER_EDIT_CHANGE,
  USER_EDIT_PWD_CHANGE,
  USER_EDIT,
  USER_EDIT_SUC,
  USER_EDIT_FAIL
} from './constants';
import role from './roleReducers';
import _ from 'lodash';

const filterInitState = {
  pageIndex: 1,
  limit: 10
};
function filter(state = filterInitState, action = {}) {
  switch (action.type) {
    case USER_LIST_FILTER_INIT:
      return userListFilterInitState;
    case USER_LIST_FILTER_CHANGE: {
      return { ...state, ...action.payload };
    }
    default:
      return state;
  }
}

const userListInitState = {
  dataList: [],
  totalPage: 0,
  totalCount: 0,
  currentPage: 0,
  limit: 10,
  loading: true
};
function result(state = userListInitState, action = {}) {
  switch (action.type) {
    case USER_LIST_SEARCH:
      return { ...state, loading: true };
    case USER_LIST_SEARCH_SUC: {
      return { ..._.get(action, ['payload'], state), loading: false };
    }
    case USER_LIST_SEARCH_FAIL:
      return { ...state, loading: false };
    default:
      return state;
  }
}
const list = combineReducers({
  filter, result
});

const initEdit = { visible: false, pwdVisible: false };
function edit(state = initEdit, action) {
  switch (action.type) {
    case USER_EDIT_CHANGE:
      return { ...state, ...action.payload };
    case USER_EDIT_PWD_CHANGE:
      return { ...state, ...action.payload };
    case USER_EDIT:
      return { ...state };
    case USER_EDIT_SUC: {
      return { ..._.get(action, ['payload'], state) };
    }
    case USER_EDIT_FAIL:
      return { ...state };
    default:
      return state;
  }
}

const initOrg = { list: [] };
function org(state = initOrg, action) {
  switch (action.type) {
    case ORG_LIST_SEARCH:
      return { ...state, loading: true };
    case ORG_LIST_SEARCH_SUC: {
      return { ..._.get(action, ['payload'], state), loading: false };
    }
    case ORG_LIST_SEARCH_FAIL:
      return { ...state, loading: false };
    default:
      return state;
  }
}

const user = combineReducers({
  list, edit, role, org
});
export default user;
