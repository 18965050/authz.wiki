import React, { PropTypes } from 'react';
import { Router, Route, IndexRedirect } from 'react-router';

import CommonUnusualView from './features/unusual/CommonUnusualView';
import NotFoundView from './features/unusual/NotFoundView';
import ErrorView from './features/unusual/ErrorView';

import HomeView from './features/common/home/HomeView';
import UserListView from './features/user/UserListView';
import RoleListView from './features/role/RoleListView';
import PermListView from './features/perm/PermListView';
import MenuListView from './features/menu/MenuListView';
import CacheListView from './features/cache/CacheListView';

import authHelper from './authHelper';

const LoginRoute = authHelper.Route;
const requireAuth = authHelper.requireAuth;
const DashboardLayout = authHelper.DashboardLayout;

/**
 * 系统路由
 */
export default class Routes extends React.Component {

  static propTypes = {
    history: PropTypes.object.isRequired,
    store: PropTypes.object,
  };

  render() {
    return (
      <Router history={this.props.history}>
        <Route path="/" component={DashboardLayout} onEnter={requireAuth}>
          <IndexRedirect to="/auth/user/list" />
          <Route path="/auth">
            <Route path="home" component={HomeView} />
            <Route path="user/list" component={UserListView} />
            <Route path="role/list" component={RoleListView} />
            <Route path="perm/list" component={PermListView} />
            <Route path="menu/list" component={MenuListView} />
            <Route path="cache/sync" component={CacheListView} />
          </Route>
        </Route>
        {LoginRoute}
        <Router component={CommonUnusualView}>
          <Route path="/error" component={ErrorView} />
          <Route path="*" component={NotFoundView} />
        </Router>
      </Router>
    );
  }
}
