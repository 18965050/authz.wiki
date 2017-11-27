/**
 * 公共的页面离开（跳转）确认功能开关 selector
 */
import _ from 'lodash';

/**
 * 是否需要离开确认，从全局 state 中取。如果 state 中未定义，默认为 true
 * @param state
 * @returns {boolean}
 */
export const needLeaveConfirmSelector = (state) => {
  return !_.isUndefined(state.needLeaveConfirm) ? state.needLeaveConfirm : true;
};
