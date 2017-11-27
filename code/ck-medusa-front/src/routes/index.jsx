/**
 * @file React Router 入口。
 * <p>本项目使用 React Router 4.x</p>
 * @author Zhang Peng
 * @see https://reacttraining.com/react-router/
 * @see https://reacttraining.cn/
 */
import React from "react";
import { Route, Switch } from "react-router-dom";
import CoreContainer from "../containers/Core";

/**
 * 子路由表
 */
export const ChildRoutes = [
  {
    'path': '/pages/home',
    'component': require('../features/common/home/HomeView').default,
    'exactly': true
  },
  {
    'path': '/pages/user',
    'component': require('../features/user/UserListView').default
  },
  {
    'path': '/pages/role',
    'component': require('../features/role/RoleListView').default
  },
  {
    'path': '/pages/perm',
    'component': require('../features/perm/PermListView').default
  },
];

/**
 * 默认路由
 * @type {XML}
 */
const Routes = (
  <Switch>
    <Route path="/" component={CoreContainer}/>
  </Switch>
);
export default Routes;
