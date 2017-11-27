/**
 * 公共的过度形式的模态框事件
 */
import { createAction } from 'redux-actions';

import { COMMON_SPIN_MODAL, COMMON_SPIN_MODAL_DIS } from '../redux/commonActionTypes';

const spinModalActionHandler = ({ spinModalType, title, width, footer, size, tip } = {}) => ({
  spinModalType,
  title,
  width,
  footer,
  size,
  tip,
});

export const showSpinModal = createAction(COMMON_SPIN_MODAL, spinModalActionHandler);
export const hideSpinModal = createAction(COMMON_SPIN_MODAL_DIS, spinModalActionHandler);
