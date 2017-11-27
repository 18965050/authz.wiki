import { combineReducers } from 'redux';
import {
  ROLE_LIST_INIT,
  ROLE_LIST_LOADING,
  ROLE_LIST_LOADING_END,
  ROLE_SEARCH,
  ROLE_SEARCH_SUCCESS,
  ROLE_SEARCH_FAILURE,
  ROLE_SEARCH_CHANGE,
  ROLE_EDIT_CHANGE,
  ROLE_RELATE_PERM_CHANGE,
  ROLE_RELATE_USER_CHANGE,
  ROLE_RESULT_SELECT,
} from './constants'

const initSearch = {};
function search(state = initSearch, action) {
  switch (action.type) {
    case ROLE_LIST_INIT:
      return initResult;
    case ROLE_SEARCH_CHANGE:
      if (action.payload && action.payload.reset) {
        return initSearch;
      }
      return { ...state, ...action.payload };
    case ROLE_SEARCH:
    case ROLE_SEARCH_SUCCESS:
    case ROLE_SEARCH_FAILURE:
      return state;
    default:
      return state;
  }
}

const initResult = { selects: [] };
function result(state = initResult, action) {
  switch (action.type) {
    case ROLE_LIST_INIT:
      return initResult;
    case ROLE_SEARCH_SUCCESS:
      return { ...action.payload.data, selects: [] };
    case ROLE_RESULT_SELECT:
      return { ...state, selects: action.payload }
    default:
      return state;
  }
}
const initEdit = { visible: false };
function edit(state = initEdit, action) {
  switch (action.type) {
    case ROLE_EDIT_CHANGE:
      return { ...state, ...action.payload };
    default:
      return state;
  }
}

const initPerm = { list: [], checkedKeys: [], roleId: undefined, roleIds: [], visible: false };
function perm(state = initPerm, action) {
  switch (action.type) {
    case ROLE_RELATE_PERM_CHANGE:
      return { ...state, ...action.payload };
    default:
      return state;
  }
}

const initUser = {
  list: [],
  checkedKeys: [],
  roleId: undefined,
  visible: false,
  loading: false
};

function user(state = initUser, action) {
  switch (action.type) {
    case ROLE_RELATE_USER_CHANGE:
      return { ...state, ...action.payload };
    default:
      return state;
  }
}

const initLoading = false;
function loading(state = initLoading, action) {
  switch (action.type) {
    case ROLE_LIST_LOADING:
      return true;
    case ROLE_LIST_LOADING_END:
      return false;
    default:
      return state;
  }
}

const role = combineReducers({
  search, result, edit, perm, user, loading
});
export default role;
