/**
 * Router 相关 selector，在 Container 中都可用
 */
export const paramsSelector = (_, props) => props.params; // url 中参数
export const querySelector = (_, props) => props.location.query; // 请求参数
export const pathnameSelector = (_, props) => props.location.pathname; // 路径
export const locationSelector = state => state.router.locationBeforeTransitions;
