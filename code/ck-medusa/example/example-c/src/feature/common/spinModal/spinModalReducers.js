/**
 * 公共的过度形式的模态框处理
 */
import Immutable from 'immutable';

import { COMMON_SPIN_MODAL, COMMON_SPIN_MODAL_DIS } from '../redux/commonActionTypes';
import { SM_DEFAULT_TYPE } from './componentsTypes';

export default function spinModals(state = Immutable.Map(), action) {
  switch (action.type) {
    case COMMON_SPIN_MODAL: {
      const payload = handlerPayload(action);
      return state.set(payload.spinModalType, { ...payload, visible: true });
    }
    case COMMON_SPIN_MODAL_DIS: {
      const payload = handlerPayload(action);
      return state.update(payload.spinModalType, conf => ({ ...conf, visible: false }));
    }
    default:
      return state;
  }
}

function handlerPayload(action) {
  let payload = action.payload;
  if (!payload || !payload.spinModalType) {
    payload = { ...payload, spinModalType: SM_DEFAULT_TYPE };
  }
  return payload;
}
