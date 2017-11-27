/**
 * 分页列表相关 Utils
 */
import { push } from "react-router-redux";
import _ from "lodash";

/**
 * 改变列表地址。根据情况判断是否需要，如果就是默认条件则不改变
 * @param location
 * @param params
 * @param dispatch
 */
export function changeListUrl(location, params, dispatch) {
  const needChangeUrl = _.has(location.query, 'pageIndex')
    || !_.isEqual(params, {
      limit: 10,
      pageIndex: 1,
    });
  if (needChangeUrl) {
    dispatch(push({
      pathname: location.pathname,
      query: params,
    }));
  }
}

