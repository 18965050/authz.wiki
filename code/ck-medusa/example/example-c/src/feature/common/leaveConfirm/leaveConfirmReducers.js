/**
 * 公共的页面离开（跳转）确认功能开关 处理
 */
import { COMMON_LEAVE_CONFIRM_ON, COMMON_LEAVE_CONFIRM_OFF } from '../redux/commonActionTypes';

export default function needLeaveConfirm(state = true, action) {
  switch (action.type) {
    case COMMON_LEAVE_CONFIRM_ON:
      return true;
    case COMMON_LEAVE_CONFIRM_OFF:
      return false;
    default:
      return state;
  }
}
