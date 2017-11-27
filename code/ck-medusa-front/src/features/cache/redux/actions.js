import { createAction } from 'redux-actions';
import { message } from 'antd';
import ERROR_HANDLER_TYPE from '../../../common/apiutils';
import { syncCache } from '../../../api/cache';
import { CACHE_SYNC, CACHE_SYNC_SUC, CACHE_SYNC_FAIL } from './constants';

const cacheSync = createAction(CACHE_SYNC);
const cacheSyncSuc = createAction(CACHE_SYNC_SUC);
const cacheSyncFail = createAction(CACHE_SYNC_FAIL);
export function onCacheSync() {
  return (dispatch) => {
    dispatch(cacheSync());
    syncCache({}, (res) => {
      dispatch(cacheSyncSuc(res));
      message.info('刷新缓存成功');
    }, (e) => {
      dispatch(cacheSyncFail(e));
      if (e.ret && e.ret !== -1) {
        message.error(`同步缓存失败：[error code]${e.ret}, ${e.msg}`);
        return ERROR_HANDLER_TYPE.NO;
      }
      return ERROR_HANDLER_TYPE.SYSTEM;
    });
  };
}

