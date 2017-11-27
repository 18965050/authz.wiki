/**
 * 公共的页面离开（跳转）确认功能 Actions
 */
import { createActions } from 'redux-actions';

import { COMMON_LEAVE_CONFIRM_ON, COMMON_LEAVE_CONFIRM_OFF } from '../redux/commonActionTypes';

export const {
               commonLeaveConfirmOn,
               commonLeaveConfirmOff,
             } = createActions(COMMON_LEAVE_CONFIRM_ON, COMMON_LEAVE_CONFIRM_OFF);
