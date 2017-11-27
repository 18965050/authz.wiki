import _ from 'lodash';
import { combineReducers } from 'redux';
import { CACHE_SYNC, CACHE_SYNC_SUC, CACHE_SYNC_FAIL } from './constants';

const cache = (state = {}, action = {}) => {
  switch (action.type) {
    case CACHE_SYNC:
      return { ...state, loading: false };
    case CACHE_SYNC_SUC:
      return _.get(action, ['payload'], state);
    case CACHE_SYNC_FAIL:
      return { ...state, loading: false };
    default:
      return state;
  }
};
export default cache;
